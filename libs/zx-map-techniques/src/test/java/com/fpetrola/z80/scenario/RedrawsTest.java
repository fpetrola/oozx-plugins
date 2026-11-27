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

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.Redraws;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A room entered is drawn afresh: thousands of bytes of the screen change at once, or, when the new room
 * shares much of the old one's picture -Jet Set Willy redraws a thousand bytes, just short of what a whole
 * screen takes-, its data are loaded: thousands of cells of memory rewritten in one tick. A sprite walking
 * changes tens of bytes, and a busy game a few hundred cells.
 */
class RedrawsTest {
  @Test
  void aRoomEnteredIsARedrawEvenIfMuchOfThePictureStays() {
    List<String> redraws = new Redraws().run(Capture.ofTimeline(theGame()), Blackboard.EMPTY).facts().stream().map(Fact::key).toList();
    assertEquals(List.of("tick 100", "tick 200"), redraws);
  }

  /** 300 ticks: a sprite of 40 bytes moving and 200 cells of the game's own busy every tick; at 100 the whole screen drawn again, at 200 a room loaded -2000 cells- with 900 bytes of the screen redrawn. */
  private static Timeline theGame() {
    int[] memory = new int[0x10000];
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 300; tick++) {
      for (int at = 0; at < 40; at++)
        memory[0x4000 + (tick * 40 + at) % 0x1800] = tick + 1 & 0xFF;
      for (int at = 0; at < 200; at++)
        memory[0x9000 + at] = tick + at & 0xFF;
      if (tick == 100)
        for (int at = 0x4000; at < 0x5800; at++)
          memory[at] = memory[at] + 1 & 0xFF;
      if (tick == 200) {
        for (int at = 0; at < 900; at++)
          memory[0x4800 + at] = memory[0x4800 + at] + 1 & 0xFF;
        for (int at = 0; at < 2000; at++)
          memory[0xA000 + at] = memory[0xA000 + at] + 1 & 0xFF;
      }
      builder.sample(0, tick, address -> memory[address]);
    }
    return builder.build();
  }
}
