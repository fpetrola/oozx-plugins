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

import com.fpetrola.z80.method.DrawnInAMap;
import com.fpetrola.z80.method.DrawnInAMap.Seen;
import com.fpetrola.z80.method.Timeline;

import java.util.Arrays;
import java.util.List;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * THE PLAYER'S PLACE KEPT WHOLE IN ONE CELL: where in a map of the game's own, row after row, of so many columns of eight pixels
 * and rows of so many -Jumping Jack, 32 by 24-. Where the first column and the first row are drawn is taken from where the
 * player was seen, and when no beginning of the map agrees with that there is no reading.
 *
 * @param word   whether the byte after is the high one of the same number
 * @param origin what the cell holds in some first column
 * @param left   the pixel that column is drawn at
 * @param top    the pixel the row of the origin is drawn at
 * @param wide   the player's size, in pixels
 */
public record PlaceInAMap(int cell, boolean word, int width, int height, int origin, int left, int top, int wide, int high) implements PlayerPosition.Kept {
  /** how many times it has to be seen each way, and how many of four of them have to agree, within a column. */
  private static final int SEEN = 3, OF_FOUR = 3, NEAR = 8;

  /** The reading that agrees with where it was seen; of those that agree alike, the one whose rows fit best on the screen. Null when none does. */
  public static PlaceInAMap of(DrawnInAMap drawn) {
    List<Seen> across = drawn.across(), down = drawn.down();
    int width = drawn.width(), height = drawn.height();
    if (across.size() < SEEN || down.size() < SEEN)
      return null;
    PlaceInAMap best = null;
    int most = 0, out = 0;
    for (int first = 0; first < width; first++) {
      int origin = first;
      int[] lefts = across.stream().mapToInt(seen -> seen.from() - 8 * Math.floorMod(seen.held() - origin, width)).toArray(),
          tops = down.stream().mapToInt(seen -> seen.from() - height * Math.floorDiv(seen.held() - origin, width)).toArray();
      int left = middle(lefts), top = middle(tops), agree = near(lefts, left), agreeDown = near(tops, top);
      if (4 * agree < OF_FOUR * lefts.length || 4 * agreeDown < OF_FOUR * tops.length)
        continue;
      int beyond = Math.max(0, -left) + Math.max(0, left + 8 * width - 256);
      if (best == null || agree + agreeDown > most || agree + agreeDown == most && (beyond < out || beyond == out && left < best.left)) {
        most = agree + agreeDown;
        out = beyond;
        int above = Math.floorDiv(top, height); // the rows are counted from the first on the screen
        best = new PlaceInAMap(drawn.cell(), drawn.word(), width, height, origin - width * above, left, top - height * above, middle(across.stream().mapToInt(Seen::size).toArray()), middle(down.stream().mapToInt(Seen::size).toArray()));
      }
    }
    return best;
  }

  private static int middle(int[] numbers) {
    return Arrays.stream(numbers).sorted().toArray()[numbers.length / 2];
  }

  private static int near(int[] numbers, int to) {
    return (int) Arrays.stream(numbers).filter(number -> Math.abs(number - to) <= NEAR).count();
  }

  public int xCell() {
    return cell;
  }

  public int yCell() {
    return cell;
  }

  /** For a column and a row of the map, as {@link #trail} gives them. */
  public int[] box(int column, int row) {
    int from = left + 8 * column, first = Math.floorDiv(from, 8);
    return new int[]{first, Math.floorDiv(from + wide - 1, 8) - first + 1, top + height * row, high};
  }

  private int part(int held, boolean ofTheRow) {
    return ofTheRow ? Math.floorDiv(held - origin, width) : Math.floorMod(held - origin, width);
  }

  public int[] trail(Timeline timeline, boolean ofTheRow) {
    int[] low = timeline.trail(cell), high = word ? timeline.trail(cell + 1) : new int[low.length];
    return IntStream.range(0, low.length).map(tick -> part(high[tick] << 8 | low[tick], ofTheRow)).toArray();
  }

  public int[] boxIn(IntUnaryOperator memory) {
    int held = memory.applyAsInt(cell) & 0xff | (word ? (memory.applyAsInt(cell + 1) & 0xff) << 8 : 0);
    return box(part(held, false), part(held, true));
  }
}
