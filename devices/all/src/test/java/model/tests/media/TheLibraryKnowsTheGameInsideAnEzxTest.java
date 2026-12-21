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
package model.tests.media;

import com.fpetrola.oozx.api.GameFingerprint;
import com.fpetrola.oozx.api.GameLibrary;
import com.fpetrola.oozx.speccy.media.DownloadAndUnzip;
import com.fpetrola.oozx.speccy.media.SnapshotPayload;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * An EZX is a snapshot like any other to the library: the game inside it gets its name, and the
 * same name as the other copies of that game. Born green (the identification already worked); kept
 * as a net.
 */
class TheLibraryKnowsTheGameInsideAnEzxTest {
  private static final double CERTAINTY = 0.3;
  private static final Path EXOLON = Path.of("../snapshots/src/test/resources/ezx/exolon.ezx");
  private static final Path BRUCE_LEE = new java.io.File(System.getenv("HOME") /* the build moves user.home */, "detodo/spectrum/Spec256-Games/Bruce Lee").toPath();

  /** What the emulator opens, as the library of this machine asks it - not a pattern of the test's own. */
  private static GameLibrary library() {
    return new GameLibrary(GameFingerprint.Index.shipped(), new GameLibrary.Emulator() {
      public boolean loadable(Path file) {
        return DownloadAndUnzip.loadable(file.getFileName().toString());
      }

      public byte[] payload(Path file) throws IOException {
        return SnapshotPayload.of(file.toFile());
      }
    });
  }

  @Test
  void aGameInsideAnEzxIsNamedByTheCatalogue(@TempDir Path directory) throws IOException {
    Files.copy(EXOLON, directory.resolve("whatever.ezx"));
    GameLibrary library = library();
    library.scan(directory, CERTAINTY);

    GameLibrary.Copy copy = library.of(directory.resolve("whatever.ezx"));
    assertTrue(copy.identified(), "no lo reconocio: " + copy.score());
    assertEquals("Exolon", copy.game().title);
  }

  @Test
  void anEzxAndASnapshotOfTheSameGameAreTheSameGame(@TempDir Path directory) throws IOException {
    assumeTrue(Files.isDirectory(BRUCE_LEE), "needs the Spec256 games");
    Files.copy(BRUCE_LEE.resolve("brucelee256.ezx"), directory.resolve("brucelee256.ezx"));
    Files.copy(BRUCE_LEE.resolve("brucelee256.SNA"), directory.resolve("brucelee256.SNA"));
    GameLibrary library = library();
    library.scan(directory, CERTAINTY);

    GameLibrary.Copy ezx = library.of(directory.resolve("brucelee256.ezx"));
    GameLibrary.Copy sna = library.of(directory.resolve("brucelee256.SNA"));
    assertTrue(ezx.identified() && sna.identified(), ezx.score() + " / " + sna.score());
    assertEquals(sna.game().id, ezx.game().id);
  }
}
