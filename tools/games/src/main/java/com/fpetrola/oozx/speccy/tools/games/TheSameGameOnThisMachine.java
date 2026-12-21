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
import com.fpetrola.oozx.plugins.TheSameGameElsewhere;
import com.fpetrola.oozx.speccy.devices.Desk;
import com.fpetrola.oozx.speccy.media.LocalGames;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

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
  /** Which game a file is, or null when the catalogue is not sure. */
  private final Function<String, String> idOf;

  /** The library of this machine; who a file is, as the rest of the emulator asks it (zips and recordings included). */
  public TheSameGameOnThisMachine() {
    this(null, file -> {
      Desk.Game known = new TheGamesKnown().gameIn(file);
      return known == null ? null : known.id();
    });
  }

  /** Over a given library, which also says who the file is; a file it did not have is not left in it, and nothing is written to disk. */
  public TheSameGameOnThisMachine(GameLibrary library) {
    this(library, file -> {
      try {
        GameLibrary.Copy copy = library.identify(Path.of(file), LocalGames.CERTAINTY);
        return copy.identified() ? copy.game().id : null;
      } catch (IOException | RuntimeException unreadable) {
        return null;
      }
    });
  }

  private TheSameGameOnThisMachine(GameLibrary library, Function<String, String> idOf) {
    this.library = library;
    this.idOf = idOf;
  }

  /** Never in the way of loading a game: a file that cannot be asked about, or a library that cannot answer, has no other copies. */
  @Override
  public List<String> with(String game, String kind) {
    try {
      return copiesWith(game, kind);
    } catch (RuntimeException notAnswered) {
      System.err.println("No other copies of " + game + " could be found: " + notAnswered);
      return List.of();
    }
  }

  private List<String> copiesWith(String game, String kind) {
    if (game == null || kind == null || !Files.isRegularFile(Path.of(game))) {
      return List.of();
    }
    String id = withoutWritingItDown(Path.of(game));
    if (id == null) {
      return List.of();
    }
    Path itself = Path.of(game).toAbsolutePath().normalize();
    return shelf().copiesOf(id).stream()
        .filter(copy -> copy.score() >= LocalGames.CERTAINTY)
        .filter(copy -> copy.beside() != null && copy.beside().contains(kind))
        .filter(copy -> !Path.of(copy.path()).toAbsolutePath().normalize().equals(itself))
        .filter(copy -> Files.isRegularFile(Path.of(copy.path())))
        .sorted(Comparator.comparingDouble(GameLibrary.Copy::score).reversed()
            .thenComparing(Comparator.comparingLong(GameLibrary.Copy::modified).reversed())
            .thenComparing(GameLibrary.Copy::path))
        .limit(AT_MOST)
        .map(GameLibrary.Copy::path)
        .toList();
  }

  /**
   * Which game a file is, leaving the library as it found it: a file only asked about - the snapshot a recording
   * carries, unpacked for a moment, or one opened from a folder never scanned - is not a copy on the shelf, and once
   * its file is gone it would stay there. A file the library already had stays, answer and all.
   */
  private String withoutWritingItDown(Path file) {
    boolean known = shelf().of(file) != null;
    try {
      return idOf.apply(file.toString());
    } finally {
      if (!known) {
        if (library != null) library.forget(file);
        else LocalGames.forget(file);
      }
    }
  }

  /** Asked for only when needed: the first time, it is read from disk and may be migrated, some seconds. */
  private GameLibrary shelf() {
    return library != null ? library : LocalGames.library();
  }
}
