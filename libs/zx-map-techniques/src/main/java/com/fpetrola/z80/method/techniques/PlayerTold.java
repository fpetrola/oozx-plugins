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

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Decl;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Technique;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * THE PLAYER, TOLD FROM OUTSIDE: another algorithm -{@link PlayerByKeys}, or somebody- says which cells keep them, and
 * all there is to work out is how the screen reads each as a place. Says nothing when it follows either by no line.
 */
public final class PlayerTold implements Technique {
  private static final Decl DECL = Decl.phase(7)
      .name("player told")
      .says("the cells said to keep the player, each read as the place on the screen that follows it best")
      .witness("jsw", "85D3 and 85CF")
      .frozenIn("PlayerByKeysTest");
  private final int x, y;

  public PlayerTold(int x, int y) {
    this.x = x;
    this.y = y;
  }

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    if (capture.timeline() == null)
      return Result.noData("this run has no timeline");
    List<Fact> facts = new ArrayList<>();
    for (boolean row : new boolean[]{false, true}) {
      int cell = row ? y : x;
      // its own line, said a round ago, is no one else's: it would be taken back the next
      if (board.ofType(row ? "screen_row" : "screen_column").stream().noneMatch(f -> f.lo() == cell && !f.proof().evidence().containsKey("told"))) {
        Fact line = ScreenAxis.placeOf(capture.timeline(), board, cell, row);
        if (line == null)
          return Result.noData(String.format("the screen does not follow %04X", cell));
        facts.add(Fact.of(line.phase(), line.technique(), line.type(), line.key(), line.lo(), line.hi(), line.proof().with("told", true)));
      }
      facts.add(Fact.of(7, DECL.name(), row ? "player_y" : "player_x", String.format("%04X", cell), cell, cell, Proof.proven("told")));
    }
    return Result.of(facts, Map.of("x", x, "y", y), String.format("===== PLAYER TOLD =====%n  %04X and %04X%n", x, y));
  }
}
