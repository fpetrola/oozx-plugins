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

/**
 * WHERE THE GAME IS PLAYED, BY WHAT A ROOM LEFT DRAWS AGAIN. Where the game is played is a rectangle with no gap in
 * it, and where the player gets to is in it for sure -where their corner gets, not what is drawn of them: a drawing
 * as tall as Antiriad's, measured once, reaches into the panel-. From there each side of the rectangle is pushed out
 * a whole line at a time, a row or a column, while the line is where the game is played; the first that is not ends
 * that side, as there is no gap. A line is where the game is played when it is drawn again with a good part of the
 * rooms walked out of -the tick before, the tick of it or the tick after, as {@link WaysOut} takes a room drawn just
 * before or after the player is moved-: a panel changes too, a score, a bar, but hardly ever because a room was
 * left, and the frame round it never. A line is where the game is played when its part is, in proportion, nearer
 * the part of the lines the player gets to -their median- than the part of a line drawn again with a single room
 * left: over the geometric mean of the two. Saboteur's ceiling, drawn again with two rooms of five, is in; Bruce
 * Lee's score, drawn with one of twenty-five, is out. A room left with no side, a death or the game drawn anew, draws the panel too
 * and says nothing.
 * <p>
 * A room's name is drawn again with every room too, but it changes only then: a line is where the game is played
 * when it also changes while the room is played, now and then at least, in the same proportion against the lines the
 * player gets to and a line that changed so once. And the lines the player gets to must be so too: Zorro jumps over
 * the score, which no room draws again.
 */
public final class RedrawnArea {
  private RedrawnArea() {
  }

  /** first and last column, first and last pixel line, as {@link WaysOut#area()}. */
  public static int[] of(Timeline timeline, WaysOut out) {
    int[] reached = out.reached();
    int ticks = timeline.ticks();
    if (reached[0] > reached[1] || reached[2] > reached[3])
      return out.area();
    boolean[] near = new boolean[ticks];
    int walked = 0;
    for (int at = 1; at < ticks; at++)
      if (out.side(at) >= 0) {
        walked++;
        for (int by = Math.max(0, at - 1); by <= Math.min(ticks - 1, at + 1); by++)
          near[by] = true;
      }
    if (walked == 0)
      return out.area();
    // how many rooms walked out of draw each cell again: a cell drawn on the three ticks around one counts it once
    int[] drawn = new int[768], lastWalk = new int[768];
    java.util.Arrays.fill(lastWalk, -1);
    int walk = -1;
    // the first tick holds all that was drawn before the game's clock began to run, and is no room walked out of
    for (int at = 1; at < ticks; at++) {
      if (near[at] && !near[at - 1])
        walk++;
      if (!near[at])
        continue;
      for (int change = timeline.firstChange(at); change < timeline.firstChange(at + 1); change++) {
        int address = timeline.address(change);
        if (address < 0x4000 || address >= 0x5B00)
          continue;
        int cell = cellOf(address);
        if (lastWalk[cell] != walk) {
          lastWalk[cell] = walk;
          drawn[cell]++;
        }
      }
    }
    // the cells that change in each visit to a room after the room is drawn, while it is played
    java.util.List<java.util.BitSet> later = new java.util.ArrayList<>();
    later.add(new java.util.BitSet(768));
    for (int at = 1; at < ticks; at++) {
      if (out.side(at) >= 0)
        later.add(new java.util.BitSet(768));
      if (near[at])
        continue;
      java.util.BitSet visit = later.get(later.size() - 1);
      for (int change = timeline.firstChange(at); change < timeline.firstChange(at + 1); change++) {
        int address = timeline.address(change);
        if (address >= 0x4000 && address < 0x5B00)
          visit.set(cellOf(address));
      }
    }
    int[] area = {reached[2] / 8, reached[3] / 8, reached[0], reached[1]};
    // A line is measured along the rectangle as it is: when a side moves the lines are measured again along it, until
    // no side moves. Saboteur's player walks six rows; along them alone the columns at its sides hardly ever change.
    for (int round = 0; round < 24 + 32; round++) {
      int[] before = area.clone();
      area = pushed(area, drawn, later, walked);
      if (java.util.Arrays.equals(before, area))
        break;
    }
    return new int[]{area[2], area[3], area[0] * 8, area[1] * 8 + 7};
  }

