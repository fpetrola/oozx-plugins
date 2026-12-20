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
 *
 * <p>A known limit: the last step has to go towards the side left by. A player who steps back on the threshold before
 * leaving -column 0, then -1, -2 and back to -1, as 255, 254, 255- has last stepped away from it, and that way out is not
 * told. Draconus's recording never does: it goes 0, 255 and into the next room.
 *
 * <p>Another: a byte past the bottom that, gone round, names a row above the top with part of the player still on the
 * screen is taken for that row. A tall player put away past the bottom -at Y 230 or so, while the next room is drawn- is
 * taken as above the top, not away, in a room that reaches the top.
 */
public final class WaysOut {
  /** Pixel bytes changed in a tick from which the whole screen was drawn again. */
  private static final int REDRAWN = 1024;
  /**
   * Times the player has to step onto a row -come to it from another row- for it to be an end of the room: Draconus falls
   * past its usual bottom, row 157, stepped onto 8 times or more, to rows 159..171, each stepped onto once or twice in two
   * falls, and the room would end there. Antiriad's lowest rows, 101..107, are stepped onto as seldom, and are lost too.
   */
  private static final int TIMES_AT_AN_END_ROW = 3;
  /**
   * the share of the player's steps taken on a row that makes it a row of the room however seldom it was stepped onto: a
   * floor walked without a jump is come to once. So does a row walked along {@link #TIMES_AT_AN_END_ROW} steps more than
   * it was come to, counted over the whole recording, not along one stay.
   */
  private static final double SHARE_OF_A_ROW = 0.05;
  /** the rows above the top a player partly on the screen can be at: no drawing of a player is taller. */
  private static final int ABOVE = 64;
  /** The sides a room is walked out by, in the order every table of four is kept in: right, left, down, up. */
  public static final int[] ACROSS = {1, -1, 0, 0}, DOWN = {0, 0, 1, -1};

  private final int[] column, row, area, reached, pixels, tall;
  private final byte[] side;
  private final boolean[] left;

