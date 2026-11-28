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
 * WHEN THE PLAYER LEAVES A ROOM, from where they are kept alone. When the column or the row goes
 * from one end of its range to the other, having last stepped towards that end and coming in where
 * they went out -no further along that side than a step-, the room was walked out of by that side.
 * When the whole screen is drawn again with no such leap near -a death, a lift, a teleport- the room
 * was left too, and nothing says by where.
 */
public final class WaysOut {
  /** Pixel bytes changed in a tick from which the whole screen was drawn again. */
  private static final int REDRAWN = 1024;
  /** The sides a room is walked out by, in the order every table of four is kept in: right, left, down, up. */
  public static final int[] ACROSS = {1, -1, 0, 0}, DOWN = {0, 0, 1, -1};

  private final int[] column, row, area;
  private final byte[] side;
  private final boolean[] left;

  public WaysOut(Timeline timeline, PlayerPosition.Kept kept) {
    int ticks = timeline.ticks();
    column = new int[ticks];
    row = new int[ticks];
    side = new byte[ticks];
    left = new boolean[ticks];
    java.util.Arrays.fill(side, (byte) -1);
    int[] xs = kept.trail(timeline, false), ys = kept.trail(timeline, true), pixels = new int[ticks];
    int[] least = {Integer.MAX_VALUE, Integer.MAX_VALUE}, most = {Integer.MIN_VALUE, Integer.MIN_VALUE};
    for (int at = 0; at < ticks; at++) {
      int[] box = kept.box(xs[at], ys[at]);
      column[at] = box[0];
      row[at] = box[2];
      for (int change = timeline.firstChange(at); change < timeline.firstChange(at + 1) && timeline.address(change) < 0x5800; change++)
        pixels[at]++;
      if (at > 0 && stepped(at) && onScreen(at)) {
        least[0] = Math.min(least[0], column[at]);
        most[0] = Math.max(most[0], column[at]);
        least[1] = Math.min(least[1], row[at]);
        most[1] = Math.max(most[1], row[at]);
      }
    }
    int[] size = ticks == 0 ? new int[4] : kept.box(xs[0], ys[0]);
    area = new int[]{Math.max(0, least[0]), Math.min(31, most[0] + size[1] - 1), Math.max(0, least[1]) & ~7, Math.min(191, most[1] + size[3] - 1) | 7};
    // A place the player never walked to, or off the screen, is no place: some games put the player away, off where the game
    // is played, while the next room is drawn -King's Valley's row 226, Switchblade's column 33-. They are where they were until they are put back, and the way out is from there to there.
    boolean[] away = new boolean[ticks];
    for (int at = 1; at < ticks; at++)
      if (column[at] < least[0] || column[at] > most[0] || row[at] < least[1] || row[at] > most[1]) {
        column[at] = column[at - 1];
        row[at] = row[at - 1];
        away[at] = true;
      }
    int goingAcross = 0, goingDown = 0;
    for (int at = 1; at < ticks; at++) {
      int sideways = leap(column[at - 1], column[at], least[0], most[0], 2), upOrDown = leap(row[at - 1], row[at], least[1], most[1], 15);
      // a way out is walked out by: the last step taken along it went towards the side left by
      if (sideways != 0 && sideways != goingAcross || upOrDown != 0 && upOrDown != goingDown)
        sideways = upOrDown = 0;
      // and the player comes in where they went out: along the side left by they are no further than a step away
      if (sideways != 0 && Math.abs(row[at] - row[at - 1]) >= 16 || upOrDown != 0 && Math.abs(column[at] - column[at - 1]) > 2)
        sideways = upOrDown = 0;
      if (Math.abs(column[at] - column[at - 1]) <= 2 && column[at] != column[at - 1])
        goingAcross = Integer.signum(column[at] - column[at - 1]);
      if (Math.abs(row[at] - row[at - 1]) < 16 && row[at] != row[at - 1])
        goingDown = Integer.signum(row[at] - row[at - 1]);
      // the room was left when the player was put away, not when they are put back
      int when = at;
      while (when > 1 && away[when - 1])
        when--;
      if (sideways != 0 ^ upOrDown != 0) {
        side[when] = (byte) (sideways > 0 ? 0 : sideways < 0 ? 1 : upOrDown > 0 ? 2 : 3);
        left[when] = true;
      }
    }
    for (int at = 1; at < ticks; at++) {
      boolean aLeapNear = false;
      for (int around = Math.max(0, at - 8); around <= Math.min(ticks - 1, at + 8); around++)
        aLeapNear |= side[around] >= 0;
      if (pixels[at] > REDRAWN && pixels[at - 1] <= REDRAWN && !aLeapNear)
        left[at] = true;
    }
  }

  private boolean onScreen(int at) {
    return column[at] >= 0 && column[at] <= 31 && row[at] >= 0 && row[at] <= 191;
  }

  private boolean stepped(int at) {
    return Math.abs(column[at] - column[at - 1]) <= 2 && Math.abs(row[at] - row[at - 1]) < 16 && (column[at] != column[at - 1] || row[at] != row[at - 1]);
  }

  /**
   * +1 when the place goes from the far end of its range to the near one -left by the far side-, -1 the
   * other way, 0 otherwise, and when the player never went that way at all. A room is left where the
   * screen ends, no further from the end than a step -a cabin that takes the player away stands inside
   * the room-; where the player comes in is looser, as games put them some way into the next room.
   */
  private static int leap(int from, int to, int least, int most, int step) {
    int into = (most - least) / 4;
    if (Math.abs(to - from) <= step)
      return 0;
    return from >= most - step && to <= least + into ? 1 : from <= least + step && to >= most - into ? -1 : 0;
  }

  /** whether a room was left at this tick, walked out of or not. */
  public boolean left(int tick) {
    return left[tick];
  }

  /** the side the room was walked out by at this tick -an index into {@link #ACROSS} and {@link #DOWN}-, or -1 when it was not walked out of then. */
  public int side(int tick) {
    return side[tick];
  }

  /** where the game is played, as far as the player ever gets with what is drawn of them: first and last column, first and last pixel row. */
  public int[] area() {
    return area;
  }
}
