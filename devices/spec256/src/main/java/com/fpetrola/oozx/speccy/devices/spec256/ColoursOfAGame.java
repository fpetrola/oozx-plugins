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

package com.fpetrola.oozx.speccy.devices.spec256;

import com.fpetrola.oozx.speccy.modules.snapshot.SnapshotFormat;
import com.fpetrola.oozx.games.GameData;
import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.plugins.TheSameGameElsewhere;
import dev.plugdesk.app.Plugins;
import dev.plugdesk.app.TellsThePerson;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

/**
 * Which sets of colours there are for a game, and what each brings: the one the whole of Spec256 asks. The game says
 * where its own are; what is Spec256's is which of them are a game's colours, those of other copies that fit, and
 * the one the person chose, which is kept for that game.
 */
public class ColoursOfAGame {
  static final String COLOURS = "gfx";
  /** How many other copies of the game are worth reading the colours of, each a file of 384K. */
  static final int COPIES_AT_MOST = 5;
  /**
   * How well colours of another copy have to fit the memory of this one to be taken (see {@link Planes#fitNonZero}):
   * measured over the games of Spec256, the same memory fits above 0.79 and another game or edition below 0.37.
   */
  static final double FITS = 0.5;
  static final String ANY_ROM = "rom0";
  private static final String CHOSEN = "spec256";
  /** What says of the moment a set was saved, which game it was and where its followers were: not part of the set. */
  static final Set<String> OF_ITS_MOMENT = Set.of("name", "regs");
  /** The endings of what goes with a game's colours. */
  private static final String OURS = "gf[x0-9ab]|cfg|sna|name|regs|b\\d\\d";

  /** A set of colours: the file whose they are, how that is said, and everything that comes with them, read. */
  public record ColoursSet(File from, String said, String name, Map<String, byte[]> files) {
    public byte[] colours() {
      return files.get(COLOURS);
    }

    @Override
    public boolean equals(Object other) {
      return other instanceof ColoursSet set && content().equals(set.content());
    }

    @Override
    public int hashCode() {
      return Arrays.hashCode(colours());
    }

    @Override
    public String toString() {
      return said + ": " + name;
    }

    private Map<String, ByteBuffer> content() {
      return files.entrySet().stream().filter(file -> !OF_ITS_MOMENT.contains(file.getKey()))
          .collect(Collectors.toMap(Map.Entry::getKey, file -> ByteBuffer.wrap(file.getValue())));
    }
  }

  /** Colours somewhere else, told without bringing them: picking one is what brings it. */
  public record Elsewhere(GameData data) {
    @Override
    public String toString() {
      return data.origin() + ": " + data.name() + " (brought when picked)";
    }
  }

  private final Set<String> told = ConcurrentHashMap.newKeySet();

  /**
   * Every set there is for a game: its own, those of other copies - at most {@value #COPIES_AT_MOST}, and only those
   * that fit what {@code fit} measures them against, as whoever says which files are the same game can be wrong -
   * and the one chosen before. The same set is listed once.
   */
  public List<ColoursSet> of(TheGame game, ToDoubleFunction<ColoursSet> fit) {
    List<ColoursSet> sets = new ArrayList<>(read(game, data(game, () -> game.dataOf(COLOURS).stream().filter(GameData::isHere).toList())));
    for (String copy : atMost(otherCopies(game))) {
      ofCopy(copy).filter(set -> fit.applyAsDouble(set) >= FITS).ifPresent(sets::add);
    }
    chosenBefore(game).ifPresent(sets::add);
    return sets.stream().distinct().toList();
  }

  /** The sets that come with the game, inside what carried it or beside it: the only ones put on without being picked. */
  public List<ColoursSet> own(TheGame game) {
    return read(game, comingWith(game));
  }

  /** What there is of the game's colours inside what carried it or beside it: what sources bring is not among it. */
  private List<GameData> comingWith(TheGame game) {
    return data(game, () -> {
      List<String> withIt = game.dataOf(name -> name.toLowerCase().endsWith("." + COLOURS)).stream().map(GameData::name).toList();
      return game.dataOf(COLOURS).stream().filter(data -> withIt.contains(data.name())).toList();
    });
  }

  private List<ColoursSet> read(TheGame game, List<GameData> data) {
    File from = new File(path(game));
    return data.stream().flatMap(one -> read(game, from, one, this::tellOnce).stream()).distinct().toList();
  }

  public List<Elsewhere> elsewhere(TheGame game) {
    return data(game, () -> game.dataOf(COLOURS).stream().filter(data -> !data.isHere()).map(Elsewhere::new).toList());
  }

  /** Brings one that is somewhere else, which takes as long as the network does; one that does not come is told. */
  public Optional<ColoursSet> bring(TheGame game, Elsewhere far) {
    return read(game, new File(path(game)), far.data(), TellsThePerson::that);
  }

