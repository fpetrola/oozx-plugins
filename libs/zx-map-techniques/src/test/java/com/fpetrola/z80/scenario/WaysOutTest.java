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
  private int tick, margin, tall = 16;
  private boolean columnRead31;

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

  /**
   * Draconus keeps the column 0..28 and one or two left of the screen as 255 and 254, read as the low five bits: 31 and 30.
   * Those two are no place the player walks to from the room, and the room still ends at 28 on the right. The recording comes
   * into the next room from 255 only -at 26, 27 or 23-, never from 254.
   */
  @Test
  void aColumnReadPastTheEndIsNoPartOfTheRoom() {
    columnRead31 = true;
    room(1);
    columns(14, 0, 100);
    at(255, 100);
    at(254, 100);
    at(255, 100);
    leave("left", 2, 28, 100);
    columns(27, 10, 100);
    columns(11, 28, 100);
    leave("right", 3, 0, 100);
    columns(1, 10, 100);
    sides();
  }

  /**
   * Draconus: the player falls past the usual bottom of the room once -from 150 down to 170 and back- and later leaves by the
   * bottom from 150. The bottom of the room is a row they step onto again and again, not once.
   */
  @Test
  void aFallPastTheUsualBottomOnceDoesNotMoveIt() {
    room(1);
    roomWalked(false);
    leave("right", 2, 8, 150);
    roomWalked(false);
    walk(240, 8, 150);
    leave("left", 1, 240, 150);
    walk(240, 120, 150);
    bounce(false);
    climb(150, 170, 2);
    climb(170, 140, -2);
    climb(140, 150, 2);
    leave("down", 2, 120, 0);
    climb(0, 40, 10);
    sides();
  }

  /** The lowest rows are stepped onto for a tick or two only, but every time the room is walked; they are the bottom, and the room is left from there. */
  @Test
  void theLowestRowsSteppedOntoLittleButEveryTimeAreTheBottom() {
    room(1);
    roomWalked(true);
    leave("right", 2, 8, 150);
    roomWalked(true);
    walk(240, 8, 150);
    leave("left", 1, 240, 150);
    walk(240, 120, 150);
    bounce(true);
    climb(150, 170, 4);
    leave("down", 2, 120, 0);
    climb(0, 40, 10);
    sides();
  }

  /** across the room at row 150 and up to the top and back, dipping to 170 for two ticks when asked. */
  private void roomWalked(boolean dips) {
    walk(8, 240, 150);
    bounce(dips);
  }

  private void bounce(boolean dips) {
    climb(150, 0, -10);
    climb(0, 150, 10);
    if (dips) {
      climb(150, 170, 10);
      climb(170, 150, -10);
    }
  }

  /** The same tall drawing jumping up and down in its room, from the floor to near the top and back, never leaves it. */
  @Test
  void aTallPlayerJumpingInHisRoomLeavesNothing() {
    tall = 32;
    room(1);
    walk(8, 120, 150);
    for (int jump = 0; jump < 4; jump++) {
      climb(150, 10, -10);
      climb(10, 150, 10);
      walk(memory[X], memory[X] + 16, 150);
    }
    sides();
  }

  /**
   * A floor walked through several rooms without a jump is stepped onto once, and a platform above it hopped on three times:
   * the floor, where the player is nearly all the time, is still a row of the room, and the rooms are left by its sides.
   */
  @Test
  void aFloorWalkedWithoutJumpingIsStillARowOfTheRoom() {
    room(1);
    walk(8, 240, 150);
    leave("right", 2, 8, 150);
    walk(8, 120, 150);
    climb(150, 120, -10);
    for (int hop = 0; hop < 3; hop++) {
      climb(120, 112, -8);
      climb(112, 120, 8);
    }
    climb(120, 150, 10);
    walk(120, 240, 150);
    leave("right", 1, 8, 150);
    walk(8, 240, 150);
    sides();
  }

  /** Ten steps into each room from its side and back out: the columns are walked in two bands apart, and both ends are the room's. */
  @Test
  void aRoomWalkedInTwoBandsOfColumnsEndsAtBoth() {
    columnRead31 = true;
    room(1);
    columns(15, 28, 100);
    for (int crossing = 0; crossing < 6; crossing++) {
      boolean right = crossing % 2 == 0;
      leave(right ? "right" : "left", 2 - crossing % 2, right ? 0 : 28, 100);
      columns(right ? 1 : 27, right ? 10 : 18, 100);
      columns(right ? 9 : 19, right ? 0 : 28, 100);
    }
    sides();
  }

  /** Zynaps: a ship that never takes a step tells no room, and the area where the game is played is still on the screen. */
  @Test
  void whoNeverStepsLeavesTheAreaOnTheScreen() {
    room(1);
    for (int still = 0; still < 50; still++)
      at(80, 100);
    int[] area = waysOut(game.build()).area(), reached = waysOut(game.build()).reached();
    assertEquals(List.of(0, 31, 0, 191), java.util.Arrays.stream(area).boxed().toList());
    assertEquals(List.of(0, 31, 0, 191), java.util.Arrays.stream(reached).boxed().toList());
  }

  private void columns(int from, int to, int y) {
    for (int x = from; x != to; x += Integer.signum(to - from))
      at(x, y);
    at(to, y);
  }

  private void sides() {
    Timeline timeline = game.build();
    WaysOut out = waysOut(timeline);
    List<String> found = new ArrayList<>();
    for (int at = 0; at < timeline.ticks(); at++)
      if (out.side(at) >= 0)
        found.add(new String[]{"right", "left", "down", "up"}[out.side(at)] + " at " + at);
    assertEquals(expected, found);
  }

  private WaysOut waysOut(Timeline timeline) {
    return new WaysOut(timeline, new PlayerPosition.Kept() {
      public int xCell() {
        return X;
      }

      public int yCell() {
        return Y;
      }

      public int[] box(int x, int y) {
        return new int[]{columnRead31 ? x & 31 : Math.floorDiv(x, 8) + margin, 1, y, tall};
      }

      public int[] trail(Timeline of, boolean ofTheRow) {
        return of.trail(ofTheRow ? Y : X);
      }
    });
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
