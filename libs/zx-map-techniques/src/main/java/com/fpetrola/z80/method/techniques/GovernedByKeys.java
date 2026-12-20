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
import com.fpetrola.z80.method.Keys;
import com.fpetrola.z80.method.Knob;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.Screen.Line;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * WHAT THE KEYS GOVERN, among what moves on the screen: a place one key sends one way and another
 * the other -its steps under each, as places and not as bytes-, or one a key sets going from rest.
 * A guardian goes its way whatever is held. Asked of the cells the screen follows, in pairs or not, but
 * those that move on their own or are told not to be the player: of every cell of memory, buffers and
 * counters would crowd in.
 */
public final class GovernedByKeys implements Technique {
  private static final int ANY = Keys.COUNT;
  private static final Decl DECL = Decl.phase(6)
      .name("governed by keys")
      .says("a place on the screen that steps one way under one key and the other way under another, or that a"
          + " key sets going from rest more often than chance, is governed by the keys")
      .witness("jsw", "Willy's column 0.58 and his row set going by SPACE 0.73, against 0.01 and less for every guardian")
      .knob(Knob.of("rest", 3, "ticks a place has to have been still for a key going down to be what set it going"))
      .knob(Knob.of("answer", 2, "ticks after the key goes down within which the place has to start: the game moves it in the turn it reads"
          + " the key or one of the next two; Abu Simbel jumps two ticks after the button, and with one the row of 198 jumps was set going by nothing"))
      .knob(Knob.of("chance.every", 16, "one tick in this many is taken as if a key had gone down in it, to know how often the place starts anyway"))
      .caution("the numbers are lower bounds at 95%: a place seen under a key five times says little, and its bound says so")
      .frozenIn("CoordinatesTest");

  private final Screen.Remembered remembered = new Screen.Remembered();

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Timeline timeline = capture.timeline();
    if (timeline == null)
      return Result.noData("this run has no timeline: the keys read in each tick are in it");
    java.util.Set<Integer> notThePlayer = new java.util.HashSet<>();
    for (String type : new String[]{"autonomous", "not_the_player"})
      board.ofType(type).forEach(fact -> notThePlayer.add(fact.lo()));
    Map<Integer, Fact> axis = new LinkedHashMap<>();
    for (Fact pair : board.ofType("on_screen"))
      for (String role : new String[]{"x", "y"}) {
        int cell = (Integer) pair.proof().evidence().get(role);
        for (Fact line : board.ofType("x".equals(role) ? "screen_column" : "screen_row"))
          if (line.lo() == cell && !notThePlayer.contains(cell))
            axis.put(cell, line);
      }
    for (String type : new String[]{"screen_column", "screen_row"})
      for (Fact line : board.ofType(type))
        if (!notThePlayer.contains(line.lo()))
          axis.putIfAbsent(line.lo(), line);
    return remembered.unless(List.copyOf(axis.values()), () -> governed(axis, timeline));
  }

  private Result governed(Map<Integer, Fact> axis, Timeline timeline) {
    List<Fact> facts = new ArrayList<>();
    StringBuilder report = new StringBuilder("===== GOVERNED BY KEYS =====\n");
    for (Map.Entry<Integer, Fact> cell : axis.entrySet()) {
      Fact fact = governed(cell.getKey(), Line.of(cell.getValue()), timeline);
      facts.add(fact);
      report.append(String.format("  %04X  %s%n", cell.getKey(), fact.proof().reason()));
    }
    Map<String, Object> data = new LinkedHashMap<>();
    data.put("governed", facts.stream().filter(f -> f.proof().holds()).count());
    return Result.of(facts, data, report.toString());
  }

  private static Fact governed(int cell, Line line, Timeline timeline) {
    int[] trail = line.trail(timeline, cell), up = new int[Keys.COUNT], down = new int[Keys.COUNT], rested = new int[ANY + 1], started = new int[ANY + 1];
    int rest = (int) DECL.knob("rest").value(), answer = (int) DECL.knob("answer").value(), every = (int) DECL.knob("chance.every").value();
    for (int tick = 1, still = 0; tick < trail.length; tick++) {
      long keys = timeline.keys(tick);
      int step = line.at(trail[tick]) - line.at(trail[tick - 1]);
      // the step counts under every key held: Renegade's left and right come as CAPS SHIFT with 3 and with 4. A bit held
      // all the way, or two keys held together, get the same steps, so their shares draw near and none stands apart
      if (step != 0)
        for (long held = keys; held != 0; held &= held - 1)
          (step > 0 ? up : down)[Long.numberOfTrailingZeros(held)]++;
      if (still >= rest)
        for (int key = 0; key <= ANY; key++) {
          boolean wentDown = key == ANY ? tick % every == 0 : (keys >> key & 1) != 0 && (timeline.keys(tick - 1) >> key & 1) == 0;
          if (!wentDown)
            continue;
          rested[key]++;
          for (int after = tick; after <= tick + answer && after < trail.length; after++)
            if (trail[after] != trail[after - 1]) {
              started[key]++;
              break;
            }
        }
      still = trail[tick] == trail[tick - 1] ? still + 1 : 0;
    }
    double steered = 0, setGoing = 0;
    int oneWay = -1, otherWay = -1, starter = -1;
    for (int one = 0; one < Keys.COUNT; one++) {
      for (int other = 0; other < Keys.COUNT; other++)
        if (one != other && up[one] + down[one] > 0 && up[other] + down[other] > 0) {
          double apart = bound(up[one], up[one] + down[one], -1) - bound(up[other], up[other] + down[other], 1);
          if (apart > steered) {
            steered = apart;
            oneWay = one;
            otherWay = other;
          }
        }
      if (rested[one] > 0 && rested[ANY] > 0) {
        double beyond = bound(started[one], rested[one], -1) - bound(started[ANY], rested[ANY], 1);
        if (beyond > setGoing) {
          setGoing = beyond;
          starter = one;
        }
      }
    }
    String said = steered <= 0 && setGoing <= 0 ? "no key sends it either way nor sets it going"
        : (steered > 0 ? String.format("%s sends it up and %s down, %.2f", Keys.name(oneWay), Keys.name(otherWay), steered) : "no key sends it either way")
        + (setGoing > 0 ? String.format("; %s sets it going, %.2f", Keys.name(starter), setGoing) : "");
    Proof proof = steered > 0 || setGoing > 0 ? Proof.proven(said) : Proof.refuted(said);
    return Fact.of(6, DECL.name(), "governed_by_keys", String.format("%04X", cell), cell, cell,
        proof.with("steered", steered).with("set_going", setGoing));
  }

  /** the Wilson bound, lower or upper, at 95%: how far a share seen in so many cases can be trusted. */
  static double bound(int hits, int cases, int side) {
    double z = 1.96, share = (double) hits / cases, spread = 1 + z * z / cases;
    return (share + z * z / (2 * cases) + side * z * Math.sqrt(share * (1 - share) / cases + z * z / (4.0 * cases * cases))) / spread;
  }
}
