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
import com.fpetrola.z80.method.Trace.ScreenReach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.IntUnaryOperator;

import static com.fpetrola.z80.analysis.MovedByKeysTest.Q;
import static com.fpetrola.z80.analysis.MovedByKeysTest.keysAt9000;
import static com.fpetrola.z80.analysis.MovedByKeysTest.only;
import static com.fpetrola.z80.analysis.MovedByKeysTest.then;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * XOR r, AND n, XOR r takes the bits of A where n has a one and those of r where it has a zero: each
 * bit of the result is of one of the two and carries only its keys (the ROM's PIXEL-ADDR at 22AA,
 * Bruce Lee's row merged into L at C302).
 */
class LogicMergeTest {
  static final int[] SPREAD = {0xE6, 0x01, 0x1F, 0x9F};               // AND 1, RRA, SBC A,A: the key in every bit of A
  static final int[] OTHER_KEY = then(new int[]{0x01, 0xFE, 0xFD, 0xED, 0x78}, SPREAD); // LD BC,FDFE, IN A,(C): the key A of the next half row
  static final long K = keysAt9000(then(OTHER_KEY, 0xE6, 0x7F));
  /** Q in every bit of L and K in every bit of A. */
  static final int[] Q_IN_L_K_IN_A = then(then(SPREAD, 0x6F), OTHER_KEY);
  /** K in every bit of B and Q in every bit of A. */
  static final int[] K_IN_B_Q_IN_A = then(then(then(SPREAD, 0x5F), OTHER_KEY), 0x47, 0x7B);

  @Test
  void theTwoKeysAreTwo() {
    assertTrue(K != 0 && (K & Q) == 0, Long.toHexString(K));
    assertEquals(Q | K, keysAt9000(then(Q_IN_L_K_IN_A, 0xAD, 0xE6, 0x7F)));
  }

  @Test
  void aRowMergedOverAColumnLeavesEachBitWithTheKeyOfWhereItCameFrom() {
    assertEquals(K, keysAt9000(then(Q_IN_L_K_IN_A, 0xAD, 0xE6, 0xE0, 0xAD, 0xE6, 0xE0)));     // XOR L, AND E0, XOR L
    assertEquals(Q, keysAt9000(then(Q_IN_L_K_IN_A, 0xAD, 0xE6, 0xE0, 0xAD, 0xE6, 0x1F)));
  }

  @Test
  void theMergeOfTheRomTakesTheMiddleBitsFromTheRegisterAndTheRestFromTheAccumulator() {
    assertEquals(Q, keysAt9000(then(K_IN_B_Q_IN_A, 0xA8, 0xE6, 0xC7, 0xA8, 0xE6, 0xC7)));     // XOR B, AND C7, XOR B
    assertEquals(K, keysAt9000(then(K_IN_B_Q_IN_A, 0xA8, 0xE6, 0xC7, 0xA8, 0xE6, 0x38)));
  }

  @Test
  void aByteOfMemoryMergesAsARegisterDoes() {
    int[] qAt9100 = then(Q_IN_L_K_IN_A, 0x55, 0x21, 0x00, 0x91, 0x72);                        // LD D,L, LD HL,9100, LD (HL),D
    assertEquals(K, keysAt9000(then(qAt9100, 0xAE, 0xE6, 0xE0, 0xAE, 0xE6, 0xE0)));            // XOR (HL), AND E0, XOR (HL)
    assertEquals(Q, keysAt9000(then(qAt9100, 0xAE, 0xE6, 0xE0, 0xAE, 0xE6, 0x1F)));
  }

  @Test
  void anotherRegisterOrAnInstructionInBetweenIsNoMerge() {
    assertEquals(Q | K, keysAt9000(then(Q_IN_L_K_IN_A, 0x26, 0x00, 0xAD, 0xE6, 0xE0, 0xAC, 0xE6, 0xE0)));  // LD H,0, XOR L, AND E0, XOR H
    assertEquals(Q | K, keysAt9000(then(Q_IN_L_K_IN_A, 0xAD, 0x00, 0xE6, 0xE0, 0xAD, 0xE6, 0xE0)));        // XOR L, NOP, AND E0, XOR L
    assertEquals(Q | K, keysAt9000(then(Q_IN_L_K_IN_A, 0xAD, 0xE6, 0xE0, 0x00, 0xAD, 0xE6, 0xE0)));        // XOR L, AND E0, NOP, XOR L
    assertEquals(Q | K, keysAt9000(then(Q_IN_L_K_IN_A, 0xAD, 0xF6, 0xE0, 0xAD, 0xE6, 0x1F)));              // XOR L, OR E0, XOR L
  }

  @Test
  void aColumnCellAndARowCellMergedIntoAnAddressReachEachItsOwnBits() {
    int row = ScreenReachTest.CELL + 1;
    int[] program = ScreenReachTest.program(new int[]{0xED, 0x78, 0xE6, 0x01, 0x20, 0x04, 0x21, 0x01, 0x90, 0x34}, // IN A,(C), AND 1, JR NZ over LD HL,9001, INC (HL): Q moves the row too
        ScreenReachTest.READ_CELL, ScreenReachTest.A_TO_L,                                    // the column with whatever it has above
        new int[]{0x3A, 0x01, 0x90}, ScreenReachTest.TO_ROW,          // LD A,(9001), RRCA x3
        new int[]{0xAD, 0xE6, 0xE0, 0xAD}, ScreenReachTest.A_TO_L,    // XOR L, AND E0, XOR L
        ScreenReachTest.H_BITMAP, ScreenReachTest.STORE_FF);
    int[] crossingTheMask = {ScreenReachTest.CELL, 0x1F, 0x07};      // the column goes 1F, 20, 21 and the row 07, 08, 09: both change on either side of E0
    List<ScreenReach> reaches = MovedByKeysTest.flow(program, new int[][]{crossingTheMask}, new int[]{ScreenReachTest.CELL, row}, ScreenReachTest.FRAMES).screenReaches();
    assertEquals(1, reaches.size(), reaches.toString());
    assertEquals(List.of(ScreenReachTest.CELL), reaches.get(0).horizontal());
    assertEquals(List.of(row), reaches.get(0).vertical());
  }

  /** the writes to 9000 of the program that reads Q W E R T into A, runs the body and ends with LD (9000),A. */
  static List<KeyWrite> writesAt9000(int[] interruptsAt, IntUnaryOperator[] frames, int... body) {
    int[] program = then(then(MovedByKeysTest.KEYS_IN_A, body), 0x32, 0x00, 0x90, 0x76);
    return MovedByKeysTest.followOn(program, new int[][]{{0x9000, 0xFF}, {0x38, 0xC9}}, interruptsAt, frames).stream()
        .filter(w -> w.address() == 0x9000).toList();
  }

  static final IntUnaryOperator[] NONE = {only(0xFBFE, -1)};

  static long keys(List<KeyWrite> writes) {
    return writes.stream().mapToLong(KeyWrite::keys).reduce(0, (a, b) -> a | b);
  }

  /** where the body starts: after LD BC,FBFE and IN A,(C). */
  static final int BODY = 0x8000 + MovedByKeysTest.KEYS_IN_A.length;

  @Test
  void anInterruptBetweenTheStepsIsNoMerge() {
    int[] body = then(Q_IN_L_K_IN_A, 0xAD, 0xE6, 0xE0, 0xAD, 0xE6, 0xE0);
    int and = BODY + Q_IN_L_K_IN_A.length + 1;
    assertEquals(K, keys(writesAt9000(new int[0], NONE, body)));
    assertEquals(Q | K, keys(writesAt9000(new int[]{and}, NONE, body)));
  }

  @Test
  void aMaskThatCarriesAKeyIsNoMerge() {
    int[] start = then(SPREAD, 0x6F, 0x32, 0x00, 0x00);               // LD L,A, LD (the mask of the AND),A: Q in it
    int mask = BODY + start.length + OTHER_KEY.length + 2;
    start[start.length - 2] = mask & 0xff;
    start[start.length - 1] = mask >> 8;
    assertEquals(Q | K, keys(writesAt9000(new int[0], NONE, then(then(start, OTHER_KEY), 0xAD, 0xE6, 0x00, 0xAD, 0xE6, 0xE0))));
  }

  @Test
  void aRegisterThatHoldsAConstantMasksAsTheConstantDoes() {
    assertEquals(K, keysAt9000(then(Q_IN_L_K_IN_A, 0x06, 0xE0, 0xAD, 0xA0, 0xAD, 0xE6, 0xE0)));      // LD B,E0, XOR L, AND B, XOR L
    assertEquals(Q | K, keysAt9000(then(Q_IN_L_K_IN_A, 0x45, 0xAD, 0xA0, 0xAD, 0xE6, 0xE0)));        // LD B,L: a mask with the key
  }

  @Test
  void anotherByteOfMemoryIsNoMerge() {
    int[] qAt9100 = then(Q_IN_L_K_IN_A, 0x55, 0x21, 0x00, 0x91, 0x72, 0xDD, 0x21, 0x00, 0x91);  // ..., LD IX,9100
    assertEquals(K, keysAt9000(then(qAt9100, 0xDD, 0xAE, 0x00, 0xE6, 0xE0, 0xDD, 0xAE, 0x00, 0xE6, 0xE0)));  // XOR (IX+0), AND E0, XOR (IX+0)
    assertEquals(Q | K, keysAt9000(then(qAt9100, 0xDD, 0xAE, 0x00, 0xE6, 0xE0, 0xDD, 0xAE, 0x01, 0xE6, 0xE0))); // XOR (IX+0), AND E0, XOR (IX+1)
  }

  @Test
  void aConstantFirstIsNoMerge() {
    assertEquals(Q | K, keysAt9000(then(Q_IN_L_K_IN_A, 0xEE, 0x55, 0xE6, 0xE0, 0xAD, 0xE6, 0xE0)));  // XOR 55, AND E0, XOR L
  }

  @Test
  void theMergedBitsKeepTheKeyPressed() {
    List<KeyWrite> writes = writesAt9000(new int[0], new IntUnaryOperator[]{only(0xFBFE, 0)},
        then(Q_IN_L_K_IN_A, 0xAD, 0xE6, 0xE0, 0xAD, 0xE6, 0x1F));
    assertEquals(Q, keys(writes));
    assertTrue(writes.stream().allMatch(w -> (w.pressed() & Q) != 0), writes.toString());
  }

  @Test
  void aDecisionWhoseWaysMeetInsideTheMergeKeepsItsKey() {
    long d = keysAt9000(0x01, 0xFE, 0xFE, 0xED, 0x78, 0xE6, 0x01);   // LD BC,FEFE, IN A,(C), AND 1: CAPS SHIFT
    assertTrue(d != 0 && (d & (Q | K)) == 0, Long.toHexString(d));
    int[] body = then(Q_IN_L_K_IN_A, 0x67, 0x01, 0xFE, 0xFE, 0xED, 0x78, 0xE6, 0x01, 0x7C,  // LD H,A, read CAPS SHIFT, LD A,H
        0x28, 0x01, 0xAD, 0xE6, 0xE0, 0xAD, 0xE6, 0xE0);                                      // JR Z,+1, XOR L, AND E0 (where they meet), XOR L
    IntUnaryOperator up = p -> 0xff, down = p -> p == 0xFEFE ? 0xFE : 0xff;
    List<KeyWrite> writes = writesAt9000(new int[0], new IntUnaryOperator[]{up, down, up, down}, body);
    int first = writes.stream().mapToInt(KeyWrite::frame).min().orElseThrow();
    long notJumping = keys(writes.stream().filter(w -> w.frame() == first || w.frame() == first + 2).toList());
    assertTrue((notJumping & d) != 0, Long.toHexString(notJumping));
  }
}
