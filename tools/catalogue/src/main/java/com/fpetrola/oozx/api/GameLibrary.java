/*
 * Copyright (c) 2023-2026 Fernando Damian Petrola
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.fpetrola.oozx.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * What is on this machine, said in the same terms as what is on the net: each file that can be
 * loaded, and which game of the catalogue it turned out to be.
 * <p>
 * Identifying it once and writing it down is the point. A file called RENE256.SNA is Renegade for
 * anything that asks afterwards - its pokes, its details, its map - instead of being a name that
 * matched nothing. What could not be identified stays in the library as unknown rather than being
 * dropped, because it is still a game somebody has.
 * <p>
 * Where the library is kept, which files count, and how to get the game's bytes out of one are the
 * caller's to decide: this end is handed them, so that the list of formats the emulator knows and
 * the readers that unpack a snapshot stay where they already live.
 */
public class GameLibrary {
  private static final ObjectMapper JSON = new ObjectMapper();
  /** Bumped whenever a copy starts recording something new, or a file would now be answered differently. */
  private static final int FORMAT = 3;
  /** Below this, one chunk shared by accident would be a tenth of the game or more, too close to sure. */
  private static final int TOO_SMALL = 10;

  private final Map<String, Copy> byPath = new LinkedHashMap<>();
  /** The paths of the copies of each game, kept along with byPath so that asking for them is not a walk of the library. */
  private final Map<String, Set<String>> byGame = new HashMap<>();
  private final GameFingerprint.Index catalogue;
  private final Emulator emulator;
  private GameFingerprint.Index learnt = new GameFingerprint.Index();
  private Path learntFile;
  private boolean learntUnreadable;
  private final Set<String> asked = new HashSet<>();

  /**
   * What the emulator knows about a file and this end does not: whether it can open it, where the
   * game's own bytes are inside it.
   */
  public interface Emulator {
    boolean loadable(Path file);

    byte[] payload(Path file) throws IOException;

    /** The part of those bytes a processor has in front of it; all of them, for a file that is not memory. */
    default byte[] inSight(Path file) throws IOException {
      return payload(file);
    }

    /**
     * The endings, in lower case, of the files of the same name beside it, as they are now. Asked
     * again on every scan: they come and go without the game itself changing.
     */
    default List<String> beside(Path file) {
      return List.of();
    }

    /**
     * What the file carries inside that a game otherwise keeps beside it, under the same endings.
     * It depends on the file's bytes, so it is asked only when the file changes.
     */
    default List<String> carried(Path file) {
      return List.of();
    }

    /**
     * Whether what its name promises is what is inside: a run's log called x.log.z80 has the name of a snapshot and
     * the bytes of a text. Asked of what is new or unknown only, so a rescan does not read every game again.
     */
    default boolean opens(Path file) {
      return true;
    }
  }

  public GameLibrary(GameFingerprint.Index catalogue, Emulator emulator) {
    this.catalogue = catalogue;
    this.emulator = emulator;
  }

  /**
   * One game as it sits on this machine. A null game is one the catalogue did not recognise, and
   * the stamp says which catalogue said so.
   * <p>
   * {@code beside} is what was found with the game, raw rather than a verdict: the endings of the
   * files of the same name beside it plus what it {@code carried} inside, in lower case. Null is
   * "not looked at yet", which is how a library written before this reads.
   */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Copy(String path, long size, long modified, GameSummary game, double score,
                     int stamp, List<String> beside, List<String> carried) {

    public boolean identified() {
      return game != null;
    }

    public String title() {
      return identified() ? game.title : Path.of(path).getFileName().toString();
    }

    Copy besideIs(List<String> nowBeside, List<String> nowCarried) {
      Set<String> both = new TreeSet<>(nowBeside);
      both.addAll(nowCarried);
      return new Copy(path, size, modified, game, score, stamp, List.copyOf(both), List.copyOf(nowCarried));
    }

    @Override
    public String toString() {
      return identified() ? game.toString() : title() + " (unknown)";
    }
  }

  public synchronized void learnsIn(Path file) throws IOException {
    learntUnreadable = true;
    learnt = read(file);
    learntUnreadable = false;
    learntFile = file;
  }

  private static GameFingerprint.Index read(Path file) throws IOException {
    GameFingerprint.Index index = new GameFingerprint.Index();
    if (Files.exists(file)) {
      index.load(file);
    }
    return index;
  }

  /** Takes somebody's word for which game a file is, when that is worth remembering. */
  public boolean learn(Path file, String id, String title, double certainty) throws IOException {
    synchronized (this) {
      if (learntFile == null || !emulator.loadable(file) || catalogue.knows(id) || learnt.knows(id)) {
        return false;
      }
    }
    Prints prints = prints(file);
    synchronized (this) {
      learnt = read(learntFile); // another emulator may have learnt since
      if (learnt.knows(id) || prints.whole().chunks().size() < TOO_SMALL) {
        return false;
      }
      GameFingerprint.Match other = match(prints, certainty);
      if (sure(other, certainty)) {
        System.err.println(file + " was not learnt as " + title + ": it looks like " + other.game().title);
        return false;
      }
      learnt.add(GameFingerprint.named(id, title), prints.whole());
      learnt.save(learntFile);
      asked.clear();
      return true;
    }
  }

