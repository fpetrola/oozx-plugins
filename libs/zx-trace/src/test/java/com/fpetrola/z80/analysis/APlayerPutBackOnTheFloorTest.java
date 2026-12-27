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
import com.fpetrola.z80.method.techniques.PlaceInAMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A whole game of a screen: a place in a map of 30 columns, kept in a word -9002-, that walks on two floors and climbs a ladder.
 * Taken to another row while it walks the game puts it back on the floor, as Saboteur does: only where the game itself goes from
 * a row to another it stays.
 */
class APlayerPutBackOnTheFloorTest {
  private static final int PLACE = 0x9002, COLUMN = 0x9001, ROW = 0x9000, FRAMES = 3000, FETCHES = 1100;

  private static final int[] GAME = {
      0xDB, 0x1F,                     // 8000 IN A,(1F)
      0x32, 0x10, 0x90,               // 8002 LD (9010),A      right 1, left 2, down 4, up 8
      0x2A, 0x02, 0x90,               // 8005 LD HL,(9002)
      0x06, 0x00,                     // 8008 LD B,0
      0x11, 0x1E, 0x00,               // 800A LD DE,30
      0xB7,                           // 800D OR A
      0xED, 0x52,                     // 800E SBC HL,DE
      0x38, 0x03,                     // 8010 JR C 8015
      0x04,                           // 8012 INC B
      0x18, 0xF8,                     // 8013 JR 800D
      0x19,                           // 8015 ADD HL,DE         L the column, B the row
      0x4D,                           // 8016 LD C,L
      0x3A, 0x10, 0x90,               // 8017 LD A,(9010)
      0x57,                           // 801A LD D,A
      0x79,                           // 801B LD A,C
      0xFE, 0x0A,                     // 801C CP 10             the ladder
      0x20, 0x17,                     // 801E JR NZ 8037
      0xCB, 0x5A,                     // 8020 BIT 3,D
      0x28, 0x07,                     // 8022 JR Z 802B
      0x78,                           // 8024 LD A,B
      0xB7,                           // 8025 OR A
      0x28, 0x2D,                     // 8026 JR Z 8055
      0x05,                           // 8028 DEC B
      0x18, 0x2A,                     // 8029 JR 8055
      0xCB, 0x52,                     // 802B BIT 2,D
      0x28, 0x11,                     // 802D JR Z 8040
      0x78,                           // 802F LD A,B
      0xFE, 0x10,                     // 8030 CP 16
      0x28, 0x21,                     // 8032 JR Z 8055
      0x04,                           // 8034 INC B
      0x18, 0x1E,                     // 8035 JR 8055
      0x78,                           // 8037 LD A,B            off the ladder, to a floor
      0xFE, 0x08,                     // 8038 CP 8
      0x06, 0x04,                     // 803A LD B,4
      0x38, 0x02,                     // 803C JR C 8040
      0x06, 0x0C,                     // 803E LD B,12
      0xCB, 0x42,                     // 8040 BIT 0,D
      0x28, 0x08,                     // 8042 JR Z 804C
      0x79,                           // 8044 LD A,C
      0xFE, 0x1D,                     // 8045 CP 29
      0x28, 0x0C,                     // 8047 JR Z 8055
      0x0C,                           // 8049 INC C
      0x18, 0x09,                     // 804A JR 8055
      0xCB, 0x4A,                     // 804C BIT 1,D
      0x28, 0x05,                     // 804E JR Z 8055
      0x79,                           // 8050 LD A,C
      0xB7,                           // 8051 OR A
      0x28, 0x01,                     // 8052 JR Z 8055
      0x0D,                           // 8054 DEC C
      0x78,                           // 8055 LD A,B
      0x32, 0x00, 0x90,               // 8056 LD (9000),A       the row
      0x79,                           // 8059 LD A,C
      0x32, 0x01, 0x90,               // 805A LD (9001),A       the column
      0x26, 0x00,                     // 805D LD H,0
      0x69,                           // 805F LD L,C
      0x11, 0x1E, 0x00,               // 8060 LD DE,30
      0x78,                           // 8063 LD A,B
      0xB7,                           // 8064 OR A
      0x28, 0x04,                     // 8065 JR Z 806B
      0x19,                           // 8067 ADD HL,DE
      0x3D,                           // 8068 DEC A
      0x18, 0xF9,                     // 8069 JR 8064
      0x22, 0x02, 0x90,               // 806B LD (9002),HL      the place
      0x78,                           // 806E LD A,B            its address on the screen
      0xE6, 0x18,                     // 806F AND 18
      0xF6, 0x40,                     // 8071 OR 40
      0x67,                           // 8073 LD H,A
      0x78,                           // 8074 LD A,B
      0xE6, 0x07,                     // 8075 AND 7
      0x0F, 0x0F, 0x0F,               // 8077 RRCA x3
      0xB1,                           // 807A OR C
      0x6F,                           // 807B LD L,A
      0xE5,                           // 807C PUSH HL
      0x2A, 0x12, 0x90,               // 807D LD HL,(9012)      where it was
      0x06, 0x08,                     // 8080 LD B,8
      0xAF,                           // 8082 XOR A
      0x77,                           // 8083 LD (HL),A
      0x24,                           // 8084 INC H
      0x10, 0xFC,                     // 8085 DJNZ 8083
      0xE1,                           // 8087 POP HL
      0x22, 0x12, 0x90,               // 8088 LD (9012),HL
      0x11, 0x20, 0x90,               // 808B LD DE,9020        its drawing
      0x06, 0x08,                     // 808E LD B,8
      0x1A,                           // 8090 LD A,(DE)
      0x77,                           // 8091 LD (HL),A
      0x24,                           // 8092 INC H
      0x13,                           // 8093 INC DE
      0x10, 0xFA,                     // 8094 DJNZ 8090
      0x0E, 0x0C,                     // 8096 LD C,12           three frames a step
      0x10, 0xFE,                     // 8098 DJNZ -2
      0x0D,                           // 809A DEC C
      0x20, 0xFB,                     // 809B JR NZ 8098
      0xC3, 0x00, 0x80,               // 809D JP loop
  };
  private static final int[] DRAWING = {0x3C, 0x7E, 0xDB, 0xF1, 0x7E, 0x24, 0x66, 0xC3};
  /** right and up, right and down, right; and the same to the left: whatever the time it takes, it climbs once it gets to the ladder. */
  private static final int[] KEYS = {9, 5, 1, 10, 6, 2};

