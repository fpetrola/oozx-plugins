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

import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Engine;
import com.fpetrola.z80.method.Store;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.CoordinatesScenario;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A game written by hand with six rooms in a row, numbered in no order, walked right to the end and
 * back once: it comes back to five rooms only, too few to prove the room cell by what it holds.
 */
class RoomCellTest {
  private static final int X = 0x9000, Y = 0x9001, ROOM = 0x9002, TO_THE_RIGHT = 0x9100, TO_THE_LEFT = 0x9101, LEVEL = 0x9010;
  private static final int[] ROOMS = {7, 3, 12, 5, 9, 1};
  private static final long RIGHT = 1L << 25, LEFT = 1L << 26, JUMP = 1L << 35, UP = 1L << 27, DOWN = 1L << 28;

  @Test
  void aGameThatKeepsItsNeighboursProvesItsRoomCellWalkedOnce() {
    assertEquals(List.of("9002 proven"), roomCell(theGame(true, false, false)), "Wanted: Monty Mole keeps the rooms each side leads to in C520..C523");
  }

  /**
   * Jet Set Willy II keeps its variables in screen bytes it never shows -their attributes have the ink
   * the colour of the paper-: the room at 5082, next to the player's X and Y.
   */
  @Test
  void aRoomKeptInAPartOfTheScreenNeverSeenIsTheRoomCell() {
    assertEquals(List.of("50C0 proven"), roomCell(theGame(true, false, false, 0x50C0)));
  }

  @Test
  void aGameThatComesBackToFewRoomsAndTellsNothingBeforeLeavingCannotTell() {
    assertEquals(List.of("9002 not proven"), roomCell(theGame(false, false, false)));
  }

