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

import com.fpetrola.z80.method.Trace.Landed;
import com.fpetrola.z80.method.Trace.ScreenReach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.IntUnaryOperator;

import static com.fpetrola.z80.analysis.MovedByKeysTest.only;
import static com.fpetrola.z80.analysis.ScreenReachTest.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Where on the screen what a copy brings with no axis falls, frame by frame: the column and the line of pixels. */
class WhereItLandsTest {
  /** both rows of the buffer cleared: 9800-9803 and 981E-9821. */
  static final int[] CLEAR = {0x21, 0x00, 0x98, 0x36, 0x00, 0x2C, 0x36, 0x00, 0x2C, 0x36, 0x00, 0x2C, 0x36, 0x00,
      0x2E, 0x1E, 0x36, 0x00, 0x2C, 0x36, 0x00, 0x2C, 0x36, 0x00, 0x2C, 0x36, 0x00};
  /** the sprite at the column the cell says, in the first row of the buffer. */
  static final int[] AT_THE_COLUMN = {0x3A, 0x00, 0x90, 0xE6, 0x03, 0x6F, 0x26, 0x98, 0x36, 0xFF};
  /** the sprite at the row the cell says: 9800 + 30 * (cell & 1). */
  static final int[] AT_THE_ROW = {0x3A, 0x00, 0x90, 0xE6, 0x01, 0x47, 0x87, 0x87, 0x87, 0x87, 0x90, 0x87, // A = 30 * (cell & 1)
      0x6F, 0x26, 0x98, 0x36, 0xFF};
  static final IntUnaryOperator PRESS = only(0xFBFE, 0), NONE = only(0xFBFE, -1);
  /** a key held down frame after frame moves nothing: it is pressed every other frame. */
  static final IntUnaryOperator[] STEPS = {PRESS, NONE, PRESS, NONE, PRESS};

  static KeyFlow flow(int[] program, IntUnaryOperator... frames) {
    return MovedByKeysTest.flow(program, new int[0][], new int[]{CELL}, frames);
  }

  @Test
  void aSpriteInABufferOfThirtyARowCopiedWithLooseLdisLandsAtItsColumnAndLine() {
    List<Landed> landed = flow(program(CLEAR, AT_THE_COLUMN, TWO_ROWS_OF_LDI), STEPS).landed();
    assertFalse(landed.isEmpty(), landed.toString());
    for (Landed l : landed) {
      assertEquals(CELL, l.cell());
      assertEquals(l.value() & 3, l.column(), landed.toString());
      assertEquals(0, l.line(), landed.toString());
      assertEquals(l.column(), l.right(), landed.toString());
      assertEquals(l.line(), l.bottom(), landed.toString());
    }
  }

  @Test
  void whatABufferKeepsFromAnEarlierFrameDoesNotStretchTheBox() {
    List<Landed> landed = flow(program(AT_THE_COLUMN, TWO_ROWS_OF_LDI), STEPS).landed(); // the buffer never cleared: the sprite of the frame before stays
    assertTrue(landed.size() >= 2, landed.toString());
    for (Landed l : landed) {
      assertEquals(l.value() & 3, l.column(), landed.toString());
      assertEquals(l.column(), l.right(), landed.toString());
    }
  }

  @Test
  void aSpriteTwoRowsTallLandsAsABoxFromItsTopToItsBottom() {
    int[] tall = {0x7D, 0xC6, 0x1E, 0x6F, 0x36, 0xFF};   // LD A,L, ADD A,1E, LD L,A, LD (HL),FF: the byte below, a row of the buffer down
    List<Landed> landed = flow(program(CLEAR, AT_THE_COLUMN, tall, TWO_ROWS_OF_LDI), STEPS).landed();
    assertFalse(landed.isEmpty(), landed.toString());
    for (Landed l : landed.subList(1, landed.size())) { // in the first frame the first row is each instruction's first copy, which brings nothing
      assertEquals(0, l.line(), landed.toString());
      assertEquals(1, l.bottom(), landed.toString());
    }
  }

  @Test
  void anXThatChangesMovesTheColumnAndNotTheLine() {
    List<Landed> landed = flow(program(CLEAR, AT_THE_COLUMN, TWO_ROWS_OF_LDI), STEPS).landed();
    assertTrue(landed.size() >= 2, landed.toString());
    assertTrue(landed.stream().map(Landed::column).distinct().count() >= 2, landed.toString());
    assertEquals(1, landed.stream().map(Landed::line).distinct().count(), landed.toString());
  }

  @Test
  void aYThatChangesMovesTheLineAndNotTheColumn() {
    List<Landed> landed = flow(program(CLEAR, AT_THE_ROW, TWO_ROWS_OF_LDI), STEPS).landed();
    assertTrue(landed.size() >= 2, landed.toString());
    assertEquals(List.of(0, 1), landed.stream().map(Landed::line).distinct().sorted().toList(), landed.toString());
    assertEquals(1, landed.stream().map(Landed::column).distinct().count(), landed.toString());
  }

  @Test
  void aFrameThatLandsTheSameAsTheLastAddsNothing() {
    List<Landed> landed = flow(program(CLEAR, AT_THE_COLUMN, TWO_ROWS_OF_LDI), PRESS, NONE, NONE, NONE).landed();
    assertEquals(1, landed.size(), landed.toString());
  }

  @Test
  void aCopyThatKeepsTheLayoutAndADrawingStraightToTheScreenLandNothing() {
    assertEquals(List.of(), flow(program(CLEAR, AT_THE_COLUMN, HL_BUFFER, DE_BITMAP, LDIR_FOUR), STEPS).landed());
    assertEquals(List.of(), flow(program(READ_CELL, COLUMN, A_TO_L, H_BITMAP, STORE_FF), STEPS).landed());
  }

  @Test
  void theLandingsOfAllTheBatchesReachTogether() {
    Landed a = new Landed(1, 0x9000, 1, 2, 3), b = new Landed(2, 0x9001, 4, 5, 6);
    ScreenReach r = new ScreenReach(1, false, List.of(), List.of(), List.of(), 1);
    KeyTrace.Reached reached = KeyTrace.followed(new int[KeyFlow.PLACES + 1],
        cells -> new KeyTrace.Reached(List.of(r), 0, List.of(cells.length == 1 ? b : a)));
    assertEquals(List.of(a, b), reached.landed());
    assertEquals(2, reached.reaches().size());
    assertEquals(List.of(), new KeyTrace.Reached(List.of(), 0).landed());
  }
}
