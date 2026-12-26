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
import model.harness.MachineTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A session: colours in a file beside a snapshot put the machine on the nine processors, and
 * everything that is not that game puts it back where it was.
 * <p>
 * No game's files here. A 48K snapshot is twenty-seven bytes of registers and the machine's RAM,
 * and colours are eight bytes for each of those, so both are written on the spot.
 */
@ExtendWith(AHomeOfItsOwn.class)
class TheSessionOfAGameTest extends MachineTest {
  @TempDir
  Path where;

  private Speccy speccy;

  private Speccy machine() {
    speccy = silentMachine();
    select(speccy, speccy.machine.model(Spec48.class));
    return speccy;
  }

  private String snapshot(String name) throws IOException {
    return snapshot(name, 27 + 0xc000);
  }

  /** As long as a 128K one is, with the PC and the paging after the first three banks, and the other five: 131103. */
  private String snapshot(String name, int length) throws IOException {
    byte[] sna = new byte[length];
    sna[23] = 0x00;
    sna[24] = 0x40;                                  // the stack points somewhere harmless
    Path file = where.resolve(name + ".sna");
    Files.write(file, sna);
    return file.toString();
  }

  private void coloursFor(String name, int length) throws IOException {
    Files.write(where.resolve(name + ".GFX"), new byte[length]);
  }

  private String aFileAt(String name) {
    try {
      return Files.write(where.resolve(name), new byte[1]).toString();
    } catch (IOException cannot) {
      throw new java.io.UncheckedIOException(cannot);
    }
  }

  private void load(String url) {
    Snapshots.of(speccy).load(url);
    speccy.loop.applyWhatWasDeferred();
  }

  private Spec256Peripheral session() {
    return (Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class);
  }

  @Test
  void aSnapshotWithItsColoursBesideItPutsTheMachineOnTheNine() throws IOException {
    machine();
    String was = speccy.processors.current();
    coloursFor("game", Planes.LENGTH);

    load(snapshot("game"));

    assertEquals("Spec256", speccy.processors.current(), "the colours are there, so the machine carries them");
    assertEquals("game.GFX", session().playing(), "and it says which game's they are");
    assertNotEquals("Spec256", was, "which is not where it started");
  }

  /**
   * A game for another machine loaded while one plays: the change of machine ends the first, and the second is on
   * the nine all the same. What is left when it ends is where the machine was before either.
   */
  @Test
  void aGameForAnotherMachineLoadedWhileOnePlaysIsOnTheNineToo() throws IOException {
    machine();
    String was = speccy.processors.current();
    coloursFor("game", Planes.LENGTH);
    load(snapshot("game"));
    coloursFor("bigger", Planes.LENGTH);

    load(snapshot("bigger", 131103));

    assertTrue(speccy.machine.current.pagesThrough7ffd(), "it is a 128K now");
    assertEquals(java.util.List.of("Spec256", "bigger.GFX"), java.util.List.of(speccy.processors.current(), session().playing()));
    load(snapshot("plain"));
    assertEquals(was, speccy.processors.current(), "back where it was before the first, not on the nine");
  }

  /**
   * A game loaded while another plays goes on as it does on a machine that has just opened it: the nine are built
   * for it, not kept from the one before.
   */
  @Test
  void aGameLoadedWhileAnotherPlaysGoesOnAsOnAMachineThatJustOpenedIt() throws IOException {
    Path exolon = Files.copy(Path.of("../snapshots/src/test/resources/ezx/exolon.ezx"), where.resolve("exolon.ezx"));
    Speccy again = machine();
    load(exolon.toString());
    runFrames(again, 400);
    load(exolon.toString());
    Speccy fresh = machine();
    load(exolon.toString());

    runFrames(again, 10);
    runFrames(fresh, 10);

    assertArrayEquals(colours(fresh), colours(again));
  }

  private static byte[] colours(Speccy speccy) {
    return ((Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class)).files().get("gfx");
  }

