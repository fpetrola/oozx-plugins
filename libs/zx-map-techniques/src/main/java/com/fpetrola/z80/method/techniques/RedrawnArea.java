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
 * WHERE THE GAME IS PLAYED, BY WHAT A ROOM LEFT DRAWS AGAIN. When the player leaves a room the next one is drawn
 * where the game is played; a panel beside it changes too, a score, a bar, but not because a room was left. A
 * character cell is where the game is played when it is drawn again more often around a room walked out of -the
 * tick before, the tick of it, the tick after, as {@link WaysOut} takes a room drawn just before or after the
 * player is moved- than in the other ticks. A room left with no side, a death or the game drawn anew, draws the
 * panel too and says nothing. Some of the panel changes with a room walked out of all the same -Saboteur's, the
 * room's own counters-, but apart: of those cells only the ones that touch, one by one, where the player gets
 * to are kept. The area is what holds them and what the player gets to: a player as big as Saboteur's never
 * reaches the top nor the bottom, and the ends they reach are kept anyway.
 */
public final class RedrawnArea {
  private RedrawnArea() {
  }

  /** first and last column, first and last pixel line, as {@link WaysOut#area()}. */
  public static int[] of(Timeline timeline, WaysOut out) {
    int ticks = timeline.ticks();
    boolean[] near = new boolean[ticks];
    int around = 0, walked = 0;
    for (int at = 1; at < ticks; at++)
      if (out.side(at) >= 0) {
        walked++;
        for (int by = Math.max(0, at - 1); by <= Math.min(ticks - 1, at + 1); by++)
          near[by] = true;
      }
    int[] nearChanges = new int[768], otherChanges = new int[768];
    int[] seen = new int[768];
    java.util.Arrays.fill(seen, -1);
    // the first tick holds all that was drawn before the game's clock began to run, and is no change of a room
    for (int at = 1; at < ticks; at++) {
      if (near[at])
        around++;
      for (int change = timeline.firstChange(at); change < timeline.firstChange(at + 1); change++) {
        int address = timeline.address(change);
        if (address < 0x4000 || address >= 0x5B00)
          continue;
        int cell = cellOf(address);
        if (seen[cell] == at)
          continue;
        seen[cell] = at;
        if (near[at])
          nearChanges[cell]++;
        else
          otherChanges[cell]++;
      }
    }
    int[] area = out.area().clone();
    int others = ticks - 1 - around;
    if (around == 0)
      return area;
    boolean[] drawn = new boolean[768];
    for (int cell = 0; cell < 768; cell++)
      // more often around a room walked out of than at other times: a rate against a rate, without dividing
      drawn[cell] = nearChanges[cell] > 0 && (long) nearChanges[cell] * others > (long) otherChanges[cell] * around;
    // A cell of a panel that hardly ever changes beats that rate by changing once or twice by chance with a room left
    // -Bruce Lee's score, over where the game is played-, where the game is played is drawn again with a good part of
    // the rooms left. The cells out of where the player gets to fall in two heaps by how many rooms left draw them again, and the higher
    // heap is kept.
    // Only the cells out of where the player gets to are in question: those in it are kept anyway.
    boolean[] beyond = drawn.clone();
    for (int line = area[2] / 8; line <= area[3] / 8; line++)
      for (int column = area[0]; column <= area[1]; column++)
        beyond[line * 32 + column] = false;
    int split = split(nearChanges, beyond, walked);
    for (int cell = 0; cell < 768; cell++)
      drawn[cell] &= !beyond[cell] || nearChanges[cell] > split;
    java.util.ArrayDeque<Integer> touching = new java.util.ArrayDeque<>();
    for (int line = area[2] / 8; line <= area[3] / 8; line++)
      for (int column = area[0]; column <= area[1]; column++)
        if (drawn[line * 32 + column]) {
          drawn[line * 32 + column] = false;
          touching.add(line * 32 + column);
        }
    while (!touching.isEmpty()) {
      int cell = touching.poll(), column = cell % 32, line = cell / 32;
      area[0] = Math.min(area[0], column);
      area[1] = Math.max(area[1], column);
      area[2] = Math.min(area[2], line * 8);
      area[3] = Math.max(area[3], line * 8 + 7);
      for (int next : new int[]{column > 0 ? cell - 1 : -1, column < 31 ? cell + 1 : -1, cell - 32, cell + 32})
        if (next >= 0 && next < 768 && drawn[next]) {
          drawn[next] = false;
          touching.add(next);
        }
    }
    return area;
  }

  /** Otsu's split of how many rooms left draw each cell again: the count that best parts them in two heaps, lower and higher. */
  private static int split(int[] counts, boolean[] among, int most) {
    long[] many = new long[most + 2];
    long all = 0, sum = 0;
    for (int cell = 0; cell < counts.length; cell++)
      if (among[cell]) {
        many[Math.min(counts[cell], most + 1)]++;
        all++;
        sum += Math.min(counts[cell], most + 1);
      }
    long below = 0, belowSum = 0;
    double best = -1;
    int split = 0;
    for (int at = 0; at <= most; at++) {
      below += many[at];
      belowSum += at * many[at];
      long above = all - below;
      if (below == 0 || above == 0)
        continue;
      double apart = (double) belowSum / below - (double) (sum - belowSum) / above, between = (double) below * above * apart * apart;
      if (between > best) {
        best = between;
        split = at;
      }
    }
    return split;
  }

  private static int cellOf(int address) {
    if (address >= 0x5800)
      return address - 0x5800;
    int at = address - 0x4000, line = (at >> 8 & 7) | (at >> 2 & 0x38) | (at >> 5 & 0xC0);
    return line / 8 * 32 + (at & 31);
  }
}
