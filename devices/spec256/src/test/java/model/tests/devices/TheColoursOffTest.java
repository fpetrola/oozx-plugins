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
import dev.plugdesk.app.Configuration;
import org.junit.jupiter.api.AfterEach;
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
 * Colours turned off from the window: whatever a game has - a file chosen, colours carried in its snapshot, a .gfx
 * by its name, another copy - it plays as a plain Spectrum, and the choice is kept for the next time.
 */
@ExtendWith(AHomeOfItsOwn.class)
class TheColoursOffTest extends MachineTest {
  @TempDir
  Path where;

  private Speccy speccy;

  private void machine() {
    speccy = silentMachine();
    select(speccy, speccy.machine.model(Spec48.class));
  }

  @AfterEach
  void backOn() {
    Configuration.shared().setValue(Spec256Peripheral.SETTINGS, "colourless", false);
    Configuration.shared().save();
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

  private void assertPlain() {
    assertNotEquals("Spec256", speccy.processors.current());
    assertTrue(session().files().isEmpty(), "nothing of a game in colours");
    assertEquals("colours off", session().coloursSaid());
  }

  @Test
  void offAGameWithAFileByItsNamePlaysWithoutThem() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    session().setColourless(true);

    load(snapshot("game"));

    assertPlain();
  }

  @Test
  void offColoursCarriedInTheSnapshotAreNotTaken() throws IOException {
    machine();
    Path exolon = Files.copy(Path.of("../snapshots/src/test/resources/ezx/exolon.ezx"), where.resolve("exolon.ezx"));
    session().setColourless(true);

    load(exolon.toString());

    assertPlain();
  }

  @Test
  void offEvenAChosenFileIsNotTaken() throws IOException {
    machine();
    session().colouredBy(colours("other.gfx", 0x22));
    session().setColourless(true);

    load(snapshot("plain"));

    assertPlain();
  }

  @Test
  void offARecordingStartsWithoutThem() throws IOException {
    machine();
    colours("rec.gfx", 0x11);
    session().setColourless(true);

    session().beside(Shelf.create().of(where.resolve("rec.rzx").toString()));

    assertPlain();
  }

  @Test
  void turnedOffWhileAGamePlaysItGoesBackToPlain() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    load(snapshot("game"));
    assertEquals("Spec256", speccy.processors.current());

    session().setColourless(true);

    assertPlain();
  }

  @Test
  void turnedOnAgainTheGameTakesItsColours() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    session().setColourless(true);
    load(snapshot("game"));

    session().setColourless(false);

    assertEquals("Spec256", speccy.processors.current());
    assertEquals("colours beside: game.gfx", session().coloursSaid());
    assertEquals(0x11, session().files().get("gfx")[Planes.BANK_LENGTH] & 0xff, "the game's colours are on the planes");
    runFrames(speccy, 5);
    assertEquals("Spec256", speccy.processors.current(), "and the nine go on with them");
    assertNotNull(session().files().get("regs"), "the followers run");
    assertEquals(0x11, session().files().get("gfx")[Planes.BANK_LENGTH] & 0xff);
  }

  @Test
  void theChoiceIsKeptForTheNextMachine() throws IOException {
    assertTrue(new File(System.getProperty("user.home")).getPath().contains("target"), "settings only in the build's home");
    machine();
    session().remember(true);

    machine();

    assertTrue(session().isColourless(), "the next machine starts with colours off");
    colours("game.gfx", 0x11);
    load(snapshot("game"));
    assertPlain();
  }

  /** Every byte the machine can see and the whole processor, which is what has to go on the same. */
  static String whereItIs(Speccy speccy) {
    java.util.zip.CRC32 crc = new java.util.zip.CRC32();
    for (int at = 0; at < 0x10000; at++) crc.update(speccy.memory.peek(at));
    return "memory " + Long.toHexString(crc.getValue()) + " " + wholeState(speccy.cpu.getOoz80().getState());
  }

  /** Every register, the alternates and index ones among them, the interrupts and the time. */
  static String wholeState(com.fpetrola.z80.cpu.State state) {
    StringBuilder said = new StringBuilder();
    for (com.fpetrola.z80.registers.RegisterName name : com.fpetrola.z80.registers.RegisterName.values()) {
      try {
        said.append(name).append('=').append(Integer.toHexString(state.getRegister(name).read())).append(' ');
      } catch (RuntimeException notInThisBank) {
        // a name the bank has no register for
      }
    }
    return said.append("iff1=").append(state.isIff1()).append(" iff2=").append(state.isIff2())
        .append(" im=").append(state.getInterruptionMode()).append(" halted=").append(state.isHalted())
        .append(" t=").append(state.getTStatesSinceCpuStart()).toString();
  }

  @Test
  void turnedOffMidwayTheMachineGoesOnAsAPlainOneWithoutTheFollowers() throws IOException {
    Path exolon = Files.copy(Path.of("../snapshots/src/test/resources/ezx/exolon.ezx"), where.resolve("exolon.ezx"));
    machine();
    Speccy plain = speccy;
    session().setColourless(true);
    load(exolon.toString());
    machine();
    Speccy coloured = speccy;
    session().setColourless(false);
    load(exolon.toString());
    assertEquals("Spec256", coloured.processors.current());
    runFrames(coloured, 50);
    runFrames(plain, 50);

    session().setColourless(true);
    coloured.loop.applyWhatWasDeferred();
    runFrames(coloured, 50);
    runFrames(plain, 50);

    assertEquals(plain.processors.current(), coloured.processors.current(), "the machine's own processor, not the nine");
    assertEquals(whereItIs(plain), whereItIs(coloured));
  }
}
