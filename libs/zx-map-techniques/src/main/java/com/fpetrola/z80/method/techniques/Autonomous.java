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
import java.util.BitSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * WHAT MOVES ON ITS OWN, told by its sequence alone: a counter steps the same in every tick, a saw tooth
 * steps the same and always falls back to one value, a countdown only goes down by one step and is set
 * up at once, a cycle repeats the same values in the same order and rhythm, a random byte takes every value with
 * no step of its own. Every one of them changes in ticks with no key held, too: a player who only walks
 * one way in a recording steps like a saw tooth, but only while a key is.
 */
public final class Autonomous implements Technique {
  private static final Decl DECL = Decl.phase(2)
      .name("autonomous")
      .says("a cell that also changes with no key held, and whose every change fits a counter, a saw tooth,"
          + " a countdown, a cycle or a random byte, moves on its own")
      .witness("jsw", "85CB counts the loops, 85D5 is the saw tooth of a jump; neither is the player")
      .knob(Knob.of("changes.minimum", 20, "with fewer changes than this any short run fits some shape"))
      .knob(Knob.of("cycle.repeats", 3, "a sequence seen fewer times than this over is not yet seen to repeat"))
      .knob(Knob.of("random.step.most", 0.05, "the share of the commonest step of a random byte: a byte drawn at"
          + " random gives each of its 256 steps about 0.4%, a coordinate gives its one or two steps a fifth or more"));

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Timeline timeline = capture.timeline();
    if (timeline == null)
      return Result.noData("this run has no timeline: what moves on its own is told by its sequence over time");
    List<Fact> facts = new ArrayList<>();
    Map<String, Integer> byKind = new TreeMap<>();
    for (int cell = Screen.END; cell < 0x10000; cell++) {
      int[] changes = timeline.changesOf(cell);
      if (changes.length < DECL.knob("changes.minimum").value() || !changesWithNoKey(timeline, changes))
        continue;
      String kind = kindOf(timeline, cell, changes);
      if (kind == null)
        continue;
      byKind.merge(kind, 1, Integer::sum);
      facts.add(Fact.of(2, DECL.name(), "autonomous", String.format("%04X", cell), cell, cell,
          Proof.proven("its " + changes.length + " changes are those of a " + kind).with("kind", kind)));
    }
    Map<String, Object> data = new LinkedHashMap<>(byKind);
    return Result.of(facts, data, String.format("===== AUTONOMOUS =====%n  %s%n%s", byKind, Screen.named(facts, "kind")));
  }

  private static boolean changesWithNoKey(Timeline timeline, int[] changes) {
    for (int change : changes) {
      int tick = change >>> 8;
      if (tick > 0 && timeline.keys(tick) == 0 && timeline.keys(tick - 1) == 0)
        return true;
    }
    return false;
  }

  /** the shape every change of the cell fits, the plainest first; null when none does. */
  private static String kindOf(Timeline timeline, int cell, int[] changes) {
    int[] steps = new int[changes.length];
    int previous = timeline.initial(cell);
    for (int k = 0; k < changes.length; k++) {
      steps[k] = (byte) ((changes[k] & 0xff) - previous);
      previous = changes[k] & 0xff;
    }
    if (changes.length >= timeline.ticks() - 1 && allEqual(steps))
      return "counter";
    if (fallsBack(changes, steps, 1) || fallsBack(changes, steps, -1))
      return "saw tooth";
    if (countsDown(changes, timeline.initial(cell)))
      return "countdown";
    if (cycles(changes))
      return "cycle";
    return random(changes, steps) ? "random" : null;
  }

  private static boolean allEqual(int[] steps) {
    for (int step : steps)
      if (step != steps[0])
        return false;
    return true;
  }

  /** every change one same step the given way, or back to one same value at once, and back at least twice. */
  private static boolean fallsBack(int[] changes, int[] steps, int way) {
    int step = 0, back = -1, backs = 0;
    for (int k = 0; k < steps.length; k++) {
      if (steps[k] * way > 0 && (step == 0 || steps[k] == step) && (back < 0 || (changes[k] & 0xff) != back)) {
        step = steps[k];
        continue;
      }
      if (back >= 0 && (changes[k] & 0xff) != back)
        return false;
      back = changes[k] & 0xff;
      backs++;
    }
    return step != 0 && backs >= 2;
  }

  /** every fall one same step, every rise -told as the values are, not as a step- further than that, and some of each. */
  private static boolean countsDown(int[] changes, int initial) {
    int step = 0, rises = 0, previous = initial;
    for (int change : changes) {
      int value = change & 0xff;
      if (value < previous)
        step = step == 0 || step == previous - value ? previous - value : -1;
      previous = value;
    }
    previous = initial;
    for (int change : changes) {
      int value = change & 0xff;
      if (value > previous && value - previous <= step)
        return false;
      rises += value > previous ? 1 : 0;
      previous = value;
    }
    return step > 0 && rises > 0;
  }

  /** the same values in the same order, over and over, and as far apart in time: a jump repeats its heights, but when a key says. */
  private static boolean cycles(int[] changes) {
    int repeats = (int) DECL.knob("cycle.repeats").value();
    for (int period = 2; period * repeats <= changes.length; period++) {
      boolean keeps = true;
      for (int k = period; k < changes.length && keeps; k++)
        keeps = (changes[k] & 0xff) == (changes[k - period] & 0xff)
            && (changes[k] >>> 8) - (changes[k - period] >>> 8) == (changes[period] >>> 8) - (changes[0] >>> 8);
      if (keeps)
        return true;
    }
    return false;
  }

  private static boolean random(int[] changes, int[] steps) {
    BitSet values = new BitSet(256);
    int[] count = new int[256];
    int most = 0;
    for (int k = 0; k < changes.length; k++) {
      values.set(changes[k] & 0xff);
      most = Math.max(most, ++count[steps[k] & 0xff]);
    }
    return values.cardinality() == 256 && most < steps.length * DECL.knob("random.step.most").value();
  }
}
