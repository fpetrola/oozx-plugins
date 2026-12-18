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
import com.fpetrola.z80.method.Trace;
import com.fpetrola.z80.method.Trace.Played;
import com.fpetrola.z80.method.Trace.ScreenReach;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * WHICH OF THE POSITIONS IS THE PLAYER'S: {@link MovedByKeys} leaves several -the player, their copies, a shot
 * that comes out of where they are-, and of those that reach the column, the X is the one whose going one way or
 * the other, from one read of the keys to the next, tells the most of which keys were held: the information the two share, up to
 * three reads after the key -a frame in which the game did not read them says nothing of them-, among those drawn with some row -what only moves the picture, as a frame of animation,
 * is drawn with none-; alike to a hundredth, the one that decides more of the column drawn. The Y is, of those that reach the row and say anything of the keys, the one that
 * decides the row in the writes that X decides the column in, for the two draw the player together; alike to a
 * hundredth, the one kept nearest to it.
 */
public final class PlayerByKeys implements Technique {
  /** how many reads of the keys after a key was held the cell may answer it. */
  private static final int LATEST = 3;
  /** a cell that changed fewer times says nothing of the keys. */
  private static final int CHANGES = 5;
  private static final Decl DECL = Decl.phase(8)
      .name("player by keys")
      .says("of the cells the keys move that reach the column drawn, the one whose way tells the most of the keys held is the"
          + " player's X; of those that reach the row, the one that draws with it is their Y")
      .witness("jsw", "85D3 tells the most of the keys")
      .frozenIn("PlayerByKeysTest");

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Trace trace = capture == null ? null : capture.trace();
    Map<Integer, String> positions = new LinkedHashMap<>();
    // a place kept twice -Saboteur: 9C42 is 30 times 9C40 plus 9C41-: the X and the Y the sum names go together, drawn or not
    Map<Integer, Integer> summed = new HashMap<>();
    for (String axis : new String[]{"x", "y", "xy"})
      board.ofType("position_" + axis).forEach(f -> {
        positions.putIfAbsent(f.lo(), axis);
        java.util.regex.Matcher sum = SUM.matcher(f.proof().reason());
        if (axis.equals("x") && sum.find())
          summed.put(f.lo(), Integer.parseInt(sum.group(1), 16));
      });
    if (trace == null || positions.isEmpty())
      return Result.noData("no position the keys move");
    int[] cells = positions.keySet().stream().mapToInt(Integer::intValue).toArray();
    List<Played> played = trace.playedWith(cells);
    Map<Integer, Double> told = new HashMap<>();
    for (int i = 0; i < cells.length; i++)
      told.put(cells[i], toldOfTheKeys(played, i));
    Map<Integer, Map<Integer, Long>> across = new HashMap<>(), down = new HashMap<>();
    for (ScreenReach reach : trace.screenReaches())
      if (!reach.attributes()) {
        reach.horizontal().forEach(c -> across.computeIfAbsent(c, k -> new HashMap<>()).merge(reach.pc(), reach.writes(), Long::sum));
        reach.vertical().forEach(c -> down.computeIfAbsent(c, k -> new HashMap<>()).merge(reach.pc(), reach.writes(), Long::sum));
      }
    List<Integer> rows = positions.keySet().stream().filter(c -> positions.get(c).contains("y") && told.get(c) > 0).toList();
    List<Integer> columns = positions.keySet().stream().filter(c -> positions.get(c).contains("x") && told.get(c) > 0).toList();
    // a column drawn with no row is no place of anything drawn: what moves the picture of it -Camelot's frame of animation-
    List<Integer> placed = columns.stream().filter(c -> summed.containsKey(c) || rows.stream().anyMatch(r -> !r.equals(c)
        && hundredths(shared(across.getOrDefault(c, Map.of()), down.getOrDefault(r, Map.of()))) > 0)).toList();
    // alike to a hundredth -a copy, a frame late-, the one that decides more of the column drawn: Exolon's copy is drawn 104 times
    Integer x = (placed.isEmpty() ? columns : placed).stream().max(Comparator.comparingLong((Integer c) -> hundredths(told.get(c)))
        .thenComparingLong(c -> across.getOrDefault(c, Map.of()).values().stream().mapToLong(Long::longValue).sum())).orElse(null);
    if (x == null)
      return Result.noData("no column tells anything of the keys");
    if (summed.containsKey(x) && positions.containsKey(summed.get(x))) {
      List<Fact> facts = new ArrayList<>();
      StringBuilder report = new StringBuilder("===== PLAYER BY KEYS =====\n");
      say(facts, report, "player_x", x, String.format("tells %.3f bits of the keys a read", told.get(x)));
      say(facts, report, "player_y", summed.get(x), "the Y of the same sum");
      return Result.of(facts, Map.of("x", x, "y", summed.get(x)), report.toString());
    }
    Map<Integer, Double> together = new HashMap<>();
    positions.forEach((c, axis) -> {
      if (axis.contains("y") && !c.equals(x) && told.get(c) > 0)
        together.put(c, shared(across.getOrDefault(x, Map.of()), down.getOrDefault(c, Map.of())));
    });
    Integer y = together.keySet().stream().min(Comparator.comparingLong((Integer c) -> -Math.round(together.get(c) * 100))
        .thenComparingInt(c -> Math.abs(c - x)).thenComparingInt(c -> c)).orElse(null);
    List<Fact> facts = new ArrayList<>();
    StringBuilder report = new StringBuilder("===== PLAYER BY KEYS =====\n");
    say(facts, report, "player_x", x, String.format("tells %.3f bits of the keys a read", told.get(x)));
    if (y != null)
      say(facts, report, "player_y", y, String.format("draws the row in %.2f of what %04X draws the column of", together.get(y), x));
    return Result.of(facts, Map.of("x", x, "y", y == null ? -1 : y), report.toString());
  }

  /** how {@link MovedByKeys} says a place kept twice: the cell drawn, the width of a row, the Y and the X. */
  private static final java.util.regex.Pattern SUM = java.util.regex.Pattern.compile("^[0-9A-F]{4} = \\d+\\*([0-9A-F]{4}) \\+ [0-9A-F]{4}");

  private static long hundredths(double value) {
    return Math.round(value * 100);
  }

  /** None is proven: each is the best of those there were. */
  private static void say(List<Fact> facts, StringBuilder report, String type, int cell, String why) {
    facts.add(Fact.of(8, DECL.name(), type, String.format("%04X", cell), cell, cell, Proof.ambiguous(why)));
    report.append(String.format("  %s %04X, %s%n", type, cell, why));
  }

  /**
   * the information, in bits a read, the way the byte went from one read of the keys to the next shares with the keys
   * held, at the delay -in reads- it shares the most; -1 when it hardly changed. A frame in which the game did not read
   * the keys says nothing of them and is left out; a trace that tells no read at all is taken frame by frame.
   */
  static double toldOfTheKeys(List<Played> all, int byteAt) {
    List<Played> read = all.stream().filter(Played::read).toList();
    List<Played> played = read.isEmpty() ? all : read;
    int[] way = new int[played.size()];
    int changes = 0;
    for (int at = 1; at < way.length; at++) {
      way[at] = Integer.signum((byte) (played.get(at).held()[byteAt] - played.get(at - 1).held()[byteAt]));
      changes += way[at] != 0 ? 1 : 0;
    }
    if (changes < CHANGES)
      return -1;
    double most = -1;
    for (int late = 0; late <= LATEST && late < way.length; late++) {
      Map<Long, Integer> keys = new HashMap<>();
      Map<Integer, Integer> ways = new HashMap<>();
      Map<List<Long>, Integer> both = new HashMap<>();
      int frames = way.length - late;
      for (int at = 0; at < frames; at++) {
        keys.merge(played.get(at).keys(), 1, Integer::sum);
        ways.merge(way[at + late], 1, Integer::sum);
        both.merge(List.of(played.get(at).keys(), (long) way[at + late]), 1, Integer::sum);
      }
      // few frames share some by chance: what chance would give is taken off
      double chance = (keys.size() - 1) * (ways.size() - 1) / (2 * frames * Math.log(2));
      most = Math.max(most, entropy(keys, frames) + entropy(ways, frames) - entropy(both, frames) - chance);
    }
    return most;
  }

  private static double entropy(Map<?, Integer> times, int of) {
    return -times.values().stream().mapToDouble(n -> (double) n / of * Math.log((double) n / of) / Math.log(2)).sum();
  }

  /** how much of what either draws, instruction by instruction, they draw together. */
  private static double shared(Map<Integer, Long> one, Map<Integer, Long> other) {
    Set<Integer> sites = new HashSet<>(one.keySet());
    sites.addAll(other.keySet());
    double least = 0, most = 0;
    for (int pc : sites) {
      least += Math.min(one.getOrDefault(pc, 0L), other.getOrDefault(pc, 0L));
      most += Math.max(one.getOrDefault(pc, 0L), other.getOrDefault(pc, 0L));
    }
    return most == 0 ? 0 : least / most;
  }
}
