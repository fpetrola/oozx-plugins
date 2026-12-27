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

import java.util.List;
import java.util.function.IntUnaryOperator;

import static com.fpetrola.z80.analysis.MovedByKeysTest.Q;
import static com.fpetrola.z80.analysis.MovedByKeysTest.only;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Two ways of reading the keys: the same half row once for each key with one IN in a loop, and INI and its kin, straight into memory. */
class KeysReadInALoopOrByABlockTest {
  /** 6: bit 4 of EFFE. */
  private static final long SIX = 1L << 24;

  /** Each time round looks at one key, the 6 the first; what was found is kept in D. In 9000 the 6 of this frame, in 9001 that of the last. */
  private static final int[] LOOP = {
      0x01, 0xFE, 0xEF,       // 8000 LD BC,EFFE
      0x16, 0x00,             // 8003 LD D,0
      0x1E, 0x10,             // 8005 LD E,10
      0xED, 0x78,             // 8007 IN A,(C)
      0x2F,                   // 8009 CPL
      0xA3,                   // 800A AND E
      0xB2,                   // 800B OR D
      0x57,                   // 800C LD D,A
      0xCB, 0x3B,             // 800D SRL E
      0x20, 0xF6,             // 800F JR NZ,8007
      0x7D,                   // 8011 LD A,L        what the last frame found
      0xE6, 0x10,             // 8012 AND 10
      0x28, 0x04,             // 8014 JR Z,801A
      0x21, 0x01, 0x90,       // 8016 LD HL,9001
      0x34,                   // 8019 INC (HL)
      0x7A,                   // 801A LD A,D
      0xE6, 0x10,             // 801B AND 10
      0x28, 0x04,             // 801D JR Z,8023
      0x21, 0x00, 0x90,       // 801F LD HL,9000
      0x34,                   // 8022 INC (HL)
      0x6A,                   // 8023 LD L,D
      0x76};                  // 8024 HALT

  private static List<KeyWrite> writes(boolean byLaps, int[] program, IntUnaryOperator... frames) {
    TinyZ80 mapping = new TinyZ80(program), following = new TinyZ80(program);
    CodeMap map = new CodeMap(mapping.state);
    mapping.listen(map);
    for (IntUnaryOperator keys : frames)
      mapping.keys(keys).run();
    KeyFlowByLaps flow = new KeyFlowByLaps(following.state, map, () -> following.frame, byLaps);
    following.listen(flow);
    for (IntUnaryOperator keys : frames)
      following.keys(keys).run();
    return flow.writes();
  }

  private static List<Integer> framesOf(int address, long key, List<KeyWrite> writes) {
    return writes.stream().filter(write -> write.address() == address && (write.keys() & key) != 0).map(KeyWrite::frame).distinct().toList();
  }

  private static final IntUnaryOperator DOWN = only(0xEFFE, 4), UP = only(0xEFFE, -1);

  @Test
  void theOtherTimesRoundTheLoopDoNotLoseWhatOneFound() {
    assertEquals(List.of(1, 2, 3), framesOf(0x9000, SIX, writes(true, LOOP, UP, DOWN, DOWN, DOWN, UP)));
  }

  @Test
  void theNextFrameIsAnotherLapAllTheSame() {
    assertEquals(List.of(), framesOf(0x9001, SIX, writes(true, LOOP, UP, DOWN, UP, DOWN, UP)));
  }

  @Test
  void theFirstSearchFollowsAsBefore() {
    assertEquals(List.of(), framesOf(0x9000, SIX, writes(false, LOOP, UP, DOWN, DOWN, DOWN, UP)));
  }

  /** Into 9300, and from there the X. */
  private static int[] block(int port, int opcode) {
    return new int[]{
        0x01, port & 0xff, port >> 8, // 8000 LD BC,port
        0x21, 0x00, 0x93,       // 8003 LD HL,9300
        0xED, opcode,           // 8006 INI, IND, INIR or INDR
        0x3A, 0x00, 0x93,       // 8008 LD A,(9300)
        0x2F,                   // 800B CPL
        0xE6, 0x01,             // 800C AND 1         Q
        0x28, 0x04,             // 800E JR Z,8014
        0x21, 0x00, 0x90,       // 8010 LD HL,9000
        0x34,                   // 8013 INC (HL)
        0x76};                  // 8014 HALT
  }

  @Test
  void aBlockReadLeavesTheKeysInTheMemoryItWrites() {
    // INIR counts B down: any port with A10 low reads the half row of Q, as in the machine
    IntUnaryOperator down = port -> (port & 0x401) == 0 ? 0xfe : 0xff, up = port -> 0xff;
    for (int opcode : new int[]{0xA2, 0xAA, 0xB2, 0xBA})
      for (boolean byLaps : new boolean[]{false, true}) {
        List<KeyWrite> writes = writes(byLaps, block(0xFBFE, opcode), up, down, down, up);
        assertEquals(List.of(1, 2), framesOf(0x9000, Q, writes), String.format("ED %02X", opcode));
        assertTrue(framesOf(0x9300, Q, writes).contains(1), String.format("ED %02X", opcode));
      }
  }

  @Test
  void aBlockReadOfAnotherPortReadsNoKeys() {
    int[] value = {0};
    assertEquals(List.of(), writes(false, block(0xFB7F, 0xA2), port -> 0xfe, port -> 0xff, port -> 0xfe));
  }
}
