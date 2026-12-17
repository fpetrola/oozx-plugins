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
 * Not told apart yet: a line drawn again with every room that never changes while the room is played. Jet Set Willy
 * II writes the room's name under the room, and that line is taken as where the game is played.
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
    int top = reached[2] / 8, bottom = reached[3] / 8, left = reached[0], right = reached[1];
    // each row across the columns the player gets to, each column down the rows they get to
    double[] rows = new double[24], columns = new double[32];
    for (int line = 0; line < 24; line++)
      rows[line] = part(drawn, line, 0, left, right, walked);
    for (int column = 0; column < 32; column++)
      columns[column] = part(drawn, column, 1, top, bottom, walked);
    // The lines the player gets to are where the game is played; a line drawn again with a single room walked out of
    // is next to never. A line is where the game is played when, in proportion, it is nearer the first than the second.
    double[] sure = new double[bottom - top + 1 + right - left + 1];
    for (int line = top; line <= bottom; line++)
      sure[line - top] = rows[line];
    for (int column = left; column <= right; column++)
      sure[bottom - top + 1 + column - left] = columns[column];
    java.util.Arrays.sort(sure);
    double split = Math.sqrt(sure[sure.length / 2] / walked);
    while (top > 0 && rows[top - 1] > split)
      top--;
    while (bottom < 23 && rows[bottom + 1] > split)
      bottom++;
    while (left > 0 && columns[left - 1] > split)
      left--;
    while (right < 31 && columns[right + 1] > split)
      right++;
    return new int[]{left, right, top * 8, bottom * 8 + 7};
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
