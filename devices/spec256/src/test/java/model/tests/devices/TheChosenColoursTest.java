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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Colours chosen from the window: a file the person picks wins over the game's own, for the game it was picked
 * for and every time it is loaded, until they go back to letting the game decide.
 */
@ExtendWith(AHomeOfItsOwn.class)
class TheChosenColoursTest extends MachineTest {
  @TempDir
  Path where;

  private Speccy speccy;

  private void machine() {
    speccy = silentMachine();
    select(speccy, speccy.machine.model(Spec48.class));
  }

  private String snapshot(String name) throws IOException {
    byte[] sna = new byte[27 + 0xc000];
    sna[24] = 0x40;
    Path file = where.resolve(name + ".sna");
    Files.write(file, sna);
    return file.toString();
  }

  private File colours(String file, int colour) throws IOException {
    byte[] gfx = new byte[Planes.LENGTH];
    java.util.Arrays.fill(gfx, (byte) colour);
    Path path = where.resolve(file);
    Files.write(path, gfx);
    return path.toFile();
  }

  private void load(String url) {
    Snapshots.of(speccy).load(url);
    speccy.loop.applyWhatWasDeferred();
  }

  private Spec256Peripheral session() {
    return (Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class);
  }

  /**
   * The colour of the first pixel past the screen, in bank 2: colours laid where the machine is have the screen's
   * bitmap reconciled with what the machine shows, so it is measured where no picture of theirs is touched.
   */
  private int firstByte() {
    return session().files().get("gfx")[Planes.BANK_LENGTH] & 0xff;
  }

  /** Every address where the colours have a picture - not eight planes equal - past the screen's bitmap, as they came. */
  static void assertTakenWhereTheyHaveAPicture(byte[] expected, byte[] seen) {
    assertEquals(expected.length, seen.length);
    for (int at = 0x1800 * 8; at < expected.length; at += 8) {
      boolean picture = false;
      for (int pixel = 0; pixel < 8; pixel++) picture |= expected[at + pixel] != 0 && expected[at + pixel] != (byte) 0xff;
      if (picture) assertArrayEquals(java.util.Arrays.copyOfRange(expected, at, at + 8), java.util.Arrays.copyOfRange(seen, at, at + 8), "at " + at / 8);
    }
  }

  @Test
  void aChosenFileWinsOverTheOneBesideTheSnapshot() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    String game = snapshot("game");
    load(game);
    session().colouredBy(colours("other.gfx", 0x22));

    load(game);

