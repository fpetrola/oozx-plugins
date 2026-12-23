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
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToDoubleBiFunction;
import java.util.stream.IntStream;

/**
 * WHICH OF THE POSITIONS IS THE PLAYER'S: {@link MovedByKeys} leaves several -the player, their copies, a shot
 * that comes out of where they are-. Of those that reach the column, the X is the one whose going one way or the other,
 * from one read of the keys to the next, tells the most of which keys were held: the information the two share, up to
 * three reads after the key. A frame in which the game did not read them says nothing of them.
 *
 * <p>That is weighed with what its way tells of them when it does move, as the root of the two multiplied: a cell that
 * goes the same way whichever key is held tells that one is, and not which. Alike to a hundredth, the X is the one that
 * decides more of the column drawn. Where no candidate says anything by its way -a recording that only goes one way-, it
 * is the one that tells the most of the keys, and only then the one that decides more of the column.
 *
 * <p>The X is chosen among those drawn with some row: what only moves the picture, as a frame of animation, is drawn with
 * none. The Y is, of those that reach the row and say anything of the keys, the one that decides the row in the writes
 * that X decides the column in, for the two draw the player together; alike to a hundredth, the one kept nearest to it.
 * When the two draw less together than apart, whichever of them draws the rest, it is not told as its Y, being only the
 * best of the bad ones: the report names it, and the X is told alone.
 *
 * <p>What a position decides is counted alike for all of them: the writes whose column (or row) the bits of its address
 * reach, and those it arrives at as squares, brought by a copy with another layout, along the axis it is a position on.
 * A place measured where it lands ({@link LandedLine}) has only the second; one by its address may have both.
 *
 * <p>Where the screen confirms some of the columns -a line over the value where what a copy brings of it lands, whether
 * that is its only axis or the one its address gives too-, the X is chosen among those it confirms: a column the
 * drawing depends on whose landing follows no line over it is drawn by it, but is not where it is drawn.
 */
