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

import com.fpetrola.z80.method.Timeline;

import java.util.Arrays;
import java.util.function.IntFunction;

/**
 * A table whose records change rows, as the games that sort their sprites do, told by the values alone: in one same tick,
 * three cells or more take what the ones a row further on held, and those what these did.
 */
record SwappedTable(int start, int length, int rows) {
  private static final int SHORTEST = 4, LONGEST = 64, PAIRS = 3, SWAPS = 10, TAKES_PART = 2, CELLS = 0x10000 + LONGEST + 1;

  int end() {
    return start + rows * length;
  }

  boolean holds(int cell) {
    return cell >= start && cell < end();
  }

  /** @param cells the changes of each cell, null for those that never change */
  static SwappedTable in(Timeline timeline, IntFunction<Changes> cells) {
    int[] ticks = new int[LONGEST + 1], last = new int[LONGEST + 1];
    swaps(timeline, cells, SHORTEST, LONGEST, (length, tick, pairs, from, to) -> {
      ticks[length] += last[length] == tick ? 0 : 1;
      last[length] = tick;
    });
    int length = firstOfTheMost(ticks);
    return ticks[length] < SWAPS ? null : ofLength(length, timeline, cells);
  }

  private static SwappedTable ofLength(int length, Timeline timeline, IntFunction<Changes> cells) {
    int[] parts = new int[CELLS], cut = new int[length];
    swaps(timeline, cells, length, length, (same, tick, pairs, from, to) -> {
      for (int i = from; i < to; i++) {
        parts[pairs[i]]++;
        parts[pairs[i] + length]++;
      }
      for (int at = pairs[from] + 1; at <= pairs[to - 1]; at++)
        cut[at % length]--;
    });
    // a row begins where the fewest swaps would be cut in two
    int phase = firstOfTheMost(cut), most = -1, first = 0, rows = 0;
    for (int row = 0; row * length + phase < 0x10000; row++) {
      int begin = row, sum = 0;
      for (int parted; (parted = partsOf(row, phase, length, parts)) >= 0; row++)
        sum += parted;
      if (row > begin && sum > most) {
        most = sum;
        first = begin;
        rows = row - begin;
      }
    }
    return rows < 2 ? null : new SwappedTable(first * length + phase, length, rows);
  }

  /** how many times the cells of a row took part, -1 when none did enough. */
  private static int partsOf(int row, int phase, int length, int[] parts) {
    int sum = 0;
    boolean any = false;
    for (int cell = row * length + phase; cell < Math.min((row + 1) * length + phase, 0x10000); cell++) {
      sum += parts[cell];
      any |= parts[cell] >= TAKES_PART;
    }
    return any ? sum : -1;
  }

  private static int firstOfTheMost(int[] times) {
    int most = 0;
    for (int i = 1; i < times.length; i++)
      if (times[i] > times[most])
        most = i;
    return most;
  }

  private interface Swap {
    /** the first cells of the pairs swapped, in order, within one row. */
    void at(int length, int tick, int[] pairs, int from, int to);
  }

  private static void swaps(Timeline timeline, IntFunction<Changes> cells, int shortest, int longest, Swap swap) {
    int[] now = new int[CELLS], was = new int[CELLS], touched = new int[CELLS], changed = new int[Timeline.CELLS], pairs = new int[Timeline.CELLS];
    boolean[] followed = new boolean[CELLS];
    for (int cell = Timeline.FROM; cell < 0x10000; cell++) {
      Changes changes = cells.apply(cell);
      followed[cell] = changes != null;
      now[cell] = changes == null ? 0 : changes.value(0);
    }
    for (int tick = 1; tick < timeline.ticks(); tick++) {
      int count = 0;
      for (int change = timeline.firstChange(tick); change < timeline.firstChange(tick + 1); change++) {
        int cell = timeline.address(change);
        if (!followed[cell])
          continue;
        changed[count++] = cell;
        was[cell] = now[cell];
        now[cell] = timeline.value(change);
        touched[cell] = tick;
      }
      for (int length = shortest; count >= 2 * PAIRS && length <= longest; length++) {
        int found = 0;
        for (int i = 0; i < count; i++) {
          int cell = changed[i], other = cell + length;
          if (touched[other] == tick && now[cell] == was[other] && now[other] == was[cell])
            pairs[found++] = cell;
        }
        for (int from = 0, to; found >= PAIRS && from < found; from = to) {
          to = from + 1;
          while (to < found && pairs[to] - pairs[from] < length)
            to++;
          if (to - from >= PAIRS && distinct(now, pairs, from, to) >= PAIRS)
            swap.at(length, tick, pairs, from, to);
        }
      }
    }
  }

  private static long distinct(int[] now, int[] cells, int from, int to) {
    return Arrays.stream(cells, from, to).map(cell -> now[cell]).distinct().count();
  }
}
