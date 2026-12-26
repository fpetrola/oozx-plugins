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

import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.speccy.media.LocalGames;
import com.fpetrola.z80.ide.rzx.RzxWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Over the library of this machine, which the build keeps under target, and the catalogue that travels with it. */
class ARecordingIsTheGameItStartsFromTest {
  private static final Path SNAPSHOTS = Path.of("../../devices/snapshots/src/test/resources/snapshots");

  @TempDir
  Path dir;
  private Path recording;

  @BeforeEach
  void recordManicMiner() throws IOException {
    assumeTrue(System.getProperty("user.home").contains("target"), "would touch the real ~/.oozx");
    recording = dir.resolve("played.rzx");
    RzxWriter.write(Files.readAllBytes(SNAPSHOTS.resolve("manicminer.z80")), "z80", List.of(), recording);
  }

  @Test
  void theCatalogueKnowsTheGameOfARecording() {
    TheGame.InTheCatalogue known = known(recording);

    assertTrue(known.title().contains("Manic Miner"), known.title());
  }

  @Test
  void itIsTheSameGameAsThatGameInAnotherFormat() {
    TheGame played = Shelf.create().of(recording.toString());

    assertTrue(played.isTheSameAs(Shelf.create().of(SNAPSHOTS.resolve("manicminer.sna").toString())));
  }

  @Test
  void theStartTakenOutForAMomentIsNotWrittenDownAsACopy() {
    new TheGamesKnown().gameIn(Shelf.create().of(recording.toString()));
    TheGame played = Shelf.create().of(recording.toString());
    played.isTheSameAs(played);

    assertNull(played.fileHandedTo(LocalGames.library()::of));
  }

  @Test
  void aZippedRecordingIsKnownToo() throws IOException {
    TheGame.InTheCatalogue known = known(zip(Map.of("played.rzx", Files.readAllBytes(recording))));

    assertTrue(known.title().contains("Manic Miner"), known.title());
  }

  @Test
  void askingWhoAFileIsWritesNothing() throws IOException {
    Path game = Files.copy(SNAPSHOTS.resolve("manicminer.sna"), dir.resolve("asked.sna"));
    LocalGames.library();
    Files.deleteIfExists(LocalGames.file());

    assertTrue(new TheGamesKnown().keyOf(game).isPresent());

    assertFalse(Files.exists(LocalGames.file()));
  }

  @Test
  void theOtherCopiesAreFoundAndNeverTheOnesTheGameCameFrom() throws IOException {
    byte[] manicMiner = Files.readAllBytes(SNAPSHOTS.resolve("manicminer.sna"));
    Path copy = Files.write(dir.resolve("manicminer.sna"), manicMiner);
    Files.write(dir.resolve("manicminer.gfx"), new byte[16]);
    Path zip = zip(Map.of("zipped.sna", manicMiner, "zipped.gfx", new byte[16]));
    TheGame game = Shelf.create().of(zip.toString());
    Path cameFrom = game.fileHandedTo(path -> path);
    LocalGames.library().scan(dir, LocalGames.CERTAINTY);
    LocalGames.library().scan(cameFrom.getParent(), LocalGames.CERTAINTY);
    try {
      assertEquals(List.of(copy.toString()), new TheSameGameOnThisMachine().with(game, "gfx"));
    } finally {
      LocalGames.forget(copy);
      LocalGames.forget(cameFrom);
    }
  }

  private static TheGame.InTheCatalogue known(Path file) {
    return new TheGamesKnown().gameIn(Shelf.create().of(file.toString())).orElseThrow();
  }

  private Path zip(Map<String, byte[]> entries) throws IOException {
    Path zip = dir.resolve("played.zip");
    try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zip))) {
      for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
        out.putNextEntry(new ZipEntry(entry.getKey()));
        out.write(entry.getValue());
      }
    }
    return zip;
  }
}