  /** Asks again about the unknown copies once something was learnt, saving at each name: a cut loses nothing. */
  public int askUnknown(double certainty, Path where) {
    int named = 0;
    for (Copy copy : toAsk()) {
      try {
        Path file = Path.of(copy.path());
        Copy answer = ask(file, copy, certainty);
        if (answer.identified() && answer == of(file)) {
          save(where);
          named++;
        }
      } catch (IOException | RuntimeException unreadable) {
        // It keeps the answer it had.
      }
    }
    return named;
  }

  private synchronized List<Copy> toAsk() {
    return learnt.size() == 0 ? List.of() : unknown().stream().filter(copy -> !asked.contains(copy.path())).toList();
  }

  private record Prints(GameFingerprint whole, GameFingerprint inSight) {
  }

  private Prints prints(Path file) throws IOException {
    return new Prints(GameFingerprint.of(emulator.payload(file)), GameFingerprint.of(emulator.inSight(file)));
  }

  private GameFingerprint.Match match(Prints prints, double certainty) {
    GameFingerprint.Match match = catalogue.identify(prints.whole(), prints.inSight());
    if (sure(match, certainty)) {
      return match;
    }
    GameFingerprint.Match taught = learnt.identify(prints.whole(), prints.inSight());
    return sure(taught, certainty) ? taught : match;
  }

  private static boolean sure(GameFingerprint.Match match, double certainty) {
    return match != null && match.score() >= certainty;
  }

  /**
   * Walks a directory and identifies what is new in it. A file already in the library with the same
   * size and date is left alone, so a rescan costs a listing rather than a fingerprint of every
   * game. Returns how many files were looked at.
   */
  public int scan(Path directory, double certainty) throws IOException {
    return scan(directory, certainty, (doing, percent) -> {
    });
  }

  /** The same, saying how far it went: what it is doing, and the percent done or -1 while it cannot tell yet. */
  public int scan(Path directory, double certainty, java.util.function.ObjIntConsumer<String> going) throws IOException {
    // Not synchronized as a whole: whoever loads a game asks about one file meanwhile, and each
    // file is its own step.
    going.accept("Listing " + directory.getFileName(), -1);
    List<Path> files;
    try (Stream<Path> walk = Files.walk(directory)) {
      files = walk.filter(Files::isRegularFile).filter(emulator::loadable).toList();
    }
    for (int done = 0; done < files.size(); done++) {
      going.accept(directory.getFileName() + ": " + done + " of " + files.size(), done * 100 / files.size());
      Path file = files.get(done);
      if (!opensIfInDoubt(file)) {
        forget(file);
        continue;
      }
      identify(file, certainty);
      lookBeside(file);
    }
    return files.size();
  }

  /**
   * Whether a file is what its name says, asked only of what is new or was not recognised: a game the catalogue knows
   * opened once, and a rescan does not read every game on the machine again to ask.
   */
  private boolean opensIfInDoubt(Path file) {
    Copy known;
    synchronized (this) {
      known = byPath.get(file.toString());
    }
    return known != null && known.identified() || emulator.opens(file);
  }

  /**
   * Who one file is, worked out once and written down. A file already in the library with the same
   * size and date is answered from what was written, which is what makes asking cheap enough to do
   * every time a game is loaded.
   */
  public Copy identify(Path file, double certainty) throws IOException {
    long size = Files.size(file);
    long modified = Files.getLastModifiedTime(file).toMillis();
    Copy known = of(file);
    return known != null && known.size() == size && known.modified() == modified && stillHolds(known)
        ? known : ask(file, known, certainty);
  }

  /** A new catalogue asks again, and so does losing what taught a name; unless what was learnt cannot be read. */
  private synchronized boolean stillHolds(Copy copy) {
    boolean taught = copy.identified() && !catalogue.knows(copy.game().id);
    return taught && learntUnreadable
        || copy.stamp() == stamp() && (!taught || learntFile == null || learnt.knows(copy.game().id));
  }

  private Copy ask(Path file, Copy known, double certainty) throws IOException {
    long size = Files.size(file);
    long modified = Files.getLastModifiedTime(file).toMillis();
    Prints prints = prints(file);
    boolean unchanged = known != null && known.size() == size && known.modified() == modified && known.carried() != null;
    List<String> beside = unchanged ? known.beside() : emulator.beside(file);
    List<String> carried = unchanged ? known.carried() : emulator.carried(file);
    synchronized (this) {
      Copy now = byPath.get(file.toString());
      GameFingerprint.Match match = match(prints, certainty);
      Copy copy = new Copy(file.toString(), size, modified, sure(match, certainty) ? match.game() : null,
          match == null ? 0 : match.score(), stamp(), null, null).besideIs(beside, carried);
      if (now != known) {
        return now != null ? now : copy;
      }
      asked.add(copy.path());
      put(copy);
      return copy;
    }
  }