  @Test
  void anEzxThatCarriesItsColoursPutsTheMachineOnTheNineWithNothingBesideIt() throws IOException {
    machine();
    Path exolon = where.resolve("exolon.ezx");
    Files.copy(Path.of("../snapshots/src/test/resources/ezx/exolon.ezx"), exolon);

    load(exolon.toString());

    assertEquals("Spec256", speccy.processors.current(), "the colours came inside the file");
    assertEquals("exolon.ezx", session().playing(), "and they are that file's");
  }

  @Test
  void aSnapshotThatBringsNoColoursLeavesTheMachineWhereItWas() throws IOException {
    machine();
    String was = speccy.processors.current();

    load(snapshot("plain"));

    assertEquals(was, speccy.processors.current());
    assertNull(session().playing());
  }

  @Test
  void theMachineGoesBackToTheProcessorItWasOnWhenTheNextSnapshotBringsNothing() throws IOException {
    machine();
    String was = speccy.processors.current();
    coloursFor("game", Planes.LENGTH);
    load(snapshot("game"));

    load(snapshot("plain"));

    assertEquals(was, speccy.processors.current(), "back where it came from, not on some default");
    assertNull(session().playing());
  }

  @Test
  void aResetEndsTheSession() throws IOException {
    machine();
    String was = speccy.processors.current();
    coloursFor("game", Planes.LENGTH);
    load(snapshot("game"));

    speccy.machine.reset(true);
    speccy.loop.applyWhatWasDeferred();

    assertEquals(was, speccy.processors.current());
    assertNull(session().playing());
  }

  @Test
  void aChangeOfMachineEndsTheSession() throws IOException {
    machine();
    String was = speccy.processors.current();
    coloursFor("game", Planes.LENGTH);
    load(snapshot("game"));

    select(speccy, speccy.machine.model(com.fpetrola.oozx.speccy.machine.Spec128.class));
    speccy.loop.applyWhatWasDeferred();

    assertEquals(was, speccy.processors.current());
    assertNull(session().playing());
  }

  @Test
  void aFileOfTheWrongSizeBesideASnapshotIsNotAGamesColours() throws IOException {
    machine();
    String was = speccy.processors.current();
    coloursFor("game", Planes.LENGTH - 1);

    load(snapshot("game"));

    assertEquals(was, speccy.processors.current(), "a machine that would not paint right does not start");
    assertNull(session().playing());
  }

  /** An empty ROM colours file is a placeholder some games ship, not colours that are wrong: nothing is said about it. */
  @Test
  void anEmptyRomColoursFileIsSkippedWithoutAWord() throws IOException {
    machine();
    coloursFor("game", Planes.LENGTH);
    Files.write(where.resolve("game.gfb"), new byte[0]);
    Files.write(where.resolve("game.gfa"), new byte[0]);
    java.util.List<String> said = new java.util.ArrayList<>();
    dev.plugdesk.app.TellsThePerson.Listening listening = said::add;
    dev.plugdesk.app.TellsThePerson.listens(listening);
    try {
      load(snapshot("game"));
    } finally {
      dev.plugdesk.app.TellsThePerson.stops(listening);
    }

    assertEquals("Spec256", speccy.processors.current());
    assertTrue(said.stream().noneMatch(s -> s.contains("ROM colours")), "nothing to tell about an empty file: " + said);
  }

  /**
   * A 128K snapshot as it is laid out: banks 5, 2 and the one at the top, the PC, the paging, and the other five in
   * order. Every byte of bank n is 0x10 + n, so where each came from shows.
   */
  private String snapshot128(String name, int paging) throws IOException {
    int top = paging & 7;
    java.io.ByteArrayOutputStream sna = new java.io.ByteArrayOutputStream();
    byte[] header = new byte[27];
    header[24] = 0x40;
    sna.write(header);
    for (int bank : new int[]{5, 2, top}) sna.write(bank128(bank));
    sna.write(new byte[]{0, 0x40, (byte) paging, 0});
    for (int bank = 0; bank < 8; bank++) if (bank != 5 && bank != 2 && bank != top) sna.write(bank128(bank));
    Path file = where.resolve(name + ".sna");
    Files.write(file, sna.toByteArray());
    return file.toString();
  }

