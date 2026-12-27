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

import com.fpetrola.z80.method.Trace.KeyWrite;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.function.IntUnaryOperator;

import static com.fpetrola.z80.analysis.MovedByKeysTest.Q;
import static com.fpetrola.z80.analysis.MovedByKeysTest.only;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What a key left in memory lasts this frame and the next, or, when asked for, this lap of the game and the next: a game that
 * looks at the keys every six frames, with a routine that reads them in every one, moves the player when the frames are over.
 */
class AMarkInMemoryCountedInLapsTest {
  private static final IntUnaryOperator DOWN = only(0xFBFE, 0), UP = only(0xFBFE, -1);

  static final int[] ONE_READER_EVERY_FRAME_AND_THE_GAMES_EVERY_SIXTH = {
      0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
      0xED, 0x78,             // 8003 IN A,(C)      read every frame, for nothing
      0x21, 0x00, 0x94,       // 8005 LD HL,9400    frames left
      0x35,                   // 8008 DEC (HL)
      0x20, 0x26,             // 8009 JR NZ,8031
      0x36, 0x06,             // 800B LD (HL),6
      0xED, 0x78,             // 800D IN A,(C)      the game reads
      0xE6, 0x01,             // 800F AND 1         Q
      0x20, 0x0F,             // 8011 JR NZ,8022
      0x3A, 0x00, 0x95,       // 8013 LD A,(9500)
      0xB7,                   // 8016 OR A
      0x20, 0x10,             // 8017 JR NZ,8029    set already
      0x3C,                   // 8019 INC A
      0x32, 0x00, 0x93,       // 801A LD (9300),A   the state
      0x32, 0x00, 0x95,       // 801D LD (9500),A
      0x18, 0x07,             // 8020 JR 8029
      0xAF,                   // 8022 XOR A         Q up
      0x32, 0x00, 0x93,       // 8023 LD (9300),A
      0x32, 0x00, 0x95,       // 8026 LD (9500),A
      0x3A, 0x00, 0x93,       // 8029 LD A,(9300)
      0x21, 0x00, 0x90,       // 802C LD HL,9000
      0x86,                   // 802F ADD A,(HL)
      0x77,                   // 8030 LD (HL),A     the X
      0x76};                  // 8031 HALT

  private static List<Integer> framesOfQ(boolean byLaps, int[] program, int[][] data, IntUnaryOperator... frames) {
    TinyZ80 mapping = new TinyZ80(program), following = new TinyZ80(program);
    for (int[] block : data)
      for (TinyZ80 each : List.of(mapping, following))
        each.load(block[0], Arrays.copyOfRange(block, 1, block.length));
    CodeMap map = new CodeMap(mapping.state);
    mapping.listen(map);
    for (IntUnaryOperator keys : frames)
      mapping.keys(keys).run();
    KeyFlowByLaps flow = new KeyFlowByLaps(following.state, map, () -> following.frame, byLaps);
    following.listen(flow);
    for (IntUnaryOperator keys : frames)
      following.keys(keys).run();
    return flow.writes().stream().filter(write -> write.address() == 0x9000 && (write.keys() & Q) != 0).map(KeyWrite::frame).distinct().toList();
  }

  private static List<Integer> framesOfTheSlowGame(boolean byLaps) {
    IntUnaryOperator[] keys = new IntUnaryOperator[54];
    for (int f = 0; f < keys.length; f++)
      keys[f] = f >= 3 && f < 40 ? DOWN : UP;
    return framesOfQ(byLaps, ONE_READER_EVERY_FRAME_AND_THE_GAMES_EVERY_SIXTH, new int[][]{{0x9400, 1}}, keys);
  }

  @Test
  void itLastsThisLapAndTheNext() {
    assertEquals(List.of(6, 12), framesOfTheSlowGame(true));
  }

  @Test
  void byFramesItIsGoneBeforeTheGameReadsAgain() {
    assertEquals(List.of(6), framesOfTheSlowGame(false));
  }

  /** Q sets the state once, read through a call from one place; from then on the same routine is called from another. */
  private static int[] readFromTwoPlaces(int second) {
    int[] program = {
        0x3A, 0x00, 0x95,       // 8000 LD A,(9500)
        0xB7,                   // 8003 OR A
        0x20, 0x12,             // 8004 JR NZ,8018    set already
        0xCD, 0x30, 0x80,       // 8006 CALL 8030
        0x20, 0x10,             // 8009 JR NZ,801B
        0x3E, 0x01,             // 800B LD A,1
        0x32, 0x00, 0x93,       // 800D LD (9300),A   the state
        0x32, 0x00, 0x95,       // 8010 LD (9500),A
        0x18, 0x06,             // 8013 JR 801B
        0, 0, 0,                // 8015
        0xCD, second, 0x80,     // 8018 CALL 8030 or 8038
        0x3A, 0x00, 0x93,       // 801B LD A,(9300)
        0x21, 0x00, 0x90,       // 801E LD HL,9000
        0x86,                   // 8021 ADD A,(HL)
        0x77,                   // 8022 LD (HL),A     the X
        0x76,                   // 8023 HALT
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0x01, 0xFE, 0xFB,       // 8030 LD BC,FBFE
        0xED, 0x78,             // 8033 IN A,(C)
        0xE6, 0x01,             // 8035 AND 1         Q
        0xC9,                   // 8037 RET
        0x01, 0xFE, 0xFB,       // 8038 the same, another instruction
        0xED, 0x78,
        0xE6, 0x01,
        0xC9};
    return program;
  }

  @Test
  void theLapGoesOnWhenTheSameInstructionReadsCalledFromAnotherPlace() {
    assertEquals(List.of(1, 2), framesOfQ(true, readFromTwoPlaces(0x30), new int[0][], UP, DOWN, DOWN, DOWN, DOWN, DOWN, DOWN, DOWN));
  }
}
