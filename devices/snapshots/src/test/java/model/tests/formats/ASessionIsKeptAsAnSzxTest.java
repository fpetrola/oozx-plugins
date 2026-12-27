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

package model.tests.formats;

import model.harness.MachineTest;
import model.harness.PackedText;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.modules.snapshot.SnapshotFormat;
import com.fpetrola.oozx.snapshots.SzxFormat;
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import com.fpetrola.oozx.speccy.modules.sound.SilentSoundDevice;
import com.fpetrola.oozx.speccy.modules.sound.SoundCard;
import com.fpetrola.oozx.speccy.modules.z80.SpectrumZ80Clock;
import com.fpetrola.z80.bytecode.RegistersBase;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * A session the desktop kept in its settings, before sessions were files, still opens: as an SZX,
 * which says so, or as the .z80 of before that, which does not.
 */
class ASessionIsKeptAsAnSzxTest {

  static Speccy machine() {
    Speccy speccy = Speccy.create(new SpectrumZ80Clock(), binder -> binder.bind(SoundCard.class).to(SilentSoundDevice.class));
    speccy.init();
    speccy.picture.active = false;
    return speccy;
  }

  @Test
  void aMachineKeptAndOpenedAgainIsTheSameMachine() throws Exception {
    Speccy kept = machine();
    Snapshots.of(kept).load(Path.of("src/test/resources/snapshots/banks.z80").toString());
    String session = "szx:" + PackedText.of(new SzxFormat().write(kept, note -> { }));

    Speccy opened = machine();
    Snapshots.of(opened).loadPacked(session);
    assertEquals(MachineDescription.of(kept), MachineDescription.of(opened));
  }

  @Test
  void whatTheEnvironmentCarriesBesideAMachineComesBackFromItsFile() throws Exception {
    Speccy kept = machine();
    Snapshots.of(kept).load(Path.of("src/test/resources/snapshots/banks.z80").toString());
    SnapshotFormat szx = new SzxFormat();
    byte[] file = szx.write(kept, Map.of("OOZX", new byte[]{1, 2, 3}), note -> { });
    assertArrayEquals(new byte[]{1, 2, 3}, szx.carried(file).get("OOZX"));

    Speccy opened = machine();
    szx.read(file, opened, note -> { });
    assertEquals(MachineDescription.of(kept), MachineDescription.of(opened), "what it carries changes nothing of the machine");
  }

  /** HALT, INC B and back: what follows the HALT runs once a frame, unless waking skips it. */
  @Test
  void aMachineKeptWhileItWaitsInAHaltGoesOnAfterIt() throws Exception {
    for (String processor : List.of("Generated", "OOP")) {
      Speccy kept = waiting(processor);
      byte[] program = {0x76, 0x04, 0x18, (byte) 0xfc};
      for (int at = 0; at < program.length; at++) kept.memory.poke(0x8000 + at, program[at]);
      RegistersBase registers = new RegistersBase(kept.cpu.getOoz80().getState());
      registers.setRegPC(0x8000);
      registers.setRegSP(0xc000);
      registers.setRegIY(0x5c3a);
      registers.setRegB(0);
      registers.setIFF1(true);
      registers.setIM(1);
      MachineTest.runFrames(kept, 3);
      while (!registers.isHalted()) kept.cpu.step();

      Speccy opened = waiting(processor);
      new SzxFormat().read(new SzxFormat().write(kept, note -> { }), opened, note -> { });
      MachineTest.runFrames(kept, 3);
      MachineTest.runFrames(opened, 3);
      assertEquals(MachineDescription.of(kept), MachineDescription.of(opened), processor);
    }
  }

  private static Speccy waiting(String processor) {
    Speccy speccy = machine();
    speccy.processors.use(processor);
    speccy.loop.applyWhatWasDeferred();
    return speccy;
  }

  @Test
  void anotherEmulatorReadsTheFilePassingOverWhatTheEnvironmentCarries() throws Exception {
    assumeTrue(Reference.present(), "libspectrum is not installed here");
    Speccy kept = machine();
    Snapshots.of(kept).load(Path.of("src/test/resources/snapshots/banks.z80").toString());
    byte[] file = new SzxFormat().write(kept, Map.of("OOZX", new byte[]{1, 2, 3}), note -> { });
    assertFalse(Reference.read(file, "szx").isRefused(), "libspectrum refused it");
  }

  @Test
  void aSessionKeptBeforeAsAZ80StillOpens() throws Exception {
    Speccy kept = machine();
    Path z80 = Path.of("src/test/resources/snapshots/manicminer.z80");
    Snapshots.of(kept).load(z80.toString());
    RegistersBase registers = new RegistersBase(kept.cpu.getOoz80().getState());
    String old = PackedText.of(Files.readAllBytes(z80));

    Speccy opened = machine();
    Snapshots.of(opened).loadPacked(old);
    assertEquals(registers.getRegPC(), new RegistersBase(opened.cpu.getOoz80().getState()).getRegPC());
    for (int address = 0x4000; address < 0x10000; address++)
      assertEquals(kept.memory.peek(address), opened.memory.peek(address), "at " + address);
  }
}
