/*
 *
 *  * Copyright (c) 2023-2026 Fernando Damian Petrola
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *
 *  *      http://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */
package com.fpetrola.z80.analysis;

import com.fpetrola.oozx.rzx.RecordingStart;
import com.fpetrola.z80.ide.rzx.InputRecordingBlock;
import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.method.DrawnAt;
import com.fpetrola.z80.method.Timeline;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A whole game with a table of two records of four bytes, label and column first, that change rows every twenty laps: the player's is the one labelled 0. */
class APlayerWhoseRecordChangesRowsTest {
  private static final int TABLE = 0x9000, FRAMES = 3000, FETCHES = 1100;
  private static final RecordCells.Labelled PLAYER = new RecordCells.Labelled(TABLE, 4, 2, 0, 0);

  private static final int[] GAME = {
      0xDB, 0x1F,                     // 8000 IN A,(1F)         right 1, left 2
      0x57,                           // 8002 LD D,A
      0x21, 0x00, 0x90,               // 8003 LD HL,9000        the record labelled 0
      0x7E,                           // 8006 LD A,(HL)
      0xB7,                           // 8007 OR A
      0x28, 0x03,                     // 8008 JR Z 800D
      0x21, 0x04, 0x90,               // 800A LD HL,9004
      0x23,                           // 800D INC HL
      0x7E,                           // 800E LD A,(HL)
      0x4F,                           // 800F LD C,A
      0xCB, 0x42,                     // 8010 BIT 0,D
      0x28, 0x06,                     // 8012 JR Z 801A
      0xFE, 0x1E,                     // 8014 CP 30
      0x28, 0x02,                     // 8016 JR Z 801A
      0x3C,                           // 8018 INC A
      0x00,                           // 8019 NOP
      0xCB, 0x4A,                     // 801A BIT 1,D
      0x28, 0x04,                     // 801C JR Z 8022
      0xB7,                           // 801E OR A
      0x28, 0x01,                     // 801F JR Z 8022
      0x3D,                           // 8021 DEC A
      0x77,                           // 8022 LD (HL),A
      0x5F,                           // 8023 LD E,A
      0x3A, 0x12, 0x90,               // 8024 LD A,(9012)       where it was
      0x4F,                           // 8027 LD C,A
      0x7B,                           // 8028 LD A,E
      0x32, 0x12, 0x90,               // 8029 LD (9012),A
      0x26, 0x48,                     // 802C LD H,48
      0x69,                           // 802E LD L,C
      0x06, 0x08,                     // 802F LD B,8
      0xAF,                           // 8031 XOR A
      0x77,                           // 8032 LD (HL),A
      0x24,                           // 8033 INC H
      0x10, 0xFC,                     // 8034 DJNZ 8032
      0x26, 0x48,                     // 8036 LD H,48
      0x6B,                           // 8038 LD L,E
      0x11, 0x20, 0x90,               // 8039 LD DE,9020        its drawing
      0x06, 0x08,                     // 803C LD B,8
      0x1A, 0x77, 0x24, 0x13,         // 803E LD A,(DE); LD (HL),A; INC H; INC DE
      0x10, 0xFA,                     // 8042 DJNZ 803E
      0x21, 0x10, 0x90,               // 8044 LD HL,9010
      0x35,                           // 8047 DEC (HL)
      0x20, 0x17,                     // 8048 JR NZ 8061
      0x36, 0x14,                     // 804A LD (HL),20
      0x21, 0x00, 0x90,               // 804C LD HL,9000        the records change rows
      0x11, 0x04, 0x90,               // 804F LD DE,9004
      0x06, 0x04,                     // 8052 LD B,4
      0x1A, 0x4E, 0x77,               // 8054 LD A,(DE); LD C,(HL); LD (HL),A
      0x79, 0x12, 0x23, 0x13,         // 8057 LD A,C; LD (DE),A; INC HL; INC DE
      0x10, 0xF7,                     // 805B DJNZ 8054
      0x00, 0x00, 0x00, 0x00,         // 805D
      0x0E, 0x0C,                     // 8061 LD C,12           three frames a step
      0x10, 0xFE,                     // 8063 DJNZ -2
      0x0D,                           // 8065 DEC C
      0x20, 0xFB,                     // 8066 JR NZ 8063
      0xC3, 0x00, 0x80,               // 8068 JP loop
  };
  private static final int[] DRAWING = {0x3C, 0x7E, 0xDB, 0xF1, 0x7E, 0x24, 0x66, 0xC3};

  private static RecordingStart start(Path folder) throws IOException {
    byte[] sna = new byte[27 + 0xC000];
    sna[24] = (byte) 0xFF;
    sna[25] = 1;
    put(sna, 0xFF00, 0x00, 0x80);
    put(sna, 0x8000, GAME);
    put(sna, 0x9020, DRAWING);
    put(sna, 0x9010, 20);
    put(sna, TABLE, 0, 15, 0, 0, 1, 25, 0, 0);
    return RecordingStart.ofSnapshot(Files.write(folder.resolve("game.sna"), sna));
  }