  /** The set a datum gives, or none where it is not a game's colours; one that cannot be read, or lacks a part it lists, is told. */
  private Optional<ColoursSet> read(TheGame game, File from, GameData data, Consumer<String> tells) {
    try {
      byte[] colours = data.content();
      if (colours.length != Planes.LENGTH) return Optional.empty();
      Map<String, byte[]> files = data.companions().stream().filter(kind -> kind.matches(OURS) && !kind.equals(COLOURS))
          .collect(Collectors.toMap(kind -> kind, kind -> data.with(kind).orElseThrow()));
      files.put(COLOURS, colours);
      return Optional.of(new ColoursSet(from, data.origin(), data.name(), withTheRom(game, files)));
    } catch (RuntimeException unreadable) {
      tells.accept("The colours of %s cannot be read: %s".formatted(data.name(),
          Objects.requireNonNullElse(unreadable.getCause(), unreadable).getMessage()));
      return Optional.empty();
    }
  }

  /** What the game has under its own name, by ending, for what a set of its colours does not bring. */
  Map<String, byte[]> byItsName(TheGame game) {
    String stem = new File(path(game)).getName().replaceFirst("[^.]*$", "").toLowerCase();
    Predicate<String> its = name -> name.toLowerCase().startsWith(stem) && name.substring(stem.length()).toLowerCase().matches(OURS);
    return withTheRom(game, data(game, () -> game.dataOf(its).stream()
        .map(data -> Map.entry(data.name().substring(stem.length()).toLowerCase(), data.content())).toList()).stream()
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (first, then) -> first)));
  }

  /** The colours of the ROM there are for every game where this one is go apart: they are the last to be taken. */
  private Map<String, byte[]> withTheRom(TheGame game, Map<String, byte[]> files) {
    files.values().removeIf(bytes -> bytes.length == 0);
    data(game, () -> game.dataOf(name -> name.equalsIgnoreCase(ANY_ROM + "." + COLOURS)).stream()
        .map(GameData::content).filter(rom -> rom.length > 0).findFirst().stream().toList())
        .forEach(rom -> files.put(ANY_ROM, rom));
    files.computeIfPresent("sna", (kind, snapshot) -> Spec256Peripheral.saysTheBankAtTheTop(snapshot) ? snapshot : null);
    return files;
  }

  /** Whether a set is a file next to the game's, rather than one carried in it. */
  static boolean isNextTo(File game, ColoursSet set) {
    return new File(game.getAbsoluteFile().getParentFile(), set.name()).isFile();
  }

  /** What the first has, and what it has not from the second. */
  static Map<String, byte[]> merged(Map<String, byte[]> first, Map<String, byte[]> second) {
    Map<String, byte[]> files = new HashMap<>(second);
    files.putAll(first);
    return files;
  }

  public void tellWhatIsNoGamesColours(TheGame game) {
    for (Map.Entry<String, Integer> data : data(game, () -> comingWith(game).stream()
        .map(one -> Map.entry(one.name(), one.content().length)).toList())) {
      int length = data.getValue();
      if (length != Planes.LENGTH && length != Planes.ROM_LENGTH) tellOnce(("%s has something called its colours that are "
          + "not a game's colours: %s is %d bytes, and they are %d").formatted(path(game), data.getKey(), length, Planes.LENGTH));
    }
  }

  /**
   * The set a file the person picks brings, under its name: what it carries or has under its name, or else the file
   * itself where it is colours, whatever it is called. One that brings none is told.
   */
  public Optional<ColoursSet> in(File file) {
    if (!file.isFile()) {
      TellsThePerson.that("%s cannot be read for a game's colours: it is not there".formatted(file));
      return Optional.empty();
    }
    try {
      TheGame game = Shelf.create().of(file.getPath());
      Map<String, byte[]> its = own(game).stream().findFirst().map(ColoursSet::files).orElse(null);
      if (its == null) {
        boolean snapshot = Plugins.found(SnapshotFormat.class).stream().anyMatch(format -> format.reads(file));
        if (snapshot || file.length() != Planes.LENGTH) {
          TellsThePerson.that(snapshot ? "%s is a snapshot that carries no colours".formatted(file)
              : "%s is not a game's colours: they are %d bytes, and it is %d".formatted(file, Planes.LENGTH, file.length()));
          return Optional.empty();
        }
        its = Map.of(COLOURS, Files.readAllBytes(file.toPath()));
      }
      return Optional.of(new ColoursSet(file, "chosen", file.getName(), merged(its, byItsName(game))));
    } catch (IOException | UncheckedIOException | IllegalArgumentException unreadable) {
      TellsThePerson.that("%s cannot be read for a game's colours: %s".formatted(file, unreadable.getMessage()));
      return Optional.empty();
    }
  }

  public Optional<ColoursSet> chosenBefore(TheGame game) {
    return data(game, () -> game.dataOf(CHOSEN).stream().filter(kept -> kept.companions().contains(COLOURS)).findFirst()
        .map(kept -> new ColoursSet(new File(path(game)), "chosen before", new String(kept.content(), StandardCharsets.UTF_8),
            kept.companions().stream().filter(part -> !part.equals(CHOSEN))
                .collect(Collectors.toMap(part -> part, part -> kept.with(part).orElseThrow()))))
        .stream().toList()).stream().findFirst();
  }

  /** The set chosen before, where it goes on the game: one of its own, the one just picked, or one that fits; or null. */
  ColoursSet toPutOn(TheGame game, List<ColoursSet> own, ColoursSet picked, ToDoubleFunction<ColoursSet> fit) {
    return chosenBefore(game).map(before -> own.contains(before) ? own.get(own.indexOf(before)) : before)
        .filter(chosen -> own.contains(chosen) || chosen.equals(picked)
            || fits(fit.applyAsDouble(chosen), "The colours of " + chosen.name(), ": they are not put on " + path(game), this::tellOnce))
        .orElse(null);
  }

  /** Keeps a set as the one chosen for this game, its name being what the set is kept under. */
  public void choose(TheGame game, ColoursSet set) {
    Map<String, byte[]> files = new HashMap<>(set.files());
    files.keySet().removeAll(OF_ITS_MOMENT);
    files.put(CHOSEN, set.name().getBytes(StandardCharsets.UTF_8));
    game.keep(CHOSEN, "chosen", files);
  }

  public void forget(TheGame game) {
    game.keep(CHOSEN, "chosen", Map.of());
  }

  /**
   * Of the other copies of a game, the one whose colours fit best what {@code fit} measures them against - the memory
   * of the game loaded - and none where there is none, or where even the best fits too little: another edition under
   * the same name, or a mistake of whoever said so, which is told once.
   */
  public ColoursSet bestCopyOf(TheGame game, ToDoubleFunction<ColoursSet> fit) {
    String path = path(game);
    String best = null;
    ColoursSet theirs = null;
    double fits = -1;
    for (String copy : atMost(otherCopies(game))) {
      ColoursSet set = ofCopy(copy).orElse(null);
      if (set == null) continue;
      double these = fit.applyAsDouble(set);
      if (these > fits) {
        fits = these;
        best = copy;
        theirs = set;
      }
    }
    if (best == null) return null;
    return fits(fits, best + " is the same game, but its colours", ": " + path + " plays without them", this::tellOnce) ? theirs : null;
  }

  /** Whether colours fit that well; where they do not, whose they are and what becomes of them is said. */
  static boolean fits(double fits, String whose, String then, Consumer<String> tells) {
    if (fits >= FITS) return true;
    tells.accept("%s fit only %d%% of this game's memory - another edition, perhaps%s".formatted(whose, Math.round(fits * 100), then));
    return false;
  }

  private Optional<ColoursSet> ofCopy(String copy) {
    File file = new File(copy);
    if (!file.isFile()) return Optional.empty();
    String folder = file.getAbsoluteFile().getParentFile().getName();
    try {
      return own(Shelf.create().of(copy)).stream().findFirst()
          .map(set -> new ColoursSet(file, "another copy", folder + File.separator + file.getName(), set.files()));
    } catch (UncheckedIOException | IllegalArgumentException unreadable) {
      tellOnce("%s cannot be read for its colours: %s".formatted(copy, unreadable.getMessage()));
      return Optional.empty();
    }
  }

  /** Whoever knows which files are the same game says which, each once; one who cannot answer says nothing. */
  public List<String> otherCopies(TheGame game) {
    List<String> copies = new ArrayList<>();
    for (TheSameGameElsewhere who : Plugins.found(TheSameGameElsewhere.class)) {
      try {
        for (String copy : who.with(game, COLOURS)) {
          if (copy != null && !copies.contains(copy)) copies.add(copy);
        }
      } catch (RuntimeException notAnswered) {
        System.err.println("Spec256: no other copies of " + game + ": " + notAnswered);
      }
    }
    return copies;
  }

  private static List<String> atMost(List<String> copies) {
    return copies.subList(0, Math.min(COPIES_AT_MOST, copies.size()));
  }

  /** The file a game is known by: its recording, where it has one, or else the one it is loaded from. */
  static String path(TheGame game) {
    return game.offeredTo(step -> Optional.of(step.toString()).filter(ColoursOfAGame::aRecording))
        .orElseGet(() -> game.fileHandedTo(Path::toString));
  }

  /** A recording puts its colours on from where it starts every time it is opened. */
  static boolean aRecording(String file) {
    return file.toLowerCase(Locale.ROOT).endsWith(".rzx");
  }

  /** Asks the game and reads what it answers: a file that is gone or cannot be read is told, never thrown. */
  private <T> List<T> data(TheGame game, Supplier<List<T>> asked) {
    try {
      return asked.get();
    } catch (UncheckedIOException unreadable) {
      tellOnce("%s cannot be read for its colours: %s".formatted(path(game), unreadable.getMessage()));
      return List.of();
    }
  }

  private void tellOnce(String said) {
    if (told.add(said)) TellsThePerson.that(said);
  }
}
