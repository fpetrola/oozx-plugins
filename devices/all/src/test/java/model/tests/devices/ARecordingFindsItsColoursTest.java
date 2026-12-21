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
import com.fpetrola.z80.cpu.Core;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.CRC32;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A recording's starting state is written out to a file of its own before it is loaded, so the
 * colours of the game are not beside THAT file: they are beside the recording, or wherever the
 * person says they are.
 */
class ARecordingFindsItsColoursTest {
  private static final String SPEC256 = "Spec256";

  @TempDir
  Path where;

  private File recordingIn(Path folder, String name) throws Exception {
    return recordingIn(folder, name, "jsw-full");
  }

  private File recordingIn(Path folder, String name, String which) throws Exception {
    Path copy = folder.resolve(name + ".rzx");
    Files.copy(model.harness.TestFiles.testFile("/rzx/" + which + ".rzx").toPath(), copy);
    return copy.toFile();
  }

  private static String colours(Path file) throws IOException {
    Files.write(file, new byte[Planes.LENGTH]);
    return file.toString();
  }

  private static Spec256Peripheral spec256(RzxSession session) {
    return (Spec256Peripheral) session.getSpeccy().peripheralRegistry.find(Spec256Peripheral.class);
  }

  private static long ramOf(Speccy speccy) {
    CRC32 crc = new CRC32();
    for (int bank = 0; bank < 8; bank++) {
      for (int address = 0; address < 0x4000; address++) {
        crc.update(speccy.banks.ram(bank).read(address));
      }
    }
    return crc.getValue();
  }

  private static void play(RzxSession session, int frames) {
    for (int i = 0; i < frames; i++) {
      assertTrue(session.playFrame(), "frame " + i + " should have played");
    }
  }

  @Test
  void coloursBesideTheRecordingPutItOnTheNine() throws Exception {
    File recording = recordingIn(where, "juego");
    colours(where.resolve("juego.gfx"));

    RzxSession session = RzxSession.open(recording).quiet();
    session.playFrame();

    assertEquals(SPEC256, session.getSpeccy().processors.current());
    assertNotNull(spec256(session).playing());

    session.rewind();
    session.playFrame();
    assertEquals(SPEC256, session.getSpeccy().processors.current(), "a rewind looks beside the recording again");
  }

  @Test
  void coloursChosenElsewhereAreKeptAndTheRecordingStillPlaysTrue() throws Exception {
    File recording = recordingIn(where, "juego");
    Path elsewhere = Files.createDirectories(where.resolve("otra"));
    String chosen = colours(elsewhere.resolve("colores.gfx"));

    RzxSession plain = RzxSession.open(recording).quiet();
    play(plain, 40);

    RzxSession coloured = RzxSession.open(recording).quiet();
    play(coloured, 5);
    coloured.besideOf(chosen);
    assertEquals(0, coloured.getPlayback().getFrameIndex(), "choosing colours starts the recording over");
    play(coloured, 40);

    assertEquals(SPEC256, coloured.getSpeccy().processors.current(), chosen + " should be playing");
    assertEquals(plain.getPlayback().getFrameIndex(), coloured.getPlayback().getFrameIndex());
    assertEquals(ramOf(plain.getSpeccy()), ramOf(coloured.getSpeccy()), "the same frames make the same machine");
  }

  /**
   * Changing processor half way through a recording must not send the recording back to its
   * first frame while the machine stays where it is.
   */
  @Test
  void aChangeOfProcessorMidRecordingDoesNotGoBackInTheRecording() throws Exception {
    changingProcessorHalfWay(recordingIn(where, "juego"), 20);
  }

  /**
   * Jet Set Willy runs with interrupts off from beginning to end, so it cannot tell whether the
   * frame's interrupt reaches the processor running now. Rick Dangerous takes one every frame.
   */
  @Test
  void aChangeOfProcessorMidRecordingInterruptsTheProcessorRunningNow() throws Exception {
    changingProcessorHalfWay(recordingIn(where, "rick", "rick1"), 300);
  }

  private void changingProcessorHalfWay(File recording, int half) {
    RzxSession plain = RzxSession.open(recording).quiet();
    play(plain, 2 * half);

    RzxSession changed = RzxSession.open(recording).quiet();
    play(changed, half);
    String other = changed.getSpeccy().processors.all().stream().map(Core::name)
        .filter(name -> !name.equals(changed.getSpeccy().processors.current()) && !name.equals(SPEC256))
        .findFirst().orElseThrow();
    changed.getSpeccy().processors.use(other);
    play(changed, half);

    assertEquals(plain.getPlayback().getFrameIndex(), changed.getPlayback().getFrameIndex());
    assertEquals(plain.getPlayback().getPlayerFrameIndex(), changed.getPlayback().getPlayerFrameIndex());
    assertEquals(ramOf(plain.getSpeccy()), ramOf(changed.getSpeccy()), "the same frames make the same machine");
    assertEquals(plain.getSpeccy().cpu.getOoz80().getState().getPc().read(), changed.getSpeccy().cpu.getOoz80().getState().getPc().read());
  }

  @Test
  void aSnapshotChosenElsewhereBringsTheColoursBesideIt() throws Exception {
    File recording = recordingIn(where, "juego");
    Path elsewhere = Files.createDirectories(where.resolve("otra"));
    colours(elsewhere.resolve("colores.gfx"));
    Path sna = Files.write(elsewhere.resolve("colores.sna"), new byte[27 + 0xc000]);

    RzxSession session = RzxSession.open(recording).quiet();
    assertTrue(session.besideOf(sna.toString()), "it says the colours were found");
    session.playFrame();
    assertEquals(SPEC256, session.getSpeccy().processors.current());

    session.rewind();
    session.playFrame();
    assertEquals(SPEC256, session.getSpeccy().processors.current(), "a later rewind remembers where they were chosen");
  }

  @Test
  void aPlaceWithNoColoursSaysSo() throws Exception {
    File recording = recordingIn(where, "juego");
    Path elsewhere = Files.createDirectories(where.resolve("otra"));

    RzxSession session = RzxSession.open(recording).quiet();
    assertFalse(session.besideOf(elsewhere.resolve("nada.gfx").toString()));
  }
}
