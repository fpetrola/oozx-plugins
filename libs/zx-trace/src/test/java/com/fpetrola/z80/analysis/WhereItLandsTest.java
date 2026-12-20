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

/** Where on the screen what a copy brings with no axis falls, pass by pass of the copy: the column and the line of pixels. */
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

  /** a toggle at 9100: the first part runs in one frame and the second in the next, as a loop not tied to the frame. */
  static final int[] TOGGLE = {0x3A, 0x00, 0x91, 0xEE, 0x01, 0x32, 0x00, 0x91}; // LD A,(9100), XOR 1, LD (9100),A
  static final IntUnaryOperator[] TWICE = {PRESS, NONE, NONE, NONE, PRESS, NONE, NONE, NONE, PRESS, NONE, NONE, NONE};

  static int[] join(int[]... parts) {
    return java.util.stream.Stream.of(parts).flatMapToInt(java.util.Arrays::stream).toArray();
  }

  @Test
  void aSpriteDrawnInTwoFramesAndCopiedAfterLandsWhole() {
    int[] bottom = {0x3A, 0x00, 0x90, 0xE6, 0x03, 0xC6, 0x1E, 0x6F, 0x26, 0x98, 0x36, 0xFF}; // the byte a row of the buffer down
    int[] top = join(CLEAR, AT_THE_COLUMN);
    int[] second = join(bottom, TWO_ROWS_OF_LDI);
    int[] body = join(TOGGLE, new int[]{0x28, top.length + 2}, top, new int[]{0x18, second.length}, second);
    List<Landed> landed = flow(program(body), TWICE).landed();
    assertTrue(landed.size() >= 3, landed.toString());
    for (Landed l : landed.subList(1, landed.size())) { // the first copy of each instruction brings nothing
      assertEquals(0, l.line(), landed.toString());
      assertEquals(1, l.bottom(), landed.toString());
      assertEquals(l.value() & 3, l.column(), landed.toString());
      assertEquals(l.column(), l.right(), landed.toString());
      assertEquals(1, l.frame() % 2, landed.toString()); // copied in the frame the bottom is drawn
    }
  }

  @Test
  void aCopyThatCrossesTheChangeOfFrameLandsAsOneBox() {
    int[] tall = {0x7D, 0xC6, 0x1E, 0x6F, 0x36, 0xFF};
    int[] first = join(CLEAR, AT_THE_COLUMN, tall, new int[]{0x21, 0x00, 0x98, 0x11, 0x00, 0x40}); // the first row of the buffer to 4000
    int[] second = {0x21, 0x1E, 0x98, 0x11, 0x00, 0x41};                                          // the second to 4100, the next frame
    int[] copy = {0xED, 0xA0, 0xED, 0xA0, 0xED, 0xA0, 0xED, 0xA0};
    int[] body = join(TOGGLE, new int[]{0x28, first.length + 2}, first, new int[]{0x18, second.length}, second, copy);
    List<Landed> landed = flow(program(body), TWICE).landed();
    assertTrue(landed.size() >= 3, landed.toString());
    for (Landed l : landed.subList(1, landed.size())) { // the first pass: each instruction's first copy brings nothing
      assertEquals(0, l.line(), landed.toString());
      assertEquals(1, l.bottom(), landed.toString());
      assertEquals(l.value() & 3, l.column(), landed.toString());
      assertEquals(l.column(), l.right(), landed.toString());
      assertEquals(0, l.frame() % 2, landed.toString()); // noted at the frame the pass started
    }
  }

  /** the second row of the buffer to 4100 first and then the first to 4000: the copy goes up the screen. */
  static final int[] TWO_ROWS_UP = {0x21, 0x1E, 0x98, 0x11, 0x00, 0x41, 0x06, 0x02, // LD HL,981E, LD DE,4100, LD B,2
      0xC5, 0xED, 0xA0, 0xED, 0xA0, 0xED, 0xA0, 0xED, 0xA0,                         // PUSH BC, LDI x4
      0xEB, 0x01, 0xFC, 0xFE, 0x09, 0xEB, 0x01, 0xDE, 0xFF, 0x09, 0xC1, 0x10, 0xEA}; // DE -= 104, HL -= 22, POP BC, DJNZ

  @Test
  void aCopyThatGoesUpTheScreenLandsAsOneBox() {
    int[] tall = {0x7D, 0xC6, 0x1E, 0x6F, 0x36, 0xFF};
    List<Landed> landed = flow(program(CLEAR, AT_THE_COLUMN, tall, TWO_ROWS_UP), STEPS).landed();
    assertTrue(landed.size() >= 3, landed.toString());
    for (Landed l : landed.subList(1, landed.size())) {
      assertEquals(0, l.line(), landed.toString());
      assertEquals(1, l.bottom(), landed.toString());
      assertEquals(l.value() & 3, l.column(), landed.toString());
      assertEquals(l.column(), l.right(), landed.toString());
    }
  }

  @Test
  void theLastPassIsNotedWhenTheLandingsAreAskedFor() {
    KeyFlow flow = flow(program(CLEAR, AT_THE_COLUMN, TWO_ROWS_OF_LDI), STEPS);
    List<Landed> landed = flow.landed();
    Landed last = landed.get(landed.size() - 1);
    assertEquals(STEPS.length - 1, last.frame(), landed.toString()); // the pass of the last frame, never followed by another
    assertEquals(last.value() & 3, last.column(), landed.toString());
    assertEquals(landed, flow.landed());
  }
}