  public WaysOut(Timeline timeline, PlayerPosition.Kept kept) {
    int ticks = timeline.ticks();
    column = new int[ticks];
    pixels = new int[ticks];
    row = new int[ticks];
    tall = new int[ticks];
    side = new byte[ticks];
    left = new boolean[ticks];
    java.util.Arrays.fill(side, (byte) -1);
    int[] xs = kept.trail(timeline, false), ys = kept.trail(timeline, true);
    int[] least = {Integer.MAX_VALUE, Integer.MAX_VALUE}, most = {Integer.MIN_VALUE, Integer.MIN_VALUE};
    for (int at = 0; at < ticks; at++) {
      int[] box = kept.box(xs[at], ys[at]);
      column[at] = box[0];
      // a row past the bottom that the same byte, gone round, names on the screen or above the top with part of the player
      // still on it is that row: Draconus going out by the top, its Y at 236 -twenty rows up- for a player 24 high, and
      // with ED80/ED81 a corridor at Y 8 read as row 264
      tall[at] = box[3];
      row[at] = box[2];
      if (box[2] > 191) {
        int above = kept.box(xs[at], ys[at] - 256)[2];
        row[at] = above >= -ABOVE && above + tall[at] > 0 && above <= 191 ? above : box[2];
      }
      for (int change = timeline.firstChange(at); change < timeline.firstChange(at + 1) && timeline.address(change) < 0x5800; change++)
        pixels[at]++;
      if (at > 0 && stepped(at) && onScreen(at)) {
        least[0] = Math.min(least[0], column[at]);
        most[0] = Math.max(most[0], column[at]);
        least[1] = Math.min(least[1], row[at]);
        most[1] = Math.max(most[1], row[at]);
      }
    }
    // the rows are those stepped onto again and again, or walked a fair share of the time: see TIMES_AT_AN_END_ROW
    int[] rows = endRows(ticks);
    if (rows != null) {
      least[1] = rows[0];
      most[1] = rows[1];
    }
    // who never takes a step -Zynaps's ship, moved by the scroll- tells nothing of where the game is played: the whole screen
    if (least[0] > most[0] || least[1] > most[1]) {
      reached = new int[]{0, 31, 0, 191};
      area = reached.clone();
    } else {
      reached = new int[]{Math.max(0, least[0]), Math.min(31, Math.max(least[0], most[0])), Math.max(0, least[1]), Math.min(191, Math.max(least[1], most[1]))};
      int[] size = ticks == 0 ? new int[4] : kept.box(xs[0], ys[0]);
      area = new int[]{Math.max(0, least[0]), Math.min(31, most[0] + size[1] - 1), Math.max(0, least[1]) & ~7, Math.min(191, most[1] + size[3] - 1) | 7};
    }
    // A place the player never walked to, or off the screen, is no place: some games put the player away, off where the game
    // is played, while the next room is drawn -King's Valley's row 226, Switchblade's column 33-. They are where they were until they are put back, and the way out is from there to there.
    boolean[] away = new boolean[ticks];
    // But a step past an end is a place, the threshold, though a byte tells it going round: Switchblade's x of 252 is four pixels left of the screen.
    for (int at = 1; at < ticks; at++) {
      column[at] = threshold(column[at], kept.box(xs[at] - 256, ys[at])[0], least[0] - 2, least[0], most[0]);
      row[at] = threshold(row[at], kept.box(xs[at], ys[at] - 256)[2], least[1] - 16, least[1], most[1]);
      if (column[at] < least[0] - 2 || column[at] > most[0] || row[at] < least[1] - 16 && !aboveTheScreen(at, least[1]) || row[at] > most[1]) {
        column[at] = column[at - 1];
        row[at] = row[at - 1];
        away[at] = true;
      }
    }
    int goingAcross = 0, goingDown = 0;
    int[] back = new int[ticks];
    for (int at = 1; at < ticks; at++) {
      // out by the top the player is no further from it than they are high: a box 26 high whose room reaches the top leaves
      // from row 16, Jack the Nipper II. The bottom keeps a step: what is drawn of the player hangs below its row, not above
      int sideways = leap(column[at - 1], column[at], least[0], most[0], 2, 2), upOrDown = leap(row[at - 1], row[at], least[1], most[1], 15, Math.max(15, tall[at - 1]));
      // a way out is walked out by: the last step taken along it went towards the side left by
      sideways = sideways == goingAcross ? sideways : 0;
      upOrDown = upOrDown == goingDown ? upOrDown : 0;
      // and the player comes in where they went out: along the side left by they are no further than a step away, unless the
      // whole screen is drawn again then, as the door they come in by may be at another height: Finders Keepers
      if (!drawnAgain(at) && !drawnAgain(at - 1)) {
        sideways = Math.abs(row[at] - row[at - 1]) < 16 ? sideways : 0;
        upOrDown = Math.abs(column[at] - column[at - 1]) <= 2 ? upOrDown : 0;
      }
      if (Math.abs(column[at] - column[at - 1]) <= 2 && column[at] != column[at - 1])
        goingAcross = Integer.signum(column[at] - column[at - 1]);
      if (Math.abs(row[at] - row[at - 1]) < 16 && row[at] != row[at - 1])
        goingDown = Integer.signum(row[at] - row[at - 1]);
      // the room was left when the player was put away, not when they are put back; unless the new one is drawn only then, as
      // they walked on off the screen before it was left: Antiriad's jumps through the ceiling
      int when = at;
      while (!drawnAgain(at) && when > 1 && away[when - 1])
        when--;
      // nor when the new room was already drawn with them still where they went out: King's Valley
      while (when > 1 && drawnAgain(when - 1))
        when--;
      if (sideways != 0 ^ upOrDown != 0) {
        // back out by where they have just come in takes no step: they stand on the threshold
        goingAcross = sideways != 0 ? -sideways : goingAcross;
        goingDown = upOrDown != 0 ? -upOrDown : goingDown;
        side[when] = (byte) (sideways > 0 ? 0 : sideways < 0 ? 1 : upOrDown > 0 ? 2 : 3);
        back[when] = at;
      }
    }
    for (int at = 0; at < ticks; at++)
      left[at] = side[at] >= 0;
    // the room come into may be drawn late: it is still that way out while the player has not taken a step in it and it was not drawn yet
    boolean arriving = false;
    for (int at = 1, cameIn = -1; at < ticks; at++) {
      if (side[at] >= 0) {
        cameIn = back[at];
        arriving = true;
      }
      boolean aLeapNear = arriving;
      if (at > cameIn && stepped(at) || drawnAgain(at))
        arriving = false;
      for (int around = Math.max(0, at - 8); around <= Math.min(ticks - 1, at + 8); around++)
        aLeapNear |= side[around] >= 0;
      if (pixels[at] > REDRAWN && pixels[at - 1] <= REDRAWN && !aLeapNear)
        left[at] = true;
    }
    roundTheSameRoom(timeline);
  }

