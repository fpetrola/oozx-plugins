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
package model.tests.devices;

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.api.GameFingerprint;
import com.fpetrola.oozx.api.GameLibrary;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Peripheral;
import com.fpetrola.oozx.speccy.machine.Spec48;
import com.fpetrola.oozx.speccy.media.DownloadAndUnzip;
import com.fpetrola.oozx.speccy.media.LocalGames;
import com.fpetrola.oozx.speccy.media.SnapshotPayload;
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import com.fpetrola.oozx.speccy.tools.games.TheSameGameOnThisMachine;
import model.harness.MachineTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * All of it real: the library of a folder that has a game's .ezx, and the same game loaded from another folder with
 * nothing beside it, which Spec256 paints in the colours that .ezx carries.
 */
class TheColoursOfAnotherCopyTest extends MachineTest {
  private static final File GAMES = new File(System.getenv("HOME"), "detodo/spectrum/Spec256-Games/Chuckie Egg");

  @TempDir
  Path where;

  @AfterEach
  void noShelf() {
    TheSameGameOnATestsShelf.shelf = null;
  }

  private static GameLibrary library() {
    return new GameLibrary(GameFingerprint.Index.shipped(), new GameLibrary.Emulator() {
      public boolean loadable(Path file) {
        return DownloadAndUnzip.loadable(file.getFileName().toString());
      }

      public byte[] payload(Path file) throws IOException {
        return SnapshotPayload.of(file.toFile());
      }

      public byte[] inSight(Path file) throws IOException {
        return SnapshotPayload.inSight(file.toFile());
      }

      public List<String> beside(Path file) {
        return LocalGames.beside(file);
      }

      public List<String> carried(Path file) {
        return LocalGames.carried(file);
      }
    });
  }

  @Test
  void aSnapshotWithNothingBesideItIsPaintedInTheColoursOfAnEzxOfTheSameGame() throws IOException {
    File sna = new File(GAMES, "CHUCKIE.sna"), ezx = new File(GAMES, "ChuckieEgg256.ezx");
    assumeTrue(sna.isFile() && ezx.isFile(), "needs " + GAMES);
    Path coloured = Files.copy(ezx.toPath(), Files.createDirectories(where.resolve("coloured")).resolve("chuckie.ezx"));
    Path plain = Files.copy(sna.toPath(), Files.createDirectories(where.resolve("plain")).resolve("chuckie.sna"));
    GameLibrary library = library();
    library.scan(where.resolve("coloured"), LocalGames.CERTAINTY);
    List<GameLibrary.Copy> before = new ArrayList<>(library.games());
    TheSameGameOnATestsShelf.shelf = new TheSameGameOnThisMachine(library);
    Speccy speccy = silentMachine();
    select(speccy, speccy.machine.model(Spec48.class));

    long started = System.nanoTime();
    Snapshots.of(speccy).load(plain.toString());
    speccy.loop.applyWhatWasDeferred();
    System.out.printf("loaded and coloured from another copy in %d ms%n", (System.nanoTime() - started) / 1_000_000);

    Spec256Peripheral spec256 = (Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class);
    assertEquals("Spec256", speccy.processors.current());
    assertEquals(coloured.toFile(), spec256.coloursCameFrom());
    assertTrue(spec256.coloursSaid().contains("chuckie.ezx"), spec256.coloursSaid());
    assertEquals(before, library.games(), "the snapshot only asked about is not written down");

    started = System.nanoTime();
    Snapshots.of(speccy).load(plain.toString());
    speccy.loop.applyWhatWasDeferred();
    System.out.printf("loaded again, the catalogue already read, in %d ms%n", (System.nanoTime() - started) / 1_000_000);
    started = System.nanoTime();
    Snapshots.of(speccy).load(where.resolve("coloured").resolve("chuckie.ezx").toString());
    speccy.loop.applyWhatWasDeferred();
    System.out.printf("the ezx itself, its colours carried, in %d ms%n", (System.nanoTime() - started) / 1_000_000);
    assertEquals("Spec256", speccy.processors.current());
  }
}
