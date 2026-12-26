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

  /** the first cells of the facts, each with what its proof says under that name, one line for a report. */
  static String named(java.util.List<Fact> facts, String what) {
    StringBuilder line = new StringBuilder();
    for (Fact fact : facts.subList(0, Math.min(facts.size(), 24)))
      line.append(String.format(" %04X %s;", fact.lo(), fact.proof().evidence().get(what)));
    return facts.isEmpty() ? "" : "  " + line.toString().trim() + (facts.size() > 24 ? " ..." : "") + "\n";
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
   * HOW A CELL'S VALUE IS READ AS A PLACE: a line with a slope that is a power of two either way -or three, by pixels, when asked- and
   * any offset, or packed in a screen address: a column in the low five bits of its low byte, a row
   * in its high byte together with the low one, the cell before -Technician Ted keeps only the
   * address of his place in a copy of the screen-. Then how many columns or rows from there the
   * screen always changes: the size of what is drawn.
   */
  record Line(boolean rows, int slope, int offset, int size) {
    /** numerator and denominator, in the order a tie is settled in: the plainest first. */
    private static final int[][] SLOPES = {{1, 1}, {1, 2}, {2, 1}, {1, 4}, {4, 1}, {1, 8}, {8, 1},
        {-1, 1}, {-1, 2}, {-2, 1}, {-1, 4}, {-4, 1}, {-1, 8}, {-8, 1}};
    static final int PACKED = SLOPES.length;

    static final int SLOPES_AND_PACKED = SLOPES.length + 1;

    /**
     * slopes of three, past the packed one so that no reckoning by columns meets them unless it asks: by pixels 3/2 and 3
     * -Switchblade's 5D01 and 5D2A against a box exact to the pixel-, and the same by columns of eight pixels, 3/16 and 3/8.
     * The screen axis by columns never asks for them: what it tells stays as it was.
     */
    private static final int[][] OF_THREE = {{3, 2}, {3, 1}, {-3, 2}, {-3, 1}, {3, 16}, {3, 8}, {-3, 16}, {-3, 8}};
    static final int OF_THREE_BY_PIXELS = PACKED + 1, OF_THREE_BY_COLUMNS = PACKED + 5, ALL = PACKED + 1 + OF_THREE.length;

    private static int[] slant(int slope) {
      return slope < PACKED ? SLOPES[slope] : OF_THREE[slope - PACKED - 1];
    }

    /** the value as the slope reads it, unpacked and with no offset: "3 * v / 2". */
    static String formula(int slope) {
      int[] slant = slant(slope);
      return (slant[0] < 0 ? "-" : "") + (Math.abs(slant[0]) > 1 ? Math.abs(slant[0]) + " * v" : "v") + (slant[1] > 1 ? " / " + slant[1] : "");
    }

    /** the value as this slope reads it: the byte, or the word of the byte over the cell before when a row is packed. */
    static int read(boolean rows, int slope, int value, int before) {
      return rows && slope == PACKED ? value << 8 | before : value;
    }

    static int bare(boolean rows, int slope, int read) {
      if (slope == PACKED)
        return rows ? rowOf(read) : read & 31;
      int[] slant = slant(slope);
      return Math.floorDiv(read * slant[0], slant[1]);
    }

    /** the pixels the place moves for each unit of the value; packed, for each unit of its lowest bits. */
    static double pixelsAStep(boolean rows, int slope) {
      int across = rows ? 1 : 8;
      return slope == PACKED ? across : across * (double) slant(slope)[0] / slant(slope)[1];
    }

    int at(int read) {
      return bare(rows, slope, read) + offset;
    }

    /** what the cell holds now in the memory given, as this line reads it. */
    int now(java.util.function.IntUnaryOperator memory, int cell) {
      int value = memory.applyAsInt(cell) & 0xff;
      return rows && slope == PACKED ? read(true, slope, value, memory.applyAsInt(cell - 1) & 0xff) : value;
    }

    /** the cell's values tick by tick as this line reads them. */
    int[] trail(Timeline timeline, int cell) {
      int[] trail = timeline.trail(cell);
      if (rows && slope == PACKED)
        for (int tick = 0, before[] = timeline.trail(cell - 1); tick < trail.length; tick++)
          trail[tick] = read(true, slope, trail[tick], before[tick]);
      return trail;
    }

    static Line of(Fact fact) {
      Map<String, Object> said = fact.proof().evidence();
      return new Line("screen_row".equals(fact.type()), (Integer) said.get("slope"), (Integer) said.get("offset"), (Integer) said.get("size"));
    }

    String said() {
      String value = slope == PACKED ? rows ? "the row of the screen address (v, the cell before)" : "(v & 31)" : formula(slope);
      return (rows ? "row = " : "column = ") + value + (offset == 0 ? "" : offset > 0 ? " + " + offset : " - " + -offset)
          + ", " + size + (rows ? " high" : " wide");
    }
  }
}