  /**
   * A leap from one side to the other with the same room on the screen before and after is no way out: the room
   * closes on itself -in Uwol whoever goes out by the right comes in by the left of the same room-. The screen is
   * looked at as each of the two stays ends, as a game draws the new room when it pleases:
   * King's Valley before it moves the player, Switchblade some twenty ticks after.
   */
  private void roundTheSameRoom(Timeline timeline) {
    int[] leftAt = java.util.stream.IntStream.range(0, side.length).filter(at -> left[at]).toArray();
    int[] display = new int[Screen.ATTRIBUTES - Timeline.FROM], before = null;
    for (int offset = 0; offset < display.length; offset++)
      display[offset] = timeline.initial(Timeline.FROM + offset);
    for (int stay = 0, at = 0; stay <= leftAt.length; stay++) {
      for (int end = stay == leftAt.length ? side.length : leftAt[stay]; at < end; at++)
        for (int change = timeline.firstChange(at); change < timeline.firstChange(at + 1) && timeline.address(change) < Screen.ATTRIBUTES; change++)
          display[timeline.address(change) - Timeline.FROM] = timeline.value(change);
      if (stay > 0 && side[leftAt[stay - 1]] >= 0 && Stays.alike(area, before, display)) {
        side[leftAt[stay - 1]] = -1;
        left[leftAt[stay - 1]] = false;
      }
      before = display.clone();
    }
  }

  /**
   * the first and the last row the player stepped onto {@link #TIMES_AT_AN_END_ROW} times or more, or took
   * {@link #SHARE_OF_A_ROW} of their steps on, or walked along {@link #TIMES_AT_AN_END_ROW} steps or more over the whole recording -Exolon's floor,
   * come to once and walked along, where a fall past it is a step on each row-; null when none. Rows above the top count.
   */
  private int[] endRows(int ticks) {
    int[] times = new int[ABOVE + 192], steps = new int[ABOVE + 192];
    int all = 0;
    for (int at = 1; at < ticks; at++)
      if (stepped(at) && onScreen(at)) {
        steps[row[at] + ABOVE]++;
        all++;
        times[row[at] + ABOVE] += row[at] != row[at - 1] ? 1 : 0;
      }
    int first = 0, last = ABOVE + 191;
    while (first < ABOVE + 192 && times[first] < TIMES_AT_AN_END_ROW && steps[first] - times[first] < TIMES_AT_AN_END_ROW && steps[first] < SHARE_OF_A_ROW * all)
      first++;
    while (last >= 0 && times[last] < TIMES_AT_AN_END_ROW && steps[last] - times[last] < TIMES_AT_AN_END_ROW && steps[last] < SHARE_OF_A_ROW * all)
      last--;
    return first > last || all == 0 ? null : new int[]{first - ABOVE, last - ABOVE};
  }

  /** whether the whole screen was drawn again at this tick. */
  boolean drawnAgain(int tick) {
    return tick < pixels.length && pixels[tick] > REDRAWN;
  }

  /** the place, or, when it is past the far end, the one the same byte names below zero if that is no further than a step before the near one. */
  private static int threshold(int place, int belowZero, int stepBefore, int least, int most) {
    return place > most && belowZero >= stepBefore && belowZero < least ? belowZero : place;
  }

  private boolean onScreen(int at) {
    return column[at] >= 0 && column[at] <= 31 && row[at] >= -ABOVE && row[at] + tall[at] > 0 && row[at] <= 191;
  }

  /**
   * whether the player is above the top of the screen, part of them still on it, in a room that reaches the top: a step
   * past it, however far the row. Above a room that starts lower they are away.
   */
  private boolean aboveTheScreen(int at, int top) {
    return row[at] < 0 && top <= 0 && row[at] + tall[at] > 0;
  }

  private boolean stepped(int at) {
    return Math.abs(column[at] - column[at - 1]) <= 2 && Math.abs(row[at] - row[at - 1]) < 16 && (column[at] != column[at - 1] || row[at] != row[at - 1]);
  }

  /**
   * +1 when the place goes from the far end of its range to the near one -left by the far side-, -1 the
   * other way, 0 otherwise, and when the player never went that way at all. A room is left where the
   * screen ends, no further from the end than a step -a cabin that takes the player away stands inside
   * the room-; where the player comes in is looser, as games put them some way into the next room. The near end is left
   * from no further than nearStep.
   */
  private static int leap(int from, int to, int least, int most, int step, int nearStep) {
    int into = (most - least) / 4;
    if (Math.abs(to - from) <= step)
      return 0;
    return from >= most - step && to <= least + into ? 1 : from <= least + nearStep && to >= most - into ? -1 : 0;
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

  /**
   * where the player's corner gets to, without what is drawn of them: first and last column, first and last pixel row.
   * It is where the game is played for sure, which {@link #area()} is not: what is drawn of the player is measured on
   * the first tick, and a drawing as tall as Antiriad's takes the area into the panel under it.
   */
  public int[] reached() {
    return reached;
  }
}
