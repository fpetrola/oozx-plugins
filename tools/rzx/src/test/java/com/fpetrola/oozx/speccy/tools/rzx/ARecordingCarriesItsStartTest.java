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

package com.fpetrola.oozx.speccy.tools.rzx;

import com.fpetrola.oozx.games.GameData;
import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.z80.ide.rzx.RzxWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

/** Through the shelf of this machine, so that what takes the start out of a recording has to be found as a plugin. */
class ARecordingCarriesItsStartTest {
  private static final byte[] SNAPSHOT = "the start of exolon".getBytes(StandardCharsets.US_ASCII);

  @TempDir
  Path dir;

  @Test
  void the_snapshot_inside_is_the_file_handed_over_and_the_recording_stays_as_data() throws IOException {
    Path recording = withItsSnapshotInside("exolon.rzx");
    TheGame game = Shelf.create().of(recording.toString());

    assertArrayEquals(SNAPSHOT, handed(game));
    List<GameData> recordings = game.dataOf("rzx");
    assertEquals(List.of("exolon.rzx"), recordings.stream().map(GameData::name).toList());
    assertArrayEquals(Files.readAllBytes(recording), recordings.getFirst().content());
  }

  @Test
  void a_recording_is_the_same_game_as_its_loose_snapshot() throws IOException {
    TheGame recording = Shelf.create().of(withItsSnapshotInside("exolon.rzx").toString());
    TheGame loose = Shelf.create().of(Files.write(dir.resolve("loose.z80"), SNAPSHOT).toString());

    assertTrue(recording.isTheSameAs(loose));
    assertTrue(loose.isTheSameAs(recording));
  }

  @Test
  void a_snapshot_left_beside_it_is_the_file_handed_over() throws IOException {
    Path beside = Files.write(dir.resolve("EXOLON.Z80"), SNAPSHOT);
    TheGame game = Shelf.create().of(withItsSnapshotOutside("exolon.rzx", "C:\\games\\exolon.z80").toString());

    assertEquals(beside, game.fileHandedTo(path -> path));
  }

  @Test
  void a_recording_inside_a_zip_gives_its_snapshot() throws IOException {
    Path recording = withItsSnapshotInside("exolon.rzx");
    TheGame game = Shelf.create().of(zipped(recording).toString());

    assertArrayEquals(SNAPSHOT, handed(game));
    assertArrayEquals(Files.readAllBytes(recording), game.dataOf("rzx").getFirst().content());
  }

  @Test
  void a_recording_with_no_snapshot_anywhere_is_its_own_file() throws IOException {
    isItsOwnFile(Files.write(dir.resolve("headerOnly.rzx"), header().array()));
    isItsOwnFile(withItsSnapshotOutside("lost.rzx", "C:\\games\\lost.z80"));
  }

  @Test
  void a_damaged_recording_is_its_own_file() throws IOException {
    isItsOwnFile(Files.writeString(dir.resolve("garbage.rzx"), "not a recording at all"));
    isItsOwnFile(Files.write(dir.resolve("cut.rzx"), header(3).put((byte) 0x30).put((byte) 100).array()));
    isItsOwnFile(Files.write(dir.resolve("negative.rzx"), header(22).put((byte) 0x10).putInt(-5).array()));
  }

  @Test
  void a_file_not_named_as_a_recording_is_not_read_as_one() throws IOException {
    Path other = Files.copy(withItsSnapshotInside("exolon.rzx"), dir.resolve("exolon.sna"));

    isItsOwnFile(other);
  }

  @Test
  void the_player_is_offered_the_recording_and_not_its_start_loose_or_zipped() throws IOException {
    Path recording = withItsSnapshotInside("exolon.rzx");

    for (Path chosen : List.of(recording, zipped(recording))) {
      Path taken = Shelf.create().of(chosen.toString()).offeredTo(
          step -> Optional.of(step).filter(one -> new RzxEquipment().opens(one.toFile()))).orElseThrow();
      assertArrayEquals(Files.readAllBytes(recording), Files.readAllBytes(taken), chosen.toString());
    }
  }

  @Test
  void opening_it_again_hands_the_same_file_and_leaves_no_other() throws IOException {
    Path recording = withItsSnapshotInside("exolon.rzx");

    for (Path chosen : List.of(recording, zipped(recording))) {
      Path first = Shelf.create().of(chosen.toString()).fileHandedTo(path -> path);
      assertEquals(first, Shelf.create().of(chosen.toString()).fileHandedTo(path -> path));
      try (Stream<Path> beside = Files.list(first.getParent())) {
        assertEquals(List.of(first), beside.toList());
      }
    }
  }

  @Test
  void a_damaged_start_left_from_before_is_taken_out_again() throws IOException {
    Path recording = withItsSnapshotInside("exolon.rzx");
    Files.write(Shelf.create().of(recording.toString()).<Path>fileHandedTo(path -> path), new byte[]{1});

    assertArrayEquals(SNAPSHOT, handed(Shelf.create().of(recording.toString())));
  }

  @Test
  void each_user_of_the_machine_has_a_folder_of_their_own_for_the_starts() throws IOException {
    String me = System.getProperty("user.name");
    System.setProperty("user.name", "somebody-else");
    try {
      Path start = Shelf.create().of(withItsSnapshotInside("exolon.rzx").toString()).fileHandedTo(path -> path);

      assertTrue(start.getParent().getParent().getFileName().toString().endsWith("-somebody-else"), start.toString());
    } finally {
      System.setProperty("user.name", me);
    }
  }

  private Path zipped(Path recording) throws IOException {
    Path zip = dir.resolve("exolon.zip");
    try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zip))) {
      out.putNextEntry(new ZipEntry("exolon.rzx"));
      Files.copy(recording, out);
    }
    return zip;
  }

  private void isItsOwnFile(Path file) {
    assertEquals(file, Shelf.create().of(file.toString()).fileHandedTo(path -> path));
  }

  private static byte[] handed(TheGame game) {
    return game.fileHandedTo(path -> {
      try {
        return Files.readAllBytes(path);
      } catch (IOException unreadable) {
        throw new UncheckedIOException(unreadable);
      }
    });
  }

  private Path withItsSnapshotInside(String name) throws IOException {
    Path recording = dir.resolve(name);
    RzxWriter.write(SNAPSHOT, "z80", List.of(), recording);
    return recording;
  }

  private Path withItsSnapshotOutside(String name, String recordedPath) throws IOException {
    byte[] path = recordedPath.getBytes(StandardCharsets.US_ASCII);
    int length = 17 + 4 + path.length + 1;
    ByteBuffer out = header(length).put((byte) 0x30).putInt(length).putInt(1)
        .put("z80\0".getBytes(StandardCharsets.US_ASCII)).putInt(0).putInt(0).put(path);
    return Files.write(dir.resolve(name), out.array());
  }

  private static ByteBuffer header() {
    return header(0);
  }

  private static ByteBuffer header(int blocks) {
    return ByteBuffer.allocate(10 + blocks).order(ByteOrder.LITTLE_ENDIAN)
        .put("RZX!".getBytes(StandardCharsets.US_ASCII)).put((byte) 0).put((byte) 13).putInt(0);
  }
}
