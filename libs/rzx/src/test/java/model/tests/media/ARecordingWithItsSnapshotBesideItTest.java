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

import com.fpetrola.oozx.rzx.RecordingStart;
import com.fpetrola.oozx.rzx.RzxRecorder;
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.z80.ide.rzx.RzxParser;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A recording may leave its snapshot out and name the file it was in instead, as a path on the
 * recorder's own disk. Only the file's name is of use here, and the file is looked for beside the
 * recording.
 */
class ARecordingWithItsSnapshotBesideItTest {
  private static final int FRAMES = 300;
  private static final File SABOTEUR =
      new File(System.getenv().getOrDefault("HOME", ""), ".oozx/downloads/www.rzxarchive.co.uk/s/saboteur2.zip/saboteur2-1.rzx");

  @TempDir
  Path dir;

  @Test
  @org.junit.jupiter.api.Timeout(value = 10, unit = java.util.concurrent.TimeUnit.MINUTES)
  void the_snapshot_beside_it_plays_the_same_as_one_inside() throws Exception {
    Path inside = recordingWithItsSnapshotInside();
    Path outside = dir.resolve("outside.rzx");
    byte[] snapshot = leaveTheSnapshotOut(inside, outside, "C:\\algo\\carpeta\\Juego.z80");
    Files.write(dir.resolve("JUEGO.Z80"), snapshot);

    RzxSession one = RzxSession.open(inside.toFile()).quiet(), other = RzxSession.open(outside.toFile()).quiet();
    for (int frame = 0; frame < FRAMES; frame++) {
      assertEquals(one.playFrame(), other.playFrame(), "frame " + frame + " played");
      assertArrayEquals(screenOf(one), screenOf(other), "screen at frame " + frame);
    }
    one.release();
    other.release();
  }

  @Test
  @org.junit.jupiter.api.Timeout(value = 10, unit = java.util.concurrent.TimeUnit.MINUTES)
  void a_snapshot_missing_beside_it_is_named() throws Exception {
    Path outside = dir.resolve("outside.rzx");
    leaveTheSnapshotOut(recordingWithItsSnapshotInside(), outside, "C:/otra/parte/perdido.z80");
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> RzxSession.open(outside.toFile()));
    assertTrue(e.getMessage().contains("perdido.z80"), e.getMessage());
    assertFalse(e.getMessage().contains("C:/otra"), "the recorded path is not offered as a place: " + e.getMessage());
  }

  @Test
  @org.junit.jupiter.api.Timeout(value = 10, unit = java.util.concurrent.TimeUnit.MINUTES)
  void the_start_of_a_recording_finds_its_snapshot_beside_it() throws Exception {
    Path inside = recordingWithItsSnapshotInside();
    Path outside = dir.resolve("outside.rzx");
    Files.write(dir.resolve("juego.z80"), leaveTheSnapshotOut(inside, outside, "D:\\x\\juego.z80"));
    RecordingStart fromInside = RecordingStart.of(new RzxParser().parseFile(inside.toString()));
    RecordingStart fromBeside = RecordingStart.of(new RzxParser().parseFile(outside.toString()), outside.toFile());
    assertArrayEquals(fromInside.memory(), fromBeside.memory());
  }

  @Test
  @org.junit.jupiter.api.Timeout(value = 10, unit = java.util.concurrent.TimeUnit.MINUTES)
  void saboteur_2_opens_and_plays() {
    Assumptions.assumeTrue(SABOTEUR.isFile(), "no " + SABOTEUR);
    RzxSession session = RzxSession.open(SABOTEUR).quiet();
    for (int frame = 0; frame < 200; frame++) assertTrue(session.playFrame(), "frame " + frame);
    session.release();
  }

  private Path recordingWithItsSnapshotInside() throws Exception {
    RzxSession played = RzxSession.open(model.harness.TestFiles.testFile("/rzx/jsw-full.rzx")).quiet();
    for (int frame = 0; frame < 200; frame++) played.playFrame();
    RzxRecorder recorder = new RzxRecorder(played.getSpeccy());
    for (int frame = 0; frame < FRAMES + 50; frame++) played.playFrame();
    recorder.stop();
    played.release();
    Path inside = dir.resolve("inside.rzx");
    recorder.writeTo(inside);
    return inside;
  }

  /** Copies a recording with its snapshot block made external, naming the given path; answers the snapshot left out. */
  private static byte[] leaveTheSnapshotOut(Path from, Path to, String recordedPath) throws Exception {
    byte[] all = Files.readAllBytes(from);
    int at = 10;
    while (all[at] != 0x30) at += intAt(all, at + 1);
    int length = intAt(all, at + 1);
    byte[] snapshot = Arrays.copyOfRange(all, at + 17, at + length);
    byte[] name = recordedPath.getBytes(StandardCharsets.US_ASCII);
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    out.write(all, 0, at);
    out.write(0x30);
    writeInt(out, 17 + 4 + name.length + 1);
    writeInt(out, 1);
    out.write(all, at + 9, 4);
    writeInt(out, snapshot.length);
    writeInt(out, 0);
    out.write(name);
    out.write(0);
    out.write(all, at + length, all.length - at - length);
    Files.write(to, out.toByteArray());
    return snapshot;
  }

  private static int intAt(byte[] b, int at) {
    return (b[at] & 0xff) | (b[at + 1] & 0xff) << 8 | (b[at + 2] & 0xff) << 16 | (b[at + 3] & 0xff) << 24;
  }

  private static void writeInt(ByteArrayOutputStream out, int value) {
    for (int i = 0; i < 4; i++) out.write(value >>> (8 * i));
  }

  private static byte[] screenOf(RzxSession session) {
    byte[] screen = new byte[6912];
    for (int offset = 0; offset < screen.length; offset++) screen[offset] = (byte) session.getSpeccy().memory.peek(0x4000 + offset);
    return screen;
  }
}
