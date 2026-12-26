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
package com.fpetrola.oozx.speccy.tools.games;

import com.fpetrola.oozx.api.GameLibrary;
import com.fpetrola.oozx.api.GameSummary;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.plugins.TheSameGameElsewhere;
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.oozx.speccy.media.LocalGames;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * The library of this machine says which other files are the same game: only copies the catalogue
 * is sure of, of the very same id, there now, and never the file asked about. Which of them really
 * fits is for whoever asks to judge - the same id can be another edition, or a mistake of the
 * catalogue - so this only orders them: surest first, then newest, then by path.
 */
public class TheSameGameOnThisMachine implements TheSameGameElsewhere {
  /** Enough to choose from: each candidate costs whoever asks a read of its colours. */
  private static final int AT_MOST = 5;

  private final GameLibrary library;

  /** The library of this machine. */
  public TheSameGameOnThisMachine() {
    this(null);
  }

  /** Over a given library, which also says who the file is. */
  public TheSameGameOnThisMachine(GameLibrary library) {
    this.library = library;
  }

  /** Never in the way of loading a game: a game that cannot be asked about, or a library that cannot answer, has no other copies. */
  @Override
  public List<String> with(TheGame game, String kind) {
    try {
      return copiesWith(game, kind);
    } catch (RuntimeException notAnswered) {
      System.err.println("No other copies of " + game + " could be found: " + notAnswered);
      return List.of();
    }
  }

  private List<String> copiesWith(TheGame game, String kind) {
    if (kind == null) {
      return List.of();
    }
    GameSummary known = game.fileHandedTo(file -> askedOnly(shelf(), file));
    if (known == null) {
      return List.of();
    }
    return shelf().copiesOf(known.id).stream()
        .filter(copy -> copy.score() >= LocalGames.CERTAINTY)
        .filter(copy -> copy.beside() != null && copy.beside().contains(kind))
        .filter(copy -> !cameFrom(game, Path.of(copy.path()).toAbsolutePath().normalize()))
        .filter(copy -> Files.isRegularFile(Path.of(copy.path())))
        .sorted(Comparator.comparingDouble(GameLibrary.Copy::score).reversed()
            .thenComparing(Comparator.comparingLong(GameLibrary.Copy::modified).reversed())
            .thenComparing(GameLibrary.Copy::path))
        .limit(AT_MOST)
        .map(GameLibrary.Copy::path)
        .toList();
  }

  private static boolean cameFrom(TheGame game, Path copy) {
    return game.offeredTo(step -> Optional.of(step.normalize()).filter(copy::equals)).isPresent();
  }

  /**
   * Which game a file is, leaving the library as it found it and writing nothing: a file only asked about - the snapshot
   * a recording carries, or one opened from a folder never scanned - is not a copy on the shelf. Null for a recording,
   * which is no copy either, or when the catalogue is not sure.
   */
  static GameSummary askedOnly(GameLibrary library, Path file) {
    if (RzxSession.isRecording(file.toString())) return null;
    boolean known = library.of(file) != null;
    try {
      return library.identify(file, LocalGames.CERTAINTY).game();
    } catch (IOException | RuntimeException unreadable) {
      return null;
    } finally {
      if (!known) library.forget(file);
    }
  }

  /** Asked for only when needed: the first time, it is read from disk and may be migrated, some seconds. */
  private GameLibrary shelf() {
    return library != null ? library : LocalGames.library();
  }
}