    assertEquals("Spec256", speccy.processors.current());
    assertEquals(0x22, firstByte());
    assertEquals("chosen before: other.gfx", String.valueOf(session().colouredBy()));
  }

  @Test
  void aFileChosenWhileAGamePlaysColoursItThere() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    load(snapshot("game"));

    session().colouredBy(colours("other.gfx", 0x22));

    assertEquals("Spec256", speccy.processors.current());
    assertEquals(0x22, firstByte());
  }

  @Test
  void aChosenFileColoursASnapshotWithNothingBesideIt() throws IOException {
    machine();
    load(snapshot("plain"));

    session().colouredBy(colours("other.gfx", 0x22));

    assertEquals("Spec256", speccy.processors.current());
    assertEquals(0x22, firstByte());
  }

  @Test
  void goingBackToTheNameLetsTheFileBesideDecideAgain() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    load(snapshot("game"));
    session().colouredBy(colours("other.gfx", 0x22));

    session().colouredBy((File) null);

    assertNull(session().colouredBy());
    assertEquals(0x11, firstByte());
  }

  @Test
  void anUnreadableFileIsToldAndThePreviousColoursStay() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    load(snapshot("game"));
    List<String> said = new ArrayList<>();
    TellsThePerson.Listening listening = said::add;
    TellsThePerson.listens(listening);
    try {
      session().colouredBy(where.resolve("missing.gfx").toFile());
      Files.write(where.resolve("short.gfx"), new byte[10]);
      session().colouredBy(where.resolve("short.gfx").toFile());
    } finally {
      TellsThePerson.stops(listening);
    }

    assertEquals(2, said.size(), "both are told: " + said);
    assertNull(session().colouredBy(), "nothing was chosen");
    assertEquals("Spec256", speccy.processors.current());
    assertEquals(0x11, firstByte());
  }

  private List<String> saying(Runnable doing) {
    List<String> said = new ArrayList<>();
    TellsThePerson.Listening listening = said::add;
    TellsThePerson.listens(listening);
    try {
      doing.run();
    } finally {
      TellsThePerson.stops(listening);
    }
    return said;
  }

  /** Mid-game the followers are copies of the machine as it is now, not what the snapshot had when it was loaded. */
  @Test
  void colouringAGameMidwayStartsTheFollowersFromTheMachineNotTheSnapshot() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    byte[] then = new byte[64];
    java.util.Arrays.fill(then, (byte) 0x5a);
    Files.write(where.resolve("game.regs"), then);
    load(snapshot("game"));
    assertArrayEquals(then, session().files().get("regs"), "loaded, they start where the snapshot says");

    session().colouredBy(colours("other.gfx", 0x22));

    byte[] now = session().files().get("regs");
    assertFalse(now != null && java.util.Arrays.equals(then, now), "not the snapshot's registers again");
  }

  @Test
  void colouringAGameMidwayKeepsWhatThePersonSetInTheWindow() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    load(snapshot("game"));
    session().registersTaken("1DEPSs");
    session().readsWhereTheMachineReads(!session().readsWhereTheMachineReads());
    boolean reads = session().readsWhereTheMachineReads();

    session().colouredBy(colours("other.gfx", 0x22));

    assertEquals("1DEPSs", session().registersTaken());
    assertEquals("1DEPSs", session().alignment().said());
    assertEquals(reads, session().readsWhereTheMachineReads());
  }

  @Test
  void choosingAfterAResetDoesNotColourTheSnapshotThatWasBefore() throws IOException {
    machine();
    String was = speccy.processors.current();
    load(snapshot("plain"));
    speccy.machine.reset(true);
    speccy.loop.applyWhatWasDeferred();

    session().colouredBy(colours("other.gfx", 0x22));

    assertEquals(was, speccy.processors.current());
    assertNull(session().playing());
  }

  @Test
  void choosingAfterAChangeOfMachineDoesNotColourTheSnapshotThatWasBefore() throws IOException {
    machine();
    String was = speccy.processors.current();
    load(snapshot("plain"));
    select(speccy, speccy.machine.model(com.fpetrola.oozx.speccy.machine.Spec128.class));
    speccy.loop.applyWhatWasDeferred();

    session().colouredBy(colours("other.gfx", 0x22));

    assertNull(session().playing());
    assertEquals(was, speccy.processors.current());
  }

  @Test
  void aChosenFileWinsOverColoursCarriedInTheSnapshot() throws IOException {
    machine();
    Path exolon = where.resolve("exolon.ezx");
    Files.copy(Path.of("../snapshots/src/test/resources/ezx/exolon.ezx"), exolon);
    load(exolon.toString());
    session().colouredBy(colours("other.gfx", 0x22));

    load(exolon.toString());

    assertEquals(0x22, firstByte());
    assertEquals("other.gfx", session().playing(), "it says whose colours they are");
  }

  @Test
  void chosenWithNothingLoadedItIsToldAndNoGameTakesIt() throws IOException {
    machine();
    String was = speccy.processors.current();
    File chosen = colours("other.gfx", 0x22);

    List<String> said = saying(() -> session().colouredBy(chosen));
    load(snapshot("plain"));

    assertEquals(1, said.size(), "told: " + said);
    assertEquals(was, speccy.processors.current());
  }

  @Test
  void aChosenFileThatIsGoneByTheNextLoadWasKeptWithTheGame() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    String game = snapshot("game");
    load(game);
    File chosen = colours("other.gfx", 0x22);
    session().colouredBy(chosen);
    Files.delete(chosen.toPath());

    List<String> said = saying(() -> load(game));

    assertEquals(List.of(), said);
    assertEquals(0x22, firstByte());
  }

  @Test
  void duringARecordingTheChoiceIsTakenThereAndFromWhereItStarts() throws IOException {
    machine();
    colours("rec.gfx", 0x11);
    String recording = Files.write(where.resolve("rec.rzx"), new byte[1]).toString();
    session().beside(Shelf.create().of(recording));

    List<String> said = saying(() -> session().colouredBy(new File(where.resolve("other.gfx").toString())));
    assertFalse(said.isEmpty(), "missing file told");
    colours("other.gfx", 0x22);
    session().colouredBy(where.resolve("other.gfx").toFile());

    assertEquals("other.gfx", session().playing(), "halfway, as turning them on is: the machine goes on as it would");
    session().beside(Shelf.create().of(recording));
    assertEquals(0x22, firstByte(), "and from where the recording starts");
  }

  private Path exolonEzx() throws IOException {
    Path exolon = where.resolve("chosen").resolve("exolon.ezx");
    Files.createDirectories(exolon.getParent());
    Files.copy(Path.of("../snapshots/src/test/resources/ezx/exolon.ezx"), exolon);
    return exolon;
  }

  @Test
  void aChosenEzxColoursTheGameWithWhatItCarries() throws IOException {
    machine();
    load(snapshot("plain"));
    Path exolon = exolonEzx();

    List<String> said = saying(() -> session().colouredBy(exolon.toFile()));

    assertEquals(List.of(), said);
    assertEquals("Spec256", speccy.processors.current());
    assertEquals("chosen before: exolon.ezx", String.valueOf(session().colouredBy()));
    assertTakenWhereTheyHaveAPicture(com.fpetrola.oozx.formats.SnapshotFormat.carriedBy(exolon.toFile()).get("gfx"), session().files().get("gfx"));
  }

  @Test
  void aChosenSnapshotThatCarriesNoColoursIsToldAndThePreviousColoursStay() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    load(snapshot("game"));
    String other = snapshot("other");

    List<String> said = saying(() -> session().colouredBy(new File(other)));

    assertEquals(1, said.size(), "told: " + said);
    assertNull(session().colouredBy());
    assertEquals(0x11, firstByte());
  }

  @Test
  void whatTheChosenFileBringsComesAlong() throws IOException {
    machine();
    colours("other.gfx", 0x22);
    Files.write(where.resolve("other.cfg"), "BkOverFF=1".getBytes());
    Files.write(where.resolve("other.b00"), new byte[320 * 200]);
    byte[] then = new byte[64];
    java.util.Arrays.fill(then, (byte) 0x5a);
    Files.write(where.resolve("other.regs"), then);
    Files.write(where.resolve("game.cfg"), "BkOverFF=0".getBytes());
    String game = snapshot("game");
    load(game);
    session().colouredBy(where.resolve("other.gfx").toFile());

    load(game);

    assertTrue(new String(session().files().get("cfg")).contains("BkOverFF=1"), "its cfg");
    assertTrue(session().files().containsKey("b00"), "its backgrounds");
    assertFalse(java.util.Arrays.equals(then, session().files().get("regs")), "never its registers");
  }

  @Test
  void aChosenEzxStillColoursTheNextLoad() throws IOException {
    machine();
    Path exolon = exolonEzx();
    String plain = snapshot("plain");
    load(plain);
    session().colouredBy(exolon.toFile());

    List<String> said = saying(() -> load(plain));

    assertEquals(List.of(), said);
    assertEquals("Spec256", speccy.processors.current());
    assertEquals("exolon.ezx", session().playing());
  }

}
