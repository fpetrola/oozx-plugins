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

import com.fpetrola.z80.method.Keys;
import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.method.Trace.ScreenReach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

import static com.fpetrola.z80.analysis.MovedByKeysTest.only;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** From the cells a key moves to the address of what is drawn: which bits of a screen address each one reached. */
class ScreenReachTest {
  static final int CELL = 0x9000;
  static final int[] KEY_MOVES_CELL = {
      0x01, 0xFE, 0xFB,         // 8000 LD BC,FBFE   the half row Q W E R T
      0xED, 0x78,               // 8003 IN A,(C)
      0xE6, 0x01,               // 8005 AND 1        Q
      0x20, 0x07,               // 8007 JR NZ,8010
      0x3A, 0x00, 0x90,         // 8009 LD A,(9000)
      0x3C,                     // 800C INC A
      0x32, 0x00, 0x90};        // 800D LD (9000),A

  static int[] program(int[]... body) {
    int length = KEY_MOVES_CELL.length + 2;
    for (int[] part : body)
      length += part.length;
    int[] program = new int[length];
    System.arraycopy(KEY_MOVES_CELL, 0, program, 0, KEY_MOVES_CELL.length);
    int at = KEY_MOVES_CELL.length;
    for (int[] part : body) {
      System.arraycopy(part, 0, program, at, part.length);
      at += part.length;
    }
    program[length - 2] = 0x18;
    program[length - 1] = -length & 0xff;
    return program;
  }

  static final int[] READ_CELL = {0x3A, 0x00, 0x90};           // LD A,(9000)
  static final int[] COLUMN = {0xE6, 0x1F};                    // AND 31
  static final int[] THREE_BITS = {0xE6, 0x07};                // AND 7
  static final int[] TO_ROW = {0x0F, 0x0F, 0x0F};              // RRCA x3: bits 0-2 to 5-7
  static final int[] TO_THIRD = {0xE6, 0x03, 0x07, 0x07, 0x07}; // AND 3, RLCA x3: bits 0-1 to 3-4
  static final int[] A_TO_L = {0x6F}, A_TO_H = {0x67}, OR_BITMAP = {0xF6, 0x40};
  static final int[] H_BITMAP = {0x26, 0x40}, L_ZERO = {0x2E, 0x00}, H_ATTRIBUTES = {0x26, 0x58}, H_OUTSIDE = {0x26, 0x91};
  static final int[] STORE_FF = {0x36, 0xFF}, STORE_ATTRIBUTE = {0x36, 0x07};

