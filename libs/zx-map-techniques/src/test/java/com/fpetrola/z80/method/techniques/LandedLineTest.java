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

package com.fpetrola.z80.method.techniques;

import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Trace.Landed;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/** The line from what a cell holds to where what a copy brought for it landed: the reckoning of {@link ScreenAxis} over the box. */
class LandedLineTest {
  static final int X = 0xED80, Y = 0xED81, POINTER = 0xED7E;

  /**
   * A sprite 2 bytes wide and 24 lines high, at column x and line y + 40, copied from a buffer of 30 a row: three frames in
   * four the copy brings all of it, the fourth only a piece -its last 4 lines-, as a copy drawn by strips does.
   */
  static List<Landed> sprite(int cell, boolean xMoves) {
    List<Landed> landed = new ArrayList<>();
    for (int f = 0; f < 60; f++) {
      int x = xMoves ? 3 + f % 20 : 10, y = (xMoves ? 20 : 3 + 3 * (f % 20)) + 40, value = xMoves ? x : y - 40;
      landed.add(f % 4 == 3 ? new Landed(f, cell, value, x, y + 20, x + 1, y + 23) : new Landed(f, cell, value, x, y, x + 1, y + 23));
    }
    return landed;
  }

  @Test
  void anXCopiedByPiecesIsAColumn() {
    List<Landed> landed = sprite(X, true);
    Fact column = LandedLine.of(X, landed, false);
    assertNotNull(column);
    assertEquals("screen_column", column.type());
    assertEquals(0, column.proof().evidence().get("offset"));
    assertEquals("where it lands", column.technique());
    assertNull(LandedLine.of(X, landed, true));
  }

  @Test
  void aYCopiedByPiecesIsARow() {
    List<Landed> landed = sprite(Y, false);
    Fact row = LandedLine.of(Y, landed, true);
    assertNotNull(row);
    assertEquals("screen_row", row.type());
    assertEquals(40, row.proof().evidence().get("offset"));
    assertNull(LandedLine.of(Y, landed, false));
  }

  @Test
  void aPointerWithNoLineIsNeither() {
    List<Landed> landed = new ArrayList<>();
    for (Landed l : sprite(POINTER, true))
      landed.add(new Landed(l.frame(), POINTER, l.frame() * 37 & 0xff, l.column(), l.line(), l.right(), l.bottom()));
    assertNull(LandedLine.of(POINTER, landed, false));
    assertNull(LandedLine.of(POINTER, landed, true));
  }

  @Test
  void aCellThatNeverTakesTheBoxFurtherThanItsOwnSizeIsNoPlace() {
    List<Landed> landed = new ArrayList<>();
    for (int f = 0; f < 60; f++) {
      int v = f % 5;
      landed.add(new Landed(f, X, v, v, 60, v + 7, 83));
    }
    assertNull(LandedLine.of(X, landed, false));
  }

  @Test
  void aBoxIsCountedAlongAllOfItAndNotOnlyAtItsEdge() {
    List<Landed> landed = new ArrayList<>();
    for (int f = 0; f < 40; f++) { // the copy starts the sprite 0, 4 or 8 lines above where the line is, every box 24 high
      int v = 3 * (f % 20) + 3, top = v + 40 - 4 * (f % 3);
      landed.add(new Landed(f, Y, v, 10, top, 11, top + 23));
    }
    Fact row = LandedLine.of(Y, landed, true);
    assertNotNull(row);
    assertEquals(40, row.proof().evidence().get("offset"));
  }

  @Test
  void aBoxAsLargeAsTheScreenNowAndThenDoesNotSpoilTheCell() {
    List<Landed> landed = new ArrayList<>(sprite(X, true));
    for (int f = 60; f < 63; f++)
      landed.add(new Landed(f, X, f & 0xff, 0, 0, 31, 191));
    assertNotNull(LandedLine.of(X, landed, false));
  }

  @Test
  void aValueThatGoesRoundIsReadAsAByteDoes() {
    List<Landed> landed = new ArrayList<>();
    for (int f = 0; f < 40; f++) { // half the changes at 255, column -1, drawn cut at column 0
      int v = f % 2 == 0 ? 255 : f % 20 + 2;
      landed.add(v == 255 ? new Landed(f, X, v, 0, 50, 1, 60) : new Landed(f, X, v, v, 50, v + 2, 60));
    }
    Fact column = LandedLine.of(X, landed, false); // three wide: the line is the band its boxes all hold, from column v + 1
    assertNotNull(column);
    assertEquals(1, column.proof().evidence().get("offset"));
  }

  @Test
  void tooFewValuesOrTooFewChangesAreNoLine() {
    List<Landed> three = new ArrayList<>(), held = new ArrayList<>();
    for (int f = 0; f < 60; f++) {
      int v = 3 + 10 * (f % 3);
      three.add(new Landed(f, X, v, v, 50, v + 1, 60));
      int w = 3 + f / 4; // 15 values, each landed four times: 15 changes
      held.add(new Landed(f, X, w, w, 50 + f % 4, w + 1, 60));
    }
    assertNull(LandedLine.of(X, three, false));
    assertNull(LandedLine.of(X, held, false));
  }

  @Test
  void theLandingsOfOtherCellsAreNotLookedAt() {
    List<Landed> landed = new ArrayList<>(sprite(X, true));
    for (Landed l : sprite(Y, false))
      landed.add(new Landed(l.frame(), POINTER, l.value(), l.column(), l.line(), l.right(), l.bottom()));
    assertNotNull(LandedLine.of(X, landed, false));
    assertNull(LandedLine.of(X, landed, true));
  }

  @Test
  void boxesFarLargerThanTheUsualOneDoNotHoldEveryLineForTheCell() {
    List<Landed> landed = new ArrayList<>();
    int f = 0;
    for (int i = 0; i < 30; i++, f++) { // a column v in 25 of 30, elsewhere in the rest: 0,83, no line
      int v = 2 + i % 20, at = i % 6 == 5 ? (v + 13) % 28 : v;
      landed.add(new Landed(f, X, v, at, 50, at + 1, 60));
      if (i % 3 != 2) { // and 20 boxes as wide as the screen, which hold any column
        landed.add(new Landed(f, X, 100 + i, 0, 50, 31, 60));
        f++;
      }
    }
    assertNull(LandedLine.of(X, landed, false));
  }

  @Test
  void landingsTheLineMissesDoNotTakeTheDrawingFurther() {
    List<Landed> landed = new ArrayList<>();
    for (int f = 0; f < 60; f++) { // as ED81 at 240 and 248: two landings far from the line, kept in place otherwise
      int v = f == 20 ? 240 : f == 40 ? 248 : f % 5;
      landed.add(new Landed(f, Y, v, 10, 60 + (v < 5 ? v : 0), 11, 83 + (v < 5 ? v : 0)));
    }
    assertNull(LandedLine.of(Y, landed, true));
  }
}
