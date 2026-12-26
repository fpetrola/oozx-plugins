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
package com.fpetrola.oozx.speccy.media;

import com.fpetrola.oozx.api.GameFingerprint;
import com.fpetrola.oozx.api.GameLibrary;
import com.fpetrola.oozx.api.GameSummary;
import dev.plugdesk.app.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The library of this machine, wired to this emulator: the catalogue that ships with it, the
 * formats it can load, and the readers that unpack a snapshot into the RAM that is worth
 * fingerprinting. The library itself knows none of those, which is why they are joined here.
 */
public class LocalGames {
  /**
   * How sure the catalogue has to be. Measured over a real collection, a game and its own tape in
   * another format score from 0.22 upwards once a snapshot is unpacked, while unrelated games sit
   * below 0.05; the room in between is what this leaves.
   */
  public static final double CERTAINTY = 0.2;

  private static GameLibrary library;
  private static final Object BEHIND = new Object();

  public static Path file() {
    return Configuration.home().toPath().resolve("library.json");
  }

  public static Path learntFile() {
    return file().resolveSibling("learnt.json");
  }

  /** The one library of this machine, read from disk the first time somebody asks for it. */
  public static synchronized GameLibrary library() {
    if (library == null) {
      library = new GameLibrary(GameFingerprint.Index.shipped(), new GameLibrary.Emulator() {
        /**
         * What the emulator can open, less the recordings: an RZX is somebody playing a game, not
         * a copy of one, and it belongs to the player rather than to this shelf.
         */
        public boolean loadable(Path file) {
          return DownloadAndUnzip.loadable(file.getFileName().toString())
              && !file.getFileName().toString().toLowerCase().endsWith(".rzx");
        }

        public byte[] payload(Path file) throws IOException {
          return SnapshotPayload.of(file.toFile());
        }

        public byte[] inSight(Path file) throws IOException {
          return SnapshotPayload.inSight(file.toFile());
        }

        public java.util.List<String> beside(Path file) {
          return LocalGames.beside(file);
        }

        public java.util.List<String> carried(Path file) {
          return LocalGames.carried(file);
        }

        public boolean opens(Path file) {
          return SnapshotPayload.opens(file.toFile());
        }
      });
      try {
        library.learnsIn(learntFile());
      } catch (IOException unreadable) {
        System.err.println("what was learnt could not be read: " + unreadable.getMessage());
      }
      try {
        library.load(file());
        // A library written against an older catalogue is asked again here, once. Without it the
        // gallery kept showing a game as unknown, with no picture and no map, until somebody
        // happened to press Rescan - and that button says it is for games added since.
        if (library.askAgain(CERTAINTY) > 0) {
          library.save(file());
        }
      } catch (IOException unreadable) {
        System.err.println("the library could not be read: " + unreadable.getMessage());
      }
      askBehind(library);
    }
    return library;
  }

  /** Not for the event thread. The kind is the catalogue's genre type: a compilation is not one game. */
  public static boolean learn(Path file, String id, String title, String genreType) {
    try {
      boolean learnt = !"Compilation".equals(genreType) && library().learn(file, id, title, CERTAINTY);
      if (learnt) {
        askBehind(library());
      }
      return learnt;
    } catch (IOException | RuntimeException notLearnt) {
      System.err.println("could not learn " + file + ": " + notLearnt.getMessage());
      return false;
    }
  }

  private static void askBehind(GameLibrary library) {
    Thread.ofPlatform().name("learnt games").daemon().priority(Thread.MIN_PRIORITY).start(() -> {
      synchronized (BEHIND) {
        library.askUnknown(CERTAINTY, file());
      }
    });
  }

  /**
   * Who a file is, as far as the catalogue can tell, or null when it cannot tell. Whatever comes
   * out of here is written down, so the next thing that asks about the same file - its pokes, its
   * details, its map - gets the same answer without paying for it again.
   */
  /** The endings of the files of the same name beside a game, as the emulator itself sees them. */
  public static java.util.List<String> beside(Path file) {
    return com.fpetrola.oozx.plugins.BesideTheGame.kindsBeside(file.toFile());
  }

  /** What a snapshot carries inside that a game otherwise keeps beside it, under the same endings. */
  public static java.util.List<String> carried(Path file) {
    return dev.plugdesk.app.Plugins.found(com.fpetrola.oozx.speccy.modules.snapshot.SnapshotFormat.class).stream()
        .flatMap(format -> format.carriedIn(file.toFile()).keySet().stream()).map(String::toLowerCase).sorted().toList();
  }

  public static GameSummary whoIs(Path file) {
    return whoIs(file, library(), file());
  }

  /** Forgets a file that was only looked at, such as the snapshot a recording carries, unpacked for a moment. */
  public static void forget(Path file) {
    GameLibrary library = library();
    if (library.of(file) == null) {
      return;
    }
    library.forget(file);
    try {
      library.save(file());
    } catch (IOException unwritable) {
      System.err.println("the library could not be written: " + unwritable.getMessage());
    }
  }

  /**
   * The same over a given library and where it is kept. It is written down only when something
   * was learnt: writing the library is some 140 times the cost of finding a file already in it.
   */
  public static GameSummary whoIs(Path file, GameLibrary library, Path where) {
    try {
      GameLibrary.Copy before = library.of(file);
      GameLibrary.Copy copy = library.identify(file, CERTAINTY);
      if (copy != before) {
        library.save(where);
      }
      return copy.game();
    } catch (IOException unreadable) {
      System.err.println("could not identify " + file + ": " + unreadable.getMessage());
      return null;
    }
  }
}
