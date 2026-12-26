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

import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.api.GameFingerprint;
import com.fpetrola.oozx.api.GameLibrary;
import com.fpetrola.oozx.speccy.media.DownloadAndUnzip;
import com.fpetrola.oozx.speccy.media.LocalGames;
import com.fpetrola.oozx.speccy.media.SnapshotPayload;
import com.fpetrola.oozx.speccy.tools.games.TheSameGameOnThisMachine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Another copy of the same game, found by what it is and not by its name, offers its colours: the
 * library of this machine answers who else is that game and has a gfx beside it or inside.
 * Over a library of the test's own, never the one in ~/.oozx.
 */
class TheSameGameElsewhereTest {
  private static final Path SNAPSHOTS = Path.of("../snapshots/src/test/resources");
  private static final Path MANIC_SNA = SNAPSHOTS.resolve("snapshots/manicminer.sna");
  private static final Path MANIC_Z80 = SNAPSHOTS.resolve("snapshots/manicminer.z80");
  private static final Path EXOLON = SNAPSHOTS.resolve("ezx/exolon.ezx");
  private static final Path NOBODY = SNAPSHOTS.resolve("snapshots/banks.sna");
  private static final Path RICK = Path.of("src/test/resources/rzx/rick1.rzx");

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

  /** A game with colours in one folder, and the same game under another name in another. */
  private static Path[] shelf(Path directory) throws IOException {
    Path coloured = Files.createDirectories(directory.resolve("coloured"));
    Path plain = Files.createDirectories(directory.resolve("plain"));
    Path juego = Files.copy(MANIC_SNA, coloured.resolve("juego.sna"));
    Files.write(coloured.resolve("juego.gfx"), new byte[16]);
    Path otro = Files.copy(MANIC_Z80, plain.resolve("otro.z80"));
    return new Path[] {juego, otro};
  }

  @Test
  void theColoursOfAnotherCopyOfTheGameAreFound(@TempDir Path directory) throws IOException {
    Path[] files = shelf(directory);
    GameLibrary library = library();
    library.scan(directory, LocalGames.CERTAINTY);

    assertEquals(List.of(files[0].toString()), new TheSameGameOnThisMachine(library).with(Shelf.create().of(files[1].toString()), "gfx"));
  }

  @Test
  void aGameNobodyKnowsGetsNoColoursFromElsewhere(@TempDir Path directory) throws IOException {
    shelf(directory);
    Path nobody = Files.copy(NOBODY, directory.resolve("nobody.sna"));
    GameLibrary library = library();
    library.scan(directory, LocalGames.CERTAINTY);

    assertEquals(List.of(), new TheSameGameOnThisMachine(library).with(Shelf.create().of(nobody.toString()), "gfx"));
  }

  @Test
  void anotherGameIsNeverOffered(@TempDir Path directory) throws IOException {
    shelf(directory);
    Path exolon = Files.copy(EXOLON, directory.resolve("exolon.ezx"));
    GameLibrary library = library();
    library.scan(directory, LocalGames.CERTAINTY);

    assertEquals(List.of(), new TheSameGameOnThisMachine(library).with(Shelf.create().of(exolon.toString()), "gfx"));
  }

  @Test
  void aCopyThatIsGoneIsNotOffered(@TempDir Path directory) throws IOException {
    Path[] files = shelf(directory);
    GameLibrary library = library();
    library.scan(directory, LocalGames.CERTAINTY);
    Files.delete(files[0]);

    assertEquals(List.of(), new TheSameGameOnThisMachine(library).with(Shelf.create().of(files[1].toString()), "gfx"));
  }

  @Test
  void theFileItselfIsNotOffered(@TempDir Path directory) throws IOException {
    Path[] files = shelf(directory);
    GameLibrary library = library();
    library.scan(directory, LocalGames.CERTAINTY);

    assertEquals(List.of(), new TheSameGameOnThisMachine(library).with(Shelf.create().of(files[0].toString()), "gfx"));
  }

  @Test
  void anEzxOfTheGameIsOfferedForItsColours(@TempDir Path directory) throws IOException {
    Path inside = Files.copy(EXOLON, Files.createDirectories(directory.resolve("a")).resolve("exolon.ezx"));
    Path other = Files.copy(EXOLON, Files.createDirectories(directory.resolve("b")).resolve("plain.ezx"));
    GameLibrary library = library();
    library.scan(directory.resolve("a"), LocalGames.CERTAINTY);

    assertEquals(List.of(inside.toString()), new TheSameGameOnThisMachine(library).with(Shelf.create().of(other.toString()), "gfx"));
  }

