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
import com.fpetrola.oozx.speccy.media.CatalogueBuilder;
import com.fpetrola.oozx.speccy.media.LocalGames;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class LearningWhatIsBroughtDownTest {
  private static final double CERTAINTY = LocalGames.CERTAINTY;

  @TempDir
  Path folder;

  private final GameFingerprint.Index shipped = new GameFingerprint.Index();
  private int asked;
  private int listed;
  private Path learntFile;
  private GameLibrary library;
  private Consumer<Path> whileReading = file -> { };

  @BeforeEach
  void aCatalogueOfOneGame() throws IOException {
    shipped.add(GameFingerprint.named("shipped", "Shipped"), GameFingerprint.of(noise(1, 30000)));
    learntFile = folder.resolve("learnt.json");
    library = library();
  }

  private GameLibrary library() throws IOException {
    return library(shipped);
  }

  private GameLibrary library(GameFingerprint.Index catalogue) throws IOException {
    GameLibrary[] opened = new GameLibrary[1];
    opened[0] = new GameLibrary(catalogue, new GameLibrary.Emulator() {
      public boolean loadable(Path file) {
        return !file.toString().endsWith(".rzx");
      }

      public byte[] payload(Path file) throws IOException {
        asked++;
        assertFalse(Thread.holdsLock(opened[0]), "the library is held while a file is read");
        whileReading.accept(file);
        return Files.readAllBytes(file);
      }

      public List<String> beside(Path file) {
        listed++;
        return List.of("pok");
      }

      public List<String> carried(Path file) {
        listed++;
        return List.of("scr");
      }
    });
    opened[0].learnsIn(learntFile);
    return opened[0];
  }

  @Test
  void whatWasBroughtDownIsRecognisedInAnotherCopyAndRemembered() throws IOException {
    assertTrue(library.learn(file("new.tap", noise(2, 30000)), "new", "New one", CERTAINTY));

    Path trained = file("copy.tap", concat(noise(9, 2000), noise(2, 30000)));
    assertEquals("New one", library.identify(trained, CERTAINTY).game().title);
    assertEquals("New one", library().identify(trained, CERTAINTY).game().title, "kept for the next start");
  }

  @Test
  void learningDoesNotMakeTheLibraryBeAskedAgain() throws IOException {
    library.identify(file("old.tap", noise(1, 30000)), CERTAINTY);
    library.identify(file("other.tap", noise(3, 30000)), CERTAINTY);
    library.learn(file("new.tap", noise(2, 30000)), "new", "New one", CERTAINTY);

    asked = 0;
    assertEquals(0, library.askAgain(CERTAINTY));
    assertEquals(0, asked);
  }

  @Test
  void onlyTheUnknownCopiesAreAskedAndEachNamedIsWrittenDown() throws IOException {
    library.identify(file("old.tap", noise(1, 30000)), CERTAINTY);
    Path waiting = file("waiting.tap", concat(noise(9, 2000), noise(2, 30000)));
    library.identify(waiting, CERTAINTY);
    library.identify(file("other.tap", noise(3, 30000)), CERTAINTY);
    library.learn(file("new.tap", noise(2, 30000)), "new", "New one", CERTAINTY);

    asked = 0;
    Path kept = folder.resolve("library.json");
    assertEquals(1, library.askUnknown(CERTAINTY, kept));
    assertEquals(2 * 2, asked, "two unknown, payload and what is in sight of each");
    assertEquals("new", library.of(waiting).game().id);
    GameLibrary reopened = library();
    reopened.load(kept);
    assertEquals("new", reopened.of(waiting).game().id);
  }

  @Test
  void askingTheUnknownAgainDoesNotLookBesideWhatDidNotChange() throws IOException {
    Path waiting = file("waiting.tap", concat(noise(9, 2000), noise(2, 30000)));
    library.identify(waiting, CERTAINTY);
    library.learn(file("new.tap", noise(2, 30000)), "new", "New one", CERTAINTY);

    listed = 0;
    assertEquals(1, library.askUnknown(CERTAINTY, folder.resolve("library.json")));
    assertEquals(0, listed);
    assertEquals(List.of("pok", "scr"), library.of(waiting).beside());

    Files.write(waiting, noise(3, 30000));
    library.identify(waiting, CERTAINTY);
    assertEquals(2, listed, "a file that changed is looked beside again");
  }

  @Test
  void nothingIsAskedWhileNothingWasLearnt() throws IOException {
    library.identify(file("other.tap", noise(3, 30000)), CERTAINTY);
    asked = 0;
    assertEquals(0, library.askUnknown(CERTAINTY, folder.resolve("library.json")));
    assertEquals(0, asked);
  }

  @Test
  void theCatalogueWinsWhenBothAreSure() throws IOException {
    learntBy("other", "Learnt", noise(1, 30000));

    assertEquals("Shipped", library().identify(file("that.tap", noise(1, 30000)), CERTAINTY).game().title);
  }

  @Test
  void aNewCatalogueWithAnotherImageOfTheSameGameKeepsTheName() throws IOException {
    library.learn(file("new.tap", noise(2, 30000)), "new", "New one", CERTAINTY);
    Path copy = file("copy.tap", concat(noise(9, 2000), noise(2, 30000)));
    library.identify(copy, CERTAINTY);
    Path kept = folder.resolve("library.json");
    library.save(kept);

    shipped.add(GameFingerprint.named("new", "New one"), GameFingerprint.of(noise(7, 30000)));
    GameLibrary later = library();
    later.load(kept);
    later.askAgain(CERTAINTY);
    assertEquals("new", later.of(copy).game().id);
  }

  @Test
  void whatIsTakenOutOfTheLearntFileStopsNamingItsCopies() throws IOException {
    Path copy = file("copy.tap", concat(noise(9, 2000), noise(2, 30000)));
    Path kept = namedByWhatWasLearnt(copy);
    Files.writeString(learntFile, "[]");

    GameLibrary later = library();
    later.load(kept);
    assertEquals(1, later.askAgain(CERTAINTY));
    assertNull(later.of(copy).game());
  }

  @Test
  void aLearntFileThatCannotBeReadTakesNoNameAway() throws IOException {
    Path copy = file("copy.tap", concat(noise(9, 2000), noise(2, 30000)));
    Path kept = namedByWhatWasLearnt(copy);
    Files.writeString(learntFile, "[{}]");

    for (boolean newCatalogue : new boolean[]{false, true}) {
      if (newCatalogue) shipped.add(GameFingerprint.named("more", "More"), GameFingerprint.of(noise(8, 30000)));
      GameLibrary later = new GameLibrary(shipped, new GameLibrary.Emulator() {
        public boolean loadable(Path file) {
          return true;
        }

        public byte[] payload(Path file) throws IOException {
          return Files.readAllBytes(file);
        }
      });
      assertThrows(IOException.class, () -> later.learnsIn(learntFile));
      later.load(kept);
      later.askAgain(CERTAINTY);
      assertEquals("new", later.of(copy).game().id, "new catalogue: " + newCatalogue);
    }
  }

  private Path namedByWhatWasLearnt(Path copy) throws IOException {
    library.learn(file("new.tap", noise(2, 30000)), "new", "New one", CERTAINTY);
    library.identify(copy, CERTAINTY);
    Path kept = folder.resolve("library.json");
    library.save(kept);
    return kept;
  }

  private void learntBy(String id, String title, byte[] image) throws IOException {
    GameFingerprint.Index index = new GameFingerprint.Index();
    index.add(GameFingerprint.named(id, title), GameFingerprint.of(image));
    index.save(learntFile);
  }

  @Test
  void twoAtOnceKeepWhatEachOneLearnt() throws IOException {
    GameLibrary other = library();
    library.learn(file("a.tap", noise(2, 30000)), "a", "A", CERTAINTY);
    other.learn(file("b.tap", noise(3, 30000)), "b", "B", CERTAINTY);

    assertEquals(List.of("a", "b"), read(learntFile).all().stream().map(known -> known.game().id).toList());
  }

  @Test
  void twoWritingAtOnceNeverLeaveAFileThatCannotBeRead() throws Exception {
    GameFingerprint.Index index = new GameFingerprint.Index();
    index.add(GameFingerprint.named("a", "A"), GameFingerprint.of(noise(2, 30000)));
    index.save(learntFile);
    try (ExecutorService two = Executors.newFixedThreadPool(2)) {
      Callable<Object> writing = () -> {
        for (int i = 0; i < 200; i++) {
          index.save(learntFile);
          assertEquals(1, read(learntFile).size());
        }
        return null;
      };
      for (Future<Object> done : two.invokeAll(List.of(writing, writing))) {
        done.get();
      }
    }
    try (Stream<Path> left = Files.list(folder)) {
      assertEquals(List.of(learntFile), left.toList());
    }
  }

  @Test
  void aGameLearntAlreadyIsNotReadAgain() throws IOException {
    library.learn(file("a.tap", noise(2, 30000)), "a", "A", CERTAINTY);
    asked = 0;
    assertFalse(library.learn(file("b.tap", noise(3, 30000)), "a", "A", CERTAINTY));
    assertEquals(0, asked);
  }

  @Test
  void whatWasJustAskedIsNotAskedAgainBehind() throws IOException {
    library.learn(file("new.tap", noise(2, 30000)), "new", "New one", CERTAINTY);
    library.identify(file("other.tap", noise(3, 30000)), CERTAINTY);
    asked = 0;
    assertEquals(0, library.askUnknown(CERTAINTY, folder.resolve("library.json")));
    assertEquals(0, asked);
  }

  @Test
  void aCopyThatChangedWhileItsFileWasReadIsLeftAsItIs() throws IOException {
    Path waiting = file("waiting.tap", concat(noise(9, 2000), noise(2, 30000)));
    library.identify(waiting, CERTAINTY);
    library.learn(file("new.tap", noise(2, 30000)), "new", "New one", CERTAINTY);
    whileReading = library::forget;

    assertEquals(0, library.askUnknown(CERTAINTY, folder.resolve("library.json")));
    assertNull(library.of(waiting));
  }

  /** Nothing here opens a snapshot, whose packed bytes would be written down as the game. */
  @Test
  void aCatalogueIsNotBuiltWithNoFormatToReadASnapshot() throws Exception {
    Files.writeString(folder.resolve("most-voted.json"), "[]");
    assertThrows(IllegalStateException.class, () -> CatalogueBuilder.build(folder, 1));
  }

  @Test
  void theCommandWithoutACatalogueSaysHowItIsUsed() throws Exception {
    PrintStream out = System.out;
    ByteArrayOutputStream said = new ByteArrayOutputStream();
    System.setOut(new PrintStream(said, true));
    try {
      CatalogueBuilder.main(new String[]{"aprendidos"});
    } finally {
      System.setOut(out);
    }
    assertTrue(said.toString().startsWith("uso:"), said.toString());
  }

  @Test
  void whatIsNotWorthLearningIsNotLearnt() throws IOException {
    assertFalse(library.learn(file("a.tap", noise(2, 30000)), "shipped", "Shipped", CERTAINTY), "id already shipped");
    assertFalse(library.learn(file("b.tap", noise(1, 30000)), "impostor", "Impostor", CERTAINTY), "another game");
    assertFalse(library.learn(file("c.rzx", noise(2, 30000)), "new", "New", CERTAINTY), "a recording");
    assertFalse(library.learn(file("d.tap", noise(2, 2000)), "new", "New", CERTAINTY), "too small");
    assertTrue(library.learn(file("e.tap", noise(4, 30000)), "new", "New", CERTAINTY));
    assertFalse(library.learn(file("f.tap", noise(5, 30000)), "new", "New", CERTAINTY), "learnt already");
    assertFalse(library.learn(file("g.tap", noise(4, 30000)), "twin", "Twin", CERTAINTY), "another learnt game");
    assertEquals(1, read(learntFile).size());
  }

  @Test
  void aLearntFileThatCannotBeReadIsNotWrittenOver() throws IOException {
    Files.writeString(learntFile, "[{\"game\":");
    assertThrows(IOException.class, this::library);

    GameLibrary unread = new GameLibrary(shipped, new GameLibrary.Emulator() {
      public boolean loadable(Path file) {
        return true;
      }

      public byte[] payload(Path file) throws IOException {
        return Files.readAllBytes(file);
      }
    });
    assertThrows(IOException.class, () -> unread.learnsIn(learntFile));
    assertFalse(unread.learn(file("new.tap", noise(2, 30000)), "new", "New one", CERTAINTY));
    assertEquals("[{\"game\":", Files.readString(learntFile));
  }

  @Test
  void theCommandAddsWhatIsNewAndNothingElse() throws IOException {
    Path catalogue = folder.resolve("catalogue.json");
    shipped.save(catalogue);
    String before = Files.readString(catalogue);
    GameFingerprint.Index learnt = new GameFingerprint.Index();
    learnt.add(GameFingerprint.named("shipped", "Shipped"), GameFingerprint.of(noise(1, 30000)));
    learnt.add(GameFingerprint.named("new", "New one"), GameFingerprint.of(noise(2, 30000)));
    learnt.add(GameFingerprint.named("alike", "Alike"), GameFingerprint.of(noise(1, 29000)));
    learnt.save(learntFile);

    assertEquals(0, CatalogueBuilder.addLearnt(catalogue, learntFile, answer("n"), System.out));
    assertEquals(before, Files.readString(catalogue));

    ByteArrayOutputStream said = new ByteArrayOutputStream();
    assertEquals(1, CatalogueBuilder.addLearnt(catalogue, learntFile, answer("s"), new PrintStream(said, true)));
    assertEquals(List.of("shipped", "new"), read(catalogue).all().stream().map(known -> known.game().id).toList());
    assertTrue(Files.readString(catalogue).startsWith(before.substring(0, before.length() - 1) + ","),
        "what was there stays byte for byte");
    assertTrue(said.toString().contains("Alike") && said.toString().contains("Shipped"), said.toString());
  }

  @Test
  void onThisMachineACompilationIsNotLearnt() throws IOException {
    assumeTrue(System.getProperty("user.home").contains("target"), "would touch the real ~/.oozx");
    Files.deleteIfExists(LocalGames.learntFile());

    assertFalse(LocalGames.learn(file("c.tap", noise(11, 30000)), "9999998", "A compilation", "Compilation"));
    assertTrue(LocalGames.learn(file("g.tap", noise(12, 30000)), "9999999", "A game", null));
    assertEquals("A game", LocalGames.whoIs(file("g2.tap", noise(12, 30000))).title);
  }

  private static BufferedReader answer(String said) {
    return new BufferedReader(new StringReader(said + "\n"));
  }

  private static GameFingerprint.Index read(Path file) throws IOException {
    GameFingerprint.Index index = new GameFingerprint.Index();
    index.load(file);
    return index;
  }

  private Path file(String name, byte[] bytes) throws IOException {
    return Files.write(folder.resolve(name), bytes);
  }

  private static byte[] noise(int seed, int length) {
    byte[] bytes = new byte[length];
    new Random(seed).nextBytes(bytes);
    return bytes;
  }

  private static byte[] concat(byte[] first, byte[] second) {
    byte[] both = Arrays.copyOf(first, first.length + second.length);
    System.arraycopy(second, 0, both, first.length, second.length);
    return both;
  }
}
