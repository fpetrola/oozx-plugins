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
 * where something moved leaves them out. A room whose picture shares much with the last one is drawn
 * with fewer bytes, but its data are loaded: thousands of cells of memory rewritten at once.
 */
public final class Redraws implements Technique {
  private static final Decl DECL = Decl.phase(2)
      .name("redraws")
      .says("a tick in which more of the screen changes than anything moving on it could change, or more of memory"
          + " is rewritten than the game's own work rewrites, is a redraw of the whole")
      .witness("jsw", "108 of 21686 ticks")
      .knob(Knob.of("pixels.changed", 1024, "a sixth of the 6144 pixel bytes: a sprite and its trail are tens"
          + " of bytes, a room drawn afresh is thousands"))
      .knob(Knob.of("cells.rewritten", 1024, "cells of memory outside the screen rewritten in one tick: 99.9% of the ticks"
          + " rewrite 339 at most in Jet Set Willy, 263 in Rex, 528 in Dynamite Dan II; Jet Set Willy loads a room"
          + " with 2053 to 2879 while redrawing 953 to 1002 bytes of the screen, short of the other knob"))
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
      boolean redraw = tick < timeline.ticks() && (screen.pixelsChanged(tick) > DECL.knob("pixels.changed").value()
          || timeline.firstChange(tick + 1) - firstOutside(timeline, tick) > DECL.knob("cells.rewritten").value());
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

  /** the first change of the tick outside the screen: a tick's changes come sorted by address. */
  private static int firstOutside(Timeline timeline, int tick) {
    int change = timeline.firstChange(tick), end = timeline.firstChange(tick + 1);
    while (change < end && timeline.address(change) < Screen.END)
      change++;
    return change;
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
