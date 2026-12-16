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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * THE STAYS OF A GAME: from one time a room is left to the next, with the picture each leaves. A room
 * is known by what stood still while it was stayed in, inside where the game is played -as far as the
 * player ever gets, with what is drawn of them; the rest of the screen is a panel-. The room is drawn
 * in the first ticks of a stay, and what changes after that is something moving in it.
 */
public final class Stays {
  /** Ticks a room has to be stayed in to be known by its picture: fewer, and it is still being drawn. */
  static final int SETTLED = 5;
  /**
   * The share of what stood still in two stays that has to be the same for them to be one room.
   * Measured on sixteen games, at rooms come back into through a door walked before: the same room
   * gives 0.9 or more -nearly always 1-, and different rooms of one game go up to 0.8 and over.
   */
  private static final double ALIKE = 0.9;
  private static final int BITMAP = Screen.ATTRIBUTES - Timeline.FROM;

  /**
   * A stay: the tick the room was come into and the one it was left at, the side it was walked into
   * by -as {@link WaysOut#side}, -1 when it was not walked into-, and its picture: each pixel byte that
   * stood still, -1 where something moved; null when the stay was too short to have one.
   */
  public record Stay(int from, int to, int side, int[] picture) {
  }

  private final List<Stay> stays = new ArrayList<>();
  private final int[] area;

  /** The stays between the ticks a room is left at: those the ways out say, or those and more -a room left with nothing on the screen to show it-. */
  public Stays(Timeline timeline, WaysOut out, java.util.function.IntPredicate left) {
    area = out.area();
    int ticks = timeline.ticks(), entered = 0;
    byte[] display = new byte[BITMAP];
    boolean[] moved = new boolean[BITMAP];
    for (int offset = 0; offset < BITMAP; offset++)
      display[offset] = (byte) timeline.initial(Timeline.FROM + offset);
    for (int tick = 0; tick <= ticks; tick++) {
      if (tick > 0 && (tick == ticks || left.test(tick))) {
        int[] picture = tick - entered < SETTLED ? null : new int[BITMAP];
        for (int offset = 0; picture != null && offset < BITMAP; offset++)
          picture[offset] = moved[offset] ? -1 : display[offset] & 0xff;
        stays.add(new Stay(entered, tick, out.side(entered), picture));
        entered = tick;
      }
      if (tick == ticks)
        break;
      if (tick - entered == SETTLED - 1)
        Arrays.fill(moved, false);
      for (int change = timeline.firstChange(tick); change < timeline.firstChange(tick + 1) && timeline.address(change) < Screen.ATTRIBUTES; change++) {
        display[timeline.address(change) - Timeline.FROM] = (byte) timeline.value(change);
        moved[timeline.address(change) - Timeline.FROM] = true;
      }
      // the room is still being drawn, or is drawn late: nothing has moved in it yet
      if (out.drawnAgain(tick))
        Arrays.fill(moved, false);
    }
  }

  /** every stay, in the order they were. */
  public List<Stay> all() {
    return stays;
  }

  /** whether two pictures are one room: of what stood still in both and either has something in, inside where the game is played. */
  public boolean alike(int[] one, int[] other) {
    return alike(area, one, other);
  }

  static boolean alike(int[] area, int[] one, int[] other) {
    int drawn = 0, same = 0;
    for (int line = area[2]; line <= area[3]; line++)
      for (int at = area[0]; at <= area[1]; at++) {
        int offset = (line & 0xC0) << 5 | (line & 7) << 8 | (line & 0x38) << 2 | at;
        if (one[offset] >= 0 && other[offset] >= 0 && (one[offset] != 0 || other[offset] != 0)) {
          drawn++;
          same += one[offset] == other[offset] ? 1 : 0;
        }
      }
    return drawn > 0 && same >= ALIKE * drawn;
  }
}
