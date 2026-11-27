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
import java.util.TreeMap;

/**
 * WHAT IS NOT WHERE THE PLAYER IS, though it does not move on its own: what the disassemblies of Jet Set
 * Willy, Manic Miner, Dynamite Dan and Wanted: Monty Mole show is left of their memory -buffers and data of
 * the room loaded as it is drawn, flags, scores, cells that rest at a value- each told by the first thing
 * in its sequence a place of the player never does. That no key moves a cell says nothing here: Abu Simbel's
 * player jumps on his own, and what the keys govern is told by {@link GovernedByKeys}.
 */
public final class NotThePlayer implements Technique {
  private static final Decl DECL = Decl.phase(3)
      .name("not the player")
      .says("a cell that changes as the screen is drawn again, that rests at one value, that"
          + " changes one bit, that only goes one way or that seldom moves is not where the player is")
      .witness("jsw", "of the 840 cells that change and do not move on their own, 835 are buffers, room data and"
          + " guardians that change as the room is drawn, flags and cells that rest")
      .knob(Knob.of("changes.minimum", 20, "with fewer changes than this nothing is told of a sequence"))
      .knob(Knob.of("redraw.share", 0.5, "the share of its changes made as the screen is drawn again: the player's"
          + " cells 0.02 at most in the four games, room data and its buffers 0.86 to 1"))
      .knob(Knob.of("rest.share", 0.9, "the share of the time a cell holds its commonest value: the player's cells 0.02"
          + " to 0.17 in the four games"))
      .knob(Knob.of("one.bit.share", 0.9, "the share of its changes that turn a single bit, with few values: a flag; a"
          + " place stepping by one turns one bit in half its steps"))
      .knob(Knob.of("one.bit.values", 16, "a flag word has few values, a place many"))
      .knob(Knob.of("seldom.every", 0.01, "changes per tick under which a cell seldom moves: the player's cells 0.086"
          + " to 0.5 in the four games, buffers and room data 0.003"));

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Timeline timeline = capture.timeline();
    if (timeline == null)
      return Result.noData("this run has no timeline: what is not the player is told by its sequence over time");
    int ticks = timeline.ticks();
    boolean[] redrawn = Redraws.around(board, ticks);
    List<Fact> facts = new ArrayList<>();
    Map<String, Integer> byWhy = new TreeMap<>();
    for (int cell = Screen.END; cell < 0x10000; cell++) {
      int[] changes = timeline.changesOf(cell);
      if (changes.length < DECL.knob("changes.minimum").value())
        continue;
      String why = why(timeline, cell, changes, redrawn);
      if (why == null)
        continue;
      byWhy.merge(why, 1, Integer::sum);
      facts.add(Fact.of(3, DECL.name(), "not_the_player", String.format("%04X", cell), cell, cell, Proof.proven(why).with("why", why)));
    }
    Map<String, Object> data = new LinkedHashMap<>(byWhy);
    return Result.of(facts, data, String.format("===== NOT THE PLAYER =====%n  %s%n%s", byWhy, Screen.named(facts, "why")));
  }

  private static String why(Timeline timeline, int cell, int[] changes, boolean[] redrawn) {
    int ticks = timeline.ticks(), n = changes.length, inRedraw = 0, oneBit = 0, ups = 0, downs = 0, previous = timeline.initial(cell);
    int[] values = new int[256];
    java.util.BitSet seen = new java.util.BitSet(256);
    int last = 0, lastValue = previous;
    for (int change : changes) {
      int tick = change >>> 8, value = change & 0xff;
      inRedraw += redrawn[tick] || redrawn[Math.min(ticks, tick + 1)] ? 1 : 0;
      oneBit += Integer.bitCount(value ^ previous) == 1 ? 1 : 0;
      ups += value > previous ? 1 : 0;
      downs += value < previous ? 1 : 0;
      seen.set(value);
      values[lastValue] += tick - last;
      last = tick;
      lastValue = value;
      previous = value;
    }
    values[lastValue] += ticks - last;
    if (inRedraw >= n * DECL.knob("redraw.share").value())
      return "it changes as the screen is drawn again";
    if (java.util.Arrays.stream(values).max().orElse(0) >= ticks * DECL.knob("rest.share").value())
      return "it rests at one value";
    if (oneBit >= n * DECL.knob("one.bit.share").value() && seen.cardinality() <= DECL.knob("one.bit.values").value())
      return "it changes one bit";
    if (ups == 0 || downs == 0)
      return "it only goes one way";
    return n < ticks * DECL.knob("seldom.every").value() ? "it seldom moves" : null;
  }
}
