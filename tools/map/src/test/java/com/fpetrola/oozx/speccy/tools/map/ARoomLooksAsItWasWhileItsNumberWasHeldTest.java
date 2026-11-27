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
package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.PlayerPosition;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * Monty on the Run changes the room's number and draws the next room in one tick, and puts the player
 * at the other end in the next: when the leap is seen, the screen already shows the room come into.
 */
class ARoomLooksAsItWasWhileItsNumberWasHeldTest {
  private static final int X = 0x9000, Y = 0x9001, ROOM = 0x9100;

  @Test
  void aRoomLooksAsTheScreenWasWhileTheGameHeldItsNumber() {
    LeapMap map = new LeapMap(theGame(), new Kept(), ROOM);
    while (map.advance()) {
    }
    BufferedImage drawn = map.drawn();
    int[] size = map.size();
    assertEquals(2, map.rooms());
    assertEquals(0x000000, drawn.getRGB(size[0] / 4, size[1] / 2) & 0xFFFFFF, "the first room is all ink");
    assertNotEquals(0x000000, drawn.getRGB(3 * size[0] / 4, size[1] / 2) & 0xFFFFFF, "the second, where the player is, all paper");
  }

  /**
   * Walks right from room 1 into room 2, ten steps in, back out to the left and ten steps into room 1,
   * and so on, seven times, ending in room 2. At the edge, the number changes and the next room is
   * drawn in one tick, and the player is put at the other edge in the next.
   */
  private static Timeline theGame() {
    int[] memory = new int[0x10000];
    for (int address = 0x5800; address < 0x5B00; address++)
      memory[address] = 0x38;
    memory[X] = 15;
    memory[Y] = 100;
    memory[ROOM] = 1;
    show(memory, 1);
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    int way = 1, frame = 0;
    for (int crossings = 0; crossings < 7; crossings++, way = -way) {
      for (int edge = way > 0 ? 29 : 2; memory[X] != edge; frame++) {
        memory[X] += way;
        builder.sample(0, frame, address -> memory[address]);
      }
      memory[ROOM] = 3 - memory[ROOM];
      show(memory, memory[ROOM]);
      builder.sample(0, frame++, address -> memory[address]);
      memory[X] = way > 0 ? 2 : 29;
      builder.sample(0, frame++, address -> memory[address]);
      for (int step = 0; step < 10; step++, frame++) {
        memory[X] += way;
        builder.sample(0, frame, address -> memory[address]);
      }
    }
    return builder.build();
  }

  private static void show(int[] memory, int room) {
    for (int address = 0x4000; address < 0x5800; address++)
      memory[address] = room == 1 ? 0xFF : 0;
  }

  /** the player's column and row as they are. */
  private static final class Kept implements PlayerPosition.Kept {
    public int xCell() {
      return X;
    }

    public int yCell() {
      return Y;
    }

    public int[] box(int x, int y) {
      return new int[]{x, 1, y, 8};
    }

    public int[] trail(Timeline timeline, boolean ofTheRow) {
      return timeline.trail(ofTheRow ? Y : X);
    }
  }
}
