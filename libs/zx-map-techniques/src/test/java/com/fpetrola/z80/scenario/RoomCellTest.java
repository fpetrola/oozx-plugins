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
  private static final int X = 0x9000, Y = 0x9001, ROOM = 0x9002, TO_THE_RIGHT = 0x9100, TO_THE_LEFT = 0x9101;
  private static final int[] ROOMS = {7, 3, 12, 5, 9, 1};
  private static final long RIGHT = 1L << 25, LEFT = 1L << 26, JUMP = 1L << 35, UP = 1L << 27, DOWN = 1L << 28;

  @Test
  void aGameThatKeepsItsNeighboursProvesItsRoomCellWalkedOnce() {
    assertEquals(List.of("9002 proven"), roomCell(theGame(true, false, false)), "Wanted: Monty Mole keeps the rooms each side leads to in C520..C523");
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

  private static List<String> roomCell(Timeline timeline) {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(timeline));
    return run.board().ofType("room_cell").stream().map(f -> String.format("%04X %s", f.lo(), f.proof().holds() ? "proven" : "not proven")).toList();
  }

  /** right through the six rooms, left back through them, then back and forth in the first; the neighbours kept when asked. */
  private static Timeline theGame(boolean keepsNeighbours, boolean byAddress, boolean putsAway) {
    int[] memory = new int[0x10000];
    int[] at = {0};
    int x = 2, y = 120, rising = 0, away = 0;
    enter(memory, 0, keepsNeighbours, byAddress);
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
          enter(memory, ++at[0], keepsNeighbours, byAddress);
          x = 1;
          away = putsAway ? 3 : 0;
        }
      if ((keys & LEFT) != 0)
        if (x > 1)
          x--;
        else if (at[0] > 0) {
          enter(memory, --at[0], keepsNeighbours, byAddress);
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
  private static void enter(int[] memory, int room, boolean keepsNeighbours, boolean byAddress) {
    memory[ROOM] = byAddress ? room * 0x80 & 0xFF : ROOMS[room];
    if (byAddress)
      memory[ROOM + 1] = 0x80 + (room * 0x80 >> 8);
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
