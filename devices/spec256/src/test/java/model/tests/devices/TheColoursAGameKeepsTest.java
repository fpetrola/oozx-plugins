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
import com.fpetrola.oozx.speccy.devices.spec256.ColoursOfAGame;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Peripheral;
import com.fpetrola.oozx.speccy.machine.Spec48;
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import dev.plugdesk.app.TellsThePerson;
import model.harness.MachineTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Frame;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

/** The colours a game has wherever they are, and the ones chosen for it, which are kept for that game and no other. */
@ExtendWith(AHomeOfItsOwn.class)
class TheColoursAGameKeepsTest extends MachineTest {
  @TempDir
  Path where;

  private Speccy speccy;

  private void machine() {
    speccy = silentMachine();
    select(speccy, speccy.machine.model(Spec48.class));
  }

  /** A 48K snapshot; games that differ in {@code which} are different games. */
  private static byte[] sna(int which) {
    byte[] sna = new byte[27 + 0xc000];
    sna[24] = 0x40;
    sna[27 + 0x9000] = (byte) which;
    sna[sna.length - 1] = (byte) 0xa5;
    return sna;
  }

  private static byte[] plain(int length, int colour) {
    byte[] bytes = new byte[length];
    Arrays.fill(bytes, (byte) colour);
    return bytes;
  }

  private static byte[] gfx(int colour) {
    return TheChosenColoursTest.saying(plain(Planes.LENGTH, colour), 0xa5); // fits every one of the snapshots
  }

  private String write(String file, byte[] bytes) throws IOException {
    Path path = where.resolve(file);
    Files.createDirectories(path.getParent());
    Files.write(path, bytes);
    return path.toString();
  }

