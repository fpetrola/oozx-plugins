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
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * THE COPIES OF THE SCREEN: cells of a buffer the game composes its picture in before it shows it.
 * Whenever one changes, one same byte of the display file takes the value it took, in that tick or
 * the next. They are thousands, they move with everything that is drawn, and none is a variable.
 */
public final class ScreenCopies implements Technique {
  static final String TOLD = "screen_copies_told";
  private static final Decl DECL = Decl.phase(2)
      .name("screen copies")
      .says("a cell every change of which one same byte of the display file mirrors, in that tick or the"
          + " next, is a copy of the screen and not a variable")
      .witness("jsw", "1452 of the 1510 cells that move in runs are copies -the buffers at 6000 and 7000-;"
          + " in Dynamite Dan, which draws straight on the screen, none")
      .knob(Knob.of("copy.share", 0.9, "the share of a cell's changes the display has to mirror: measured"
          + " in two heaps with nothing between, 0.9 to 1 for a buffer in Jet Set Willy and under 0.1 for"
          + " a variable; nothing in Dynamite Dan reaches 0.7"))
      .knob(Knob.of("changes.minimum", 20, "with fewer changes than this any byte of the display matches by accident"))
      .frozenIn("CoordinatesTest");

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Timeline timeline = capture.timeline();
    if (timeline == null)
      return Result.noData("this run has no timeline: the copies of the screen are told by how memory and the display change together");
    int[] shown = new int[timeline.changes()], from = new int[timeline.ticks() + 2];
    int count = 0;
    for (int tick = 0; tick < timeline.ticks(); tick++) {
      from[tick] = count;
      for (int change = timeline.firstChange(tick); change < timeline.firstChange(tick + 1) && timeline.address(change) < Screen.END; change++)
        shown[count++] = timeline.value(change) << 13 | timeline.address(change) - Timeline.FROM;
      Arrays.sort(shown, from[tick], count);
    }
    from[timeline.ticks()] = from[timeline.ticks() + 1] = count;
    List<Fact> facts = new ArrayList<>();
    int copies = 0, runStart = -1;
    for (int cell = Screen.END; cell <= 0x10000; cell++) {
      boolean copy = cell < 0x10000 && mirrored(timeline.changesOf(cell), shown, from) >= DECL.knob("copy.share").value();
      if (copy && runStart < 0)
        runStart = cell;
      if (!copy && runStart >= 0) {
        facts.add(Fact.of(2, DECL.name(), "screen_copy", String.format("%04X", runStart), runStart, cell - 1,
            Proof.proven("the display mirrors their changes").with("cells", cell - runStart)));
        runStart = -1;
      }
      copies += copy ? 1 : 0;
    }
    facts.add(Fact.inTime(2, DECL.name(), TOLD, "all", 0, Math.max(0, timeline.ticks() - 1),
        Proof.proven(copies + " cells are copies of the screen").with("cells", copies)));
    Map<String, Object> data = new LinkedHashMap<>();
    data.put("copies", copies);
    return Result.of(facts, data, String.format("===== SCREEN COPIES =====%n  %d cells in %d stretches%n", copies, facts.size() - 1));
  }

  /** the share of the cell's changes that its best byte of the display mirrors. */
  private static double mirrored(int[] changes, int[] shown, int[] from) {
    if (changes.length < DECL.knob("changes.minimum").value())
      return 0;
    Set<Integer> candidates = null;
    for (int k = 0; k < changes.length && k < 12 && (candidates == null || candidates.size() > 4); k++) {
      Set<Integer> now = new HashSet<>();
      int tick = changes[k] >>> 8, value = changes[k] & 0xff;
      for (int around = tick; around <= tick + 1; around++)
        for (int at = lowest(shown, from[around], from[around + 1], value << 13); at < from[around + 1] && shown[at] >>> 13 == value; at++)
          now.add(shown[at] & 0x1fff);
      if (candidates == null)
        candidates = now;
      else
        candidates.retainAll(now);
    }
    if (candidates == null || candidates.isEmpty() || candidates.size() > 64)
      return 0;
    int best = 0;
    for (int place : candidates) {
      int hits = 0;
      for (int change : changes) {
        int tick = change >>> 8, key = (change & 0xff) << 13 | place;
        if (Arrays.binarySearch(shown, from[tick], from[tick + 1], key) >= 0 || Arrays.binarySearch(shown, from[tick + 1], from[tick + 2], key) >= 0)
          hits++;
      }
      best = Math.max(best, hits);
    }
    return (double) best / changes.length;
  }

  private static int lowest(int[] sorted, int from, int to, int key) {
    int at = Arrays.binarySearch(sorted, from, to, key);
    return at < 0 ? -at - 1 : at;
  }
}
