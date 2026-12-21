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

import com.fpetrola.oozx.formats.SnapshotFormat;
import com.fpetrola.oozx.plugins.TheSameGameElsewhere;
import dev.plugdesk.app.Plugins;
import dev.plugdesk.app.TellsThePerson;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.ToDoubleBiFunction;

/**
 * Which sets of colours there are for a game, and what each brings: the one the whole of Spec256 asks, whether to
 * play a game in them or to list them for the person to pick. It hides where they are - carried in the snapshot, a
 * .gfx by the game's name with its banks, ROM, .cfg and pictures beside it, other copies of the same game that
 * whoever knows which files are the same game says, the file chosen by hand - and which of the copies fits.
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

  /** Where a set of colours is, as far as the game is concerned. */
  public enum Kind {
    CARRIED("carried in "), BY_NAME("by the game's name: "), ANOTHER_COPY("another copy: "), CHOSEN("chosen: ");

    private final String said;

    Kind(String said) {
      this.said = said;
    }

    /** The game's own, which take it with nothing chosen. */
    public boolean itsOwn() {
      return this == CARRIED || this == BY_NAME;
    }
  }

  /** A set of colours for a game: the file they are in - a .gfx or a snapshot carrying them - and what it is to it. */
  public record ColoursSet(File file, Kind kind) {
    @Override
    public String toString() {
      File folder = file.getAbsoluteFile().getParentFile();
      return kind.said + (kind == Kind.ANOTHER_COPY && folder != null ? folder.getName() + File.separator : "") + file.getName();
    }
  }

  /** Each game and copy whose colours did not fit, told once for as long as this lasts rather than at every load. */
  private final Set<String> toldTheyDoNotFit = new HashSet<>();

  /**
   * Every set there is for the game in this file: carried in it, by its name, of other copies - at most
   * {@value #COPIES_AT_MOST} - and the one chosen by hand, each once and in that order. Nothing missing is listed.
   */
  public List<ColoursSet> of(String game, File chosen) {
    return of(game, chosen, (colours, beside) -> FITS);
  }

  /**
   * As {@link #of(String, File)}, but of the other copies only those whose colours fit what {@code fit} measures them
   * against - the memory of the game loaded - as {@link #bestCopyOf} takes them: whoever says which files are the same
   * game can be wrong, and another game's colours are not offered as this one's.
   */
  public List<ColoursSet> of(String game, File chosen, ToDoubleBiFunction<byte[], Function<String, byte[]>> fit) {
    List<ColoursSet> sets = new ArrayList<>();
    if (game != null) {
      if (carries(new File(game))) sets.add(new ColoursSet(new File(game), Kind.CARRIED));
      File byName = byName(game);
      if (byName != null) sets.add(new ColoursSet(byName, Kind.BY_NAME));
      for (String copy : atMost(otherCopies(game))) {
        File theirs = carries(new File(copy)) ? new File(copy) : byName(copy);
        if (theirs != null && !listed(sets, theirs) && fits(copy, fit)) sets.add(new ColoursSet(theirs, Kind.ANOTHER_COPY));
      }
    }
    if (chosen != null && chosen.exists() && !listed(sets, chosen)) sets.add(new ColoursSet(chosen, Kind.CHOSEN));
    return sets;
  }

  private static boolean fits(String copy, ToDoubleBiFunction<byte[], Function<String, byte[]>> fit) {
    Function<String, byte[]> beside = besideOf(copy);
    byte[] colours = beside.apply(COLOURS);
    return colours != null && colours.length == Planes.LENGTH && fit.applyAsDouble(colours, beside) >= FITS;
  }

  /** A copy whose colours were found to fit, with everything it keeps beside it. */
  public record Copy(File from, Function<String, byte[]> beside) {
  }

  /**
   * Of the other copies of a game, the one whose colours fit best what {@code fit} measures them against - the memory
   * of the game loaded - and none where there is none, or where even the best fits too little: another edition under
   * the same name, or a mistake of whoever said so, which is told once.
   */
  public Copy bestCopyOf(String game, ToDoubleBiFunction<byte[], Function<String, byte[]>> fit) {
    String best = null;
    Function<String, byte[]> theirs = null;
    double fits = -1;
    for (String copy : atMost(otherCopies(game))) {
      Function<String, byte[]> beside = besideOf(copy);
      byte[] colours = beside.apply(COLOURS);
      if (colours == null || colours.length != Planes.LENGTH) continue;
      double these = fit.applyAsDouble(colours, beside);
      if (these > fits) {
        fits = these;
        best = copy;
        theirs = beside;
      }
    }
    if (best == null) return null;
    if (fits < FITS) {
      if (toldTheyDoNotFit.add(game + "\n" + best)) TellsThePerson.that("%s is the same game, but its colours fit only %d%% of this one's memory - another edition, perhaps: it plays without them"
          .formatted(best, Math.round(fits * 100)));
      return null;
    }
    return new Copy(new File(best), theirs);
  }

  /** Whether a game has a set of its own: carried in its snapshot, or by its name beside it. */
  public static boolean hasItsOwn(String game) {
    return byName(game) != null || carries(new File(game));
  }

  public static boolean carries(File snapshot) {
    return SnapshotFormat.carriedBy(snapshot).containsKey(COLOURS);
  }

  public static File byName(String game) {
    return withTheSameName(game, "." + COLOURS);
  }

  /** Whoever knows which files are the same game says which, each once; one who cannot answer says nothing. */
  public List<String> otherCopies(String game) {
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

  private static boolean listed(List<ColoursSet> sets, File file) {
    return sets.stream().anyMatch(set -> set.file().getAbsoluteFile().equals(file.getAbsoluteFile()));
  }

  /** What a game keeps beside it, by ending: what the snapshot carries, or else a file of the same name next to it. */
  public static Function<String, byte[]> besideOf(String url) {
    return besideOf(url, SnapshotFormat.carriedBy(new File(url)));
  }

  public static Function<String, byte[]> besideOf(String url, Map<String, byte[]> carried) {
    return ending -> carried.containsKey(ending) ? carried.get(ending) : read(withTheSameName(url, "." + ending));
  }

  static byte[] read(File file) {
    if (file == null) return null;
    try {
      return Files.readAllBytes(file.toPath());
    } catch (IOException unreadable) {
      TellsThePerson.that("%s is beside the game but cannot be read: %s".formatted(file, unreadable.getMessage()));
      return null;
    }
  }

  /** A file with the game's name and another ending; which letters it is written in is the system's business. */
  static File withTheSameName(String url, String ending) {
    File snapshot = new File(url);
    File where = snapshot.getParentFile();
    if (where == null) return null;
    String wanted = withoutItsEnding(snapshot.getName()) + ending;
    File[] beside = where.listFiles();
    if (beside == null) return null;
    for (File file : beside) {
      if (file.getName().equalsIgnoreCase(wanted)) return file;
    }
    return null;
  }

  private static String withoutItsEnding(String name) {
    int dot = name.lastIndexOf('.');
    return dot < 0 ? name : name.substring(0, dot);
  }
}
