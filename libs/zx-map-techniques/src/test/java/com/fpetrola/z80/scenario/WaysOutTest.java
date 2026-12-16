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
package com.fpetrola.z80.scenario;

import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.PlayerPosition;
import com.fpetrola.z80.method.techniques.WaysOut;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The ways out of a game whose place is a pixel in a byte, the drawing 8 wide and 16 high: a place a few pixels
 * past the left or the top of the screen is 250 or so. Each room is drawn whole when the player gets in.
 */
class WaysOutTest {
  private static final int X = 0x9000, Y = 0x9001, CLOCK = 0x9002;

  private final int[] memory = new int[0x10000];
  private final Timeline.Builder game = new Timeline.Builder("by hand", address -> memory[address]);
  private final List<String> expected = new ArrayList<>();
  private int tick, margin;

  /** Switchblade, played in part of the screen: they go out by the right, show up four pixels left of the next room and turn back before being on the screen. */
  @Test
  void lookingIntoTheNextRoomAndBackIsTwoWaysOut() {
    margin = 5;
    room(1);
    walk(8, 156, 100);
    leave("right", 2, 252, 100);
    stand(6);
    leave("left", 1, 156, 100);
    walk(156, 8, 100);
    sides();
  }

  /** Back out by the side they came in, with no step taken in the room. */
  @Test
  void goingBackFromTheThresholdTakesNoStep() {
    room(1);
    walk(8, 240, 100);
    leave("right", 2, 8, 100);
    stand(10);
    leave("left", 1, 240, 100);
    walk(240, 8, 100);
    sides();
  }

  /** Antiriad: they jump through the ceiling and are some fourteen ticks off the screen before the room is left, when the next one is drawn. */
  @Test
  void whoWalksOnOffTheScreenLeavesTheRoomWhenTheNextIsDrawn() {
    room(1);
    walk(8, 240, 100);
    walk(240, 100, 100);
    climb(100, 160, 2);
    climb(160, 0, -2);
    climb(255, 241, -1);
    leave("up", 2, 100, 152);
    walk(100, 180, 152);
    sides();
  }

  /** Finders Keepers: the door of the next room is at another height. The room drawn again tells it from a fall to the other side of the same one. */
  @Test
  void theNextRoomMayBeComeIntoAtAnotherHeight() {
    room(1);
    walk(8, 240, 60);
    leave("right", 2, 8, 100);
    walk(8, 240, 100);
    at(8, 60);
    walk(8, 100, 60);
    sides();
  }

  private void sides() {
    Timeline timeline = game.build();
    WaysOut out = new WaysOut(timeline, new PlayerPosition.Kept() {
      public int xCell() {
        return X;
      }

      public int yCell() {
        return Y;
      }

      public int[] box(int x, int y) {
        return new int[]{Math.floorDiv(x, 8) + margin, 1, y, 16};
      }

      public int[] trail(Timeline of, boolean ofTheRow) {
        return of.trail(ofTheRow ? Y : X);
      }
    });
    List<String> found = new ArrayList<>();
    for (int at = 0; at < timeline.ticks(); at++)
      if (out.side(at) >= 0)
        found.add(new String[]{"right", "left", "down", "up"}[out.side(at)] + " at " + at);
    assertEquals(expected, found);
  }

  private void walk(int from, int to, int y) {
    for (int x = from; x != to; x += Integer.signum(to - from) * 4)
      at(x, y);
    at(to, y);
  }

  private void climb(int from, int to, int step) {
    for (int y = from; y != to; y += step)
      at(memory[X], y);
    at(memory[X], to);
  }

  private void stand(int ticks) {
    for (int left = ticks; left > 0; left--)
      at(memory[X], memory[Y]);
  }

  private void leave(String by, int room, int x, int y) {
    expected.add(by + " at " + tick);
    room(room);
    at(x, y);
  }

  private void room(int number) {
    for (int at = 0x4000; at < 0x5800; at++)
      memory[at] = at * number * 37 & 0xFF | 1;
  }

  private void at(int x, int y) {
    memory[X] = x;
    memory[Y] = y;
    memory[CLOCK] = tick & 0xFF;
    game.sample(0, tick++, address -> memory[address]);
  }
}