  private static void put(byte[] sna, int address, int... bytes) {
    for (int i = 0; i < bytes.length; i++)
      sna[27 + address - 0x4000 + i] = (byte) bytes[i];
  }

  private static RzxFile played() {
    InputRecordingBlock input = new InputRecordingBlock();
    for (int f = 0; f < FRAMES; f++) {
      InputRecordingBlock.Frame frame = new InputRecordingBlock.Frame();
      frame.fetchCounter = FETCHES;
      byte keys = (byte) new int[]{1, 2, 0, 2, 1}[f / 40 % 5];
      frame.returnValues = new byte[]{keys, keys};
      input.frames.add(frame);
    }
    return new RzxFile(null, null, null, input);
  }

  @Test
  void itsColumnIsOneWhereverTheRecordIs(@TempDir Path folder) throws IOException {
    RecordCells records = new RecordCells();
    int column = records.cellOf(PLAYER, 1);
    CellTrials.Pass pass = CellTrials.of(played(), start(folder), FRAMES, new int[]{column, TABLE + 1}, new int[0], 8, records, () -> true, doing -> {
    });
    CellTrials.Tried its = pass.cells().get(0), row = pass.cells().get(1);
    assertEquals(CellTrials.Role.X, its.role(), pass.cells().toString());
    assertTrue(PlayerChoice.passesAsX(its), its.toString());
    assertEquals(8, its.perUnit());
    assertEquals(new DrawnAt(8, 0, 8), pass.drawn().get(column));
    assertTrue(row.role() != CellTrials.Role.X || row.purity() < its.purity(), "the cell alone is the player's half of the time: " + pass.cells());
  }

  @Test
  void theNumberOfAByteStaysAsTheTableIsKnownBetter() {
    RecordCells records = new RecordCells();
    int column = records.cellOf(PLAYER, 1);
    assertTrue(RecordCells.isOne(column));
    assertFalse(RecordCells.isOne(TABLE + 1));
    assertEquals(column + 1, records.cellOf(PLAYER, 2));
    assertNotEquals(column, records.cellOf(new RecordCells.Labelled(TABLE, 4, 2, 0, 1), 1), "another record of the same table");
    assertEquals("9000+1", records.name(column));
    // it begins two bytes before, a row up, and is labelled by another byte
    RecordCells.Labelled better = new RecordCells.Labelled(TABLE - 6, 4, 6, 1, 7);
    records.knownBetter(PLAYER, better);
    assertEquals(column, records.cellOf(better, 3));
    assertEquals(column + 1, records.cellOf(better, 0));
    assertEquals("8FFA+3", records.name(column));
    assertEquals(TABLE + 5, records.address(column, address -> address == TABLE + 3 ? 7 : 0));
    assertEquals("9001", records.name(TABLE + 1));
  }

  @Test
  void itIsWhereItsLabelIs() {
    RecordCells records = new RecordCells();
    int column = records.cellOf(PLAYER, 1);
    int[] memory = new int[0x10000];
    memory[TABLE] = 1;
    assertEquals(TABLE + 5, records.address(column, address -> memory[address]));
    assertEquals(TABLE + 6, records.address(column + 1, address -> memory[address]));
    memory[TABLE + 4] = 1;
    assertEquals(-1, records.address(column, address -> memory[address]), "in no row");
    assertEquals(TABLE + 1, records.address(TABLE + 1, address -> memory[address]), "a cell of the memory is where it is");
    assertArrayEquals(new int[]{TABLE + 1, TABLE + 5}, records.addresses(column));
    assertTrue(records.holds(column + 2));
    assertFalse(records.holds(column - 1), "the label is not to be changed");
    assertFalse(records.holds(column + 3), "of the next record");
  }

  @Test
  void aTimelineHoldsWhatWasWorkedOutOfIt() {
    int[] memory = new int[0x10000];
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 4; tick++) {
      memory[0x5000] = memory[0x9000] = 10 + tick;
      builder.sample(0, tick, address -> memory[address]);
    }
    Timeline played = builder.build(), held = played.holding(0x8000, new int[][]{{7, 7, 9, 8}, {1, 2, 2, 2}});
    assertArrayEquals(new int[]{7, 7, 9, 8}, held.trail(0x8000));
    assertArrayEquals(new int[]{1, 2, 2, 2}, held.trail(0x8001));
    assertArrayEquals(played.trail(0x5000), held.trail(0x5000));
    assertArrayEquals(played.trail(0x9000), held.trail(0x9000));
    assertEquals(List.of(0x5000, 0x8000, 0x9000), IntStream.range(held.firstChange(2), held.firstChange(3)).mapToObj(held::address).toList());
  }
}