  private static byte[] bank128(int bank) {
    byte[] bytes = new byte[0x4000];
    java.util.Arrays.fill(bytes, (byte) (0x10 + bank));
    return bytes;
  }

  /** A game's colours, the three thirds each all of one colour. */
  private void coloursFor128(String name, int second, int third, int top) throws IOException {
    byte[] gfx = new byte[Planes.LENGTH];
    java.util.Arrays.fill(gfx, 0, Planes.BANK_LENGTH, (byte) second);
    java.util.Arrays.fill(gfx, Planes.BANK_LENGTH, 2 * Planes.BANK_LENGTH, (byte) third);
    java.util.Arrays.fill(gfx, 2 * Planes.BANK_LENGTH, 3 * Planes.BANK_LENGTH, (byte) top);
    Files.write(where.resolve(name + ".gfx"), gfx);
  }

  private void bankColours(String name, int bank, int colour) throws IOException {
    byte[] file = new byte[Planes.BANK_LENGTH];
    java.util.Arrays.fill(file, (byte) colour);
    Files.write(where.resolve(name + ".GF" + bank), file);
  }

  /** The colour of the first pixel of the first byte of a bank's colours, as the session would keep them. */
  private int firstColourOf(java.util.Map<String, byte[]> files, String key, int third) {
    return files.get(key)[third * Planes.BANK_LENGTH + 7] & 0xff;
  }

  /** What eight planes equal to a byte 0x10 + n say of the leftmost pixel: nothing, as bit 7 is clear. And of pixel 3: everything. */
  private int pixel3Of(java.util.Map<String, byte[]> files, String key) {
    return files.get(key)[7 - 3] & 0xff;
  }

  @Test
  void aGameFor128KHasItsColoursBankByBank() throws IOException {
    machine();
    coloursFor128("game", 50, 20, 60);
    bankColours("game", 3, 33);

    load(snapshot128("game", 0x16));

    java.util.Map<String, byte[]> files = session().files();
    assertEquals("Spec256", speccy.processors.current());
    assertEquals(java.util.List.of(50, 20, 60), java.util.List.of(firstColourOf(files, "gfx", 0), firstColourOf(files, "gfx", 1),
        firstColourOf(files, "gfx", 2)), "the game's file is banks 5, 2 and the one the snapshot had at the top, which is 6");
    assertEquals(60, firstColourOf(files, "gf6", 0), "and kept as its own bank too, so it comes back there whatever is at the top");
    assertEquals(33, firstColourOf(files, "gf3", 0), "a bank's own file is that bank");
    assertEquals(0, firstColourOf(files, "gf1", 0), "a bank with no file is the machine's byte, 0x11");
    assertEquals(255, pixel3Of(files, "gf1"), "eight planes of 0x11");
  }

  @Test
  void aBanksOwnFileWinsOverTheGamesFile() throws IOException {
    machine();
    coloursFor128("game", 50, 20, 60);
    bankColours("game", 6, 66);

    load(snapshot128("game", 0x16));

    assertEquals(66, firstColourOf(session().files(), "gfx", 2));
  }

  /**
   * Colours chosen for a machine that has another bank at the top now - a recording that starts later than the
   * snapshot the colours were made from: the game's file says which bank its last third is through the snapshot of
   * the same name, not through the machine.
   */
  @Test
  void theLastThirdIsTheBankTheSnapshotOfTheSameNameHadAtTheTop() throws IOException {
    machine();
    load(snapshot128("playing", 0x16));
    coloursFor128("colours", 50, 20, 60);
    snapshot128("colours", 0x10);

    session().beside(Shelf.create().of(aFileAt("colours.rzx")));

    java.util.Map<String, byte[]> files = session().files();
    assertEquals("Spec256", speccy.processors.current());
    assertEquals(60, firstColourOf(files, "gf0", 0), "bank 0 was at the top in the snapshot the colours came with");
    assertEquals(255, files.get("gfx")[2 * Planes.BANK_LENGTH + 7 - 3] & 0xff,
        "bank 6, at the top now, brought no colours of its own and is eight planes of the machine's 0x16");
  }

