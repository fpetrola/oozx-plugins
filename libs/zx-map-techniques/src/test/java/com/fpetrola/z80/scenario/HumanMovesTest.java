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
import com.fpetrola.z80.method.techniques.HumanMoves;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A person holds a key as long as they please and rests as long as they please: the column they walk
 * takes stretches of many lengths, seldom the last one again, and rests of many lengths. A guardian
 * patrols the same stretch over and over, a counter never rests, and what chases the player goes where
 * he went, as human as he is, but four of them in a table one after the other.
 */
class HumanMovesTest {
  private static final int X = 0x9000, GUARDIAN = 0x9001, COUNTER = 0x9002, CHASERS = 0x9100, CHASER_SIZE = 4, CHASER_SLOTS = 4;

  @Test
  void onlyThePlaceAPersonWalksMovesLikeAPerson() {
    com.fpetrola.z80.method.Technique.Result result = new HumanMoves().run(Capture.ofTimeline(theGame()), Blackboard.EMPTY);
    assertEquals(List.of("9000"), result.facts().stream().filter(f -> f.type().equals("human_moves")).map(Fact::key).toList());
    assertEquals(List.of("9100", "9104", "9108", "910C"), result.facts().stream().filter(f -> f.type().equals("human_in_a_table")).map(Fact::key).toList());
    assertEquals(java.util.Set.of(X), HumanMoves.cells(theGame()));
    assertEquals(CHASER_SLOTS, result.data().get("in tables"), "what chases the player moves as humanly as he does, but in a table");
  }

  /**
   * 8000 ticks. The person holds right or left for 1 to 60 ticks and rests 0 to 40 between, the column
   * stepping by 2 inside 4..230; four chasers in a table go where the player was 5, 10, 15 and 20 ticks
   * before. The guardian walks 20 to 90 and back, the counter steps every tick.
   */
  private static Timeline theGame() {
    int[] memory = new int[0x10000];
    memory[X] = 100;
    memory[GUARDIAN] = 20;
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    long seed = 12345;
    int holding = 0, resting = 0, way = 1, guardianWay = 1;
    int[] was = new int[8000];
    for (int tick = 0; tick < 8000; tick++) {
      seed = seed * 6364136223846793005L + 1442695040888963407L;
      int chance = (int) (seed >>> 33);
      long keys = 0;
      if (holding > 0) {
        holding--;
        keys = way > 0 ? 1 : 2;
        memory[X] = Math.max(4, Math.min(230, memory[X] + 2 * way));
        if (holding == 0)
          resting = chance % 41;
      } else if (resting > 0)
        resting--;
      else {
        holding = 1 + chance % 60;
        way = chance / 60 % 2 == 0 ? 1 : -1;
      }
      was[tick] = memory[X];
      for (int chaser = 0; chaser < CHASER_SLOTS; chaser++)
        memory[CHASERS + chaser * CHASER_SIZE] = was[Math.max(0, tick - 5 * (chaser + 1))];
      if (memory[GUARDIAN] == 20 || memory[GUARDIAN] == 90)
        guardianWay = memory[GUARDIAN] == 20 ? 1 : -1;
      memory[GUARDIAN] += guardianWay;
      memory[COUNTER] = memory[COUNTER] + 1 & 0xFF;
      builder.sample(keys, tick, address -> memory[address]);
    }
    return builder.build();
  }
}