  private String zip(String file, Map<String, byte[]> entries) throws IOException {
    Path path = where.resolve(file);
    Files.createDirectories(path.getParent());
    try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(path))) {
      for (var entry : entries.entrySet()) {
        zip.putNextEntry(new ZipEntry(entry.getKey()));
        zip.write(entry.getValue());
      }
    }
    return path.toString();
  }

  private void load(String url) {
    Snapshots.of(speccy).load(url);
    speccy.loop.applyWhatWasDeferred();
  }

  private Spec256Peripheral session() {
    return (Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class);
  }

  private int colour() {
    return session().files().get("gfx")[Planes.BANK_LENGTH] & 0xff;
  }

  private int colourOfTheTopBank() {
    return session().files().get("gfx")[2 * Planes.BANK_LENGTH] & 0xff;
  }

  private List<String> listed() {
    return session().coloursAvailable().stream().map(String::valueOf).toList();
  }

  private ColoursOfAGame.ColoursSet theSet(String said) {
    return session().coloursAvailable().stream().filter(set -> set.toString().equals(said)).findFirst()
        .orElseThrow(() -> new AssertionError("no " + said + " among " + listed()));
  }

  @Test
  void coloursInsideTheZipUnderAnotherName() throws IOException {
    machine();
    load(zip("game.zip", Map.of("inner.sna", sna(1), "colours.gfx", gfx(0x11))));

    assertEquals("Spec256", speccy.processors.current());
    assertEquals(0x11, colour());
    assertEquals(List.of("inside: colours.gfx"), listed());
  }

  @Test
  void coloursBesideTheZip() throws IOException {
    machine();
    write("game.gfx", gfx(0x22));
    load(zip("game.zip", Map.of("inner.sna", sna(2))));

    assertEquals("Spec256", speccy.processors.current());
    assertEquals(0x22, colour());
    assertEquals(List.of("beside: game.gfx"), listed());
  }

  @Test
  void twoSetsWithTheirOwnBanksDoNotMix() throws IOException {
    machine();
    Map<String, byte[]> entries = new LinkedHashMap<>();
    entries.put("game.sna", sna(3));
    entries.put("a.gfx", gfx(0x11));
    entries.put("a.gf0", plain(Planes.BANK_LENGTH, 0x77));
    entries.put("b.gfx", gfx(0x22));
    entries.put("b.gf0", plain(Planes.BANK_LENGTH, 0x55));
    load(zip("game.zip", entries));

    session().colouredWith(theSet("inside: b.gfx"));
    assertEquals(List.of(0x22, 0x55), List.of(colour(), colourOfTheTopBank()));

    session().colouredWith(theSet("inside: a.gfx"));
    assertEquals(List.of(0x11, 0x77), List.of(colour(), colourOfTheTopBank()));
  }

  @Test
  void coloursBesideARecording() throws IOException {
    machine();
    write("rec.gfx", gfx(0x11));
    session().beside(Shelf.create().of(write("rec.rzx", new byte[] {1})));

    assertEquals("Spec256", speccy.processors.current());
    assertEquals(List.of("beside: rec.gfx"), listed());
  }

  @Test
  void whatIsChosenIsFoundAgainForTheSameGameInAnotherFolder() throws IOException {
    machine();
    load(write("one/game.sna", sna(4)));
    write("mine/other.gfx", gfx(0x22));
    write("mine/other.cfg", "BkOverFF=1".getBytes());
    write("mine/rom0.gfx", plain(Planes.ROM_LENGTH, 0x33));
    session().colouredBy(where.resolve("mine/other.gfx").toFile());
    delete("mine");

    load(write("two/copy.sna", sna(4)));

    assertEquals("Spec256", speccy.processors.current());
    assertEquals(0x22, colour());
    assertTrue(new String(session().files().get("cfg")).contains("BkOverFF=1"), "its cfg");
    assertTrue(session().files().containsKey("gfb"), "the ROM's colours");
    assertEquals("colours from other.gfx", session().coloursSaid());
    assertEquals(List.of("chosen before: other.gfx"), listed());
  }

  private void delete(String folder) throws IOException {
    try (Stream<Path> files = Files.list(where.resolve(folder))) {
      for (Path file : files.toList()) Files.delete(file);
    }
  }

  @Test
  void whatIsChosenForOneGameIsNotChosenForAnother() throws IOException {
    machine();
    String was = speccy.processors.current();
    load(write("one.sna", sna(5)));
    session().colouredBy(new File(write("mine/other.gfx", gfx(0x22))));

    load(write("two.sna", sna(6)));

    assertEquals(was, speccy.processors.current());
    assertNull(session().colouredBy());
    assertEquals(List.of(), listed());
  }

  @Test
  void nothingIsWrittenBesideTheFilesOfThePerson() throws IOException {
    machine();
    load(write("here/game.sna", sna(7)));
    File chosen = new File(write("mine/other.gfx", gfx(0x22)));
    session().colouredBy(chosen);
    session().colouredBy((File) null);

    assertArrayEquals(new String[] {"game.sna"}, where.resolve("here").toFile().list());
    assertArrayEquals(new String[] {"other.gfx"}, where.resolve("mine").toFile().list());
  }

  @Test
  void forgettingTheChoiceStaysForgotten() throws IOException {
    machine();
    write("game.gfx", gfx(0x11));
    String game = write("game.sna", sna(8));
    load(game);
    session().colouredBy(new File(write("mine/other.gfx", gfx(0x22))));

    session().colouredBy((File) null);
    load(game);

    assertEquals(0x11, colour());
    assertEquals(List.of("beside: game.gfx"), listed());
  }

  @Test
  void offAndThenPickedAgainFromTheList() throws IOException {
    machine();
    write("game.gfx", gfx(0x11));
    load(write("game.sna", sna(9)));
    session().setColourless(true);

    session().colouredWith(theSet("beside: game.gfx"));

    assertFalse(session().isColourless());
    assertEquals(0x11, colour());
    session().remember(false);
  }

  @Test
  void theSameColoursTwiceAreShownOnce() throws IOException {
    machine();
    write("game.gfx", gfx(0x11));
    load(write("game.sna", sna(10)));

    session().colouredBy(new File(write("mine/other.gfx", gfx(0x11))));

    assertEquals(List.of("beside: game.gfx"), listed());
  }

  @Test
  void coloursThatDoNotFitAGameAreNotOffered() throws IOException {
    machine();
    write("game.gfx", plain(Planes.LENGTH - 1, 0x11));
    load(write("game.sna", sna(11)));

    assertEquals(List.of(), listed());
  }

  @Test
  void whatTheChosenColoursLackComesFromTheGames() throws IOException {
    machine();
    write("game.cfg", "BkOverFF=1".getBytes());
    load(write("game.sna", sna(13)));

    session().colouredBy(new File(write("mine/other.gfx", gfx(0x22))));

    assertTrue(new String(session().files().get("cfg")).contains("BkOverFF=1"));
  }

  @Test
  void whatCameWithAnEarlierChoiceDoesNotStayWithTheNext() throws IOException {
    machine();
    load(write("game.sna", sna(14)));
    write("first/one.cfg", "BkOverFF=1".getBytes());
    session().colouredBy(new File(write("first/one.gfx", gfx(0x11))));

    session().colouredBy(new File(write("second/two.gfx", gfx(0x22))));
    load(write("elsewhere/game.sna", sna(14)));

    assertEquals(0x22, colour());
    assertTrue(new String(session().files().get("cfg")).contains("BkOverFF=0"));
  }

  @Test
  void whatAForgottenChoiceBroughtIsNotTheNextOnes() throws IOException {
    machine();
    load(write("game.sna", sna(15)));
    write("a/a.cfg", "BkOverFF=1".getBytes());
    write("a/a.gf0", plain(Planes.BANK_LENGTH, 0x77));
    write("a/a.b00", new byte[320 * 200]);
    session().colouredBy(new File(write("a/a.gfx", gfx(0x11))));
    session().colouredBy((File) null);

    session().colouredBy(new File(write("b/b.gfx", gfx(0x22))));

    assertTrue(new String(session().files().get("cfg")).contains("BkOverFF=0"), "its cfg");
    assertFalse(session().files().containsKey("b00"), "its background");
    assertEquals(0x22, colourOfTheTopBank(), "its bank");
  }

  @Test
  void theSameColoursWithOtherCompanionsAreAnotherSet() throws IOException {
    machine();
    write("game.gfx", gfx(0x11));
    load(write("game.sna", sna(16)));
    write("mine/o.cfg", "BkOverFF=1".getBytes());

    session().colouredBy(new File(write("mine/o.gfx", gfx(0x11))));

    assertTrue(new String(session().files().get("cfg")).contains("BkOverFF=1"));
    assertEquals(List.of("beside: game.gfx", "chosen before: o.gfx"), listed());
  }

  @Test
  void twoSetsOfTheSameColoursAndDifferentBanksAreBothListed() throws IOException {
    machine();
    Map<String, byte[]> entries = new LinkedHashMap<>();
    entries.put("game.sna", sna(17));
    entries.put("a.gfx", gfx(0x11));
    entries.put("a.gf0", plain(Planes.BANK_LENGTH, 0x77));
    entries.put("b.gfx", gfx(0x11));
    entries.put("b.gf0", plain(Planes.BANK_LENGTH, 0x55));

    load(zip("game.zip", entries));

    assertEquals(List.of("inside: a.gfx", "inside: b.gfx"), listed());
  }

  private Path anEzxWithOtherColoursBeside() throws IOException {
    Path ezx = Files.copy(Path.of("../snapshots/src/test/resources/ezx/exolon.ezx"), where.resolve("exolon.ezx"));
    write("exolon.gfx", gfx(0x33));
    return ezx;
  }

  /** What the machine does not show of them: the first third is the screen's, which the followers change. */
  private static void assertCarried(Path ezx, byte[] seen) {
    TheChosenColoursTest.assertTakenWhereTheyHaveAPicture(
        Shelf.create().partsOf(ezx).get("gfx"), seen);
  }

  @Test
  void whatAFileCarriesWinsOverTheColoursBesideIt() throws IOException {
    machine();
    Path ezx = anEzxWithOtherColoursBeside();

    load(ezx.toString());

    assertCarried(ezx, session().files().get("gfx"));
  }

  @Test
  void aFilePickedBringsWhatItCarriesAndNotWhatIsBesideIt() throws IOException {
    machine();
    Path ezx = anEzxWithOtherColoursBeside();
    load(write("plain.sna", sna(18)));

    session().colouredBy(ezx.toFile());

    assertCarried(ezx, session().files().get("gfx"));
  }

  @Test
  void aPickedFileOfColoursUnderAnyName() throws IOException {
    machine();
    load(write("game.sna", sna(19)));

    session().colouredBy(new File(write("mine/colours.bin", gfx(0x22))));

    assertEquals(0x22, colour());
  }

  @Test
  void aPickedZipThatIsBrokenIsTold() throws IOException {
    machine();
    load(write("game.sna", sna(20)));
    List<String> said = new java.util.ArrayList<>();
    TellsThePerson.Listening listening = said::add;
    TellsThePerson.listens(listening);
    try {
      session().colouredBy(new File(write("mine/broken.zip", new byte[] {1, 2, 3})));
    } finally {
      TellsThePerson.stops(listening);
    }

    assertEquals(1, said.size(), "told: " + said);
  }

  @Test
  void withNothingLoadedThereAreNoSets() {
    machine();

    assertEquals(List.of(), listed());
  }

  @Test
  void aLoadAsksTheGameForFewThings() throws IOException {
    machine();
    write("game.gfx", gfx(0x11));
    AGameThatCountsWhatItIsAsked game = new AGameThatCountsWhatItIsAsked(write("game.sna", sna(21)));

    session().beside(game);

    assertEquals("Spec256", speccy.processors.current());
    assertTrue(game.asked <= 30, "asked " + game.asked);
  }

  @Test
  void withTheColoursOffALoadReadsNothing() throws IOException {
    machine();
    write("game.gfx", gfx(0x11));
    AGameThatCountsWhatItIsAsked game = new AGameThatCountsWhatItIsAsked(write("game.sna", sna(22)));
    session().setColourless(true);

    session().beside(game);

    assertEquals(0, game.asked);
  }

  /** As the window does them: queued for the machine's thread, with another game loaded right behind. */
  @Test
  void aGameLoadedRightAfterTurningColoursOnOrPickingThemHasItsOwn() throws IOException {
    machine();
    write("one.gfx", gfx(0x11));
    write("two.gfx", gfx(0x22));
    String picked = write("mine/other.gfx", gfx(0x33));
    session().setColourless(true);
    load(write("one.sna", sna(30)));
    speccy.loop.later(() -> session().setColourless(false));
    load(write("two.sna", sna(31)));
    assertEquals(List.of(0x22, "Spec256"), List.of(colour(), speccy.processors.current()));

    load(where.resolve("one.sna").toString());
    speccy.loop.later(session().onlyFor(session().loadedGame(), () -> session().colouredBy(new File(picked))));
    load(where.resolve("two.sna").toString());
    assertEquals(List.of(0x22, "Spec256"), List.of(colour(), speccy.processors.current()));
  }

  private List<String> told(Runnable what) {
    List<String> said = new java.util.ArrayList<>();
    TellsThePerson.Listening listening = said::add;
    TellsThePerson.listens(listening);
    try {
      what.run();
    } finally {
      TellsThePerson.stops(listening);
    }
    return said;
  }

  @Test
  void aChoiceKeepsForTheSameGameLoadedAgainAndOneForAnotherIsTold() throws IOException {
    machine();
    write("one.gfx", gfx(0x11));
    write("two.gfx", gfx(0x22));
    File picked = new File(write("mine/other.gfx", gfx(0x33)));
    String one = write("one.sna", sna(34));
    load(one);
    Runnable again = session().onlyFor(session().loadedGame(), () -> session().colouredBy(picked));
    load(one);
    assertEquals(List.of(), told(again));
    assertEquals(0x33, colour());

    Runnable another = session().onlyFor(session().loadedGame(), () -> session().colouredBy(picked));
    load(write("two.sna", sna(35)));
    assertEquals(1, told(another).size());
    assertEquals(0x22, colour());
  }

  @Test
  void theColoursOfTheRomBesideAZipAreFound() throws IOException {
    machine();
    write("rom0.gfx", plain(Planes.ROM_LENGTH, 0x33));
    write("game.gfx", gfx(0x11));

    load(zip("game.zip", Map.of("inner.sna", sna(39))));

    assertEquals(0x33, session().files().get("gfb")[0]);
  }

  @Test
  void aPictureAfterAGapInTheNumbersComesToo() throws IOException {
    machine();
    write("game.gfx", gfx(0x11));
    write("game.b42", plain(320 * 200, 0x44));

    load(write("game.sna", sna(40)));

    assertEquals(1, session().backgrounds());
  }

  /** The window's list may still show the sets of the game before: a pick on it is not for the one loaded now. */
  @Test
  void aPickOnTheListOfTheGameBeforeIsNotForTheOneLoadedSince() throws Exception {
    machine();
    write("one.gfx", gfx(0x11));
    write("two.gfx", gfx(0x22));
    load(write("one.sna", sna(37)));
    String two = write("two.sna", sna(38));
    Spec256Frame window = new Spec256Frame() {
      @Override
      protected Speccy machine() {
        return speccy;
      }
    };
    JComboBox<?> sets = find(window.getContentPane(), JComboBox.class, any -> true);
    Object ofOne = null;
    for (int tries = 0; ofOne == null && tries < 200; tries++, Thread.sleep(50)) {
      Object[] found = new Object[1];
      SwingUtilities.invokeAndWait(() -> {
        for (int i = 0; i < sets.getItemCount(); i++) {
          if (sets.getItemAt(i) instanceof ColoursOfAGame.ColoursSet set) found[0] = set;
        }
      });
      ofOne = found[0];
    }
    assertNotNull(ofOne, "the list was never filled");

    Object picked = ofOne;
    SwingUtilities.invokeAndWait(() -> {
      load(two);
      sets.setSelectedItem(picked);
      speccy.loop.applyWhatWasDeferred();
    });

    assertEquals(0x22, colour());
  }

  @Test
  void theGamesOwnColoursOfTheRomWinOverTheRomOfAPickedSetsFolder() throws IOException {
    machine();
    write("game.gfb", plain(Planes.ROM_LENGTH, 0x22));
    load(write("game.sna", sna(41)));
    write("lib/rom0.gfx", plain(Planes.ROM_LENGTH, 0x33));

    session().colouredBy(new File(write("lib/x.gfx", gfx(0x11))));

    assertEquals(0x11, colour());
    assertEquals(0x22, session().files().get("gfb")[0]);
  }

  @Test
  void aKeptChoiceWithoutColoursIsNone() throws IOException {
    machine();
    String was = speccy.processors.current();
    String game = write("game.sna", sna(42));
    Shelf.create().of(game).keep("spec256", "chosen", Map.of("spec256", "x.gfx".getBytes()));

    load(game);

    assertEquals(was, speccy.processors.current());
  }

  /** The list is still that of the game before while the sets of the one just loaded are looked for. */
  @Test
  void itsOwnRightAfterALoadIsForTheGameLoaded() throws Exception {
    machine();
    write("one.gfx", gfx(0x11));
    write("two.gfx", gfx(0x22));
    File picked = new File(write("mine/other.gfx", gfx(0x33)));
    String two = write("two.sna", sna(44));
    load(two);
    session().colouredBy(picked);
    load(write("one.sna", sna(43)));
    session().colouredBy(picked);
    Spec256Frame window = new Spec256Frame() {
      @Override
      protected Speccy machine() {
        return speccy;
      }
    };
    JButton itsOwn = find(window.getContentPane(), JButton.class, button -> "Its own".equals(button.getText()));
    JComboBox<?> sets = find(window.getContentPane(), JComboBox.class, any -> true);
    boolean[] shown = new boolean[1];
    for (int tries = 0; !shown[0] && tries < 200; tries++, Thread.sleep(50)) {
      SwingUtilities.invokeAndWait(() -> shown[0] = itsOwn.isEnabled() && sets.getItemCount() > 2);
    }
    assertTrue(shown[0], "the list was never filled");

    SwingUtilities.invokeAndWait(() -> {
      load(two);
      itsOwn.doClick();
      speccy.loop.applyWhatWasDeferred();
    });

    assertEquals(0x22, colour());
  }

  private static <T> T find(java.awt.Container in, Class<T> kind, java.util.function.Predicate<T> wanted) {
    for (java.awt.Component one : in.getComponents()) {
      if (kind.isInstance(one) && wanted.test(kind.cast(one))) return kind.cast(one);
      if (one instanceof java.awt.Container inner) {
        T found = find(inner, kind, wanted);
        if (found != null) return found;
      }
    }
    return null;
  }
}