  @Test
  void whatA128KGameKeepsBesideItBringsTheSameColoursBack() throws IOException {
    machine();
    coloursFor128("game", 50, 20, 60);
    bankColours("game", 3, 33);
    load(snapshot128("game", 0x16));
    java.util.Map<String, byte[]> kept = session().files();
    Files.copy(where.resolve("game.sna"), where.resolve("again.sna"));
    for (var file : kept.entrySet()) Files.write(where.resolve("again." + file.getKey()), file.getValue());

    load(where.resolve("again.sna").toString());

    java.util.Map<String, byte[]> back = session().files();
    assertEquals(kept.keySet(), back.keySet());
    for (String key : kept.keySet()) assertArrayEquals(kept.get(key), back.get(key), key);
  }

  /** Saved with bank 6 at the top and loaded beside a snapshot with bank 0 there: every bank comes back where it was. */
  @Test
  void savedColoursComeBackInTheirBanksWhateverIsAtTheTop() throws IOException {
    machine();
    coloursFor128("game", 50, 20, 60);
    bankColours("game", 3, 33);
    bankColours("game", 0, 70);
    load(snapshot128("game", 0x16));
    java.util.Map<String, byte[]> kept = session().files();
    snapshot128("again", 0x10);
    for (var file : kept.entrySet()) Files.write(where.resolve("again." + file.getKey()), file.getValue());

    load(where.resolve("again.sna").toString());

    java.util.Map<String, byte[]> back = session().files();
    for (int bank : new int[]{0, 1, 3, 4, 6, 7}) assertArrayEquals(kept.get("gf" + bank), back.get("gf" + bank), "bank " + bank);
    assertEquals(70, firstColourOf(back, "gf0", 0));
    assertEquals(60, firstColourOf(back, "gf6", 0));
  }

  @Test
  void anEmptyBankFileIsSkippedWithoutAWord() throws IOException {
    machine();
    coloursFor128("game", 50, 20, 60);
    Files.write(where.resolve("game.GF3"), new byte[0]);
    java.util.List<String> said = new java.util.ArrayList<>();
    dev.plugdesk.app.TellsThePerson.Listening listening = said::add;
    dev.plugdesk.app.TellsThePerson.listens(listening);
    try {
      load(snapshot128("game", 0x16));
    } finally {
      dev.plugdesk.app.TellsThePerson.stops(listening);
    }
    assertEquals("Spec256", speccy.processors.current());
    assertTrue(said.isEmpty(), "nothing to tell about an empty file: " + said);
  }

  /** The +3's all-RAM paging is not something the planes follow: the game is not started on the nine, and it says why. */
  @Test
  void aMachineInAllRamPagingIsNotPutOnTheNine() throws IOException {
    machine();
    load(snapshot128("plain", 0x10));
    String was = speccy.processors.current();
    coloursFor128("game", 50, 20, 60);
    speccy.machine.current.paging().write1ffd((byte) 1);
    java.util.List<String> said = new java.util.ArrayList<>();
    dev.plugdesk.app.TellsThePerson.Listening listening = said::add;
    dev.plugdesk.app.TellsThePerson.listens(listening);
    try {
      session().beside(Shelf.create().of(aFileAt("game.sna")));
    } finally {
      dev.plugdesk.app.TellsThePerson.stops(listening);
    }
    assertEquals(was, speccy.processors.current());
    assertFalse(said.isEmpty(), "it says why");
  }

  @Test
  void aLonger128KSnapshotSaysWhichBankIsAtTheTopToo() throws IOException {
    machine();
    load(snapshot128("playing", 0x16));
    coloursFor128("colours", 50, 20, 60);
    Files.write(where.resolve("colours.sna"), java.util.Arrays.copyOf(Files.readAllBytes(Path.of(snapshot128("x", 0x10))), 147487));

    session().beside(Shelf.create().of(aFileAt("colours.rzx")));

    assertEquals(60, firstColourOf(session().files(), "gf0", 0));
  }
}
