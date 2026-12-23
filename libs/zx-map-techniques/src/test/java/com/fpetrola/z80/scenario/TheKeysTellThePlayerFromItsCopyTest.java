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

import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Engine;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Store;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.CoordinatesScenario;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A player kept in two cells and copied, as he is drawn, into the two the drawing routine works with -Three Weeks
 * in Paradise's 6CBF and 6CC0, copies of Wally's 6CB6 and 6CB7, that hold another man's place as he is drawn-:
 * the screen follows both pairs alike, and the keys tell which is the player's.
 */
class TheKeysTellThePlayerFromItsCopyTest {
  private static final int X = 0x9000, Y = 0x9001, WORK_X = 0x9100, WORK_Y = 0x9101;
  private static final long RIGHT = 1L << 25, LEFT = 1L << 26, JUMP = 1L << 35;

  @Test
  void theCopyAndThePlayerAreOneThing() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame()));
    assertTrue(run.board().ofType("copy_of").stream().anyMatch(f -> f.lo() == WORK_X || f.lo() == X), "one pair only repeats the other");
  }

  @Test
  void ofThePlayerAndItsCopyTheKeysTellThePlayer() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE, X, Y), Capture.ofTimeline(theGame()));
    assertEquals(List.of(X), cells(run, "player_x"));
    assertEquals(List.of(Y), cells(run, "player_y"));
  }

  @Test
  void ofThePlayerAndItsCopyTheKeysMayTellTheCopy() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE, WORK_X, WORK_Y), Capture.ofTimeline(theGame()));
    assertEquals(List.of(WORK_X), cells(run, "player_x"));
    assertEquals(List.of(WORK_Y), cells(run, "player_y"));
  }

  /** the keys may say the X and no Y: of each axis they choose by itself. */
  @Test
  void theKeysTellingOnlyTheColumnChooseOnlyTheColumn() {
    Timeline game = theGame();
    Store.Run alone = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(game));
    for (int column : new int[]{X, WORK_X}) {
      Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE, column, -1), Capture.ofTimeline(game));
      assertEquals(List.of(column), cells(run, "player_x"));
      assertEquals(cells(alone, "player_y"), cells(run, "player_y"));
    }
  }

  @Test
  void withNothingFromTheKeysTheScreenChoosesAsAlways() {
    Timeline game = theGame();
    Store.Run alone = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(game));
    Store.Run unknown = Engine.run(new CoordinatesScenario(Store.CONSOLE, -1, -1), Capture.ofTimeline(game));
    assertEquals(cells(alone, "player_x"), cells(unknown, "player_x"));
    assertEquals(cells(alone, "player_y"), cells(unknown, "player_y"));
  }

  @Test
  void keysThatSayAnotherThingChangeNothing() {
    Timeline game = theGame();
    Store.Run alone = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(game));
    Store.Run other = Engine.run(new CoordinatesScenario(Store.CONSOLE, 0x9500, 0x9501), Capture.ofTimeline(game));
    assertEquals(cells(alone, "player_x"), cells(other, "player_x"));
    assertEquals(cells(alone, "player_y"), cells(other, "player_y"));
  }

  private static List<Integer> cells(Store.Run run, String type) {
    return run.board().ofType(type).stream().map(Fact::lo).toList();
  }

  /** 1200 ticks of walking right and left and jumping now and then; the player is drawn from the copy, which is where he was a tick before. */
  private static Timeline theGame() {
    int[] memory = new int[0x10000];
    int x = 10, y = 120, rising = 0;
    memory[X] = memory[WORK_X] = x;
    memory[Y] = memory[WORK_Y] = y;
    draw(memory, x, y, 1);
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 1200; tick++) {
      long keys = (tick / 37 % 3 == 0 ? RIGHT : tick / 37 % 3 == 1 ? LEFT : 0) | (tick % 53 == 5 || tick % 61 == 3 ? JUMP : 0);
      draw(memory, memory[WORK_X], memory[WORK_Y], 0);
      if ((keys & RIGHT) != 0 && x < 29) x++;
      if ((keys & LEFT) != 0 && x > 1) x--;
      if ((keys & JUMP) != 0 && rising == 0) rising = 40;
      if (rising > 0) y += rising-- > 20 ? -2 : 2;
      memory[WORK_X] = memory[X];
      memory[WORK_Y] = memory[Y];
      memory[X] = x;
      memory[Y] = y;
      draw(memory, memory[WORK_X], memory[WORK_Y], tick + 2);
      builder.sample(keys, tick, address -> memory[address]);
    }
    return builder.build();
  }

  private static int screen(int column, int row) {
    return 0x4000 | (row & 0xC0) << 5 | (row & 7) << 8 | (row & 0x38) << 2 | column;
  }

  private static void draw(int[] memory, int column, int row, int step) {
    for (int line = Math.max(0, row); line < row + 8; line++)
      memory[screen(column, line)] = step == 0 ? 0 : (step * 37 + (line - row) * 11 & 0x7F) | 0x80;
  }
}
