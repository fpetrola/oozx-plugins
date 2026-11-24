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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * THE CELLS THAT ONLY REPEAT ANOTHER: one whose every new value another held then, or a tick or two
 * before -where the thing was, kept to rub it out; or where it is, taken from where it meant to go-. The screen follows both and the keys govern both,
 * so they come out as two things where there is one. Which of the two is the place is not said here:
 * in Sir Fred the one that goes first is where he means to go, and the screen follows the one behind.
 */
public final class DerivedCells implements Technique {
  private static final Decl DECL = Decl.phase(5)
      .name("derived cells")
      .says("a cell the screen follows that takes no value another did not hold then, or a tick or two before, repeats it")
      .witness("monty", "FF08 and FF09 against FF02 and FF03: two pairs governed 0.91 and 0.90 that are one player")
      .knob(Knob.of("behind.most", 2, "ticks a copy may be behind: where a thing was is kept for the next turn, or the one after"))
      .frozenIn("CoordinatesScenarioTest");

  private final Screen.Remembered remembered = new Screen.Remembered();

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Timeline timeline = capture.timeline();
    if (timeline == null)
      return Result.noData("this run has no timeline: a copy is told by what two cells hold tick by tick");
    List<Fact> lines = new ArrayList<>(board.ofType("screen_column"));
    lines.addAll(board.ofType("screen_row"));
    return remembered.unless(lines, () -> copies(lines, timeline));
  }

  private Result copies(List<Fact> lines, Timeline timeline) {
    Map<Integer, int[]> trails = new HashMap<>();
    List<Fact> facts = new ArrayList<>();
    StringBuilder report = new StringBuilder("===== DERIVED CELLS =====\n");
    for (Fact copy : lines)
      for (Fact source : lines) {
        if (copy.lo() == source.lo() || !copy.type().equals(source.type()) || facts.stream().anyMatch(f -> f.lo() == copy.lo()))
          continue;
        if (!repeats(trails.computeIfAbsent(source.lo(), timeline::trail), trails.computeIfAbsent(copy.lo(), timeline::trail)))
          continue;
        String said = String.format("takes no value %04X did not hold then or just before", source.lo());
        facts.add(Fact.of(5, DECL.name(), "copy_of", String.format("%04X", copy.lo()), copy.lo(), copy.lo(), Proof.proven(said).with("source", source.lo())));
        report.append(String.format("  %04X %s%n", copy.lo(), said));
      }
    Map<String, Object> data = new LinkedHashMap<>();
    data.put("copies", facts.size());
    return Result.of(facts, data, report.toString());
  }

  /** whether every value the copy takes the source held then or up to so many ticks before, and the source moved besides. */
  private static boolean repeats(int[] source, int[] copy) {
    int most = (int) DECL.knob("behind.most").value();
    for (int tick = most; tick < copy.length; tick++) {
      if (copy[tick] == copy[tick - 1])
        continue;
      boolean held = false;
      for (int behind = 0; behind <= most && !held; behind++)
        held = source[tick - behind] == copy[tick];
      if (!held)
        return false;
    }
    return true;
  }
}
