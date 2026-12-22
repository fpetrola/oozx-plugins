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

package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** The replay the colours ask for only wants memory and keys: it plays on the machine's own processor, never on the nine. */
class TheColoursReplayIsPlainTest {
  private static final File JSW = new File("../../libs/zx-rzx/src/test/resources/rzx/jsw-full.rzx");

  @TempDir
  Path where;

  @Test
  void aGameWithColoursBesideIsReplayedWithoutThem() throws Exception {
    Path copy = where.resolve("jsw.rzx");
    Files.copy(JSW.toPath(), copy);
    Files.write(where.resolve("jsw.gfx"), new byte[Planes.LENGTH]);
    RzxSession coloured = RzxSession.open(copy.toFile()).quiet();
    try {
      assertEquals("Spec256", coloured.getSpeccy().processors.current(), "the fixture does take colours when opened as usual");
    } finally {
      coloured.release();
    }
    RzxSession plain = ReplayedRecording.sessionOn(copy.toFile());
    try {
      assertNotEquals("Spec256", plain.getSpeccy().processors.current());
      for (int frame = 0; frame < 50; frame++) assertTrue(plain.playFrame());
      assertNotEquals("Spec256", plain.getSpeccy().processors.current());
    } finally {
      plain.release();
    }
  }

  /** Without colours to leave out, the plain session plays the recording exactly as the usual one. */
  @Test
  void withNothingBesideItPlaysTheSameAsTheUsualSession() {
    RzxSession usual = RzxSession.open(JSW).quiet(), plain = RzxSession.openWithoutItsFiles(JSW).quiet();
    try {
      for (int frame = 0; frame < 50; frame++) {
        assertTrue(usual.playFrame());
        assertTrue(plain.playFrame());
      }
      assertEquals(whereItIs(usual), whereItIs(plain));
    } finally {
      usual.release();
      plain.release();
    }
  }

  private static String whereItIs(RzxSession session) {
    var speccy = session.getSpeccy();
    java.util.zip.CRC32 crc = new java.util.zip.CRC32();
    for (int bank = 0; bank < 8; bank++) for (int at = 0; at < 0x4000; at++) crc.update(speccy.banks.ram(bank).read(at));
    var state = speccy.cpu.getOoz80().getState();
    StringBuilder said = new StringBuilder("ram " + Long.toHexString(crc.getValue()));
    for (var name : com.fpetrola.z80.registers.RegisterName.values()) {
      try {
        said.append(' ').append(name).append('=').append(Integer.toHexString(state.getRegister(name).read()));
      } catch (RuntimeException notInThisBank) {
        // a name the bank has no register for
      }
    }
    return said.append(" t=").append(state.getTStatesSinceCpuStart()).toString();
  }
}