  /** A snapshot of 48K: the registers, and the memory from 4000; it begins where the stack says. */
  private static RecordingStart start(Path folder, int place) throws IOException {
    byte[] sna = new byte[27 + 0xC000];
    sna[23] = 0;
    sna[24] = (byte) 0xFF;
    sna[25] = 1;
    put(sna, 0xFF00, 0x00, 0x80);
    put(sna, 0x8000, GAME);
    for (int i = 0; i < GAME.length - 2; i++)
      if ((GAME[i] == 0x2A || GAME[i] == 0x22) && GAME[i + 1] == (PLACE & 0xff) && GAME[i + 2] == PLACE >> 8)
        put(sna, 0x8001 + i, place & 0xff, place >> 8);
    put(sna, 0x9020, DRAWING);
    put(sna, 0x9012, 0x00, 0x50);
    put(sna, place, 30 * 4 + 5, 0);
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
      byte keys = (byte) KEYS[f / 120 % KEYS.length];
      frame.returnValues = new byte[]{keys, keys};
      input.frames.add(frame);
    }
    return new RzxFile(null, null, null, input);
  }

  @Test
  void itsRowIsSeenWhereTheGameItselfGoesFromOneToAnother(@TempDir Path folder) throws IOException {
    CellTrials.Pass pass = CellTrials.of(played(), start(folder, PLACE), FRAMES, new int[]{PLACE}, new int[]{ROW, COLUMN}, 8, () -> true, doing -> {
    });
    assertEquals(Map.of(PLACE, new CellTrials.Grid(30, 8, new CellTrials.Parts(COLUMN, ROW))), pass.grids(), pass.cells().toString());
    PlayerChoice.Said said = PlayerChoice.said(pass, Set.of());
    assertEquals("9001/9000", String.format("%04X/%04X", said.x(), said.y()));
    assertEquals(new DrawnAt(8, 0, 8), pass.drawn().get(COLUMN), "where it is drawn is known by them too");
    assertEquals(new DrawnAt(8, 0, 8), pass.drawn().get(ROW));
  }

  /** With no cells for its column and its row, the place itself is read as where the player is drawn. */
  @Test
  void withoutItsColumnAndItsRowThePlaceIsReadWhereItIsDrawn(@TempDir Path folder) throws IOException {
    int alone = 0x9040;
    CellTrials.Pass pass = CellTrials.of(played(), start(folder, alone), FRAMES, new int[]{alone}, new int[0], 8, () -> true, doing -> {
    });
    assertEquals(Map.of(alone, new CellTrials.Grid(30, 8, null)), pass.grids(), pass.cells().toString());
    PlaceInAMap place = PlaceInAMap.of(pass.places().get(alone));
    int held = 30 * 12 + 7;
    assertEquals("[7, 1, 96, 8]", Arrays.toString(place.boxIn(address -> address == alone ? held & 0xff : address == alone + 1 ? held >> 8 : 0)), place.toString());
  }

  @Test
  void aHeightIsSaidByThreeAndTwiceAsManyAsAnother() {
    assertEquals(8, CellTrials.agreed(List.of(0, 8, 8, 0, 8, 0, 0, 0)), "nothing is not against");
    assertEquals(0, CellTrials.agreed(List.of(8, 8, 0)));
    assertEquals(0, CellTrials.agreed(List.of(8, 8, 8, 16, 16)));
    assertEquals(8, CellTrials.agreed(List.of(16, 8, 8, 8)));
    assertEquals(0, CellTrials.agreed(List.of()));
  }
}
