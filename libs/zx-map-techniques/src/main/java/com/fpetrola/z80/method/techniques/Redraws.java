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
import com.fpetrola.z80.method.Knob;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Timeline;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * THE TICKS THE WHOLE SCREEN IS DRAWN AGAIN IN: a room entered, a title shown. In them the screen
 * changes everywhere, so they say nothing about where any one thing is, and whoever asks the screen
 * where something moved leaves them out.
 */
public final class Redraws implements Technique {
  private static final Decl DECL = Decl.phase(2)
      .name("redraws")
      .says("a tick in which more of the screen changes than anything moving on it could change is a redraw of the whole")
      .witness("jsw", "108 of 21686 ticks")
      .knob(Knob.of("pixels.changed", 1024, "a sixth of the 6144 pixel bytes: a sprite and its trail are tens"
          + " of bytes, a room drawn afresh is thousands; to be replaced by the rewriting of the room's own data"))
      .frozenIn("CoordinatesTest");

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Timeline timeline = capture.timeline();
    if (timeline == null)
      return Result.noData("this run has no timeline: a redraw is told by how much of the display changes in a tick");
    Screen screen = Screen.of(timeline);
    List<Fact> facts = new ArrayList<>();
    for (int tick = 0, start = -1; tick <= timeline.ticks(); tick++) {
      boolean redraw = tick < timeline.ticks() && screen.pixelsChanged(tick) > DECL.knob("pixels.changed").value();
      if (redraw && start < 0)
        start = tick;
      if (!redraw && start >= 0) {
        facts.add(Fact.inTime(2, DECL.name(), "redraw", "tick " + start, start, tick - 1, Proof.proven("the whole screen is drawn again")));
        start = -1;
      }
    }
    Map<String, Object> data = new LinkedHashMap<>();
    data.put("redraws", facts.size());
    return Result.of(facts, data, String.format("===== REDRAWS =====%n  %d stretches%n", facts.size()));
  }

  /** the ticks of the redraws on the board, and the one before each: what was moving then is drawn with the rest. */
  static boolean[] around(Blackboard board, int ticks) {
    boolean[] around = new boolean[ticks + 1];
    for (Fact redraw : board.ofType("redraw"))
      for (int tick = Math.max(0, redraw.lo() - 1); tick <= redraw.hi(); tick++)
        around[tick] = true;
    return around;
  }
}
