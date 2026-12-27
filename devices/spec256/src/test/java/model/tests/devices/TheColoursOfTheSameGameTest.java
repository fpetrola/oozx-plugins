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

import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Peripheral;
import com.fpetrola.oozx.speccy.machine.Spec48;
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import dev.plugdesk.app.TellsThePerson;
import model.harness.MachineTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * A game with no colours of its own beside it takes those of another copy of the same game on this machine, but
 * only where they fit its memory, and only when nothing chosen, carried or of its own name gave any.
 */
@ExtendWith(AHomeOfItsOwn.class)
class TheColoursOfTheSameGameTest extends MachineTest {
  @TempDir
  Path where;

  private Speccy speccy;

  @BeforeEach
  @AfterEach
  void forgetTheCopies() {
    OtherCopiesAsATestSays.forget();
  }

  private void machine() {
    speccy = silentMachine();
    select(speccy, speccy.machine.model(Spec48.class));
  }

  /** What the games in these tests have in memory, the same in every copy. */
  private static byte[] memory() {
    byte[] ram = new byte[0xc000];
    for (int at = 0; at < ram.length; at++) ram[at] = (byte) (at * 37 + 11);
    return ram;
  }

  private String snapshot(String file) {
    byte[] sna = new byte[27 + 0xc000];
    System.arraycopy(memory(), 0, sna, 27, 0xc000);
    sna[23] = 0x00;
    sna[24] = (byte) 0xc0; // the stack where nothing is checked
    return write(file, sna);
  }

