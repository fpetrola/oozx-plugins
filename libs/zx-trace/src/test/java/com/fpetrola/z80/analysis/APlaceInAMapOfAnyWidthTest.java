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

import com.fpetrola.z80.analysis.CellTrials.Outcome;
import com.fpetrola.z80.analysis.CellTrials.Role;
import com.fpetrola.z80.analysis.CellTrials.Seen;
import com.fpetrola.z80.analysis.CellTrials.Tried;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** A cell that is an address in a map of its own: how wide the map is comes from how the game itself moves the cell. */
class APlaceInAMapOfAnyWidthTest {
  private static final int FRAMES = 1200;

  /** Walked at random over a map: by columns, and by rows now and then; {column, row} each frame. */
  private static int[][] walked(int width, int rows) {
    Random random = new Random(width);
    int[][] at = new int[FRAMES][];
    int column = width / 2, row = rows / 2;
    for (int f = 0; f < FRAMES; f++) {
      int what = random.nextInt(8), way = random.nextBoolean() ? 1 : -1;
      if (what < 3) column = Math.max(0, Math.min(width - 1, column + way));
      if (what == 7) row = Math.max(0, Math.min(rows - 1, row + way));
      at[f] = new int[]{column, row};
    }
    return at;
  }

  private static int[] words(int[][] at, int width, int base) {
    return java.util.Arrays.stream(at).mapToInt(place -> base + place[0] + width * place[1]).toArray();
  }

  private static int[] low(int[] words) {
    return java.util.Arrays.stream(words).map(word -> word & 0xff).toArray();
  }

  private static int[] high(int[] words) {
    return java.util.Arrays.stream(words).map(word -> word >> 8 & 0xff).toArray();
  }

  @Test
  void theRowIsTheStepTheGameRepeatsMostBothWays() {
    for (int width : new int[]{30, 32, 40}) {
      int[] words = words(walked(width, 17), width, 0xE0C0);
      assertArrayEquals(new int[]{width}, CellTrials.rowSteps(low(words), high(words)));
    }
  }

  @Test
  void aCellThatOnlyGoesByOneOrOneWayHasNone() {
    int[] column = java.util.Arrays.stream(walked(200, 1)).mapToInt(place -> place[0]).toArray(), falls = new int[FRAMES];
    for (int f = 0; f < FRAMES; f++)
      falls[f] = f * 30 & 0xff;
    assertEquals(0, CellTrials.rowSteps(column, new int[FRAMES]).length);
    assertEquals(0, CellTrials.rowSteps(falls, new int[FRAMES]).length);
  }

  /** The byte after may be anything: Jumping Jack's is a counter. */
  @Test
  void theByteAfterIsPartOfItOnlyWhenItGoesAsItsHighOne() {
    int[] words = words(walked(30, 17), 30, 0xE0C0), counter = new int[FRAMES];
    for (int f = 0; f < FRAMES; f++)
      counter[f] = f / 9 & 0xff;
    assertEquals(true, CellTrials.isAWord(low(words), high(words)));
    assertEquals(false, CellTrials.isAWord(low(words), counter));
    assertEquals(false, CellTrials.isAWord(low(words), new int[FRAMES]), "it never changes: nothing says it is");
    assertArrayEquals(new int[]{30}, CellTrials.rowSteps(low(words), counter));
  }

  @Test
  void aRowAddedCarriesToTheHighByte() {
    int[] memory = {0xF0, 0xE0, 0x55};
    RewindableReplay.addToWord(memory, 0, 30);
    assertArrayEquals(new int[]{0x0E, 0xE1, 0x55}, memory);
    RewindableReplay.addToWord(memory, 0, -30);
    assertArrayEquals(new int[]{0xF0, 0xE0, 0x55}, memory);
  }

  private static Outcome outcome(int... shifts) {
    List<Seen> seen = new ArrayList<>();
    for (int i = 0; i < shifts.length; i += 2)
      seen.add(new Seen(shifts[i], shifts[i + 1], 1));
    return new Outcome(false, seen, false, List.of());
  }

  /** Up or down always the same, that may be more than one line of text, and nothing aside. */
  @Test
  void aRowTakesTheDrawingUpOrDownWithoutTakingItAside() {
    assertEquals(8, CellTrials.heightOfARow(30, List.of(outcome(0, 8, 0, 8), outcome(0, -8))));
    assertEquals(24, CellTrials.heightOfARow(32, List.of(outcome(0, 24), outcome(0, -24, 3, 5))));
    assertEquals(-8, CellTrials.heightOfARow(30, List.of(outcome(0, -8), outcome(0, 8))));
    assertEquals(0, CellTrials.heightOfARow(32, List.of(outcome(-8, 8, -8, 8), outcome(8, -8))), "Saboteur by 32: a row and two columns");
    assertEquals(0, CellTrials.heightOfARow(30, List.of(outcome(0, 8), outcome(0, 0))), "seen once");
    assertEquals(0, CellTrials.heightOfARow(30, List.of(outcome(0, 8), outcome(0, 8))), "not the other way when taken away");
  }

  @Test
  void aRowOfItsOwnThatIsNotSeenEnoughLeavesTheXItWas() {
    assertEquals(Role.BOTH, CellTrials.withRows(List.of(Role.BOTH, Role.BOTH, Role.BOTH, Role.X)).role());
    assertEquals(Role.X, CellTrials.withRows(List.of(Role.BOTH, Role.BOTH, Role.X, Role.X, Role.X)).role());
  }

  @Test
  void theColumnAndTheRowKeptApartAreFound() {
    int[][] at = walked(30, 17);
    int[] words = words(at, 30, 0xE0C0), columns = java.util.Arrays.stream(at).mapToInt(place -> place[0] + 2).toArray(),
        rows = java.util.Arrays.stream(at).mapToInt(place -> place[1]).toArray(), other = java.util.Arrays.stream(walked(31, 9)).mapToInt(place -> place[0]).toArray();
    // of two that hold the same, the nearest to the word
    Map<Integer, int[]> cells = new java.util.TreeMap<>(Map.of(0x9000, rows, 0x9C40, rows, 0x9C41, columns, 0x9C44, other, 0x9C42, low(words)));
    CellTrials.Parts parts = CellTrials.parts(0x9C42, words, 30, cells);
    assertEquals(new CellTrials.Parts(0x9C41, 0x9C40), parts);
    cells.remove(0x9C41);
    assertNull(CellTrials.parts(0x9C42, words, 30, cells));
  }

  private static PlayerChoice.Said said(CellTrials.Grid grid) {
    Tried word = new Tried(0x9C42, Role.BOTH, 8, 8, 1, 900, .8, 20, 24);
    return PlayerChoice.said(new CellTrials.Pass(List.of(word), List.of(), Map.of(), Map.of(0x9C42, grid)), Set.of());
  }

  @Test
  void theColumnAndTheRowAreSaidAndWithoutThemTheWordWithItsWidth() {
    PlayerChoice.Said both = said(new CellTrials.Grid(30, 8, new CellTrials.Parts(0x9C41, 0x9C40))), alone = said(new CellTrials.Grid(30, 8, null));
    assertEquals(List.of(0x9C41, 0x9C40, false), List.of(both.x(), both.y(), both.ofItsOwnMap()));
    assertEquals(List.of(0x9C42, 0x9C42, true), List.of(alone.x(), alone.y(), alone.ofItsOwnMap()));
    assertEquals("misma celda; es un lugar en un mapa de 30 columnas", alone.note());
  }
}
