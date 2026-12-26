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

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.function.IntUnaryOperator;

import static com.fpetrola.z80.analysis.MovedByKeysTest.Q;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * SCF and CCF only change the carry, H, N and the copies of two bits: what a key left in Z is still the key's. The comparison of a
 * compiler ends in them before its RET Z -Panic, Barmy Burgers-.
 */
class SetCarryKeepsTheOtherFlagsTest {
  private static final IntUnaryOperator PRESSED = port -> port == 0xFBFE ? 0xFC : 0xFF, UP = port -> 0xFF;
  private static final int NZ = 0x20, NC = 0x30, C = 0x38;

  /** the keys that reach 9000: Q in bit 0 of A, then that code, and that jump over an INC (HL) on 9000. */
  private static long keys(int jump, int... body) {
    int[] start = {0x3E, 0xFB, 0xDB, 0xFE, 0xE6, 0x01}, end = {jump, 0x06, 0x21, 0x00, 0x90, 0x34, 0x00, 0x00, 0x76};
    int[] program = Arrays.copyOf(start, start.length + body.length + end.length);
    System.arraycopy(body, 0, program, start.length, body.length);
    System.arraycopy(end, 0, program, start.length + body.length, end.length);
    IntUnaryOperator[] frames = {UP, PRESSED, UP, PRESSED};
    TinyZ80 mapping = new TinyZ80(program), following = new TinyZ80(program);
    mapping.load(0x9000, 0x10);
    following.load(0x9000, 0x10);
    CodeMap map = new CodeMap(mapping.state);
    mapping.listen(map);
    for (IntUnaryOperator frame : frames)
      mapping.keys(frame).run();
    KeyFlowByLaps flow = new KeyFlowByLaps(following.state, map, () -> following.frame);
    following.listen(flow);
    for (IntUnaryOperator frame : frames)
      following.keys(frame).run();
    return flow.writes().stream().filter(write -> write.address() == 0x9000).mapToLong(write -> write.keys()).reduce(0, (a, b) -> a | b);
  }

  @Test
  void zIsStillTheKeysAfterThem() {
    assertEquals(Q, keys(NZ));
    assertEquals(Q, keys(NZ, 0x37), "SCF");
    assertEquals(Q, keys(NZ, 0x3F), "CCF");
    assertEquals(Q, keys(NZ, 0x37, 0x3F), "SCF and CCF");
  }

  @Test
  void theCarryScfSetsIsNobodysAndTheOneCcfTurnsOverIsStillTheKeys() {
    assertEquals(0, keys(NC, 0x1F, 0x37), "RRA, SCF, JR NC");
    assertEquals(Q, keys(C, 0x1F, 0x3F), "RRA, CCF, JR C");
  }

  /** OR A of a constant leaves Z with no key, and RRA gives the key to the carry alone. */
  @Test
  void ccfDoesNotGiveTheKeyOfTheCarryToZ() {
    assertEquals(0, keys(NZ, 0x47, 0x3E, 0x00, 0xB7, 0x78, 0x1F, 0x3F));
  }
}