public final class PlayerByKeys implements Technique {
  /** how many reads of the keys after a key was held the cell may answer it. */
  private static final int LATEST = 3;
  /** a cell that changed fewer times says nothing of the keys. */
  private static final int CHANGES = 5;
  /** the share of all that the X and a Y draw that they draw together, when it is as much as what one or the other draws apart. */
  private static final double AS_MUCH_TOGETHER_AS_APART = 0.5;
  private static final Decl DECL = Decl.phase(8)
      .name("player by keys")
      .says("of the cells the keys move that reach the column drawn, the one whose way tells the most of the keys held, both by"
          + " moving at all and by which way it moves (the geometric mean of the two), is the player's X, and where"
          + " none says anything by its way, the one that tells the most; of those that reach the row, the one that draws with"
          + " it is their Y, and none is told when the two draw less together than apart, whichever of them draws the rest;"
          + " what a copy brings of each as squares counts along its axis, for all of them alike; where the"
          + " screen confirms some columns with a line over their value, the X is among those")
      .witness("jsw", "85D3, the one candidate drawn along the columns, tells 0.105 bits of the keys and 0.020 by its way in 8000 frames")
      .frozenIn("PlayerByKeysTest, AnAxisMeasuredWhereItLandsTest");

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Trace trace = capture == null ? null : capture.trace();
    Map<Integer, String> positions = new LinkedHashMap<>();
    // a place kept twice -Saboteur: 9C42 is 30 times 9C40 plus 9C41-: the X and the Y the sum names go together, drawn or not
    Map<Integer, Integer> summed = new HashMap<>();
    // what a copy brings as squares is drawn where it lands: for every place alike, those writes count along its axis
    Map<Integer, Integer> owner = new HashMap<>();
    // a column a line where the cell lands confirms -measured there, or by its address and confirmed-
    Set<Integer> onTheLine = new HashSet<>();
    for (String axis : new String[]{"x", "y", "xy"})
      board.ofType("position_" + axis).forEach(f -> {
        positions.putIfAbsent(f.lo(), axis);
        for (int b = f.lo(); b <= f.hi(); b++)
          owner.putIfAbsent(b, f.lo());
        if (names(f, "landed", "screen_column") || names(f, "confirmed", "screen_column"))
          onTheLine.add(f.lo());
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
    Map<Integer, Double> way = new HashMap<>();
    for (int i = 0; i < cells.length; i++)
      way.put(cells[i], toldByTheWay(played, i));
    Map<Integer, Map<Integer, Long>> across = new HashMap<>(), down = new HashMap<>();
    for (ScreenReach reach : trace.screenReaches())
      if (!reach.attributes()) {
        reach.horizontal().forEach(c -> across.computeIfAbsent(c, k -> new HashMap<>()).merge(reach.pc(), reach.writes(), Long::sum));
        reach.vertical().forEach(c -> down.computeIfAbsent(c, k -> new HashMap<>()).merge(reach.pc(), reach.writes(), Long::sum));
        reach.squares().stream().filter(owner::containsKey).map(owner::get).distinct().forEach(c -> {
          if (positions.get(c).contains("x"))
            across.computeIfAbsent(c, k -> new HashMap<>()).merge(reach.pc(), reach.writes(), Long::sum);
          if (positions.get(c).contains("y"))
            down.computeIfAbsent(c, k -> new HashMap<>()).merge(reach.pc(), reach.writes(), Long::sum);
        });
      }
    List<Integer> rows = positions.keySet().stream().filter(c -> positions.get(c).contains("y") && told.get(c) > 0).toList();
    List<Integer> columns = positions.keySet().stream().filter(c -> positions.get(c).contains("x") && told.get(c) > 0).toList();
    // a column drawn with no row is no place of anything drawn: what moves the picture of it -Camelot's frame of animation-
    List<Integer> placed = columns.stream().filter(c -> summed.containsKey(c) || rows.stream().anyMatch(r -> !r.equals(c)
        && hundredths(shared(across.getOrDefault(c, Map.of()), down.getOrDefault(r, Map.of()))) > 0)).toList();
    // alike to a hundredth -a copy, a frame late-, the one that decides more of the column drawn: Exolon's copy is drawn 104 times
    List<Integer> pool = placed.isEmpty() ? columns : placed;
    // where the screen confirms some column with a line over its value, the X is among those it confirms
    List<Integer> confirmed = pool.stream().filter(onTheLine::contains).toList();
    Integer x = (confirmed.isEmpty() ? pool : confirmed).stream().max(Comparator
        .comparingLong((Integer c) -> score(told.get(c), way.get(c)))
        // with nothing said by the way of any -a recording that only goes one way-, what they tell of the keys
        .thenComparingLong(c -> score(told.get(c), way.get(c)) == 0 ? hundredths(told.get(c)) : 0)
        .thenComparingLong(c -> across.getOrDefault(c, Map.of()).values().stream().mapToLong(Long::longValue).sum())).orElse(null);
    if (x == null)
      return Result.noData("no column tells anything of the keys");
    if (summed.containsKey(x) && positions.containsKey(summed.get(x))) {
      List<Fact> facts = new ArrayList<>();
      StringBuilder report = candidates(positions, told, way, across, down);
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
    StringBuilder report = candidates(positions, told, way, across, down);
    say(facts, report, "player_x", x, String.format("tells %.3f bits of the keys a read", told.get(x)));
    if (y != null && hundredths(together.get(y)) < hundredths(AS_MUCH_TOGETHER_AS_APART)) {
      report.append(String.format("  no Y: %04X draws the row in only %.2f of what %04X draws the column of%n", y, together.get(y), x));
      y = null;
    }
    if (y != null)
      say(facts, report, "player_y", y, String.format("draws the row in %.2f of what %04X draws the column of", together.get(y), x));
    return Result.of(facts, Map.of("x", x, "y", y == null ? -1 : y), report.toString());
  }

  /** how {@link MovedByKeys} says a place kept twice: the cell drawn, the width of a row, the Y and the X. */
  private static final java.util.regex.Pattern SUM = java.util.regex.Pattern.compile("^[0-9A-F]{4} = \\d+\\*([0-9A-F]{4}) \\+ [0-9A-F]{4}");

  /** in hundredths, what a cell that tells something of the keys tells of them and what it tells by its way, one as much as the other. */
  private static long score(double told, double way) {
    return hundredths(Math.sqrt(told * way));
  }

  private static long hundredths(double value) {
    return Math.round(value * 100);
  }

  /** the report, opened with what each candidate tells of the keys, how much it decides of the column and of the row, and what it tells by its way. */
  private static StringBuilder candidates(Map<Integer, String> positions, Map<Integer, Double> told, Map<Integer, Double> way,
                                          Map<Integer, Map<Integer, Long>> across, Map<Integer, Map<Integer, Long>> down) {
    StringBuilder report = new StringBuilder("===== PLAYER BY KEYS =====\n");
    positions.forEach((c, axis) -> report.append(String.format("  told %04X %-2s %.3f column %d row %d way %.3f%n", c, axis, told.get(c),
        across.getOrDefault(c, Map.of()).values().stream().mapToLong(Long::longValue).sum(),
        down.getOrDefault(c, Map.of()).values().stream().mapToLong(Long::longValue).sum(), way.get(c))));
    return report;
  }

  /** whether the evidence of the fact under {@code key} names {@code axis}: "screen_column", "screen_row" or both. */
  private static boolean names(Fact f, String key, String axis) {
    return f.proof().evidence().get(key) instanceof String said && java.util.Arrays.asList(said.split(" ")).contains(axis);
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
    return most(all, byteAt, PlayerByKeys::information);
  }

  /**
   * the same, asked only of the reads in which the byte moved -which way it went, not whether it did- and counted for as
   * many of them all as those are; 0 when it hardly changed, or goes one way whichever key is held.
   */
  static double toldByTheWay(List<Played> all, int byteAt) {
    return Math.max(0, most(all, byteAt, (keys, ways) -> {
      int[] moved = IntStream.range(0, ways.size()).filter(at -> ways.get(at) != 0).toArray();
      return moved.length < CHANGES ? 0 : information(Arrays.stream(moved).mapToObj(keys::get).toList(),
          Arrays.stream(moved).mapToObj(ways::get).toList()) * moved.length / ways.size();
    }));
  }

  /** the most the keys held and the way the byte went some reads later say of each other, over the delays; -1 when it hardly changed. */
  private static double most(List<Played> all, int byteAt, ToDoubleBiFunction<List<Long>, List<Integer>> told) {
    List<Played> read = all.stream().filter(Played::read).toList();
    List<Played> played = read.isEmpty() ? all : read;
    List<Long> keys = played.stream().map(Played::keys).toList();
    List<Integer> ways = IntStream.range(0, played.size()).mapToObj(at -> at == 0 ? 0
        : Integer.signum((byte) (played.get(at).held()[byteAt] - played.get(at - 1).held()[byteAt]))).toList();
    if (ways.stream().filter(way -> way != 0).count() < CHANGES)
      return -1;
    double most = -1;
    for (int late = 0; late <= LATEST && late < ways.size(); late++)
      most = Math.max(most, told.applyAsDouble(keys.subList(0, keys.size() - late), ways.subList(late, ways.size())));
    return most;
  }

  /** the information, in bits, the keys and the ways share, one of each a read. */
  private static double information(List<Long> keys, List<Integer> ways) {
    Map<Long, Integer> ofKeys = new HashMap<>();
    Map<Integer, Integer> ofWays = new HashMap<>();
    Map<List<Long>, Integer> both = new HashMap<>();
    int frames = ways.size();
    for (int at = 0; at < frames; at++) {
      ofKeys.merge(keys.get(at), 1, Integer::sum);
      ofWays.merge(ways.get(at), 1, Integer::sum);
      both.merge(List.of(keys.get(at), (long) ways.get(at)), 1, Integer::sum);
    }
    // few frames share some by chance: what chance would give is taken off
    double chance = (ofKeys.size() - 1) * (ofWays.size() - 1) / (2 * frames * Math.log(2));
    return entropy(ofKeys, frames) + entropy(ofWays, frames) - entropy(both, frames) - chance;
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
