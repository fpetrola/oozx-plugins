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
import com.fpetrola.z80.method.Store;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.DrawnAt;
import com.fpetrola.z80.method.techniques.PlayerAndRoom;
import com.fpetrola.z80.method.techniques.PlayerPosition;
import com.fpetrola.z80.method.techniques.ScreenAxis;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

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

  /**
   * A thing kept in columns and rows of eight pixels, taken off the screen before every tick -Jungle Trouble-, and a fire that never
   * goes out: watching the screen the cells follow the fire, and only where the thing was seen drawn tells how they are read.
   */
  @Test
  void aPlaceNeverSeenAtATickIsReadByWhereItWasSeenDrawn() {
    int[] memory = new int[0x10000];
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 2400; tick++) {
      memory[X] = Math.abs(tick % 62 - 31);
      memory[X + 1] = 5 + Math.abs(tick / 7 % 32 - 16);
      for (int fire = 20; fire < 25; fire++)
        for (int row = 0; row < 8; row++)
          memory[0x4000 + row * 256 + fire] = (tick + fire + row) % 255 + 1;
      builder.sample(0, tick, address -> memory[address]);
    }
    Timeline game = builder.build();
    PlayerPosition.Kept blind = PlayerAndRoom.told(game, QUIET, X, X + 1).kept(),
        seen = PlayerAndRoom.told(game, QUIET, X, X + 1, new DrawnAt(8, 0, 16), new DrawnAt(8, -8, 16)).kept();
    assertNotEquals(2, blind.box(12, 13)[0] - blind.box(10, 13)[0], "read by the fire");
    assertArrayEquals(new int[]{12, 2, 96, 16}, seen.box(12, 13));
  }

  /** With the player told no other cell is read: asked only of theirs it says of them the same as asked of all, in far less time. */
  @Test
  void askedOnlyOfSomeCellsItSaysTheSameOfThem() {
    for (boolean copied : new boolean[]{false, true})
      for (int drawn : new int[]{7, 10}) {
        Timeline game = theGame(copied, drawn);
        for (int cell : new int[]{EARLIER, X, X + 1})
          assertEquals(offered(new ScreenAxis(), game, cell).toString(), offered(new ScreenAxis(cell), game, cell).toString());
      }
    assertEquals(1, offered(theGame(true, 10), EARLIER).size());
  }

  /** Drawn as it is read: what was seen changes nothing, though it says some other size. */
  @Test
  void aPlaceTheScreenReadsAtItsStepStaysAsItWas() {
    int[] memory = new int[0x10000];
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 2400; tick++) {
      memory[X] = Math.abs(tick % 400 - 200);
      memory[X + 1] = 20 + Math.abs(tick % 200 - 100);
      int row = memory[X + 1];
      memory[0x4000 | (row & 0xC0) << 5 | (row & 7) << 8 | (row & 0x38) << 2 | memory[X] / 8 + 2] = tick % 255 + 1;
      builder.sample(0, tick, address -> memory[address]);
    }
    Timeline game = builder.build();
    PlayerPosition.Kept blind = PlayerAndRoom.told(game, QUIET, X, X + 1).kept(), seen = PlayerAndRoom.told(game, QUIET, X, X + 1, new DrawnAt(1, 90, 30), new DrawnAt(1, 90, 30)).kept();
    assertArrayEquals(blind.box(80, 50), seen.box(80, 50));
  }

  private static final Store QUIET = new Store() {
    public void intermediates(int round, Blackboard board) {
    }

    public void result(String technique, java.util.Map<String, Object> data) {
    }

    public void report(String text) {
    }
  };

  private static List<Fact> offered(Timeline game, int cell) {
    return offered(new ScreenAxis(), game, cell);
  }

  private static List<Fact> offered(ScreenAxis axis, Timeline game, int cell) {
    return axis.run(Capture.ofTimeline(game), told()).facts().stream().filter(fact -> fact.lo() == cell).toList();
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
