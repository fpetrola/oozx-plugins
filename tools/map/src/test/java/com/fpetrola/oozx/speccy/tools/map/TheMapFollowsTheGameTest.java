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

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The map goes on beyond the recording it was made from: a side left by while the game is played adds the room beside at once. */
class TheMapFollowsTheGameTest {
  private static final int X = 0x9000, Y = 0x9001;
  private static final PlayerPosition.Kept KEPT = new PlayerPosition.Kept() {
    public int xCell() {
      return X;
    }

    public int yCell() {
      return Y;
    }

    public int[] box(int x, int y) {
      return new int[]{x, 2, y, 16};
    }
  };

  @Test
  void walkingOutByTheRightPutsTheNextRoomOnTheRightAtOnce() {
    LeapMap map = new LeapMap(aWalkAcrossAndBack(), KEPT);
    while (map.advance()) {
    }
    assertEquals(new LeapMap.Square(0, 0, 0), map.now());
    int rooms = map.rooms();
    byte[] screen = new byte[Screens.SCREEN];
    for (int column = 1; column <= 29; column++)
      map.followed(column, 100, screen);
    assertEquals(new LeapMap.Square(0, 0, 0), map.now(), "walking to the right end is still the same room");
    map.followed(0, 100, screen);
    assertEquals(new LeapMap.Square(0, 1, 0), map.now(), "from the right end to the left one, having walked right: the room on the right");
    assertEquals(rooms, map.rooms(), "the room left stays on the map; the one come into is drawn from the screen until it is left");
    map.followed(29, 100, screen);
    assertEquals(new LeapMap.Square(0, 1, 0), map.now(), "back at the right end without having walked left is no way out: a death puts the player anywhere");
  }

  /** the player walks from column 0 to 29 and back to 0 along one row, so both ends of the range are known. */
  private static Timeline aWalkAcrossAndBack() {
    int[] memory = new int[0x10000];
    memory[Y] = 100;
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 58; tick++) {
      memory[X] = tick < 29 ? tick + 1 : 58 - tick - 1;
      memory[0x4000] = tick;
      builder.sample(0, tick, address -> memory[address]);
    }
    return builder.build();
  }
}
