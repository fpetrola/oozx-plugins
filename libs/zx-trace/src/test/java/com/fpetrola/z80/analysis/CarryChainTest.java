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

import com.fpetrola.z80.method.Trace.ScreenReach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.IntUnaryOperator;

import static com.fpetrola.z80.analysis.MovedByKeysTest.Q;
import static com.fpetrola.z80.analysis.MovedByKeysTest.keysAt9000;
import static com.fpetrola.z80.analysis.MovedByKeysTest.keysAt9000On;
import static com.fpetrola.z80.analysis.MovedByKeysTest.only;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A key in the low bits of a sum reaches the bits above only through a carry this run had: a column
 * stepped inside its row stays a column (Bruce Lee's INC E at C316), and so does one a step short of
 * its last (Kokotoni Wilf's INC HL at 7089). Flag C still keeps every carry that would have been. A
 * subtraction is the same with its borrow: a column stepped down inside its row stays a column (Sir
 * Fred's DEC L at 80ED).
 */
class CarryChainTest {
  static final int[] Q_AT_41_IN_E = {0xE6, 0x01, 0xF6, 0x40, 0x5F};   // AND 1, OR 40, LD E,A: Q in bit 0 of 41
  static final int[] ROW_AT_5F_IN_E = {0xE6, 0x1F, 0xF6, 0x40, 0x5F}; // AND 1F, OR 40, LD E,A: the keys in bits 0-4 of 5F
  static final int[] ROW_IN_DE = {0xE6, 0x1F, 0x5F, 0x16, 0x00, 0x21, 0x00, 0x40}; // LD E,A, LD D,0, LD HL,4000
  static final IntUnaryOperator[] Q_DOWN = {only(0xFBFE, 0)};

  static int[] then(int[] before, int... after) {
    return MovedByKeysTest.then(before, after);
  }

  @Test
  void aStepThatCarriesNothingOutOfTheColumnLeavesTheRowWithoutItsKey() {
    assertEquals(0, keysAt9000(then(Q_AT_41_IN_E, 0x1C, 0x7B, 0xE6, 0xE0)));
    assertEquals(Q, keysAt9000(then(Q_AT_41_IN_E, 0x1C, 0x7B, 0xE6, 0x1F)));
  }

  @Test
  void aStepThatCarriesOutOfTheColumnTakesItsKeysToTheBitItChanges() {
    assertEquals(Q, keysAt9000(then(ROW_AT_5F_IN_E, 0x1C, 0x7B, 0xE6, 0x20)) & Q);
    assertEquals(0, keysAt9000(then(ROW_AT_5F_IN_E, 0x1C, 0x7B, 0xE6, 0xC0)));
  }

  @Test
  void aColumnAddedToABaseWithNoLowBitsStaysBelowIt() {
    assertEquals(0, keysAt9000(0xE6, 0x1F, 0x06, 0x40, 0x80, 0xE6, 0xE0));
    assertEquals(Q, keysAt9000(0xE6, 0x1F, 0x06, 0x40, 0x80, 0xE6, 0x1F) & Q);
  }

  @Test
  void aColumnAddedToASixteenBitBaseWithNoLowBitsStaysBelowIt() {
    assertEquals(0, keysAt9000(then(ROW_IN_DE, 0x19, 0x7C)));
    assertEquals(0, keysAt9000(then(ROW_IN_DE, 0x19, 0x7D, 0xE6, 0xE0)));
    assertEquals(Q, keysAt9000(then(ROW_IN_DE, 0x19, 0x7D, 0xE6, 0x1F)) & Q);
  }

  @Test
  void aStepDownTakesTheKeyAsFarAsTheBorrowWent() {
    assertEquals(Q, keysAt9000On(Q_DOWN, then(Q_AT_41_IN_E, 0x1D, 0x7B, 0xE6, 0x40)));        // 40 to 3F: the borrow ends in bit 6
    assertEquals(0, keysAt9000On(Q_DOWN, then(Q_AT_41_IN_E, 0x1D, 0x7B, 0xE6, 0x80)));
    assertEquals(0, keysAt9000(then(Q_AT_41_IN_E, 0x1D, 0x7B, 0xE6, 0xFE)));                  // 41 to 40: nothing is borrowed
    assertEquals(Q, keysAt9000(then(Q_AT_41_IN_E, 0x1D, 0x7B, 0xE6, 0x01)));
  }

  @Test
  void aStepDownThatBorrowsNothingLeavesTheBitsAboveWithoutTheKey() {
    int[] qAt43 = {0xE6, 0x01, 0xF6, 0x42, 0x5F};
    assertEquals(0, keysAt9000(then(qAt43, 0x1D, 0x7B, 0xE6, 0xFE)));                         // 43 to 42: down it would have borrowed from bit 1
    assertEquals(Q, keysAt9000(then(qAt43, 0x1D, 0x7B, 0xE6, 0x01)));
  }

  @Test
  void aSubtractionTakesTheKeyOnlyThroughABorrowItHad() {
    assertEquals(0, keysAt9000(0xE6, 0x01, 0xF6, 0x40, 0xD6, 0x02, 0xE6, 0xFE));
    assertEquals(0, keysAt9000(0xE6, 0x01, 0xF6, 0x40, 0xD6, 0x01, 0xE6, 0xFE));               // 41 - 1: nothing is borrowed
    assertEquals(Q, keysAt9000On(Q_DOWN, 0xE6, 0x01, 0xF6, 0x40, 0xD6, 0x01, 0xE6, 0x40));     // 40 - 1: the borrow ends in bit 6
    assertEquals(0, keysAt9000On(Q_DOWN, 0xE6, 0x01, 0xF6, 0x40, 0xD6, 0x01, 0xE6, 0x80));
  }

  @Test
  void aSubtractionWithCarryCountsTheCarryItTook() {
    assertEquals(Q, keysAt9000On(Q_DOWN, 0xE6, 0x01, 0xF6, 0x40, 0x37, 0xDE, 0x00, 0xE6, 0x40));       // 40 - 0 - 1: the borrow ends in bit 6
    assertEquals(0, keysAt9000On(Q_DOWN, 0xE6, 0x01, 0xF6, 0x40, 0x37, 0x3F, 0xDE, 0x00, 0xE6, 0xFE)); // 40 - 0 - 0: nothing is borrowed
    assertEquals(0, keysAt9000(0xE6, 0x01, 0xF6, 0x40, 0x37, 0xDE, 0x00, 0xE6, 0xFE));                 // 41 - 0 - 1: bit 0 pays it
    assertEquals(0, keysAt9000(0xE6, 0x01, 0xF6, 0x40, 0x37, 0x3F, 0xDE, 0x00, 0xE6, 0xFE));
  }

  @Test
  void aKeyDownThatWouldStartACarryStaysInItsBitWhileNothingCarries() {
    assertEquals(0, keysAt9000On(Q_DOWN, 0xE6, 0x01, 0xF6, 0x40, 0xC6, 0x1F, 0xE6, 0xFE)); // 40 + 1F: up it would have carried into bit 5
    assertEquals(Q, keysAt9000On(Q_DOWN, 0xE6, 0x01, 0xF6, 0x40, 0xC6, 0x1F, 0xE6, 0x01));
  }

  @Test
  void aSumThatReallyCarriesTakesTheKeyToTheBitTheCarryEndsIn() {
    assertEquals(Q, keysAt9000(0xE6, 0x01, 0xF6, 0x40, 0xC6, 0x1F, 0xE6, 0x20));           // 41 + 1F
    assertEquals(0, keysAt9000(0xE6, 0x01, 0xF6, 0x40, 0xC6, 0x1F, 0xE6, 0xC0));
    assertEquals(Q, keysAt9000On(Q_DOWN, 0xE6, 0x01, 0xEE, 0x01, 0xF6, 0x40, 0xC6, 0x1F, 0xE6, 0x20)); // XOR 1: down it is the 1 that carries
  }

  @Test
  void aColumnWithOneBitLeftToFillIsSteppedWithoutReachingTheRow() {
    assertEquals(0, keysAt9000On(Q_DOWN, then(ROW_AT_5F_IN_E, 0x1C, 0x7B, 0xE6, 0xE0)));  // 5E + 1: nothing carried out of bit 0
    assertEquals(Q, keysAt9000On(Q_DOWN, then(ROW_AT_5F_IN_E, 0x1C, 0x7B, 0xE6, 0x01)));
  }

  static List<ScreenReach> steppedFrom(int column) {
    return ScreenReachTest.reaches(ScreenReachTest.program(ScreenReachTest.READ_CELL, ScreenReachTest.COLUMN, ScreenReachTest.A_TO_L,
        ScreenReachTest.H_BITMAP, new int[]{0x23}, ScreenReachTest.STORE_FF), new int[]{ScreenReachTest.CELL, column}); // INC HL
  }

  @Test
  void aColumnInAScreenPointerSteppedShortOfItsLastOneReachesOnlyTheHorizontalBits() {
    List<ScreenReach> reaches = steppedFrom(0x1C);                      // the cell goes through 1D and 1E: one bit left to fill, no carry out
    assertEquals(1, reaches.size(), reaches.toString());
    assertEquals(List.of(ScreenReachTest.CELL), reaches.get(0).horizontal());
    assertEquals(List.of(), reaches.get(0).vertical());
  }

  @Test
  void aColumnInAScreenPointerSteppedOutOfItsLastOneReachesTheRow() {
    List<ScreenReach> reaches = steppedFrom(0x1D);                      // 1E twice, and then 1F: only that step carries into the row
    assertEquals(List.of(2L, 1L), reaches.stream().map(ScreenReach::writes).toList(), reaches.toString());
    assertEquals(List.of(), reaches.get(0).vertical());
    assertEquals(List.of(ScreenReachTest.CELL), reaches.get(1).vertical());
  }

  @Test
  void theCarryFlagStillTakesTheKeyThatWouldHaveStartedACarry() {
    assertEquals(Q, keysAt9000On(Q_DOWN, 0xE6, 0x01, 0xF6, 0x40, 0xC6, 0xBF, 0x3E, 0x00, 0x17)); // 40 + BF, LD A,0, RLA: no carry, with Q up there is
    assertEquals(0, keysAt9000On(Q_DOWN, 0xE6, 0x01, 0xF6, 0x40, 0xC6, 0xBF, 0xE6, 0xFE));
  }

  @Test
  void theCarryFlagStillTakesTheKeyThatWouldHaveStartedABorrow() {
    IntUnaryOperator[] qUp = {p -> 0xFF};
    assertEquals(Q, keysAt9000On(qUp, 0xE6, 0x01, 0xD6, 0x01, 0x3E, 0x00, 0x17)); // 1 - 1, LD A,0, RLA: no borrow, with Q down there is
    assertEquals(0, keysAt9000On(qUp, 0xE6, 0x01, 0xD6, 0x01, 0xE6, 0xFE));
  }

  @Test
  void aColumnAddedToARowBaseAndSteppedReachesOnlyTheHorizontalBits() {
    ScreenReach reach = ScreenReachTest.theOne(ScreenReachTest.program(ScreenReachTest.READ_CELL, ScreenReachTest.COLUMN,
        new int[]{0x21, 0x40, 0x40, 0x85, 0x6F, 0x2C}, ScreenReachTest.STORE_FF)); // LD HL,4040, ADD A,L, LD L,A, INC L
    assertEquals(List.of(ScreenReachTest.CELL), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
  }

  static final int[] Q_AT_41 = {0xE6, 0x01, 0xF6, 0x40};              // AND 1, OR 40: Q in bit 0 of 41
  static final IntUnaryOperator[] ROW_DOWN = {p -> p == 0xFBFE ? 0xE0 : 0xFF};

  @Test
  void aValueAddedToItselfMovesItsKeyOneBitUpWhateverItHolds() {
    assertEquals(Q, keysAt9000On(Q_DOWN, 0xE6, 0x01, 0x87, 0xE6, 0x02));
    assertEquals(Q, keysAt9000(0xE6, 0x01, 0x87, 0xE6, 0x02));
    assertEquals(0, keysAt9000On(Q_DOWN, 0xE6, 0x01, 0x87, 0xE6, 0xFD));
  }

  @Test
  void aPairAddedToItselfMovesAKeyFromTheTopOfTheLowByteToTheHighByte() {
    int[] qAtBit7OfL = {0xE6, 0x01, 0x0F, 0x6F, 0x26, 0x00};          // AND 1, RRCA, LD L,A, LD H,0
    assertEquals(Q, keysAt9000On(Q_DOWN, then(qAtBit7OfL, 0x29, 0x7C, 0xE6, 0x01)));
    assertEquals(0, keysAt9000On(Q_DOWN, then(qAtBit7OfL, 0x29, 0x7C, 0xE6, 0xFE)));
    assertEquals(0, keysAt9000On(Q_DOWN, then(qAtBit7OfL, 0x29, 0x7D)));
  }

  @Test
  void aRowTurnedIntoAnAddressByFiveDoublingsEndsInTheBitsOfTheRow() {
    int[] rowTimes32 = {0xE6, 0x1F, 0x6F, 0x26, 0x00, 0x29, 0x29, 0x29, 0x29, 0x29}; // LD L,A, LD H,0, ADD HL,HL x5
    assertEquals(0, keysAt9000On(ROW_DOWN, then(rowTimes32, 0x7D, 0xE6, 0x1F)));
    assertEquals(Q * 7, keysAt9000On(ROW_DOWN, then(rowTimes32, 0x7D, 0xE6, 0xE0)));
    assertEquals(Q * 24, keysAt9000On(ROW_DOWN, then(rowTimes32, 0x7C, 0xE6, 0x03)));
    assertEquals(0, keysAt9000On(ROW_DOWN, then(rowTimes32, 0x7C, 0xE6, 0xFC)));
  }

  @Test
  void theCarryFlagOfASumTakesOnlyTheKeysItsCarryDependsOn() {
    assertEquals(0, keysAt9000(0xE6, 0x1F, 0x21, 0x40, 0x40, 0x85, 0x6F, 0x7C, 0xCE, 0x00));   // LD HL,4040, ADD A,L, LD L,A, LD A,H, ADC A,0
    assertEquals(Q, keysAt9000(0xE6, 0x1F, 0x21, 0xE1, 0x40, 0x85, 0x6F, 0x7C, 0xCE, 0x00) & Q);
  }

  @Test
  void aNegationTakesTheKeyAsFarAsItsBorrowWent() {
    assertEquals(Q, keysAt9000(then(Q_AT_41, 0xED, 0x44, 0xE6, 0x40)));
    assertEquals(0, keysAt9000(then(Q_AT_41, 0xED, 0x44, 0xE6, 0x80)));
    assertEquals(0, keysAt9000On(Q_DOWN, then(Q_AT_41, 0xED, 0x44, 0xE6, 0xFE))); // 0 - 40 borrows nothing out of bit 0
  }

  @Test
  void anAdditionWithCarryCountsTheCarryItTook() {
    assertEquals(Q, keysAt9000(then(Q_AT_41, 0x37, 0xCE, 0x1E, 0xE6, 0x20)));
    assertEquals(0, keysAt9000(then(Q_AT_41, 0x37, 0xCE, 0x1E, 0xE6, 0xC0)));
    assertEquals(0, keysAt9000(then(Q_AT_41, 0x37, 0x3F, 0xCE, 0x1E, 0xE6, 0xFE)));
  }

  @Test
  void aPairSteppedDownTakesTheKeyAsFarAsTheBorrowWent() {
    int[] qAt4001InHL = {0xE6, 0x01, 0x6F, 0x26, 0x40};
    assertEquals(Q, keysAt9000On(Q_DOWN, then(qAt4001InHL, 0x2B, 0x7C, 0xE6, 0x40)));          // 4000 to 3FFF: the borrow ends in bit 14
    assertEquals(0, keysAt9000On(Q_DOWN, then(qAt4001InHL, 0x2B, 0x7C, 0xE6, 0x80)));
    assertEquals(0, keysAt9000(then(qAt4001InHL, 0x2B, 0x7C)));                                // 4001 to 4000: nothing is borrowed
  }

  @Test
  void aSumWhoseValuesDoNotAddUpStillCarriesEverywhere() {
    assertEquals(Q, keysAt9000(0xE6, 0x01, 0x6F, 0x26, 0x01, 0x39, 0x7C));                     // LD HL,0101, ADD HL,SP: nothing carries, but SP is not followed
  }
}