  @Test
  void noMoreThanFiveAreOfferedTheNewestFirst(@TempDir Path directory) throws IOException {
    Path otro = Files.copy(MANIC_Z80, Files.createDirectories(directory.resolve("plain")).resolve("otro.z80"));
    List<String> copies = new ArrayList<>();
    for (int i = 0; i < 7; i++) {
      Path folder = Files.createDirectories(directory.resolve("c" + i));
      Path copy = Files.copy(MANIC_SNA, folder.resolve("juego.sna"));
      Files.write(folder.resolve("juego.gfx"), new byte[16]);
      Files.setLastModifiedTime(copy, FileTime.fromMillis(1_000_000_000_000L + i * 60_000L));
      copies.add(0, copy.toString());
    }
    GameLibrary library = library();
    library.scan(directory, LocalGames.CERTAINTY);

    assertEquals(copies.subList(0, 5), new TheSameGameOnThisMachine(library).with(Shelf.create().of(otro.toString()), "gfx"));
  }

  @Test
  void aKindNobodyHasIsNotOffered(@TempDir Path directory) throws IOException {
    Path[] files = shelf(directory);
    GameLibrary library = library();
    library.scan(directory, LocalGames.CERTAINTY);

    assertEquals(List.of(), new TheSameGameOnThisMachine(library).with(Shelf.create().of(files[1].toString()), "pok"));
  }

  /** The build moves user.home under target, so the library of "this machine" is the build's own. */
  private static void notTheRealHome() {
    assumeTrue(System.getProperty("user.home").contains("target"), "would touch the real ~/.oozx");
  }

  @Test
  void theLibraryOfThisMachineAnswers(@TempDir Path directory) throws IOException {
    notTheRealHome();
    Path[] files = shelf(directory);
    try {
      LocalGames.library().scan(directory, LocalGames.CERTAINTY);

      assertEquals(List.of(files[0].toString()), new TheSameGameOnThisMachine().with(Shelf.create().of(files[1].toString()), "gfx"));
    } finally {
      LocalGames.forget(files[0]);
      LocalGames.forget(files[1]);
    }
  }

  @Test
  void aRecordingOfTheGameFindsThem(@TempDir Path directory) throws IOException {
    notTheRealHome();
    com.fpetrola.z80.ide.rzx.SnapshotBlock carried = new com.fpetrola.z80.ide.rzx.RzxParser().parseFile(RICK.toString()).getSnapshotBlock();
    Path coloured = Files.createDirectories(directory.resolve("coloured"));
    Path rick = coloured.resolve("rick." + carried.getSnapshotExtension().trim().toLowerCase());
    Files.write(rick, carried.getSnapshotData());
    Files.write(coloured.resolve("rick.gfx"), new byte[16]);
    Path recording = Files.copy(RICK, directory.resolve("played.rzx"));
    try {
      LocalGames.library().scan(directory, LocalGames.CERTAINTY);
      assumeTrue(LocalGames.library().of(rick).identified(), "the catalogue does not know the game in rick1.rzx");

      assertEquals(List.of(rick.toString()), new TheSameGameOnThisMachine().with(Shelf.create().of(recording.toString()), "gfx"));
    } finally {
      LocalGames.forget(rick);
    }
  }

  @Test
  void aFileThatCannotBeAskedAboutGetsNothing() {
    assertEquals(List.of(), new TheSameGameOnThisMachine().with(Shelf.create().of("bad\0path"), "gfx"));
  }

  /** A file asked about is not a copy of the shelf: a recording's snapshot, unpacked for a moment, would stay there with its file gone. */
  @Test
  void aFileOnlyAskedAboutIsNotWrittenDown(@TempDir Path directory) throws IOException {
    Path[] files = shelf(directory);
    GameLibrary library = library();
    library.scan(directory.resolve("coloured"), LocalGames.CERTAINTY);
    List<GameLibrary.Copy> before = new ArrayList<>(library.games());

    assertEquals(List.of(files[0].toString()), new TheSameGameOnThisMachine(library).with(Shelf.create().of(files[1].toString()), "gfx"));
    assertEquals(before, library.games());
  }

  @Test
  void aFileTheLibraryKnewStaysInIt(@TempDir Path directory) throws IOException {
    Path[] files = shelf(directory);
    GameLibrary library = library();
    library.scan(directory, LocalGames.CERTAINTY);
    List<GameLibrary.Copy> before = new ArrayList<>(library.games());

    new TheSameGameOnThisMachine(library).with(Shelf.create().of(files[1].toString()), "gfx");

    assertEquals(before, library.games());
  }
}