  /** the rectangle {top, bottom, left, right} in cells with its sides pulled in from lines that are not where the game is played, then pushed out over lines that are. */
  private static int[] pushed(int[] area, int[] drawn, java.util.List<java.util.BitSet> later, int walked) {
    int top = area[0], bottom = area[1], left = area[2], right = area[3];
    // each row across the columns of the rectangle, each column down its rows
    double[] rows = new double[24], columns = new double[32], rowsLive = new double[24], columnsLive = new double[32];
    for (int line = 0; line < 24; line++) {
      rows[line] = part(drawn, line, 0, left, right, walked);
      rowsLive[line] = living(later, line, 0, left, right);
    }
    for (int column = 0; column < 32; column++) {
      columns[column] = part(drawn, column, 1, top, bottom, walked);
      columnsLive[column] = living(later, column, 1, top, bottom);
    }
    // The lines the player gets to are where the game is played; a line drawn again with a single room walked out of
    // is next to never. A line is where the game is played when, in proportion, it is nearer the first than the second.
    // Rows against rows and columns against columns: a row is as long as the player goes across, a column as the player
    // goes up and down, and the longer a line the more often something changes in it.
    double rowsDrawn = Math.sqrt(median(rows, top, bottom) / walked), columnsDrawn = Math.sqrt(median(columns, left, right) / walked);
    // And the same with the part of the visits to a room in which a line changes after the room is drawn: a room's name
    // changes only when the room does -Jet Set Willy II, three visits in a hundred; Technician Ted, none-, the edges of
    // a room now and then while it is played -Saboteur's ceiling, three visits in ten-.
    double rowsLiving = Math.sqrt(median(rowsLive, top, bottom) / walked), columnsLiving = Math.sqrt(median(columnsLive, left, right) / walked);
    java.util.function.IntPredicate row = line -> rows[line] > rowsDrawn && rowsLive[line] > rowsLiving;
    java.util.function.IntPredicate column = at -> columns[at] > columnsDrawn && columnsLive[at] > columnsLiving;
    // Where the player gets to is where the game is played but for a line that is not: Zorro jumps over the score.
    while (top < bottom && !row.test(top))
      top++;
    while (bottom > top && !row.test(bottom))
      bottom--;
    while (left < right && !column.test(left))
      left++;
    while (right > left && !column.test(right))
      right--;
    while (top > 0 && row.test(top - 1))
      top--;
    while (bottom < 23 && row.test(bottom + 1))
      bottom++;
    while (left > 0 && column.test(left - 1))
      left--;
    while (right < 31 && column.test(right + 1))
      right++;
    return new int[]{top, bottom, left, right};
  }

  /** the part of the visits to a room in which a row (0) or a column (1) changes, from..to along it, after the room is drawn */
  private static double living(java.util.List<java.util.BitSet> later, int at, int ofTheColumn, int from, int to) {
    int living = 0;
    for (java.util.BitSet visit : later)
      for (int along = from; along <= to; along++)
        if (visit.get(ofTheColumn == 0 ? at * 32 + along : along * 32 + at)) {
          living++;
          break;
        }
    return (double) living / later.size();
  }

  /** the median of the lines from..to */
  private static double median(double[] lines, int from, int to) {
    double[] sure = java.util.Arrays.copyOfRange(lines, from, to + 1);
    java.util.Arrays.sort(sure);
    return sure[sure.length / 2];
  }

  /** the part of the rooms walked out of that draw again a row (0) or a column (1), cell by cell along from..to. */
  private static double part(int[] drawn, int at, int ofTheColumn, int from, int to, int walked) {
    long sum = 0;
    for (int along = from; along <= to; along++)
      sum += drawn[ofTheColumn == 0 ? at * 32 + along : along * 32 + at];
    return (double) sum / (to - from + 1) / walked;
  }

  private static int cellOf(int address) {
    if (address >= 0x5800)
      return address - 0x5800;
    int at = address - 0x4000, line = (at >> 8 & 7) | (at >> 2 & 0x38) | (at >> 5 & 0xC0);
    return line / 8 * 32 + (at & 31);
  }
}
