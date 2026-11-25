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
import com.fpetrola.z80.method.Timeline;

import java.util.Map;

/**
 * WHERE THE SCREEN CHANGED, tick by tick, in the screen's own terms: which of its 32 columns and
 * 192 rows, and how many pixel bytes. The shape of the Spectrum's display file -where a byte of it
 * falls on the picture- is said here and nowhere else.
 */
final class Screen {
  static final int ATTRIBUTES = 0x5800, END = 0x5B00, COLUMNS = 32, ROWS = 192;
  /** The last timeline's screen: the techniques of a run all ask of the same one, and one kept by timeline would keep every timeline, as each screen holds its own. */
  private static Screen last;

  private final Timeline timeline;
  private final int[] columns, pixels;
  private final long[] rows;

  static synchronized Screen of(Timeline timeline) {
    if (last == null || last.timeline != timeline)
      last = new Screen(timeline);
    return last;
  }

  private Screen(Timeline timeline) {
    this.timeline = timeline;
    int ticks = timeline.ticks();
    columns = new int[ticks + 1];
    pixels = new int[ticks + 1];
    rows = new long[(ticks + 1) * 3];
    for (int tick = 0; tick < ticks; tick++)
      for (int change = timeline.firstChange(tick); change < timeline.firstChange(tick + 1) && timeline.address(change) < END; change++) {
        int address = timeline.address(change);
        columns[tick] |= 1 << columnOf(address);
        if (address < ATTRIBUTES) {
          pixels[tick]++;
          mark(tick, rowOf(address));
        } else
          for (int row = (address - ATTRIBUTES >> 5) * 8, last = row + 8; row < last; row++)
            mark(tick, row);
      }
  }

  static int columnOf(int address) {
    return address & 31;
  }

  /** the pixel row of a byte of the display file's pixels. */
  static int rowOf(int address) {
    return address >> 8 & 7 | address >> 2 & 0x38 | address >> 5 & 0xC0;
  }

  private void mark(int tick, int row) {
    rows[tick * 3 + (row >> 6)] |= 1L << (row & 63);
  }

  int pixelsChanged(int tick) {
    return pixels[tick];
  }

  /** the columns that changed in this tick or the next: a drawing may land a tick after what it draws moved. */
  int columnsAround(int tick) {
    return columns[tick] | columns[tick + 1];
  }

  /** one of the three words of 64 rows that changed in this tick or the next. */
  long rowsAround(int tick, int word) {
    return rows[tick * 3 + word] | rows[tick * 3 + 3 + word];
  }

  /** whether a pixel byte changed inside the box, from this tick up to, and not counting, that other one. */
  boolean changedIn(int tick, int before, int column, int columnsWide, int row, int rowsHigh) {
    for (int change = timeline.firstChange(tick), end = timeline.firstChange(Math.min(timeline.ticks(), before)); change < end; change++) {
      int address = timeline.address(change);
      if (address < ATTRIBUTES && columnOf(address) - column >= 0 && columnOf(address) - column < columnsWide
          && rowOf(address) - row >= 0 && rowOf(address) - row < rowsHigh)
        return true;
    }
    return false;
  }

  /**
   * What a technique told the last time, told again when it reads the same facts off the board: the
   * engine does as much for the techniques that read nothing, and a round that changed nothing for
   * this one should cost it nothing either.
   */
  static final class Remembered {
    private java.util.List<?> read;
    private com.fpetrola.z80.method.Technique.Result told;

    com.fpetrola.z80.method.Technique.Result unless(java.util.List<?> reading, java.util.function.Supplier<com.fpetrola.z80.method.Technique.Result> telling) {
      if (!reading.equals(read)) {
        told = telling.get();
        read = reading;
      }
      return told;
    }
  }

  /**
   * HOW A CELL'S VALUE IS READ AS A PLACE: a line with a slope that is a power of two either way and
   * any offset, or the low five bits -a column packed in a screen address-. Then how many columns or
   * rows from there the screen always changes: the size of what is drawn.
   */
  record Line(boolean rows, int slope, int offset, int size) {
    /** numerator and denominator, in the order a tie is settled in: the plainest first. */
    private static final int[][] SLOPES = {{1, 1}, {1, 2}, {2, 1}, {1, 4}, {4, 1}, {1, 8}, {8, 1},
        {-1, 1}, {-1, 2}, {-2, 1}, {-1, 4}, {-4, 1}, {-1, 8}, {-8, 1}};
    static final int PACKED = SLOPES.length;

    static int slopes(boolean rows) {
      return rows ? SLOPES.length : SLOPES.length + 1;
    }

    static int bare(int slope, int value) {
      return slope == PACKED ? value & 31 : Math.floorDiv(value * SLOPES[slope][0], SLOPES[slope][1]);
    }

    int at(int value) {
      return bare(slope, value) + offset;
    }

    static Line of(Fact fact) {
      Map<String, Object> said = fact.proof().evidence();
      return new Line("screen_row".equals(fact.type()), (Integer) said.get("slope"), (Integer) said.get("offset"), (Integer) said.get("size"));
    }

    String said() {
      int[] slant = SLOPES[Math.min(slope, PACKED - 1)];
      String value = slope == PACKED ? "(v & 31)" : (slant[0] < 0 ? "-" : "") + (Math.abs(slant[0]) > 1 ? Math.abs(slant[0]) + " * v" : "v")
          + (slant[1] > 1 ? " / " + slant[1] : "");
      return (rows ? "row = " : "column = ") + value + (offset == 0 ? "" : offset > 0 ? " + " + offset : " - " + -offset)
          + ", " + size + (rows ? " high" : " wide");
    }
  }
}