  /**
   * Looks again at what is beside a copy already written down, without identifying it: a listing
   * of its folder, and what it carries only if that was never asked. Answers whether it changed.
   */
  private synchronized boolean lookBeside(Path file) {
    Copy known = byPath.get(file.toString());
    if (known == null) {
      return false;
    }
    List<String> carried = known.carried() != null ? known.carried() : emulator.carried(file);
    Copy now = known.besideIs(emulator.beside(file), carried);
    if (now.equals(known)) {
      return false;
    }
    put(now);
    return true;
  }

  private void put(Copy copy) {
    Copy before = byPath.put(copy.path(), copy);
    if (before != null && before.identified()) {
      unindex(before);
    }
    if (copy.identified()) {
      byGame.computeIfAbsent(copy.game().id, id -> new LinkedHashSet<>()).add(copy.path());
    }
  }

  private void unindex(Copy copy) {
    Set<String> paths = byGame.get(copy.game().id);
    if (paths != null) {
      paths.remove(copy.path());
      if (paths.isEmpty()) {
        byGame.remove(copy.game().id);
      }
    }
  }

  private void remove(String path) {
    Copy gone = byPath.remove(path);
    if (gone != null && gone.identified()) {
      unindex(gone);
    }
  }

  /**
   * What an answer was worked out from: the catalogue, and how much a copy records. Both change
   * what is written down, so both have to make a library written earlier be asked again - adding a
   * field and not bumping this is how a whole library keeps saying false about something nobody
   * had thought to look at yet.
   */
  private int stamp() {
    return catalogue.stamp() * 31 + FORMAT;
  }

  /** The catalogue it identifies against, for asking what else is known about a game. */
  public GameFingerprint.Index catalogue() {
    return catalogue;
  }

  public synchronized List<Copy> games() {
    return byPath.values().stream().sorted(Comparator.comparing(Copy::title, String.CASE_INSENSITIVE_ORDER)).toList();
  }

  public synchronized Copy of(Path file) {
    return byPath.get(file.toString());
  }

  /** The identified copies of one game on this machine, wherever they are and whatever they are called. */
  public synchronized List<Copy> copiesOf(String id) {
    return byGame.getOrDefault(id, Set.of()).stream().map(byPath::get).toList();
  }

  public synchronized List<Copy> unknown() {
    return byPath.values().stream().filter(copy -> !copy.identified()).toList();
  }

  public synchronized void forget(Path file) {
    remove(file.toString());
  }

  /** Drops what is no longer on disk, which is what makes a moved or deleted game disappear. */
  public synchronized int forgetMissing() {
    List<String> gone = new ArrayList<>(byPath.keySet()).stream()
        .filter(path -> !Files.exists(Path.of(path))).toList();
    gone.forEach(this::remove);
    return gone.size();
  }

  /**
   * Asks again about every copy whose answer was worked out from another catalogue, and answers
   * how many of them were. Each one is checked by {@link #identify} already, but nothing was doing
   * the asking: the gallery lists what was written down, so a library went on saying "unknown"
   * about Atic Atac long after the catalogue that knows it had shipped. Only the ones whose stamp
   * moved cost a fingerprint - 1.3 s for 1191 copies of which 10 changed their mind.
   * <p>
   * A copy that was never looked beside - a library written before copies said so - is looked
   * beside here without being identified again: that would be 38 to 54 s for a library of 6332.
   */
  public int askAgain(double certainty) {
    int asked = 0;
    List<Copy> copies;
    synchronized (this) {
      copies = new ArrayList<>(byPath.values());
    }
    for (Copy copy : copies) {
      Path file = Path.of(copy.path());
      if (!Files.exists(file)) {
        continue;
      }
      try {
        // Not equals: identify hands back the very copy it was given when nothing has moved.
        boolean answered = identify(file, certainty) != copy;
        boolean looked = !answered && copy.beside() == null && lookBeside(file);
        asked += answered || looked ? 1 : 0;
      } catch (IOException unreadable) {
        // One file that cannot be read now keeps the answer it had; forgetMissing drops the gone.
      }
    }
    return asked;
  }

  public synchronized void save(Path file) throws IOException {
    GameFingerprint.writeWhole(JSON, file, byPath.values());
  }

  public synchronized void load(Path file) throws IOException {
    if (!Files.exists(file)) {
      return;
    }
    for (Copy copy : JSON.readValue(file.toFile(), Copy[].class)) {
      put(copy);
    }
  }
}