  /**
   * Saboteur keeps no number of the room but the address of its data, two cells: its low byte changes at
   * every way out but repeats in other rooms, its high byte changes at some ways out only. The two together
   * are the room.
   */
  @Test
  void aRoomKeptAsTheAddressOfItsDataIsTheTwoCellsTogether() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(false, true, false)));
    assertEquals(List.of(ROOM, ROOM + 1), java.util.Arrays.stream(com.fpetrola.z80.method.techniques.RoomCell.on(run.board())).boxed().toList());
  }

  /**
   * Preliminary Monty keeps the room as its column and its row, in two cells side by side: the column
   * steps at the ways out by the sides, the row at those up and down. What a room shows changes as it is
   * walked again -what was taken is gone-, so the pictures do not tell it is the same room; that every way
   * out steps one way and the opposite one undoes it does.
   */
  @Test
  void aRoomKeptAsItsColumnAndRowIsTheTwoCellsTogether() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGrid()));
    assertEquals(List.of(ROOM, ROOM + 1), java.util.Arrays.stream(com.fpetrola.z80.method.techniques.RoomCell.on(run.board())).boxed().toList());
  }

  /** three columns by two rows of rooms walked round and round -right along the top, down from the middle of the last, left along the bottom, up from the middle of the first-, with rests and turns as a person makes them. */
  private static Timeline theGrid() {
    int[] memory = new int[0x10000], visits = new int[6];
    java.util.Random person = new java.util.Random(7);
    int x = 2, y = 100, column = 0, row = 0, back = 0;
    long turned = 0;
    enterGrid(memory, column, row, visits);
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 6000; tick++) {
      long way = row == 0 ? column < 2 || x < 15 ? RIGHT : DOWN : column > 0 || x > 15 ? LEFT : UP;
      if (back == 0 && person.nextInt(30) == 0) {
        back = 1 + person.nextInt(9);
        turned = way == RIGHT ? LEFT : way == LEFT ? RIGHT : way == UP ? DOWN : UP;
      }
      long keys = person.nextInt(5) == 0 ? 0 : back > 0 ? turned : way;
      back = Math.max(0, back - 1);
      draw(memory, x, y, 0);
      if ((keys & RIGHT) != 0 && ++x > 29 && column < 2) { enterGrid(memory, ++column, row, visits); x = 1; }
      if ((keys & LEFT) != 0 && --x < 1 && column > 0) { enterGrid(memory, --column, row, visits); x = 29; }
      if ((keys & DOWN) != 0 && (y += 2) > 176 && row < 1) { enterGrid(memory, column, ++row, visits); y = 40; }
      if ((keys & UP) != 0 && (y -= 2) < 8 && row > 0) { enterGrid(memory, column, --row, visits); y = 140; }
      x = Math.max(1, Math.min(29, x));
      y = Math.max(8, Math.min(176, y));
      memory[X] = x;
      memory[Y] = y;
      draw(memory, x, y, tick + 2);
      builder.sample(keys, tick, address -> memory[address]);
    }
    return builder.build();
  }

  private static void enterGrid(int[] memory, int column, int row, int[] visits) {
    memory[ROOM] = column + 4;
    memory[ROOM + 1] = row + 9;
    int seen = visits[row * 3 + column]++;
    for (int line = 90; line < 106; line++)
      for (int at = 0; at < 32; at++)
        memory[address(at, line)] = ((row * 3 + column) * 29 + at * (column + 3) + line * (row + 1) + seen * 53) & 0xFF | 1;
  }

  /**
   * King's Valley and Switchblade put the player away, off the screen, for some ticks while the next room
   * is drawn: the way out is from where they went out to where they come in, the place off the screen is
   * no place.
   */
  @Test
  void aPlayerPutAwayOffTheScreenWhileTheRoomIsDrawnStillWalksOutBySides() {
    assertEquals(List.of("9002 proven"), roomCell(theGame(true, false, true)));
  }

  /**
   * The new room is drawn when the game pleases: King's Valley draws it for many ticks while the player is still where
   * they went out, its number already written; Switchblade some twenty ticks after the player came in, standing still.
   * Either way it is the room that way out leads to.
   */
  @Test
  void aRoomDrawnLongBeforeOrAfterThePlayerIsMovedIsTheOneThatWayOutLeadsTo() {
    assertEquals(List.of("9002 proven"), roomCell(theRoomsDrawn(-12)));
    assertEquals(List.of("9002 proven"), roomCell(theRoomsDrawn(20)));
  }

  /** six rooms in a row walked through there and back again and again; the whole screen of the next one drawn for that many ticks before the player is moved, or once that many after. */
  private static Timeline theRoomsDrawn(int when) {
    int[] memory = new int[0x10000];
    java.util.Random person = new java.util.Random(7);
    int x = 2, y = 120, room = 0, way = 1, rising = 0, waits = 0;
    whole(memory, 0);
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 9000; tick++) {
      long walk = person.nextInt(6) == 0 ? (way > 0 ? LEFT : RIGHT) : way > 0 ? RIGHT : LEFT;
      long keys = (person.nextInt(5) == 0 ? 0 : walk) | (tick % 53 == 5 ? JUMP : 0);
      if (waits == 0) {
        draw(memory, x, y, 0);
        x = Math.max(1, Math.min(way > 0 ? 30 : 29, x + ((keys & RIGHT) != 0 ? 1 : (keys & LEFT) != 0 ? -1 : 0)));
        if (x > 29 && way > 0 || x == 1 && way < 0) {
          waits = Math.abs(when);
          x = Math.min(29, x);
          room += way;
          memory[ROOM] = ROOMS[room];
          if (when > 0)
            x = way > 0 ? 1 : 29;
        }
        if ((keys & JUMP) != 0 && rising == 0)
          rising = 40;
        if (rising > 0)
          y += rising-- > 20 ? -2 : 2;
        memory[X] = x;
        memory[Y] = y;
        draw(memory, x, y, tick + 2);
      } else {
        if (when < 0)
          for (int at = 0x4000; at < 0x5800; at++)
            memory[at] = waits & 1;
        if (--waits == 0) {
          whole(memory, room);
          if (when < 0)
            x = way > 0 ? 1 : 29;
          way = room == ROOMS.length - 1 || room == 0 ? -way : way;
          memory[X] = x;
          draw(memory, x, y, tick + 2);
        }
      }
      builder.sample(keys, tick, address -> memory[address]);
    }
    return builder.build();
  }

  /**
   * In Uwol whoever goes out by a side comes in by the other of the same room; here the rooms are one
   * below the other. A leap that leaves the same room on the screen is no way out, and the room cell does not change at it.
   */
  @Test
  void goingRoundTheSameRoomIsNoWayOut() {
    assertEquals(List.of("9002 proven"), roomCell(theRoomsThatCloseOnThemselves()));
  }

  /** King's Valley keeps apart which half of the pyramid is on the screen: 0 and 1, one more to the right and one less to the left, in every pyramid. */
  @Test
  void aBitTurnedOnAndOffIsNoRoom() {
    assertEquals(List.of(), roomCell(theHalves()).stream().filter(said -> said.endsWith(" proven") && !said.contains("not")).toList());
  }

  /**
   * King's Valley keeps which half of the pyramid the player is in at F276, and the pyramid at F1ED, which
   * changes only between pyramids, never when the player walks out of a half: the two together are the room.
   */
  @Test
  void aHalfAndTheLevelItIsInAreTheRoom() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theHalves(true)));
    assertEquals(List.of("9002 proven"), run.board().ofType("room_cell").stream().map(f -> String.format("%04X %s", f.lo(), f.proof().holds() ? "proven" : "not proven")).toList());
    assertEquals(List.of("9010"), run.board().ofType("room_apart").stream().map(f -> String.format("%04X", f.lo())).toList());
  }

  private static Timeline theHalves() {
    return theHalves(false);
  }

  /** pairs of rooms side by side, right and left and back, the next pair by itself after a while: only which half of the pair is kept; when asked, the pair too, the whole screen drawn again for the next and the player put down in its middle. */
  private static Timeline theHalves(boolean keepsThePair) {
    int[] memory = new int[0x10000];
    java.util.Arrays.fill(memory, 0x5800, 0x5B00, 0x38);
    int x = 2, y = 120, half = 0, rising = 0;
    half(memory, 0, 0);
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 4000; tick++) {
      int pair = tick / 400;
      long keys = (tick / 60 % 2 == 0 ? RIGHT : LEFT) | (tick % 53 == 5 ? JUMP : 0);
      if (tick % 400 == 0) {
        half(memory, pair, half);
        memory[LEVEL] = keepsThePair ? pair : 0;
        if (keepsThePair && tick > 0) {
          draw(memory, x, y, 0);
          for (int line = 0; line < 192; line++)
            for (int column = 0; column < 32; column++)
              memory[address(column, line)] = (pair * 53 + column * 7 + line * 3) & 0xFF | 1;
          half(memory, pair, half);
          x = 15;
          y = 60;
          rising = 0;
        }
      }
      draw(memory, x, y, 0);
      x += (keys & RIGHT) != 0 ? 1 : -1;
      if (x > 29 && half == 0 || x < 1 && half == 1) {
        half = 1 - half;
        half(memory, pair, half);
        x = half == 1 ? 1 : 29;
      }
      x = Math.max(1, Math.min(29, x));
      if ((keys & JUMP) != 0 && rising == 0)
        rising = 40;
      if (rising > 0)
        y += rising-- > 20 ? -2 : 2;
      memory[X] = x;
      memory[Y] = y;
      draw(memory, x, y, tick + 2);
      builder.sample(keys, tick, address -> memory[address]);
    }
    return builder.build();
  }

  private static void half(int[] memory, int pair, int half) {
    memory[ROOM] = half;
    for (int line = 90; line < 106; line++)
      for (int column = 0; column < 32; column++)
        memory[address(column, line)] = ((pair * 2 + half) * 29 + column * (pair + 3) + line) & 0xFF | 1;
  }

  /** six rooms one below the other, gone round by their sides several times before going down to the next, and back up. */
  private static Timeline theRoomsThatCloseOnThemselves() {
    int[] memory = new int[0x10000];
    java.util.Random person = new java.util.Random(7);
    int x = 2, y = 40, room = 0, way = 1, inIt = 0;
    whole(memory, 0);
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 9000; tick++) {
      inIt++;
      long walk = person.nextInt(6) == 0 ? LEFT : RIGHT;
      long keys = person.nextInt(5) == 0 ? 0 : inIt < 150 ? walk : way > 0 ? DOWN : UP;
      draw(memory, x, y, 0);
      x += (keys & RIGHT) != 0 ? 1 : (keys & LEFT) != 0 ? -1 : 0;
      x = x > 29 ? 1 : x < 1 ? 29 : x;
      y += (keys & DOWN) != 0 ? 2 : (keys & UP) != 0 ? -2 : 0;
      if (y > 176 || y < 8) {
        room += way;
        y = way > 0 ? 8 : 176;
        way = room == ROOMS.length - 1 || room == 0 ? -way : way;
        whole(memory, room);
        inIt = 0;
      }
      memory[X] = x;
      memory[Y] = y;
      draw(memory, x, y, tick + 2);
      builder.sample(keys, tick, address -> memory[address]);
    }
    return builder.build();
  }

  private static void whole(int[] memory, int room) {
    memory[ROOM] = ROOMS[room];
    for (int line = 0; line < 192; line++)
      for (int column = 0; column < 32; column++)
        memory[address(column, line)] = (ROOMS[room] * 29 + column * (room + 3) + line) & 0xFF | 1;
  }

  private static List<String> roomCell(Timeline timeline) {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(timeline));
    return run.board().ofType("room_cell").stream().map(f -> String.format("%04X %s", f.lo(), f.proof().holds() ? "proven" : "not proven")).toList();
  }

  /** right through the six rooms, left back through them, then back and forth in the first; the neighbours kept when asked. */
  private static Timeline theGame(boolean keepsNeighbours, boolean byAddress, boolean putsAway) {
    return theGame(keepsNeighbours, byAddress, putsAway, ROOM);
  }

  /** the same, the room kept at the cell given; the screen in black on white but its bottom rows, never seen, where a cell on the screen goes. */
  private static Timeline theGame(boolean keepsNeighbours, boolean byAddress, boolean putsAway, int roomCell) {
    int[] memory = new int[0x10000];
    java.util.Arrays.fill(memory, 0x5800, 0x5800 + 21 * 32, 0x38);
    int[] at = {0};
    int x = 2, y = 120, rising = 0, away = 0;
    enter(memory, 0, keepsNeighbours, byAddress, roomCell);
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < (byAddress ? 2400 : 1200); tick++) {
      long walk = byAddress ? (tick / 180 % 2 == 0 ? RIGHT : LEFT) : tick < 180 ? RIGHT : tick < 360 ? LEFT : tick / 10 % 2 == 0 ? RIGHT : LEFT;
      long keys = walk | (tick % 53 == 5 ? JUMP : 0);
      if (away < 0)
        draw(memory, x, y, 0);
      if ((keys & RIGHT) != 0)
        if (x < 29)
          x++;
        else if (at[0] < ROOMS.length - 1) {
          enter(memory, ++at[0], keepsNeighbours, byAddress, roomCell);
          x = 1;
          away = putsAway ? 3 : 0;
        }
      if ((keys & LEFT) != 0)
        if (x > 1)
          x--;
        else if (at[0] > 0) {
          enter(memory, --at[0], keepsNeighbours, byAddress, roomCell);
          x = 29;
          away = putsAway ? 3 : 0;
        }
      if ((keys & JUMP) != 0 && rising == 0)
        rising = 40;
      if (rising > 0)
        y += rising-- > 20 ? -2 : 2;
      memory[X] = x;
      memory[Y] = away-- > 0 ? 226 : y;
      if (away < 0)
        draw(memory, x, y, tick + 2);
      builder.sample(keys, tick, address -> memory[address]);
    }
    return builder.build();
  }

  /** the room's number, or, kept by address, the address of its data: 8000, 8080, 8100... whose low byte repeats every other room. */
  private static void enter(int[] memory, int room, boolean keepsNeighbours, boolean byAddress, int roomCell) {
    memory[roomCell] = byAddress ? room * 0x80 & 0xFF : ROOMS[room];
    if (byAddress)
      memory[roomCell + 1] = 0x80 + (room * 0x80 >> 8);
    memory[TO_THE_RIGHT] = keepsNeighbours && room < ROOMS.length - 1 ? ROOMS[room + 1] : 0;
    memory[TO_THE_LEFT] = keepsNeighbours && room > 0 ? ROOMS[room - 1] : 0;
    for (int line = 90; line < 106; line++)
      for (int column = 0; column < 32; column++)
        memory[address(column, line)] = (ROOMS[room] * 29 + column * (room + 3) + line) & 0xFF | 1;
  }

  /** eight rows of one byte at the column and row, each row with its own pattern, another at every step; 0 rubs it out. */
  private static void draw(int[] memory, int column, int row, int step) {
    for (int line = row; line < row + 8; line++)
      memory[address(column, line)] = step == 0 ? 0 : (step * 37 + (line - row) * 11 & 0x7F) | 0x80;
  }

  private static int address(int column, int line) {
    return 0x4000 | (line & 0xC0) << 5 | (line & 7) << 8 | (line & 0x38) << 2 | column;
  }
}
