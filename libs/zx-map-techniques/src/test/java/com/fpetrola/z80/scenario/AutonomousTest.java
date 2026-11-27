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
import com.fpetrola.z80.method.techniques.Autonomous;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Cells that move on their own, each told by its sequence: a counter, a saw tooth, a countdown, a
 * guardian that goes back and forth, a random byte. The player, whom the keys walk both ways and who
 * leaps from one edge to the other when he leaves a room, is none of them; nor is a room number.
 */
class AutonomousTest {
  private static final int COUNTER = 0x9000, SAW = 0x9001, COUNTDOWN = 0x9002, GUARDIAN = 0x9003, RANDOM = 0x9004,
      X = 0x9005, ROOM = 0x9006, WALKS_RIGHT = 0x9007;

  @Test
  void eachCellThatMovesOnItsOwnIsNamedAndThePlayerIsNot() {
    Map<String, String> named = new TreeMap<>();
    for (Fact fact : new Autonomous().run(Capture.ofTimeline(theGame()), Blackboard.EMPTY).facts())
      named.put(fact.key(), String.valueOf(fact.proof().evidence().get("kind")));
    assertEquals(Map.of("9000", "counter", "9001", "saw tooth", "9002", "countdown", "9003", "cycle", "9004", "random"), named);
  }

  /**
   * 3000 ticks. The counter steps by 3 every tick; the saw tooth by 1 every other tick, back to 4 after
   * 20; the countdown goes down by 2 every 5 ticks and is set up to some value when it runs out; the guardian walks
   * 5 to 40 and back; the random byte takes every value. The player walks right and left as the keys
   * say, and from 230 to 2 when he leaves by the right, and the room changes then; a second player only
   * walks right in this run, and is not a saw tooth either as his steps come when a key is held.
   */
  private static Timeline theGame() {
    int[] memory = new int[0x10000];
    memory[SAW] = 4;
    memory[COUNTDOWN] = 200;
    memory[GUARDIAN] = 5;
    memory[X] = 100;
    memory[WALKS_RIGHT] = 10;
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    int way = 1;
    long seed = 7;
    for (int tick = 0; tick < 3000; tick++) {
      long keys = tick / 40 % 3 == 0 ? 1 : tick / 40 % 3 == 1 ? 2 : 0;
      memory[COUNTER] = memory[COUNTER] + 3 & 0xFF;
      if (tick % 2 == 0)
        memory[SAW] = memory[SAW] == 23 ? 4 : memory[SAW] + 1;
      if (tick % 5 == 0)
        memory[COUNTDOWN] = memory[COUNTDOWN] < 10 ? 150 + tick % 50 : memory[COUNTDOWN] - 2;
      if (memory[GUARDIAN] == 5 || memory[GUARDIAN] == 40)
        way = memory[GUARDIAN] == 5 ? 1 : -1;
      memory[GUARDIAN] += way;
      seed = seed * 6364136223846793005L + 1442695040888963407L;
      memory[RANDOM] = (int) (seed >>> 56);
      if (keys == 1) {
        memory[X] = memory[X] >= 230 ? 2 : memory[X] + 2;
        memory[ROOM] += memory[X] == 2 ? 1 : 0;
        memory[WALKS_RIGHT] = memory[WALKS_RIGHT] >= 230 ? 10 : memory[WALKS_RIGHT] + 2;
      } else if (keys == 2 && memory[X] > 4)
        memory[X] -= 2;
      builder.sample(keys, tick, address -> memory[address]);
    }
    return builder.build();
  }
}