  private String write(String file, byte[] bytes) {
    try {
      Path path = where.resolve(file);
      Files.createDirectories(path.getParent());
      Files.write(path, bytes);
      return path.toString();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * Colours that say nothing but the machine's own byte at each address - every plane all on or all off - and say it
   * right at {@code tenths} of every ten addresses, and wrong at the rest.
   */
  private String colours(String file, int tenths) {
    byte[] ram = memory();
    byte[] gfx = new byte[Planes.LENGTH];
    for (int at = 0; at < ram.length; at++) {
      int said = at % 10 < tenths ? ram[at] & 0xff : (ram[at] ^ 0x5a) & 0xff;
      for (int plane = 0; plane < 8; plane++) gfx[at * 8 + plane] = (byte) ((said >> plane & 1) != 0 ? 0xff : 0);
    }
    return write(file, gfx);
  }

  private String plainColours(String file, int colour) {
    byte[] gfx = new byte[Planes.LENGTH];
    Arrays.fill(gfx, (byte) colour);
    return write(file, TheChosenColoursTest.saying(gfx, memory()[0xc000 - 1]));
  }

  private List<String> load(String url) {
    List<String> said = new ArrayList<>();
    TellsThePerson.Listening listening = said::add;
    TellsThePerson.listens(listening);
    try {
      Snapshots.of(speccy).load(url);
      speccy.loop.applyWhatWasDeferred();
    } finally {
      TellsThePerson.stops(listening);
    }
    return said;
  }

  private Spec256Peripheral session() {
    return (Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class);
  }

  /**
   * The colours taken, at the addresses where they say what the memory has ({@link #colours}): elsewhere they are
   * of another moment, and the machine's byte wins.
   */
  private static void assertWhereTheyFitTheMemory(byte[] expected, byte[] seen, int tenths) {
    assertEquals(expected.length, seen.length);
    for (int at = 0; at < expected.length / 8; at++)
      if (at % 10 < tenths) assertArrayEquals(Arrays.copyOfRange(expected, at * 8, at * 8 + 8), Arrays.copyOfRange(seen, at * 8, at * 8 + 8), "at " + at);
  }

  private byte[] gfx() {
    return session().files().get("gfx");
  }

  private byte[] read(String file) throws IOException {
    return Files.readAllBytes(Path.of(file));
  }

  @Test
  void aGameWithNothingBesideItTakesTheColoursOfAnotherCopy() throws IOException {
    machine();
    String copy = snapshot("elsewhere/copy.sna");
    String itsColours = colours("elsewhere/copy.gfx", 10);
    String game = snapshot("here/game.sna");
    OtherCopiesAsATestSays.say(game, copy);

    List<String> said = load(game);

    assertEquals(List.of(), said);
    assertEquals("Spec256", speccy.processors.current());
    assertArrayEquals(read(itsColours), gfx());
  }

  @Test
  void coloursOfAnotherGameWithTheSameIdDoNotFitThisMemoryAndAreNotTaken() {
    machine();
    String was = speccy.processors.current();
    String copy = snapshot("elsewhere/copy.sna");
    colours("elsewhere/copy.gfx", 0);
    String game = snapshot("here/game.sna");
    OtherCopiesAsATestSays.say(game, copy);

    List<String> said = load(game);

    assertEquals(was, speccy.processors.current());
    assertNull(session().playing());
    assertEquals(1, said.size(), "told once: " + said);
    assertTrue(said.get(0).contains(copy), "naming the copy: " + said);
    assertEquals("no colours for this game", session().coloursSaid());
  }

  @Test
  void ofSeveralCopiesTheOneThatFitsTheMemoryIsTaken() throws IOException {
    machine();
    String wrong = snapshot("one/copy.sna");
    colours("one/copy.gfx", 2);
    String right = snapshot("two/copy.sna");
    String itsColours = colours("two/copy.gfx", 9);
    String game = snapshot("here/game.sna");
    OtherCopiesAsATestSays.say(game, wrong, right, wrong);

    load(game);

    assertWhereTheyFitTheMemory(read(itsColours), gfx(), 9);
    assertTrue(session().coloursSaid().contains("two"), session().coloursSaid());
  }

  @Test
  void coloursThatFitMoreThanHalfOfTheMemoryAreTaken() {
    machine();
    String copy = snapshot("elsewhere/copy.sna");
    colours("elsewhere/copy.gfx", 6);
    String game = snapshot("here/game.sna");
    OtherCopiesAsATestSays.say(game, copy);

    load(game);

    assertEquals("Spec256", speccy.processors.current());
  }

  @Test
  void coloursThatFitLessThanHalfOfTheMemoryAreNotTaken() {
    machine();
    String was = speccy.processors.current();
    String copy = snapshot("elsewhere/copy.sna");
    colours("elsewhere/copy.gfx", 4);
    String game = snapshot("here/game.sna");
    OtherCopiesAsATestSays.say(game, copy);

    load(game);

    assertEquals(was, speccy.processors.current());
  }

  @Test
  void aChosenFileWinsOverTheColoursOfAnotherCopy() {
    machine();
    String copy = snapshot("elsewhere/copy.sna");
    colours("elsewhere/copy.gfx", 10);
    String game = snapshot("here/game.sna");
    OtherCopiesAsATestSays.say(game, copy);
    load(game);
    session().colouredBy(new File(plainColours("chosen/other.gfx", 0x22)));
    int asked = OtherCopiesAsATestSays.asked().size();

    load(game);

    assertEquals(0x22, gfx()[Planes.BANK_LENGTH] & 0xff, "away from the screen, which agrees with the machine");
    assertEquals(asked, OtherCopiesAsATestSays.asked().size(), "nobody asked");
    assertEquals("colours from other.gfx", session().coloursSaid());
  }

  @Test
  void whatTheSnapshotCarriesWinsOverAnotherCopy() throws IOException {
    machine();
    Path exolon = where.resolve("here/exolon.ezx");
    Files.createDirectories(exolon.getParent());
    Files.copy(Path.of("../snapshots/src/test/resources/ezx/exolon.ezx"), exolon);
    String copy = snapshot("elsewhere/copy.sna");
    colours("elsewhere/copy.gfx", 10);
    OtherCopiesAsATestSays.say(exolon.toString(), copy);

    load(exolon.toString());

    assertArrayEquals(Shelf.create().partsOf(exolon).get("gfx"), gfx());
    assertEquals(List.of(), OtherCopiesAsATestSays.asked(), "nobody asked");
    assertEquals("colours inside: exolon.gfx", session().coloursSaid());
  }

  @Test
  void theFileOfTheSameNameWinsOverAnotherCopy() {
    machine();
    String copy = snapshot("elsewhere/copy.sna");
    colours("elsewhere/copy.gfx", 10);
    String game = snapshot("here/game.sna");
    plainColours("here/game.gfx", 0x11);
    OtherCopiesAsATestSays.say(game, copy);

    load(game);

    assertEquals(0x11, gfx()[0] & 0xff);
    assertEquals(List.of(), OtherCopiesAsATestSays.asked(), "nobody asked");
    assertEquals("colours beside: game.gfx", session().coloursSaid());
  }

  @Test
  void theWindowSaysTheColoursAreOfAnotherCopyAndWhichOne() {
    machine();
    String copy = snapshot("elsewhere/copy.sna");
    colours("elsewhere/copy.gfx", 10);
    String game = snapshot("here/game.sna");
    OtherCopiesAsATestSays.say(game, copy);

    load(game);

    assertEquals("colours of the same game, from elsewhere" + File.separator + "copy.sna", session().coloursSaid());
    assertEquals(new File(copy), session().coloursCameFrom());
  }

  @Test
  void aGameWithColoursNowhereSaysSoAndReadsNoColours() {
    machine();
    String game = snapshot("here/game.sna");

    List<String> said = load(game);

    assertEquals(List.of(), said, "nothing to tell: no copy had any");
    assertEquals("no colours for this game", session().coloursSaid());
    assertNull(session().coloursCameFrom());
  }

  @Test
  void theRestOfWhatThatCopyHasComesWithItsColoursButNeverItsRegisters() {
    machine();
    String copy = snapshot("elsewhere/copy.sna");
    colours("elsewhere/copy.gfx", 10);
    write("elsewhere/copy.cfg", "BkOverFF=1".getBytes());
    byte[] bank = new byte[Planes.BANK_LENGTH];
    Arrays.fill(bank, (byte) 0x77);
    write("elsewhere/copy.gf0", bank);
    byte[] rom = new byte[Planes.ROM_LENGTH];
    Arrays.fill(rom, (byte) 0x33);
    write("elsewhere/rom0.gfx", rom);
    write("elsewhere/copy.b00", new byte[320 * 200]);
    byte[] then = new byte[64];
    Arrays.fill(then, (byte) 0x5a);
    write("elsewhere/copy.regs", then);
    write("elsewhere/copy.name", "Another".getBytes());
    String game = snapshot("here/game.sna");
    OtherCopiesAsATestSays.say(game, copy);

    load(game);

    assertTrue(new String(session().files().get("cfg")).contains("BkOverFF=1"), "its cfg");
    assertTrue(session().files().containsKey("b00"), "its backgrounds");
    assertEquals(0x77, gfx()[2 * Planes.BANK_LENGTH] & 0xff, "its colours of bank 0, the one at the top of a 48K");
    assertTrue(session().files().containsKey("gfb"), "the ROM's colours beside it");
    assertFalse(Arrays.equals(then, session().files().get("regs")), "never its registers");
    assertNotEquals("Another", session().playing(), "nor which game it says it is");
  }

  @Test
  void goingBackToTheNameLetsAnotherCopyDecide() throws IOException {
    machine();
    String copy = snapshot("elsewhere/copy.sna");
    String itsColours = colours("elsewhere/copy.gfx", 10);
    String game = snapshot("here/game.sna");
    OtherCopiesAsATestSays.say(game, copy);
    load(game);
    session().colouredBy(new File(plainColours("chosen/other.gfx", 0x22)));

    session().colouredBy((File) null);

    assertArrayEquals(read(itsColours), gfx());
    assertEquals(new File(copy), session().coloursCameFrom());
  }

  @Test
  void aChosenFileSaysItsOwnRulesWhenChosenMidGame() {
    machine();
    plainColours("here/game.gfx", 0x11);
    write("here/game.cfg", "BkOverFF=0".getBytes());
    load(snapshot("here/game.sna"));
    String chosen = plainColours("chosen/other.gfx", 0x22);
    write("chosen/other.cfg", "BkOverFF=1".getBytes());

    session().colouredBy(new File(chosen));

    assertTrue(new String(session().files().get("cfg")).contains("BkOverFF=1"), new String(session().files().get("cfg")));
  }

  @Test
  void theRomColoursBesideTheChosenFileComeAlong() {
    machine();
    String chosen = plainColours("chosen/other.gfx", 0x22);
    byte[] rom = new byte[Planes.ROM_LENGTH];
    Arrays.fill(rom, (byte) 0x33);
    write("chosen/rom0.gfx", rom);
    String game = snapshot("here/game.sna");
    load(game);
    session().colouredBy(new File(chosen));

    load(game);

    assertTrue(session().files().containsKey("gfb"), "the ROM's colours beside the chosen file");
  }

  @Test
  void aChosenSnapshotWithNoColoursIsToldItCarriesNone() {
    machine();
    plainColours("here/game.gfx", 0x11);
    load(snapshot("here/game.sna"));
    String other = snapshot("there/other.sna");
    List<String> said = new ArrayList<>();
    TellsThePerson.Listening listening = said::add;
    TellsThePerson.listens(listening);
    try {
      session().colouredBy(new File(other));
    } finally {
      TellsThePerson.stops(listening);
    }

    assertEquals(1, said.size(), "told: " + said);
    assertTrue(said.get(0).contains("carries no colours"), said.get(0));
  }

  private static final File GAMES = new File(System.getenv("HOME"), "detodo/spectrum/Spec256-Games");

  private String aCopyOf(String game, String as) throws IOException {
    File real = new File(GAMES, game);
    assumeTrue(real.isFile(), "needs " + real);
    Path copy = where.resolve("plain").resolve(as);
    Files.createDirectories(copy.getParent());
    Files.copy(real.toPath(), copy);
    return copy.toString();
  }

  @Test
  void aSnapshotOfChuckieEggWithNothingBesideItIsColouredByItsEzx() throws IOException {
    machine();
    String game = aCopyOf("Chuckie Egg/CHUCKIE.sna", "chuckie.sna");
    String ezx = new File(GAMES, "Chuckie Egg/ChuckieEgg256.ezx").getPath();
    OtherCopiesAsATestSays.say(game, ezx);

    List<String> said = load(game);

    assertEquals(List.of(), said);
    assertEquals("Spec256", speccy.processors.current());
    assertEquals(new File(ezx), session().coloursCameFrom());
  }

  /** The catalogue has been seen to give one id to games that are not the same; the memory says they are not. */
  @Test
  void theColoursOfGameOverTwoDoNotFitGameOverOne() throws IOException {
    machine();
    String was = speccy.processors.current();
    String game = aCopyOf("Game Over 1/GAMEOV1.SNA", "gameov1.sna");
    String other = new File(GAMES, "Game Over 2/GAMEOV2.SNA").getPath();
    OtherCopiesAsATestSays.say(game, other);

    List<String> said = load(game);

    assertEquals(was, speccy.processors.current());
    assertEquals(1, said.size(), "told: " + said);
  }

  @Test
  void coloursThatDoNotFitAreToldOnceAndNotAtEveryLoad() {
    machine();
    String copy = snapshot("elsewhere/copy.sna");
    colours("elsewhere/copy.gfx", 0);
    String game = snapshot("here/game.sna");
    OtherCopiesAsATestSays.say(game, copy);

    List<String> said = new ArrayList<>(load(game));
    said.addAll(load(game));

    assertEquals(1, said.size(), "told once: " + said);
  }

  /** A 128K snapshot: its header, banks 5, 2 and the one at the top, where it was, then the rest of the banks in order. */
  private String snapshot128(String file, int top, byte[][] banks) {
    byte[] sna = new byte[131103];
    sna[24] = (byte) 0xc0;
    int at = 27;
    for (int bank : new int[] {5, 2, top}) {
      System.arraycopy(banks[bank], 0, sna, at, 0x4000);
      at += 0x4000;
    }
    sna[at + 2] = (byte) (0x10 | top);
    at += 4;
    for (int bank = 0; bank < 8; bank++) {
      if (bank == 5 || bank == 2 || bank == top) continue;
      System.arraycopy(banks[bank], 0, sna, at, 0x4000);
      at += 0x4000;
    }
    return write(file, sna);
  }

  /** How well the colours of another copy fit is asked of the bank that copy had at the top, as its colours are laid. */
  @Test
  void aCopyWithAnotherBankAtTheTopIsMeasuredAgainstThatBank() {
    machine();
    byte[][] banks = new byte[8][0x4000];
    for (int at = 0; at < 0x4000; at++) banks[3][at] = (byte) (at * 13 + 7);
    String game = snapshot128("here/game.sna", 0, banks);
    String copy = snapshot128("elsewhere/copy.sna", 3, banks);
    byte[] gfx = new byte[Planes.LENGTH];
    for (int at = 0; at < 0x4000; at++) {
      int said = banks[3][at] & 0xff;
      for (int pixel = 0; pixel < 8; pixel++) gfx[(2 * 0x4000 + at) * 8 + pixel] = (byte) ((said >> pixel & 1) != 0 ? 0xff : 0);
    }
    write("elsewhere/copy.gfx", gfx);
    OtherCopiesAsATestSays.say(game, copy);

    List<String> said = load(game);

    assertEquals(List.of(), said);
    assertEquals("Spec256", speccy.processors.current());
  }
  @Test
  void theGamesOwnColoursOfTheRomWinOverTheRomOfTheCopysFolder() {
    machine();
    String copy = snapshot("elsewhere/copy.sna");
    colours("elsewhere/copy.gfx", 10);
    byte[] rom = new byte[Planes.ROM_LENGTH];
    Arrays.fill(rom, (byte) 0x33);
    write("elsewhere/rom0.gfx", rom);
    String game = snapshot("here/game.sna");
    Arrays.fill(rom, (byte) 0x22);
    write("here/game.gfb", rom);
    OtherCopiesAsATestSays.say(game, copy);

    load(game);

    assertEquals(0x22, session().files().get("gfb")[0]);
  }
}
