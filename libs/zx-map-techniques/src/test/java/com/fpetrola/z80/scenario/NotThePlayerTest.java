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
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.NotThePlayer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Cells the keys walk the player with are told apart from what the disassemblies of Jet Set Willy, Manic
 * Miner, Dynamite Dan and Wanted: Monty Mole show is left after what moves on its own: data of a room
 * loaded as it is drawn, a cell at rest but now and then, a flag, a score, a cell that seldom moves. Each is
 * named by the first thing that tells it from a place of the player. A guardian is not: by its sequence it
 * is a place like the player's, and only the keys tell them apart.
 */
class NotThePlayerTest {
  private static final int ROOM_DATA = 0x9000, GUARDIAN = 0x9001, AT_REST = 0x9002, FLAG = 0x9003, SCORE = 0x9004, SELDOM = 0x9005,
      X = 0x9006, Y = 0x9007;
  private static final int TICKS = 6000, ROOM_EVERY = 250;

  @Test
  void whatIsNotThePlayerIsNamedAndHisPlaceIsNot() {
    List<Fact> redraws = new ArrayList<>();
    for (int tick = ROOM_EVERY; tick < TICKS; tick += ROOM_EVERY)
      redraws.add(Fact.inTime(2, "redraws", "redraw", "tick " + tick, tick, tick + 1, Proof.proven("the whole screen is drawn again")));
    Map<String, String> named = new TreeMap<>();
    for (Fact fact : new NotThePlayer().run(Capture.ofTimeline(theGame()), Blackboard.of(redraws)).facts())
      named.put(fact.key(), String.valueOf(fact.proof().evidence().get("why")));
    assertEquals(Map.of("9000", "it changes as the screen is drawn again", "9002", "it rests at one value",
        "9003", "it changes one bit", "9004", "it only goes one way", "9005", "it seldom moves"), named);
  }

  /**
   * The player walks right and left as two keys say and jumps with a third at no fixed rhythm; the room
   * changes every 250 ticks, and its data with it; the guardian walks on its own; the cell at rest takes
   * another value only in the tick a walk starts; the flag turns a bit as a jump starts; the score goes up
   * at each jump; the seldom one goes up 3 or down 2 at one walk in four. A byte of the screen changes in
   * every tick, so that every tick is one of the timeline.
   */
  private static Timeline theGame() {
    int[] memory = new int[0x10000];
    memory[X] = 100;
    memory[Y] = 120;
    memory[GUARDIAN] = 5;
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    int way = 1, rising = 0, walks = 0;
    for (int tick = 0; tick < TICKS; tick++) {
      boolean jump = tick % 53 == 5 || tick % 61 == 3;
      long keys = (tick / 40 % 3 == 0 ? 1 : tick / 40 % 3 == 1 ? 2 : 0) | (jump ? 4 : 0);
      boolean walkStarts = tick % 40 == 0 && tick / 40 % 3 != 2;
      if ((keys & 1) != 0 && memory[X] < 230) memory[X] += 2;
      if ((keys & 2) != 0 && memory[X] > 4) memory[X] -= 2;
      if (jump && rising == 0) {
        rising = 20;
        memory[FLAG] ^= 8;
        memory[SCORE] = Math.min(255, memory[SCORE] + 1);
      }
      if (rising > 0) memory[Y] += rising-- > 10 ? -3 : 3;
      if (tick % ROOM_EVERY == 0 && tick > 0) memory[ROOM_DATA] = tick / ROOM_EVERY * 7 & 0xFF;
      if (memory[GUARDIAN] == 5 || memory[GUARDIAN] == 40) way = memory[GUARDIAN] == 5 ? 1 : -1;
      if (tick % 3 != 0) memory[GUARDIAN] += way;
      memory[AT_REST] = walkStarts ? 1 + tick % 5 : 0;
      if (walkStarts && walks++ % 4 == 0) memory[SELDOM] = memory[SELDOM] + (walks % 8 == 1 ? 3 : -2) & 0xFF;
      memory[0x4000] = tick & 0xFF;
      builder.sample(keys, tick, address -> memory[address]);
    }
    return builder.build();
  }
}
