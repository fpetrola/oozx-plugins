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
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Peripheral;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.registers.RegisterName;
import dev.plugdesk.app.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.CRC32;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Colours turned off while a recording plays in them: the nine stop and the machine's own processor goes on with the
 * recording, frame by frame as a machine that played it without colours from the start.
 */
class ARecordingGoesOnWithoutItsColoursTest {
  @TempDir
  Path where;

  @AfterEach
  void backOn() {
    Configuration.shared().setValue(Spec256Peripheral.SETTINGS, "colourless", false);
    Configuration.shared().save();
  }

  private File recordingIn(Path folder) throws Exception {
    Files.createDirectories(folder);
    Path copy = folder.resolve("rick.rzx");
    Files.copy(model.harness.TestFiles.testFile("/rzx/rick1.rzx").toPath(), copy);
    return copy.toFile();
  }

  private static Spec256Peripheral spec256(RzxSession session) {
    return (Spec256Peripheral) session.getSpeccy().peripheralRegistry.find(Spec256Peripheral.class);
  }

  /** All eight banks, the whole processor and where in the recording it is. */
  private static String whereItIs(RzxSession session) {
    Speccy speccy = session.getSpeccy();
    CRC32 crc = new CRC32();
    for (int bank = 0; bank < 8; bank++) for (int at = 0; at < 0x4000; at++) crc.update(speccy.banks.ram(bank).read(at));
    State state = speccy.cpu.getOoz80().getState();
    StringBuilder said = new StringBuilder("frame " + session.getPlayback().getFrameIndex() + "/" + session.getPlayback().getPlayerFrameIndex()
        + " ram " + Long.toHexString(crc.getValue()) + " ");
    for (RegisterName name : RegisterName.values()) {
      try {
        said.append(name).append('=').append(Integer.toHexString(state.getRegister(name).read())).append(' ');
      } catch (RuntimeException notInThisBank) {
        // a name the bank has no register for
      }
    }
    return said.append("iff1=").append(state.isIff1()).append(" iff2=").append(state.isIff2()).append(" im=")
        .append(state.getInterruptionMode()).append(" halted=").append(state.isHalted()).append(" t=")
        .append(state.getTStatesSinceCpuStart()).toString();
  }

  @Test
  void turnedOffHalfWayTheRecordingGoesOnAsIfPlayedWithoutThem() throws Exception {
    File coloured = recordingIn(where.resolve("coloured"));
    Files.write(where.resolve("coloured").resolve("rick.gfx"), new byte[Planes.LENGTH]);
    File plain = recordingIn(where.resolve("plain"));

    RzxSession withColours = RzxSession.open(coloured).quiet();
    RzxSession without = RzxSession.open(plain).quiet();
    for (int frame = 0; frame < 300; frame++) {
      assertTrue(withColours.playFrame());
      assertTrue(without.playFrame());
    }
    assertEquals("Spec256", withColours.getSpeccy().processors.current());
    assertEquals(whereItIs(without), whereItIs(withColours), "the nine play it as the machine does");

    spec256(withColours).setColourless(true);
    for (int frame = 0; frame < 300; frame++) {
      assertTrue(withColours.playFrame(), "frame " + frame + " after");
      assertTrue(without.playFrame());
      assertEquals(whereItIs(without), whereItIs(withColours), "frame " + frame + " after turning them off");
    }
    assertEquals(without.getSpeccy().processors.current(), withColours.getSpeccy().processors.current());
  }

  @Test
  void turnedOnHalfWayTheRecordingGoesOnAsIfPlayedWithoutThem() throws Exception {
    File coloured = recordingIn(where.resolve("coloured"));
    Files.write(where.resolve("coloured").resolve("rick.gfx"), new byte[Planes.LENGTH]);
    File plain = recordingIn(where.resolve("plain"));
    Configuration.shared().setValue(Spec256Peripheral.SETTINGS, "colourless", true);
    Configuration.shared().save();

    RzxSession withColours = RzxSession.open(coloured).quiet();
    RzxSession without = RzxSession.open(plain).quiet();
    spec256(withColours).setColourless(true);
    spec256(without).setColourless(true);
    for (int frame = 0; frame < 300; frame++) {
      assertTrue(withColours.playFrame());
      assertTrue(without.playFrame());
    }
    assertNotEquals("Spec256", withColours.getSpeccy().processors.current());
    assertEquals(whereItIs(without), whereItIs(withColours));

    spec256(withColours).setColourless(false);
    assertEquals("Spec256", withColours.getSpeccy().processors.current(), "the nine take over halfway");
    for (int frame = 0; frame < 300; frame++) {
      assertTrue(withColours.playFrame(), "frame " + frame + " after");
      assertTrue(without.playFrame());
      assertEquals(whereItIs(without), whereItIs(withColours), "frame " + frame + " after turning them on");
    }
  }
}
