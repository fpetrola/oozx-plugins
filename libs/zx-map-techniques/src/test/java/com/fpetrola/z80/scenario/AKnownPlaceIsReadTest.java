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
import com.fpetrola.z80.method.techniques.ScreenAxis;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A cell already known to be the player's place is read by the line the screen follows it best by, whatever
 * kept it from being found by the screen: Crimbo is not drawn at every step, and Bomb Jack and Jet Set Willy II
 * keep the same place in an earlier cell too.
 */
class AKnownPlaceIsReadTest {
  private static final int X = 0x9001, EARLIER = 0x9000;

  @Test
  void aPlaceNotDrawnAtEveryStepIsReadByTheLineItIsDrawnByMost() {
    Timeline game = theGame(false, 7);
    assertEquals(List.of(), offered(game, X));
    assertEquals("offset 2, 1 wide", read(game));
  }

  @Test
  void aPlaceAnEarlierCellAlwaysHoldsTooIsReadAsItIs() {
    Timeline game = theGame(true, 10);
    assertEquals(List.of(), offered(game, X));
    assertEquals("offset 2, 1 wide", read(game));
  }

  private static List<Fact> offered(Timeline game, int cell) {
    return new ScreenAxis().run(Capture.ofTimeline(game), told()).facts().stream().filter(fact -> fact.lo() == cell).toList();
  }

  private static String read(Timeline game) {
    Fact fact = ScreenAxis.placeOf(game, Blackboard.EMPTY, X, false);
    return "offset " + fact.proof().evidence().get("offset") + ", " + fact.proof().evidence().get("size") + " wide";
  }

  /** the board once the copies of the screen were looked for: there are none. */
  private static Blackboard told() {
    Timeline still = theGame(false, 7);
    return Blackboard.EMPTY.plus(new com.fpetrola.z80.method.techniques.ScreenCopies().run(Capture.ofTimeline(still), Blackboard.EMPTY).facts());
  }

  /** a thing walked from side to side by pixels, at column x / 8 + 2, drawn that many steps of every ten; its place kept in an earlier cell too when asked. */
  private static Timeline theGame(boolean twice, int drawnOfTen) {
    int[] memory = new int[0x10000];
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    int x = 0, way = 1;
    for (int tick = 0; tick < 2400; tick++) {
      x += way;
      if (x == 200 || x == 0)
        way = -way;
      memory[X] = x;
      if (twice)
        memory[EARLIER] = x;
      if (tick % 10 < drawnOfTen)
        memory[0x4800 + x / 8 + 2] = tick % 255 + 1;
      builder.sample(0, tick, address -> memory[address]);
    }
    return builder.build();
  }
}