  static final IntUnaryOperator[] FRAMES = {only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0)};

  static List<ScreenReach> reaches(int[] program, int[]... data) {
    return MovedByKeysTest.flow(program, data, new int[]{CELL}, FRAMES).screenReaches();
  }

  static ScreenReach theOne(int[] program, int[]... data) {
    List<ScreenReach> reaches = reaches(program, data);
    assertEquals(1, reaches.size(), reaches.toString());
    return reaches.get(0);
  }

  @Test
  void aCellThatBuildsTheColumnOfAScreenAddressReachesTheHorizontalBits() {
    ScreenReach reach = theOne(program(READ_CELL, COLUMN, A_TO_L, H_BITMAP, STORE_FF));
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
    assertEquals(List.of(), reach.value());
    assertEquals(3, reach.writes());
  }

  @Test
  void aCellThatBuildsTheLineOfAScreenAddressReachesTheVerticalBits() {
    ScreenReach reach = theOne(program(READ_CELL, THREE_BITS, OR_BITMAP, A_TO_H, L_ZERO, STORE_FF));
    assertEquals(List.of(CELL), reach.vertical());
    assertEquals(List.of(), reach.horizontal());
  }

  @Test
  void aCellThatBuildsTheRowOfAScreenAddressReachesTheVerticalBits() {
    ScreenReach reach = theOne(program(READ_CELL, THREE_BITS, TO_ROW, A_TO_L, H_BITMAP, STORE_FF));
    assertEquals(List.of(CELL), reach.vertical());
    assertEquals(List.of(), reach.horizontal());
  }

  @Test
  void aCellThatBuildsTheThirdOfAScreenAddressReachesTheVerticalBits() {
    ScreenReach reach = theOne(program(READ_CELL, TO_THIRD, OR_BITMAP, A_TO_H, L_ZERO, STORE_FF));
    assertEquals(List.of(CELL), reach.vertical());
    assertEquals(List.of(), reach.horizontal());
  }

  @Test
  void aCellAddedWholeToARowReachesOnlyTheColumnSinceItsHighBitsNeverChanged() {
    int[] addedToTheRow = {0x57, 0x3E, 0xE0, 0x82}; // LD D,A; LD A,E0; ADD A,D
    ScreenReach reach = theOne(program(READ_CELL, addedToTheRow, A_TO_L, H_BITMAP, STORE_FF));
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
  }

  @Test
  void theBitsOfACellThatOnlyAStoreWithNoKeyChangedCarryNoPlace() {
    int[] setOnceWithNoKey = {0x3A, 0x00, 0x91, 0xB7, 0x20, 0x09,     // LD A,(9100), OR A, JR NZ over it: only the first time
        0x3C, 0x32, 0x00, 0x91, 0x3E, 0xE0, 0x32, 0x00, 0x90};       // INC A, LD (9100),A, LD A,E0, LD (9000),A
    int[] addedToTheRow = {0x57, 0x3E, 0xE0, 0x82};                  // LD D,A; LD A,E0; ADD A,D
    ScreenReach reach = theOne(program(setOnceWithNoKey, READ_CELL, addedToTheRow, A_TO_L, H_BITMAP, STORE_FF));
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
  }

  @Test
  void aColumnSteppedDownWithNoBorrowOutOfItReachesOnlyTheHorizontalBits() {
    ScreenReach reach = theOne(program(READ_CELL, COLUMN, A_TO_L, new int[]{0x2D}, H_BITMAP, STORE_FF)); // DEC L: 01 to 00, 02 to 01
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
  }

  @Test
  void aColumnSteppedDownFromItsFirstOneBorrowsFromTheRowAndReachesIt() {
    int[] atTheFirstColumnOfARow = {0x3D, 0xF6, 0x20};               // DEC A, OR 20: 20, 20 and 21
    List<ScreenReach> reaches = reaches(program(READ_CELL, COLUMN, atTheFirstColumnOfARow, A_TO_L, new int[]{0x2D}, H_BITMAP, STORE_FF)); // DEC L
    assertEquals(2, reaches.size(), reaches.toString());
    assertTrue(reaches.stream().allMatch(r -> r.horizontal().equals(List.of(CELL))), reaches.toString());
    assertEquals(2, reaches.stream().filter(r -> r.vertical().equals(List.of(CELL))).mapToLong(ScreenReach::writes).sum()); // 20 to 1F, twice
    assertEquals(1, reaches.stream().filter(r -> r.vertical().isEmpty()).mapToLong(ScreenReach::writes).sum());            // 21 to 20
  }

  @Test
  void aPlaceStoredBackOverTheWholeCellIsStillOnlyOnTheBitsThatChanged() {
    int[] spread = {0x1F, 0x9F, 0x47};                               // RRA, SBC A,A, LD B,A: the cell's bit 0 in every bit of B
    int[] storedBack = {0xA8, 0xA8, 0x32, 0x00, 0x90};               // XOR B, XOR B, LD (9000),A: the same value, the place in every bit
    int[] addedToTheRow = {0x57, 0x3E, 0xE0, 0x82};                  // LD D,A; LD A,E0; ADD A,D
    ScreenReach reach = theOne(program(READ_CELL, spread, READ_CELL, storedBack, READ_CELL, addedToTheRow, A_TO_L, H_BITMAP, STORE_FF));
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
  }

  @Test
  void theBitsOfACellThatDidChangeStillReachTheRowTheyAreTurnedInto() {
    ScreenReach reach = theOne(program(READ_CELL, TO_ROW, A_TO_L, H_BITMAP, STORE_FF));
    assertEquals(List.of(CELL), reach.vertical());
    assertEquals(List.of(), reach.horizontal());
  }

  @Test
  void aCellThatOnlyFillsWhatIsDrawnReachesOnlyTheValue() {
    ScreenReach reach = theOne(program(READ_CELL, new int[]{0x21, 0x00, 0x40, 0x77}));
    assertEquals(List.of(CELL), reach.value());
    assertEquals(List.of(), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
  }

  @Test
  void aStoreThroughAConstantAddressHasNoCellInIt() {
    assertEquals(List.of(), reaches(program(READ_CELL, new int[]{0x3E, 0xFF, 0x32, 0x00, 0x40})));
  }

  @Test
  void aStoreOutsideTheScreenHasNoReach() {
    assertEquals(List.of(), reaches(program(READ_CELL, COLUMN, A_TO_L, H_OUTSIDE, STORE_FF)));
  }

  @Test
  void anAttributeStoreIsToldApart() {
    ScreenReach column = theOne(program(READ_CELL, COLUMN, A_TO_L, H_ATTRIBUTES, STORE_ATTRIBUTE));
    assertTrue(column.attributes());
    assertEquals(List.of(CELL), column.horizontal());
    ScreenReach row = theOne(program(READ_CELL, THREE_BITS, TO_ROW, A_TO_L, H_ATTRIBUTES, STORE_ATTRIBUTE));
    assertTrue(row.attributes());
    assertEquals(List.of(CELL), row.vertical());
    assertEquals(List.of(), row.horizontal());
  }

  @Test
  void aBlockCopyTakesTheAddressOfTheScreenFromDEAndNotFromHL() {
    int[] copy = {0x01, 0x01, 0x00, 0xED, 0xB0};
    ScreenReach toTheColumn = theOne(program(READ_CELL, COLUMN, new int[]{0x5F, 0x16, 0x40, 0x21, 0x00, 0x92}, copy));
    assertEquals(List.of(CELL), toTheColumn.horizontal());
    assertEquals(List.of(), reaches(program(READ_CELL, COLUMN, new int[]{0x6F, 0x26, 0x92, 0x11, 0x00, 0x40}, copy)));
  }

  @Test
  void aCellMovedByNoKeyIsNotACandidate() {
    int[] enemy = {0x3A, 0x00, 0x91, 0x3C, 0x32, 0x00, 0x91};
    List<KeyWrite> writes = MovedByKeysTest.follow(program(enemy), FRAMES);
    assertArrayEquals(new int[]{CELL}, KeyTrace.candidates(writes));
  }

  @Test
  void theKeyWritesAreTheSameWithTheCellsKeptApart() {
    int[] program = program(READ_CELL, COLUMN, A_TO_L, H_BITMAP, STORE_FF);
    List<KeyWrite> writes = MovedByKeysTest.follow(program, FRAMES);
    assertTrue(!writes.isEmpty());
    assertEquals(writes, MovedByKeysTest.flow(program, new int[]{CELL}, FRAMES).writes());
  }

  @Test
  void aPairStoredWithACarryBetweenItsBytesReachesTheScreenToo() {
    int[] word = {0x6F, 0x26, 0x00, 0x11, 0xFE, 0x00, 0x19, 0x22, 0x00, 0x40}; // + 00FE: the cell, 1 and then 2, carries only with 2
    List<ScreenReach> reaches = reaches(program(READ_CELL, word));
    assertEquals(4, reaches.stream().filter(r -> r.value().equals(List.of(CELL))).mapToLong(ScreenReach::writes).sum(), reaches.toString());
  }

  @Test
  void aPairStoredFromASumThatCarriesEveryTimeReachesTheScreenWithBothBytes() {
    int[] word = {0x6F, 0x26, 0x00, 0x11, 0xFF, 0x00, 0x19, 0x22, 0x00, 0x40}; // + 00FF: the cell, 1 and then 2, carries every time
    List<ScreenReach> reaches = reaches(program(READ_CELL, word));
    assertEquals(6, reaches.stream().filter(r -> r.value().equals(List.of(CELL))).mapToLong(ScreenReach::writes).sum(), reaches.toString());
  }

  @Test
  void aPlaceBitInAFlagDecidesNothing() {
    int[] decided = {0xE6, 0x01, 0x28, 0x05, 0x3E, 0x01, 0x32, 0x00, 0x91, 0x3E, 0x02, 0x32, 0x01, 0x91};
    int[] program = program(READ_CELL, decided);
    List<KeyWrite> writes = MovedByKeysTest.follow(program, FRAMES);
    List<KeyWrite> apart = MovedByKeysTest.flow(program, new int[]{CELL}, FRAMES).writes();
    assertTrue(apart.stream().anyMatch(w -> w.address() == 0x9100), apart.toString());
    assertEquals(writes, apart);
    assertTrue(apart.stream().allMatch(w -> w.keys() >>> Keys.COUNT == 0), apart.toString());
  }

  @Test
  void aPushToTheScreenReachesOnlyByValueSinceTheStackPointerIsNoPlace() {
    int[] push = {0x6F, 0x31, 0x00, 0x41, 0xE5};
    List<ScreenReach> reaches = reaches(program(READ_CELL, push));
    assertTrue(reaches.stream().anyMatch(r -> r.value().equals(List.of(CELL))), reaches.toString());
    assertTrue(reaches.stream().allMatch(r -> r.horizontal().isEmpty() && r.vertical().isEmpty()), reaches.toString());
  }

  @Test
  void anIndexedAddressTakesTheLabelsOfTheBitsOfTheRegisterAndNotOfTheCarryOfTheDisplacement() {
    int[] indexed = {0xDD, 0x6F, 0xDD, 0x26, 0x40, 0xDD, 0x36, 0x7F, 0xFF};
    ScreenReach reach = theOne(program(READ_CELL, COLUMN, indexed));
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
  }

  @Test
  void theCellsTheKeysMovedAreFollowedToTheScreenInBatchesAndTheOnesLeftOverAreCounted() {
    int[] program = program(READ_CELL, COLUMN, A_TO_L, H_BITMAP, STORE_FF);
    KeyTrace.Reached reached = KeyTrace.reached(KeyTrace.candidates(MovedByKeysTest.follow(program, FRAMES)),
        cells -> MovedByKeysTest.flow(program, cells, FRAMES).screenReaches());
    assertEquals(List.of(CELL), reached.reaches().get(0).horizontal());
    assertEquals(0, reached.unexamined());
    List<KeyWrite> many = IntStream.range(0, KeyFlow.PLACES * KeyTrace.MAX_BATCHES + 5)
        .mapToObj(i -> new KeyWrite(1, 0x8000, 0x9000 + i, 1, 0, 1, true, 1, 1, 0, List.of())).toList();
    assertEquals(5, KeyTrace.reached(KeyTrace.candidates(many), cells -> List.of()).unexamined());
  }

  @Test
  void theCellsWrittenOneByOneGoBeforeTheOnesAnInstructionWritesInBulk() {
    List<KeyWrite> writes = new java.util.ArrayList<>();
    for (int i = 0; i < KeyFlow.PLACES * KeyTrace.MAX_BATCHES; i++)
      writes.add(new KeyWrite(1, 0x8000, 0xE000 + i, 1, 0, 1, true, 1, 1, 0, List.of()));
    writes.add(new KeyWrite(2, 0x8100, 0x9000, 1, 0, 1, true, 1, 1, 0, List.of()));
    writes.add(new KeyWrite(2, 0x8200, 0x9001, 1, 0, 1, true, 1, 1, 0, List.of()));
    int[] cells = KeyTrace.candidates(writes);
    assertEquals(0x9000, cells[0]);
    assertEquals(0x9001, cells[1]);
    assertEquals(0xE000, cells[2]);
    java.util.Set<Integer> examined = new java.util.HashSet<>();
    KeyTrace.reached(cells, batch -> {
      synchronized (examined) {
        for (int cell : batch)
          examined.add(cell);
      }
      return List.of();
    });
    assertTrue(examined.contains(0x9000) && examined.contains(0x9001));
  }

  @Test
  void theBatchesAreFollowedAtTheSameTimeAndTheirReachesKeepTheOrderOfTheBatches() {
    java.util.concurrent.atomic.AtomicInteger running = new java.util.concurrent.atomic.AtomicInteger(), most = new java.util.concurrent.atomic.AtomicInteger();
    KeyTrace.Reached reached = KeyTrace.reached(IntStream.range(0, KeyFlow.PLACES * 3).toArray(), cells -> {
      most.accumulateAndGet(running.incrementAndGet(), Math::max);
      try {
        Thread.sleep(200 - cells[0]);
      } catch (InterruptedException e) {
        throw new IllegalStateException(e);
      }
      running.decrementAndGet();
      return List.of(new ScreenReach(cells[0], false, List.of(), List.of(), List.of(), 1));
    });
    assertEquals(List.of(0, KeyFlow.PLACES, KeyFlow.PLACES * 2), reached.reaches().stream().map(ScreenReach::pc).toList());
    assertTrue(most.get() > 1);
  }

  @Test
  void theCandidatesAreFollowedInBatchesOfThePlacesThereAreAndNoMoreThanTheCap() {
    assertEquals(List.of(19, 19, 2), KeyTrace.batches(new int[40]).stream().map(batch -> batch.length).toList());
    assertEquals(KeyTrace.MAX_BATCHES, KeyTrace.batches(new int[19 * KeyTrace.MAX_BATCHES * 3]).size());
  }

  static final int[] ROWS = {0x9800, 0x00, 0x40, 0x20, 0x40, 0x40, 0x40, 0x60, 0x40};
  static final int[] COLUMNS = {0x9800, 0x00, 0x40, 0x01, 0x40, 0x02, 0x40, 0x03, 0x40};
  static final int[] TABLE_OF_THE_CELL = {0x87, 0x6F, 0x26, 0x98, 0x5E, 0x2C, 0x56, 0x3E, 0xFF, 0x12};

  @Test
  void aRowTableIndexedByTheCellGivesVerticalReachOnly() {
    ScreenReach reach = theOne(program(READ_CELL, TABLE_OF_THE_CELL), ROWS);
    assertEquals(List.of(CELL), reach.vertical());
    assertEquals(List.of(), reach.horizontal());
  }

  @Test
  void aTableThatVariesTheColumnBitsGivesHorizontalReachOnly() {
    ScreenReach reach = theOne(program(READ_CELL, TABLE_OF_THE_CELL), COLUMNS);
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
  }

  @Test
  void anIxTableOfRowAddressesGivesVerticalReach() {
    int[] indexed = {0x87, 0xDD, 0x6F, 0xDD, 0x26, 0x98, 0xDD, 0x5E, 0x00, 0xDD, 0x56, 0x01, 0x3E, 0xFF, 0x12};
    ScreenReach reach = theOne(program(READ_CELL, indexed), ROWS);
    assertEquals(List.of(CELL), reach.vertical());
    assertEquals(List.of(), reach.horizontal());
  }

  static final int[] IX_AT_THE_ROW_OF_THE_CELL = {0x87, 0xDD, 0x6F, 0xDD, 0x26, 0x98, 0x0E, 0x05};       // ADD A,A, LD IXl,A, LD IXh,98, LD C,05
  static final int[] ROW_START_OR_COLUMN = {0xDD, 0x7E, 0x00, 0xDD, 0x2C, 0xB1, 0xDD, 0x66, 0x00, 0xDD, 0x2C, 0x6F, 0x36, 0xFF};
  // LD A,(IX+0), INC IXl, OR C, LD H,(IX+0), INC IXl, LD L,A, LD (HL),FF

  @Test
  void aRowStartReadFromATableAndJoinedToAColumnReachesOnlyTheVerticalBits() {
    ScreenReach reach = theOne(program(READ_CELL, IX_AT_THE_ROW_OF_THE_CELL, ROW_START_OR_COLUMN), ROWS);
    assertEquals(List.of(CELL), reach.vertical());
    assertEquals(List.of(), reach.horizontal());
  }

  @Test
  void aColumnReadFromATableAndJoinedToAConstantReachesTheHorizontalBits() {
    ScreenReach reach = theOne(program(READ_CELL, IX_AT_THE_ROW_OF_THE_CELL, ROW_START_OR_COLUMN), COLUMNS);
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
  }

  @Test
  void aStrayIndexOutOfTheTableDoesNotSpoilWhatTheTableWasSeenToVary() {
    int[] astrayTheFirstTwoTimes = {0x21, 0x01, 0x91, 0x34, 0x7E, 0xFE, 0x03, 0x3E, 0x97, 0x38, 0x02, 0x3E, 0x98, 0xDD, 0x67};
    // LD HL,9101, INC (HL), LD A,(HL), CP 3, LD A,97, JR C over LD A,98, LD IXh,A: page 97 twice, then the table's
    int[] ixLowAtTheRowOfTheCell = {0x87, 0xDD, 0x6F, 0x0E, 0x05};                            // ADD A,A, LD IXl,A, LD C,05
    int[] whatIsOutOfTheTable = {0x9700, 0x00, 0x00, 0x1F, 0x92, 0x03, 0x92};                 // low bytes that vary in the column bits, away from the screen
    IntUnaryOperator[] frames = {only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0)}; // the cell is 1, 2, 2 and 3
    List<ScreenReach> reaches = MovedByKeysTest.flow(program(astrayTheFirstTwoTimes, READ_CELL, ixLowAtTheRowOfTheCell, ROW_START_OR_COLUMN),
        new int[][]{ROWS, whatIsOutOfTheTable}, new int[]{CELL}, frames).screenReaches();
    assertEquals(1, reaches.size(), reaches.toString());
    assertEquals(List.of(CELL), reaches.get(0).vertical());
    assertEquals(List.of(), reaches.get(0).horizontal());
  }

  @Test
  void anAddressSavedInMemoryAndReloadedKeepsItsCells() {
    int[] saved = {0x6F, 0x26, 0x40, 0x22, 0x00, 0x91, 0x21, 0x00, 0x00, 0x2A, 0x00, 0x91, 0x36, 0xFF};
    assertEquals(List.of(CELL), theOne(program(READ_CELL, COLUMN, saved)).horizontal());
  }

  @Test
  void anAddressPushedAndPoppedKeepsItsCells() {
    int[] pushed = {0x6F, 0x26, 0x40, 0xE5, 0x21, 0x00, 0x00, 0xE1, 0x36, 0xFF};
    assertEquals(List.of(CELL), theOne(program(READ_CELL, COLUMN, pushed)).horizontal());
  }

  static final int[] SPRITE_INTO_BUFFER = {0xE6, 0x03, 0x6F, 0x26, 0x98, 0x36, 0xFF};
  static final int[] LDIR_FOUR = {0x01, 0x04, 0x00, 0xED, 0xB0}, HL_BUFFER = {0x21, 0x00, 0x98}, DE_BITMAP = {0x11, 0x00, 0x40}, DE_ATTRIBUTES = {0x11, 0x00, 0x58};

  @Test
  void aSpriteDrawnIntoABufferAndCopiedWithLdirReachesTheScreenAlongTheSameAxes() {
    ScreenReach reach = theOne(program(READ_CELL, SPRITE_INTO_BUFFER, HL_BUFFER, DE_BITMAP, LDIR_FOUR));
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
  }

  @Test
  void aBufferWithAnotherLayoutCopiedToTheScreenDoesNotBringTheAxesOfItsOwnAddresses() {
    int[] intoTheHighByte = {0xE6, 0x03, 0xF6, 0x98, 0x67, 0x2E, 0x00, 0x36, 0xFF};   // AND 3, OR 98, LD H,A, LD L,0, LD (HL),FF
    int[] copy = {0x21, 0x00, 0x99, 0x11, 0x00, 0x40, 0x01, 0x00, 0x01,              // LD HL,9900, LD DE,4000, LD BC,0100
        0x7E, 0x12, 0x13, 0x09, 0x7B, 0xFE, 0x02, 0x20, 0xF7};                       // LD A,(HL), LD (DE),A, INC DE, ADD HL,BC, until E is 2
    List<ScreenReach> reaches = reaches(program(READ_CELL, intoTheHighByte, copy));
    assertTrue(reaches.stream().allMatch(r -> r.horizontal().isEmpty() && r.vertical().isEmpty()), reaches.toString());
    assertTrue(reaches.stream().anyMatch(r -> r.squares().contains(CELL)), reaches.toString());
  }

  static final int[] TWO_ROWS_OF_LDI = {0x21, 0x00, 0x98, 0x11, 0x00, 0x40, 0x06, 0x02, // LD HL,9800, LD DE,4000, LD B,2
      0xC5, 0xED, 0xA0, 0xED, 0xA0, 0xED, 0xA0, 0xED, 0xA0,                           // PUSH BC, LDI x4
      0xEB, 0x01, 0xFC, 0x00, 0x09, 0xEB, 0x01, 0x1A, 0x00, 0x09, 0xC1, 0x10, 0xEA};  // DE += FC, HL += 1A (30 a row), POP BC, DJNZ

  @Test
  void aCopyUnrolledIntoOneInstructionForEachByteBringsItsCellsWithNoAxis() {
    List<ScreenReach> reaches = reaches(program(READ_CELL, SPRITE_INTO_BUFFER, TWO_ROWS_OF_LDI));
    assertTrue(reaches.stream().allMatch(r -> r.horizontal().isEmpty() && r.vertical().isEmpty()), reaches.toString());
    assertTrue(reaches.stream().anyMatch(r -> r.squares().contains(CELL)), reaches.toString());
  }

  /**
   * Draconus: where the sprite goes in a buffer 30 bytes a row is chosen with the cell, and what is drawn there was read at an
   * address made with what a byte chosen by the cell held; then unrolled LDIs copy the buffer, frame after frame as it moves.
   * What the byte of the buffer carried from its drawing is of the layout of the buffer, the same places its own address was
   * reached by: it arrives as squares, and never as the column of the screen.
   */
  @Test
  void whatABufferWithAnotherLayoutCarriedFromItsDrawingIsNoColumnOfTheScreen() {
    IntUnaryOperator[] frames = new IntUnaryOperator[12];
    for (int f = 0; f < frames.length; f++)
      frames[f] = only(0xFBFE, f % 3 == 2 ? -1 : 0);
    int[] drawn = {0xE6, 0x03, 0x6F, 0x26, 0x9A, 0x36, 0xFF, 0x7E, // AND 3, LD L,A, LD H,9A, LD (HL),FF, LD A,(HL): a byte the cell chose
        0x5F, 0x16, 0x9B, 0x1A,                                    // LD E,A, LD D,9B, LD A,(DE): what is drawn, read at an address made with it
        0x26, 0x98, 0x77};                                         // LD H,98, LD (HL),A: into the buffer, where the cell says
    List<ScreenReach> reaches = MovedByKeysTest.flow(program(READ_CELL, drawn, TWO_ROWS_OF_LDI), new int[0][], new int[]{CELL}, frames).screenReaches();
    assertTrue(reaches.stream().allMatch(r -> r.horizontal().isEmpty() && r.vertical().isEmpty()), reaches.toString());
    assertTrue(reaches.stream().anyMatch(r -> r.squares().contains(CELL)), reaches.toString());
  }

  @Test
  void aCopyThatKeepsTheLayoutFrameAfterFrameStillBringsTheAxes() {
    IntUnaryOperator[] frames = new IntUnaryOperator[12];
    for (int f = 0; f < frames.length; f++)
      frames[f] = only(0xFBFE, f % 3 == 2 ? -1 : 0);
    List<ScreenReach> reaches = MovedByKeysTest.flow(program(READ_CELL, SPRITE_INTO_BUFFER, HL_BUFFER, DE_BITMAP, LDIR_FOUR), new int[0][], new int[]{CELL}, frames).screenReaches();
    assertTrue(reaches.stream().anyMatch(r -> r.horizontal().contains(CELL)), reaches.toString());
    assertTrue(reaches.stream().allMatch(r -> r.squares().isEmpty()), reaches.toString());
  }

  @Test
  void theFirstByteAnInstructionCopiesBringsNothing() {
    int[] once = {0x3A, 0x00, 0x91, 0xB7, 0x20, 0x0C, 0x3C, 0x32, 0x00, 0x91,   // LD A,(9100), OR A, JR NZ past, INC A, LD (9100),A
        0x21, 0x01, 0x98, 0x11, 0x00, 0x40, 0xED, 0xA0};                       // LD HL,9801, LD DE,4000, LDI
    List<ScreenReach> reaches = reaches(program(READ_CELL, SPRITE_INTO_BUFFER, once));
    assertTrue(reaches.stream().allMatch(r -> r.squares().isEmpty() && r.horizontal().isEmpty()), reaches.toString());
  }

  @Test
  void aCopyFromTheScreenToTheScreenWithAnotherLayoutBringsNoSquares() {
    int[] draw = {0xE6, 0x03, 0x6F, 0x26, 0x40, 0x36, 0xFF};                                  // AND 3, LD L,A, LD H,40, LD (HL),FF
    int[] copy = {0x21, 0x00, 0x40, 0x11, 0x00, 0x48, 0x7E, 0x12, 0x13, 0x23, 0x23, 0x7B, 0xFE, 0x02, 0x20, 0xF6}; // 4000,4002.. to 4800,4801..
    List<ScreenReach> reaches = reaches(program(READ_CELL, draw, copy));
    assertTrue(reaches.stream().allMatch(r -> r.squares().isEmpty()), reaches.toString());
  }

  @Test
  void aCopyThatKeepsTheLayoutStillBringsTheAxes() {
    ScreenReach reach = theOne(program(READ_CELL, SPRITE_INTO_BUFFER, HL_BUFFER, DE_BITMAP, LDIR_FOUR));
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(List.of(), reach.squares());
  }

  @Test
  void aBufferCopiedWithTheSameOffsetEveryFrameHasNoCells() {
    assertEquals(List.of(), reaches(program(READ_CELL, new int[]{0x36, 0xFF}, HL_BUFFER, DE_BITMAP, LDIR_FOUR)));
  }

  @Test
  void aRegionOfAttributesBehindABufferKeepsTheAttributeReach() {
    ScreenReach reach = theOne(program(READ_CELL, SPRITE_INTO_BUFFER, HL_BUFFER, DE_ATTRIBUTES, LDIR_FOUR));
    assertTrue(reach.attributes());
    assertEquals(List.of(CELL), reach.horizontal());
  }

  @Test
  void aTableWithTheSameContentAtEveryIndexReachesNothing() {
    int[] same = {0x9800, 0x20, 0x40, 0x20, 0x40, 0x20, 0x40, 0x20, 0x40};
    assertEquals(List.of(), reaches(program(READ_CELL, TABLE_OF_THE_CELL), same));
  }

  @Test
  void aReadOfTheSameAddressWhoseContentChangesByAnotherCauseReachesNothing() {
    int[] counted = {0xAF, 0x6F, 0x26, 0x98, 0x34, 0x5E, 0x16, 0x40, 0x3E, 0xFF, 0x12};
    assertEquals(List.of(), reaches(program(READ_CELL, counted)));
  }

  @Test
  void aTableReadOnlyOnceHasNotBeenSeenToVaryYetAndReachesOnlyByValue() {
    List<ScreenReach> reaches = MovedByKeysTest.flow(program(READ_CELL, TABLE_OF_THE_CELL), new int[][]{ROWS}, new int[]{CELL}, only(0xFBFE, 0)).screenReaches();
    assertTrue(reaches.stream().allMatch(r -> r.horizontal().isEmpty() && r.vertical().isEmpty()), reaches.toString());
  }

  @Test
  void aByteLoadedFromTheBufferAndStoredToTheScreenReachesOnceAlongTheAxesOfTheBuffer() {
    int[] copy = {0x21, 0x01, 0x98, 0x7E, 0x11, 0x00, 0x40, 0x12};
    ScreenReach reach = theOne(program(READ_CELL, SPRITE_INTO_BUFFER, copy));
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(2, reach.writes()); // the first copy has none before it to tell that it keeps the layout
  }

  @Test
  void aFlowThatForgetsTheWritesReachesTheSameScreen() {
    int[] program = program(READ_CELL, COLUMN, A_TO_L, H_BITMAP, STORE_FF);
    KeyFlow keeping = MovedByKeysTest.flow(program, new int[0][], new int[]{CELL}, true, FRAMES);
    KeyFlow forgetting = MovedByKeysTest.flow(program, new int[0][], new int[]{CELL}, false, FRAMES);
    assertTrue(keeping.writes().size() > 0);
    assertEquals(List.of(), forgetting.writes());
    assertEquals(keeping.screenReaches(), forgetting.screenReaches());
  }

  /** a square of the map at 9100 chosen by the cell, and the square 9101 read as the scan that draws the map would. */
  static final int[] PUT_IN_THE_MAP = {0x6F, 0x26, 0x91, 0x36, 0x05}, SCAN = {0x3A, 0x01, 0x91}; // LD L,A; LD H,91; LD (HL),5 - LD A,(9101)
  static final int[] DRAW_AT_A_FIXED_PLACE = {0x32, 0x03, 0x40};                                   // LD (4003),A

  static final int[] SHAPE = {0x6F, 0x26, 0x92, 0x7E};                                             // LD L,A; LD H,92; LD A,(HL)

  @Test
  void aSquareOfAMapPutWhereTheCellSaysTakesItToTheShapeTheScanDrawsForIt() {
    ScreenReach reach = theOne(program(READ_CELL, COLUMN, PUT_IN_THE_MAP, SCAN, SHAPE, DRAW_AT_A_FIXED_PLACE));
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
  }

  @Test
  void aShapeTakenWithPopFromWhereTheSquareSaysIsStillOfThatSquare() {
    int[] shape = {0x6F, 0x26, 0x92, 0xED, 0x73, 0x00, 0x93, 0xF9, 0xD1, 0xED, 0x7B, 0x00, 0x93, 0x7B}; // LD L,A; LD H,92; LD (9300),SP; LD SP,HL; POP DE; LD SP,(9300); LD A,E
    ScreenReach reach = theOne(program(READ_CELL, COLUMN, PUT_IN_THE_MAP, SCAN, shape, DRAW_AT_A_FIXED_PLACE));
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
  }

  @Test
  void whatIsMixedWithAShapeAlreadyOnTheScreenIsNotDrawnForItsSquare() {
    int[] mix = {0x3A, 0x03, 0x40, 0xEE, 0x01, 0x32, 0x03, 0x40}; // LD A,(4003); XOR 1; LD (4003),A
    ScreenReach reach = theOne(program(READ_CELL, COLUMN, PUT_IN_THE_MAP, SCAN, SHAPE, DRAW_AT_A_FIXED_PLACE, mix));
    assertEquals(List.of(CELL), reach.horizontal());
  }

  @Test
  void aSquareOfAMapNotLaidOutAsTheScreenSaysNoAxis() {
    int[] thirtyThreeTimes = {0x47, 0x0F, 0x0F, 0x0F, 0xB0}, scan = {0x3A, 0x21, 0x91}; // LD B,A; RRCA x3; OR B - LD A,(9121)
    ScreenReach reach = theOne(program(READ_CELL, COLUMN, thirtyThreeTimes, PUT_IN_THE_MAP, scan, SHAPE, DRAW_AT_A_FIXED_PLACE));
    assertEquals(List.of(), reach.horizontal());
    assertEquals(List.of(), reach.vertical());
    assertEquals(List.of(CELL), reach.squares());
  }

  /**
   * The squares of two rows of a map at 917D, as many bytes to a square as said, each drawn where its turn falls:
   * HL goes over the map, E over the columns of the screen. The byte of the square chooses the shape.
   */
  static int[] scanOf(int bytesToASquare) {
    return new int[]{
        0x21, 0x7D, 0x91,                    // 00 LD HL,917D
        0x11, 0x00, 0x40,                    // 03 LD DE,4000
        0x7E, 0xB7, 0x28, 0x06,              // 06 LD A,(HL); OR A; JR Z,10
        0xE5, 0x6F, 0x26, 0xA0, 0x7E, 0xE1,  // 0A PUSH HL; LD L,A; LD H,A0; LD A,(HL); POP HL
        0x12,                                // 10 LD (DE),A
        0x01, bytesToASquare, 0x00, 0x09,    // 11 LD BC,size; ADD HL,BC
        0x1C, 0x7B, 0xFE, 0x40, 0x20, 0xEA}; // 15 INC E; LD A,E; CP 40; JR NZ,06
  }

  /** A holds the square: it is put in the map, its own and the one beside it. HL is 917D + A by the bytes of a square. */
  static int[] putIn(int doublings) {
    int[] put = new int[3 + doublings + 4 + 2 + 4 + 2];
    int at = 0;
    for (int b : new int[]{0x6F, 0x26, 0x00})                     // LD L,A; LD H,0
      put[at++] = b;
    for (int i = 0; i < doublings; i++)
      put[at++] = 0x29;                                           // ADD HL,HL
    for (int b : new int[]{0x11, 0x7D, 0x91, 0x19, 0x36, 0x05, 0x11, 1 << doublings, 0x00, 0x19, 0x36, 0x05})
      put[at++] = b;                                              // LD DE,917D; ADD HL,DE; LD (HL),5; LD DE,size; ADD HL,DE; LD (HL),5
    return put;
  }

  @Test
  void theColumnOfAMapOfFourBytesToASquareIsAColumnOfTheScreenItsScanDraws() {
    List<ScreenReach> reaches = reaches(program(READ_CELL, COLUMN, putIn(2), scanOf(4)));
    assertTrue(reaches.stream().anyMatch(r -> r.horizontal().contains(CELL)), reaches.toString());
    assertTrue(reaches.stream().allMatch(r -> r.vertical().isEmpty()), reaches.toString());
  }

  @Test
  void theRowOfAMapOfFourBytesToASquareIsARowOfTheScreenItsScanDraws() {
    int[] row = {0xE6, 0x01, 0x0F, 0x0F, 0x0F};                   // AND 1; RRCA x3
    List<ScreenReach> reaches = reaches(program(READ_CELL, row, putIn(2), scanOf(4)));
    assertTrue(reaches.stream().anyMatch(r -> r.vertical().contains(CELL)), reaches.toString());
    assertTrue(reaches.stream().allMatch(r -> r.horizontal().isEmpty()), reaches.toString());
  }

  @Test
  void aMapOfThreeBytesToASquareStillSaysNoAxisItCannotTell() {
    int[] three = {0xE6, 0x1F, 0x57, 0x82, 0x82};                 // AND 31; LD D,A; ADD A,D; ADD A,D
    List<ScreenReach> reaches = reaches(program(READ_CELL, three, putIn(0), scanOf(3)));
    List<ScreenReach> before = reaches(program(READ_CELL, three, putIn(0), SCAN, SHAPE, DRAW_AT_A_FIXED_PLACE));
    assertTrue(before.stream().allMatch(r -> r.vertical().isEmpty()), before.toString());
    assertTrue(reaches.stream().allMatch(r -> r.vertical().isEmpty()), reaches.toString());
  }

  @Test
  void aSquareTheCellNeverPutBringsNothing() {
    int[] another = {0x3A, 0x20, 0x91}; // LD A,(9120)
    assertEquals(List.of(), reaches(program(READ_CELL, COLUMN, PUT_IN_THE_MAP, another, SHAPE, DRAW_AT_A_FIXED_PLACE)));
  }

  @Test
  void anAddressThatHoldsAnotherInstructionLaterIsFollowedAsTheOneItHolds() {
    int[] nopThenExchange = {0x00, 0x3E, 0xE3, 0x32, 0x10, 0x80}; // 8010 NOP; LD A,E3; LD (8010),A: from the second frame, EX (SP),HL
    ScreenReach reach = theOne(program(nopThenExchange, READ_CELL, COLUMN, A_TO_L, H_BITMAP, STORE_FF));
    assertEquals(List.of(CELL), reach.horizontal());
    assertEquals(3, reach.writes());
  }

  /** the cell the key moves, 9000, is the speed; 9010 is what it moves, told in the two frames the key is down. */
  static List<Boolean> selfWritesOf(int cell, int... body) {
    return MovedByKeysTest.flow(program(body), new int[0][], new int[0], FRAMES).writes().stream().filter(w -> w.address() == cell).map(w -> w.self()).toList();
  }

  @Test
  void aCellAddedToItsSpeedIsMovedByItWhicheverIsAddedToTheOther() {
    assertEquals(List.of(true, true), selfWritesOf(0x9010, 0x3A, 0x00, 0x90, 0x21, 0x10, 0x90, 0x86, 0x77));       // LD A,(9000); LD HL,9010; ADD A,(HL); LD (HL),A
    assertEquals(List.of(true, true), selfWritesOf(0x9010, 0x3A, 0x10, 0x90, 0x21, 0x00, 0x90, 0x86, 0x32, 0x10, 0x90)); // the other way round
  }

  @Test
  void aWordAddedToItsSpeedAndStoredByteByByteIsMovedByIt() {
    // LD DE,(9010); LD HL,(9000); ADD HL,DE; LD DE,9010; LD A,L; LD (DE),A; INC DE; LD A,H; LD (DE),A: what compiled C does (Uwol)
    assertEquals(List.of(true, true), selfWritesOf(0x9010, 0xED, 0x5B, 0x10, 0x90, 0x2A, 0x00, 0x90, 0x19, 0x11, 0x10, 0x90, 0x7D, 0x12, 0x13, 0x7C, 0x12));
  }

  @Test
  void aSumStoredInAThirdCellIsMovedByNeither() {
    assertEquals(List.of(false, false), selfWritesOf(0x9020, 0x3A, 0x00, 0x90, 0x21, 0x10, 0x90, 0x86, 0x32, 0x20, 0x90));
  }

  /** A times {@code by} in HL, added bit by bit as Camelot's C202, Abu Simbel's A25C and Uwol's CD33 do, and the bitmap added to it. */
  private static int[] multiplied(int by) {
    return new int[]{0x0E, 0x00,          // LD C,0
        0x11, by & 0xff, by >> 8,         // LD DE,by
        0x21, 0x00, 0x00,                 // LD HL,0
        0x06, 0x10,                       // LD B,16
        0xCB, 0x39, 0x1F,                 // SRL C; RRA
        0x30, 0x01, 0x19,                 // JR NC over it; ADD HL,DE
        0xEB, 0x29, 0xEB,                 // EX DE,HL; ADD HL,HL; EX DE,HL
        0x10, 0xF5,                       // DJNZ
        0x11, 0x00, 0x40, 0x19};          // LD DE,4000; ADD HL,DE
  }

  @Test
  void aCellMultipliedBitByBitReachesWhatItsBitsAdd() {
    ScreenReach column = theOne(program(READ_CELL, multiplied(1), STORE_FF));
    assertEquals(List.of(CELL), column.horizontal());
    assertEquals(List.of(), column.vertical());
    ScreenReach line = theOne(program(READ_CELL, multiplied(256), STORE_FF));
    assertEquals(List.of(CELL), line.vertical());
    assertEquals(List.of(), line.horizontal());
  }

  @Test
  void aCellThatChoosesWhetherToRunSomethingElseStillReachesNothing() {
    // LD HL,4000; RRA; JR NC over it; INC L: not a sum the carry adds or not
    assertEquals(List.of(), reaches(program(READ_CELL, new int[]{0x21, 0x00, 0x40, 0x1F, 0x30, 0x01, 0x2C}, STORE_FF)));
  }
}
