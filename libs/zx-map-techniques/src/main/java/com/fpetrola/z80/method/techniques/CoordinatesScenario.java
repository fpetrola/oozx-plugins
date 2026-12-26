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
package com.fpetrola.z80.method.techniques;

import com.fpetrola.z80.method.Scenario;
import com.fpetrola.z80.method.Setup;
import com.fpetrola.z80.method.Store;

/**
 * Where the player is, asked of the game over time: what is a copy of the screen and when all of it
 * is drawn again, which cells the screen follows, which two of them name one place, which of those
 * the keys govern, and, from when that one leaves a room, which cell says the room.
 */
public final class CoordinatesScenario implements Scenario {
  private final Store results;
  private final PlayerTold told;
  private final int keysX, keysY;

  public CoordinatesScenario(Store results) {
    this(results, null);
  }

  /** With the player already told, nothing is asked of who they are: only how the screen reads them, and the room. */
  public CoordinatesScenario(Store results, PlayerTold told) {
    this(results, told, -1, -1);
  }

  /** Watching the screen, knowing besides the cells the keys say keep the player: see {@link PlayerPosition#PlayerPosition(int, int)}. */
  public CoordinatesScenario(Store results, int keysX, int keysY) {
    this(results, null, keysX, keysY);
  }

  private CoordinatesScenario(Store results, PlayerTold told, int keysX, int keysY) {
    this.results = results;
    this.told = told;
    this.keysX = keysX;
    this.keysY = keysY;
  }

  @Override
  public String name() {
    return "coordenadas";
  }

  @Override
  public void declare(Setup setup) {
    if (told != null) {
      setup.phase(2, "what is a copy of the screen, and when all of it is drawn").with(new ScreenCopies()).with(new Redraws()).and()
          .phase(4, "what the screen follows").with(new ScreenAxis(told.cells())).and()
          .phase(7, "the player").with(told).and()
          .phase(8, "the room").with(new RoomCell()).and()
          .fixedPoint(6, "each phase reads the one before off the previous round's board")
          .results(results)
          .intermediates(results);
      return;
    }
    setup.phase(2, "what is not a variable, and when nothing can be told").with(new ScreenCopies()).with(new Redraws()).with(new Autonomous()).with(new HumanMoves()).and()
        .phase(3, "what is not the player").with(new NotThePlayer()).and()
        .phase(4, "what the screen follows").with(new ScreenAxis()).and()
        .phase(5, "what moves on the screen").with(new OnScreenPairs()).with(new DerivedCells()).and()
        .phase(6, "what the keys govern").with(new GovernedByKeys()).and()
        .phase(7, "the player").with(new PlayerPosition(keysX, keysY)).and()
        .phase(8, "the room").with(new RoomCell()).and()
        .fixedPoint(9, "each phase reads the one before off the previous round's board: six rounds fill it and one more says nothing moved")
        .results(results)
        .intermediates(results);
  }
}
