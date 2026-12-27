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
import com.fpetrola.oozx.speccy.media.LocalGames;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TheLibraryOfWhatIsOnThisMachineTest {
  private static final double CERTAINTY = 0.3;
  /** Beside the test rather than up the tree: the emulator's doc folder is another repository. */
  private static final Path MANIC_MINER = Path.of("src/test/resources/manicminer.z80");
  private static final Path EXOLON = Path.of("../snapshots/src/test/resources/ezx/exolon.ezx");

  private static GameLibrary libraryOf() {
    return libraryOf(GameFingerprint.Index.shipped());
  }

  private static GameLibrary libraryOf(GameFingerprint.Index catalogue) {
    return new GameLibrary(catalogue, new GameLibrary.Emulator() {
      public boolean loadable(Path file) {
        return file.toString().toLowerCase().matches(".*\\.(tap|tzx|z80|sna|szx|ezx)$");
      }

      public byte[] payload(Path file) throws IOException {
        return com.fpetrola.oozx.speccy.media.SnapshotPayload.of(file.toFile());
      }

      public java.util.List<String> beside(Path file) {
        return LocalGames.beside(file);
      }

      public java.util.List<String> carried(Path file) {
        return LocalGames.carried(file);
      }

      public boolean opens(Path file) {
        return com.fpetrola.oozx.speccy.media.SnapshotPayload.opens(file.toFile());
      }
    });
  }

  @Test
  void aGameOfTheCatalogueIsNamedByTheCatalogue(@TempDir Path directory) throws IOException {
    Files.copy(MANIC_MINER, directory.resolve("whatever.z80"));
    GameLibrary library = libraryOf();
    library.scan(directory, CERTAINTY);

    GameLibrary.Copy copy = library.of(directory.resolve("whatever.z80"));
    assertTrue(copy.identified(), "no lo reconocio: " + copy.score());
    assertEquals("Manic Miner", copy.game().title);
  }

  /** A run's log named lock-bytecode-avalon.log.z80 is text, not a snapshot: its name alone does not make it a game. */
  @Test
  void aTextFileNamedLikeASnapshotIsNotAGame(@TempDir Path directory) throws IOException {
    Path log = Files.writeString(directory.resolve("lock-bytecode-avalon.log.z80"),
        "java.lang.IllegalStateException: lock lost\n\tat com.example.Run.main(Run.java:12)\n".repeat(4));
    Files.copy(MANIC_MINER, directory.resolve("whatever.z80"));
    GameLibrary library = libraryOf();
    library.scan(directory, CERTAINTY);

    assertEquals(null, library.of(log), "a log is not written down as a game");
    assertTrue(library.of(directory.resolve("whatever.z80")).identified(), "a real .z80 still is");
  }

  /** One written down by an older scan, which trusted the name, goes on the next scan. */
  @Test
  void aTextFileWrittenDownBeforeAsAGameGoesOnTheNextScan(@TempDir Path directory) throws IOException {
    Path log = Files.writeString(directory.resolve("lock-source-renegade128.log.z80"), "Exception in thread main\n");
    GameLibrary trusting = new GameLibrary(GameFingerprint.Index.shipped(), new GameLibrary.Emulator() {
      public boolean loadable(Path file) {
        return true;
      }

      public byte[] payload(Path file) throws IOException {
        return Files.readAllBytes(file);
      }
    });
    trusting.scan(directory, CERTAINTY);
    assertTrue(trusting.of(log) != null);
    trusting.save(directory.resolve("library.json"));

    GameLibrary library = libraryOf();
    library.load(directory.resolve("library.json"));
    library.scan(directory, CERTAINTY);
    assertEquals(null, library.of(log));
  }

  @Test
  void whatTheCatalogueDoesNotKnowIsKeptAsUnknown(@TempDir Path directory) throws IOException {
    byte[] noise = new byte[40000];
    new Random(7).nextBytes(noise);
    Files.write(directory.resolve("nothing.tap"), noise);
    GameLibrary library = libraryOf();
    library.scan(directory, CERTAINTY);

    GameLibrary.Copy copy = library.of(directory.resolve("nothing.tap"));
    assertFalse(copy.identified());
    assertEquals("nothing.tap", copy.title());
    assertEquals(1, library.unknown().size());
  }

  @Test
  void whatIsWrittenDownIsNotIdentifiedAgain(@TempDir Path directory) throws IOException {
    Files.copy(MANIC_MINER, directory.resolve("whatever.z80"));
    GameLibrary library = libraryOf();
    library.scan(directory, CERTAINTY);
    library.save(directory.resolve("library.json"));

    GameLibrary reopened = libraryOf();
    reopened.load(directory.resolve("library.json"));
    assertEquals("Manic Miner", reopened.of(directory.resolve("whatever.z80")).game().title);

    // A file that has not changed is skipped, so overwriting it with something else and rescanning
    // without touching its date leaves the library saying what it said before.
    Files.copy(MANIC_MINER, directory.resolve("whatever.z80"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    Files.setLastModifiedTime(directory.resolve("whatever.z80"),
        java.nio.file.attribute.FileTime.fromMillis(reopened.of(directory.resolve("whatever.z80")).modified()));
    reopened.scan(directory, CERTAINTY);
    assertEquals("Manic Miner", reopened.of(directory.resolve("whatever.z80")).game().title);
  }

  @Test
  void aLibraryWrittenAgainstAnOlderCatalogueIsAskedAgain(@TempDir Path directory) throws IOException {
    Files.copy(MANIC_MINER, directory.resolve("whatever.z80"));
    // Written when the catalogue knew nothing: the copy is written down, and written down unknown.
    GameLibrary before = libraryOf(new GameFingerprint.Index());
    before.scan(directory, CERTAINTY);
    assertEquals(1, before.unknown().size());
    before.save(directory.resolve("library.json"));

    // Reopened once the catalogue that knows it has shipped. Reading the library does not ask
    // anything - which is what left a game on the disk with no name and no picture after the
    // catalogue grew - so it is asked, and then there is nothing left to ask.
    GameLibrary reopened = libraryOf();
    reopened.load(directory.resolve("library.json"));
    assertEquals(1, reopened.unknown().size(), "what was written down cannot name it by itself");

    assertEquals(1, reopened.askAgain(CERTAINTY));
    assertEquals("Manic Miner", reopened.of(directory.resolve("whatever.z80")).game().title);
    assertEquals(0, reopened.askAgain(CERTAINTY), "asked again about something already answered");
  }

  @Test
  void aGameThatIsGoneLeavesTheLibrary(@TempDir Path directory) throws IOException {
    Files.copy(MANIC_MINER, directory.resolve("whatever.z80"));
    GameLibrary library = libraryOf();
    library.scan(directory, CERTAINTY);
    Files.delete(directory.resolve("whatever.z80"));

    assertEquals(1, library.forgetMissing());
    assertEquals(0, library.games().size());
  }

  @Test
  void whatIsBesideACopyIsWrittenDown(@TempDir Path directory) throws IOException {
    Files.copy(MANIC_MINER, directory.resolve("game.z80"));
    Files.write(directory.resolve("game.gfx"), new byte[10]);
    Files.write(directory.resolve("GAME.CFG"), new byte[10]);
    GameLibrary library = libraryOf();
    library.scan(directory, CERTAINTY);

    GameLibrary.Copy copy = library.of(directory.resolve("game.z80"));
    assertTrue(copy.beside().containsAll(java.util.List.of("gfx", "cfg")), "" + copy.beside());
    library.save(directory.resolve("library.json"));
    GameLibrary reopened = libraryOf();
    reopened.load(directory.resolve("library.json"));
    assertEquals(copy.beside(), reopened.of(directory.resolve("game.z80")).beside());
  }

  /**
   * How many pieces each has and their hash, as the reader of before the formats gave them: the catalogue that ships was
   * made with those, and said otherwise no game on it would be recognised.
   */
  @ParameterizedTest
  @CsvSource({"banks, 36, 666365414", "banks-5-on-top, 36, 666365414", "manicminer, 68, 1044283906",
      "manicminer-v1, 68, 1044283906", "manicminer-v1-packed, 68, 1044283906", "manicminer-v2, 68, 1044283906",
      "plus3-1ffd, 36, 666365414", "sixteen, 5, -1791481009", "libspectrum/empty, 0, 0", "libspectrum/plus3, 0, 0"})
  void theFingerprintOfASnapshotIsTheOneTheCatalogueWasMadeWith(String snapshot, int pieces, int hash) throws IOException {
    Path file = Path.of("../snapshots/src/test/resources/snapshots", snapshot + ".z80");
    java.util.Set<Integer> chunks = GameFingerprint.of(com.fpetrola.oozx.speccy.media.SnapshotPayload.of(file.toFile())).chunks();
    assertEquals(java.util.List.of(pieces, hash), java.util.List.of(chunks.size(), chunks.hashCode()));
  }

  @Test
  void whatASnapshotCarriesIsWrittenDownToo(@TempDir Path directory) throws IOException {
    Files.copy(EXOLON, directory.resolve("exolon.ezx"));
    GameLibrary library = libraryOf();
    library.scan(directory, CERTAINTY);

    assertTrue(library.of(directory.resolve("exolon.ezx")).beside().contains("gfx"),
        "" + library.of(directory.resolve("exolon.ezx")).beside());
  }

  @Test
  void coloursThatArriveLaterAreSeenByTheNextScan(@TempDir Path directory) throws IOException {
    Files.copy(MANIC_MINER, directory.resolve("game.z80"));
    GameLibrary library = libraryOf();
    library.scan(directory, CERTAINTY);
    assertFalse(library.of(directory.resolve("game.z80")).beside().contains("gfx"));

    Files.write(directory.resolve("game.gfx"), new byte[10]);
    library.scan(directory, CERTAINTY);
    assertTrue(library.of(directory.resolve("game.z80")).beside().contains("gfx"));
  }

  @Test
  void coloursThatAreGoneAreForgottenByTheNextScan(@TempDir Path directory) throws IOException {
    Files.copy(MANIC_MINER, directory.resolve("game.z80"));
    Files.write(directory.resolve("game.gfx"), new byte[10]);
    GameLibrary library = libraryOf();
    library.scan(directory, CERTAINTY);
    assertTrue(library.of(directory.resolve("game.z80")).beside().contains("gfx"));

    Files.delete(directory.resolve("game.gfx"));
    library.scan(directory, CERTAINTY);
    assertFalse(library.of(directory.resolve("game.z80")).beside().contains("gfx"));
  }

  @Test
  void allTheCopiesOfAGameAreFoundByTheGame(@TempDir Path directory) throws IOException {
    Files.copy(MANIC_MINER, directory.resolve("one.z80"));
    Files.createDirectories(directory.resolve("elsewhere"));
    Files.copy(MANIC_MINER, directory.resolve("elsewhere/two.z80"));
    GameLibrary library = libraryOf();
    library.scan(directory, CERTAINTY);
    String id = library.of(directory.resolve("one.z80")).game().id;

    assertEquals(2, library.copiesOf(id).size());
    Files.delete(directory.resolve("elsewhere/two.z80"));
    library.forgetMissing();
    assertEquals(java.util.List.of(library.of(directory.resolve("one.z80"))), library.copiesOf(id));
    assertTrue(library.copiesOf("no such game").isEmpty());
  }

  @Test
  void aLibraryFromBeforeIsLookedBesideWithoutBeingIdentifiedAgain(@TempDir Path directory) throws IOException {
    Files.copy(MANIC_MINER, directory.resolve("game.z80"));
    Files.write(directory.resolve("game.gfx"), new byte[10]);
    GameLibrary before = libraryOf();
    before.scan(directory, CERTAINTY);
    // What a library written before copies said what was beside them looks like.
    String json = Files.readString(save(before, directory)).replaceAll(",\"(beside|carried)\":(null|\\[[^\\]]*\\])", "");
    assertFalse(json.contains("beside"));
    Files.writeString(directory.resolve("library.json"), json);

    int[] fingerprinted = {0};
    GameLibrary reopened = new GameLibrary(GameFingerprint.Index.shipped(), new GameLibrary.Emulator() {
      public boolean loadable(Path file) {
        return true;
      }

      public byte[] payload(Path file) throws IOException {
        fingerprinted[0]++;
        return com.fpetrola.oozx.speccy.media.SnapshotPayload.of(file.toFile());
      }

      public java.util.List<String> beside(Path file) {
        return LocalGames.beside(file);
      }
    });
    reopened.load(directory.resolve("library.json"));
    assertEquals(null, reopened.of(directory.resolve("game.z80")).beside());

    assertEquals(1, reopened.askAgain(CERTAINTY));
    assertEquals(0, fingerprinted[0], "identified again");
    assertTrue(reopened.of(directory.resolve("game.z80")).beside().contains("gfx"));
    assertEquals("Manic Miner", reopened.of(directory.resolve("game.z80")).game().title);
    assertEquals(0, reopened.askAgain(CERTAINTY));
  }

  @Test
  void aFileThatIsKnownIsNotWrittenDownAgain(@TempDir Path directory) throws IOException {
    Files.copy(MANIC_MINER, directory.resolve("game.z80"));
    GameLibrary library = libraryOf();
    Path written = directory.resolve("library.json");
    assertEquals("Manic Miner", LocalGames.whoIs(directory.resolve("game.z80"), library, written).title);
    assertTrue(Files.exists(written));
    Files.delete(written);

    assertEquals("Manic Miner", LocalGames.whoIs(directory.resolve("game.z80"), library, written).title);
    assertFalse(Files.exists(written), "written down again with nothing new");
  }

  @Test
  void aLibraryWrittenByANewerVersionIsStillRead(@TempDir Path directory) throws IOException {
    Files.copy(MANIC_MINER, directory.resolve("game.z80"));
    GameLibrary before = libraryOf();
    before.scan(directory, CERTAINTY);
    Path written = save(before, directory);
    Files.writeString(written, Files.readString(written).replace("{\"path\"", "{\"somethingNew\":7,\"path\""));

    GameLibrary reopened = libraryOf();
    reopened.load(written);
    assertEquals("Manic Miner", reopened.of(directory.resolve("game.z80")).game().title);
  }

  private static Path save(GameLibrary library, Path directory) throws IOException {
    library.save(directory.resolve("library.json"));
    return directory.resolve("library.json");
  }

  /** Over a real collection, to see how much of it the shipped catalogue actually names. */
  @Test
  @EnabledIfSystemProperty(named = "oozx.games", matches = ".+")
  void mostOfARealCollectionGetsANameAndTheRestIsUnknown() throws IOException {
    GameLibrary library = libraryOf();
    library.scan(Path.of(System.getProperty("oozx.games")), CERTAINTY);
    long named = library.games().stream().filter(GameLibrary.Copy::identified).count();
    System.out.println("en la biblioteca: " + library.games().size() + ", con nombre: " + named
        + ", desconocidos: " + library.unknown().size());
    assertTrue(named > 0);
  }
}
