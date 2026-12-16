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
package com.fpetrola.z80.analysis;

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Trace.Played;
import com.fpetrola.z80.method.Trace.ScreenReach;
import com.fpetrola.z80.method.techniques.PlayerByKeys;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Of the cells the keys move, whose are the player's: the one that goes as the keys say, and the one that draws with it. */
class PlayerByKeysTest {
  private static final int X = 0x9000, Y = 0x9010, SHOT = 0x9002, SHOTS_ROW = 0x9001, COPY = 0x9003;
  private static final long LEFT = 1, RIGHT = 2, UP = 4;
  private final Random random = new Random(7);

  /** left and right walk, up jumps; the shot comes out of where the player is and goes its own way. */
  private List<int[]> play() {
    List<int[]> frames = new ArrayList<>();
    int x = 100, y = 100, shot = 0, row = 0, jump = 0;
    long keys = 0;
    for (int at = 0; at < 2000; at++) {
      if (at % 12 == 0)
        keys = new long[]{0, LEFT, RIGHT, UP}[random.nextInt(4)];
      x += keys == LEFT ? -1 : keys == RIGHT ? 1 : 0;
      jump = jump == 0 && keys == UP ? 16 : Math.max(0, jump - 1);
      y += jump > 8 ? -1 : jump > 0 ? 1 : 0;
      shot = at % 30 == 0 ? x : shot + 2;
      row = at % 30 == 0 ? y : row + at % 2;
      frames.add(new int[]{(int) keys, x & 0xff, y & 0xff, shot & 0xff, row & 0xff, y & 0xff});
    }
    return frames;
  }

  private Map<String, Object> chosen(ScreenReach... reaches) {
    List<int[]> frames = play();
    List<Integer> order = List.of(X, Y, SHOT, SHOTS_ROW, COPY);
    KeyedTrace trace = new KeyedTrace(new AnalysisDB(), List.of(), List.of(reaches), cells -> List.of(), cells -> frames.stream()
        .map(f -> new Played(f[0], java.util.Arrays.stream(cells).map(c -> f[1 + order.indexOf(c)]).toArray())).toList());
    return new PlayerByKeys().run(Capture.onlyTrace(trace), Blackboard.of(List.of(position("x", X), position("x", SHOT), position("y", Y), position("y", SHOTS_ROW), position("y", COPY)))).data();
  }

  private static Fact position(String axis, int cell) {
    return Fact.of(7, "moved by keys", "position_" + axis, "position@" + cell, cell, cell, Proof.ambiguous("one of several"));
  }

  @Test
  void theXGoesAsTheKeysSayAndTheYDrawsWithIt() {
    // the row of the shot is kept nearer to the X, but is drawn by instructions of its own
    assertEquals(Map.of("x", X, "y", Y), chosen(new ScreenReach(0x8000, false, List.of(X), List.of(Y), List.of(), 500),
        new ScreenReach(0x8100, false, List.of(SHOT), List.of(SHOTS_ROW), List.of(), 900)));
  }

  @Test
  void whereBothDrawWithTheXTheNearestIsTheY() {
    assertEquals(Map.of("x", X, "y", COPY), chosen(new ScreenReach(0x8000, false, List.of(X), List.of(Y, COPY), List.of(), 500)));
  }

  @Test
  void withNoPositionNothingIsSaid() {
    assertTrue(new PlayerByKeys().run(Capture.onlyTrace(new KeyedTrace(new AnalysisDB(), List.of(), List.of())), Blackboard.EMPTY).facts().isEmpty());
  }
}
