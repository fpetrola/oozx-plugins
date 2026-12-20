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
  private int tick, margin, tall = 16, scale = 1, offset;
  private boolean columnAsByte;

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
   * Draconus keeps the column 0..28 and one left of the screen as 255, read going round as a byte: -1, the threshold of the
   * left side. The recording goes 0, 255 and into the next room at 26, 27 or 23; the room still ends at 28 on the right.
   */
  @Test
  void aColumnGoingRoundPastTheLeftIsTheThresholdOfTheRoom() {
    columnAsByte = true;
    room(1);
    columns(14, 0, 100);
    at(255, 100);
    leave("left", 2, 26, 100);
    columns(27, 28, 100);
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

  /**
   * Exolon: the floor at the bottom of a room is come to once and walked along, a small share of the steps, as the player is
   * mostly hopping higher up; it is still a row of the room. A fall past it and back, a step on each row, is not.
   */
  @Test
  void aFloorWalkedAlongOnceAtAnEndIsARowOfTheRoom() {
    room(1);
    walk(8, 120, 100);
    for (int hop = 0; hop < 40; hop++) {
      climb(100, 0, -10);
      climb(0, 100, 10);
    }
    climb(100, 150, 10);
    walk(120, 240, 150);
    climb(150, 170, 2);
    climb(170, 150, -2);
    assertEquals(150, waysOut(game.build()).reached()[3]);
  }

  /**
   * Draconus: a tall player going out by the top is named by a byte that goes round past zero, 254 down to 232, more than a
   * step above the room but still partly on the screen. Those are rows above the top, and the room is left when the player
   * comes into the next one -drawn a few ticks later-, not when the byte went round.
   */
  @Test
  void aTallPlayerGoingOutByTheTopIsAboveTheRoomUntilTheNextOne() {
    tall = 32;
    room(1);
    walk(8, 120, 150);
    for (int jump = 0; jump < 4; jump++) {
      climb(150, 0, -10);
      climb(0, 150, 10);
    }
    climb(150, 0, -2);
    climb(254, 232, -2);
    expected.add("up at " + tick);
    at(120, 150);
    stand(3);
    room(2);
    walk(120, 200, 150);
    sides();
  }

  /**
   * Jack the Nipper II: a player 26 high whose room reaches the top of the screen goes out by the top from row 16, more than
   * fifteen rows under it, as the box is that high: a way out by the top is no further from it than the player is high.
   */
  @Test
  void aTallPlayerGoesOutByTheTopFromLessThanItsHeightUnderIt() {
    tall = 26;
    room(1);
    walk(8, 120, 150);
    for (int jump = 0; jump < 4; jump++) {
      climb(150, 0, -10);
      climb(0, 150, 10);
    }
    climb(150, 18, -4);
    climb(18, 16, -2);
    leave("up", 2, 120, 150);
    walk(120, 200, 150);
    sides();
  }

  /**
   * A room from row 40 down: the player put away at Y 0 while the next one is drawn is above where the game is played, not
   * above the screen, and away; the room was left by the right.
   */
  @Test
  void parkedAtRowZeroAboveARoomThatStartsLowerIsAway() {
    parked(40, 150, 0);
  }

  /** rows twice the byte: put away at byte 130, row 260, past the bottom; the same byte gone round is no row above the top. */
  @Test
  void rowsTwiceTheByteParkedPastTheBottomAreAway() {
    scale = 2;
    parked(0, 75, 130);
  }

  /** rows of cells, eight pixels each: put away at cell 31, row 248, past the bottom, is away. */
  @Test
  void cellRowsParkedPastTheBottomAreAway() {
    scale = 8;
    room(1);
    walk(8, 120, 18);
    for (int jump = 0; jump < 4; jump++) {
      climb(18, 0, -1);
      climb(0, 18, 1);
    }
    walk(120, 240, 18);
    expected.add("right at " + tick);
    at(240, 31);
    room(2);
    at(240, 31);
    stand(2);
    at(8, 18);
    walk(8, 100, 18);
    sides();
  }

  /** walked through a room, put away at that Y while the next one is drawn, and walking on in it. */
  private void parked(int top, int floor, int parkY) {
    room(1);
    walk(8, 120, floor);
    for (int jump = 0; jump < 4; jump++) {
      climb(floor, top, -5);
      climb(top, floor, 5);
    }
    walk(120, 240, floor);
    expected.add("right at " + tick);
    at(240, parkY);
    room(2);
    at(240, parkY);
    stand(2);
    at(8, floor);
    walk(8, 100, floor);
    sides();
  }

  /**
   * Rows above the top stepped onto again and again are rows of the room: the top moves up to them, and a player 32 high
   * going out by it from row -30 comes in at row 112, a quarter of the room from its bottom, now 45 rows.
   */
  @Test
  void rowsAboveTheTopSteppedOntoAgainAndAgainMoveTheTop() {
    tall = 32;
    room(1);
    walk(8, 120, 150);
    for (int hover = 0; hover < 3; hover++) {
      climb(150, 0, -10);
      for (int y : new int[]{246, 236, 226, 236, 246, 0})
        at(memory[X], y);
      climb(0, 150, 10);
    }
    climb(150, 0, -10);
    for (int y : new int[]{246, 236, 226})
      at(memory[X], y);
    leave("up", 2, 120, 112);
    walk(120, 200, 112);
    sides();
  }

  /** Out by the bottom the player is no further from it than a step, however tall: 20 rows above it is inside the room. */
  @Test
  void aTallPlayerIsAStepFromTheBottomToGoOutByIt() {
    tall = 32;
    room(1);
    walk(8, 120, 150);
    for (int jump = 0; jump < 4; jump++) {
      climb(150, 0, -10);
      climb(0, 150, 10);
    }
    climb(150, 130, -2);
    climb(130, 132, 2);
    room(2);
    at(memory[X], 4);
    walk(120, 200, 4);
    sides();
  }

  /**
   * Draconus with ED80/ED81: along a corridor at Y 8 the row read is 264, the byte gone round past the bottom; the same
   * byte names row 8, on the screen, and the corridor is left by its sides.
   */
  @Test
  void aRowGoneRoundPastTheBottomThatNamesOneOnTheScreenIsThatRow() {
    offset = 256;
    room(1);
    walk(8, 120, 8);
    for (int jump = 0; jump < 4; jump++) {
      climb(8, 98, 5);
      climb(98, 8, -5);
    }
    walk(120, 240, 8);
    leave("right", 2, 8, 8);
    walk(8, 240, 8);
    walk(240, 8, 8);
    leave("left", 1, 240, 8);
    walk(240, 100, 8);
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
        return new int[]{columnAsByte ? x : Math.floorDiv(x, 8) + margin, 1, y * scale + offset, tall};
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
