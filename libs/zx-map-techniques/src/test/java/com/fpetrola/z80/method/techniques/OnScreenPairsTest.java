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

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Timeline;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OnScreenPairsTest {
  private static final int X = 0x9000, Y = 0x9001, BAND = 0x9002, ABOVE = 0x9003, ROOM_TICKS = 400, BAND_HEIGHT = 61;

  /**
   * Saboteur 2 keeps, besides the ninja's row, a cell that changes only when a room is drawn and reads as a band 61 rows
   * tall where he always is (664E), though his row's box goes past it at times. With his column both are followed by the
   * screen in every change, and the band a little sooner: his row's box is drawn a tick after the rest of him now and then.
   * The row is the cell that moves with him, not the one that changes as rooms are drawn.
   */
  @Test
  void ofTwoRowsTheScreenFollowsWithTheColumnTheOneThatChangesAsRoomsAreDrawnIsNot() {
    List<Fact> facts = new ArrayList<>();
    Timeline timeline = theGame(facts);
    facts.add(line("screen_column", X, 1));
    facts.add(line("screen_row", Y, 8));
    facts.add(line("screen_row", BAND, BAND_HEIGHT));
    List<String> pairs = new OnScreenPairs().run(Capture.ofTimeline(timeline), Blackboard.of(facts)).facts().stream().map(Fact::key).toList();
    assertTrue(pairs.contains("9000@9001"), "pairs " + pairs);
    assertFalse(pairs.contains("9000@9002"), "pairs " + pairs);
  }

  /** Two rows that move with him, his and the one of his upper half, drawn first: the one the screen follows sooner, as ever. */
  @Test
  void ofTwoRowsThatMoveWithTheThingTheOneTheScreenFollowsSoonerIsThePlace() {
    List<Fact> facts = new ArrayList<>();
    Timeline timeline = theGame(facts);
    facts.add(line("screen_column", X, 1));
    facts.add(line("screen_row", Y, 8));
    facts.add(line("screen_row", ABOVE, 8));
    List<String> pairs = new OnScreenPairs().run(Capture.ofTimeline(timeline), Blackboard.of(facts)).facts().stream().map(Fact::key).toList();
    assertTrue(pairs.contains("9000@9003"), "pairs " + pairs);
    assertFalse(pairs.contains("9000@9001"), "pairs " + pairs);
  }

  private static Fact line(String type, int cell, int size) {
    return Fact.of(4, "by hand", type, String.format("%04X", cell), cell, cell,
        Proof.proven("by hand").with("slope", 0).with("offset", 0).with("size", size));
  }

  /**
   * Three rooms, one band each; the ninja walks back and forth and bobs up and down inside the band. His upper half, above
   * his row, is drawn as he steps; his lower half, his row's box, a tick later every fifth step. His row's box goes past the band at
   * its lowest.
   */
  private static Timeline theGame(List<Fact> facts) {
    int[] memory = new int[0x10000];
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    int x = 5, way = 1, room = 0, y = 30, steps = 0, sampled = 0;
    int[] late = null;
    keep(memory, x, y, room);
    for (int tick = 0; tick < 3 * ROOM_TICKS * 2; tick++) {
      if (late != null) {
        half(memory, late[0], late[1], 0, late[2]);
        half(memory, x, y, 0, tick + 1);
        late = null;
      }
      if (tick > 0 && tick % ROOM_TICKS == 0) {
        whole(memory, x, y, 0);
        room = (room + 1) % 3;
        y = 65 * room + 30;
        whole(memory, x, y, tick + 1);
        facts.add(Fact.inTime(0, "by hand", "redraw", "room " + tick, sampled, sampled + 2, Proof.proven("by hand")));
      } else if (tick % 3 == 0) {
        int wasX = x, wasY = y;
        if (x == 2 || x == 29)
          way = -way;
        x += way;
        if (tick % 7 == 0)
          y = 65 * room + 20 + (tick / 7 % 5) * 9;
        steps++;
        half(memory, wasX, wasY, -8, 0);
        half(memory, x, y, -8, tick + 1);
        if (steps % 5 == 0)
          late = new int[]{wasX, wasY, 0};
        else {
          half(memory, wasX, wasY, 0, 0);
          half(memory, x, y, 0, tick + 1);
        }
      }
      keep(memory, x, y, room);
      if (builder.sample(0, tick, address -> memory[address]))
        sampled++;
    }
    return builder.build();
  }

  private static void keep(int[] memory, int x, int y, int room) {
    memory[X] = x;
    memory[Y] = y;
    memory[BAND] = 65 * room;
    memory[ABOVE] = y - 8;
  }

  private static void whole(int[] memory, int column, int row, int step) {
    half(memory, column, row, -8, step);
    half(memory, column, row, 0, step);
  }

  /** eight rows of one byte from row + from, each with its own pattern, another at every step; 0 rubs it out. */
  private static void half(int[] memory, int column, int row, int from, int step) {
    for (int line = row + from; line < row + from + 8; line++)
      memory[screen(column, line)] = step == 0 ? 0 : (step * 37 + (line - row) * 11 & 0x7F) | 0x80;
  }

  private static int screen(int column, int row) {
    return 0x4000 | (row & 0xC0) << 5 | (row & 7) << 8 | (row & 0x38) << 2 | column;
  }
}
