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
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.IntStream;

/**
 * WHAT MOVES AS A PERSON MOVES IT: a person holds a key as long as they please and rests as long as they
 * please, so the place they walk takes stretches one way of many lengths, seldom the length of the last
 * one again, and rests of many lengths; a guardian patrols the same stretch over and over, a counter never
 * rests. Lengths are counted against the logarithm of how many there are, as new ones come ever more
 * seldom. The shots a player fires and what chases him move as humanly as he does, but are many, alike,
 * in a table: a cell with three or more like it at one same distance from each other is told apart, as
 * a row of a table -which of the rows the player is, if any, only the keys tell-. A leap from one side of
 * the room to the other, as he goes into the next one, is no step of his. Besides those told so, the cells
 * are told in order of how little their next stretch can be foretold by those before ({@link #byHowUnpredictable}):
 * nothing is left out by it, and going one way only is as human as going back.
 * Told by the sequence alone, without the screen or the keys.
 */
public final class HumanMoves implements Technique {
  private static final Decl DECL = Decl.phase(2)
      .name("human moves")
      .says("a cell whose stretches one way take many lengths, seldom the last one again, and whose rests take many"
          + " lengths, and that is no row of a table of cells alike, moves as a person moves it")
      .witness("bench", "the player's column passes in the 15 games whose truth is known; of thousands of cells, 2 to 17"
          + " are left, mostly the player's own cells and copies of them")
      .knob(Knob.of("changes.minimum", 20, "with fewer changes than this nothing is told of a sequence"))
      .knob(Knob.of("stretches.minimum", 10, "with fewer stretches than this their lengths say nothing"))
      .knob(Knob.of("stretch.lengths", 2.0, "distinct stretch lengths over log2 of how many stretches: the player's column"
          + " 2.05 (Rex) to 17.6 (Chuckie Egg) in the bench, the median of the rest about 0.3"))
      .knob(Knob.of("rest.lengths", 3.5, "distinct rest lengths over log2 of how many rests: the player's column 3.51 (Dizzy)"
          + " and more in the bench"))
      .knob(Knob.of("repeats.most", 0.4, "the share of stretches as long as the one before: the player's column 0.31 at most"
          + " in the bench, a guardian 0.64 and more"))
      .knob(Knob.of("strays.most", 0.005, "a value at either end of the range taken in a smaller share of the changes is"
          + " no part of the room: Draconus walks 0 to 27, and only once each is his column 254 and 255"))
      .knob(Knob.of("pause.paces", 4, "a rest this many times as long as the usual wait between two steps ends a stretch:"
          + " Benny Bunny takes more than 8 ticks a step, and a fixed rest would cut his walk at each"))
      .knob(Knob.of("own.leap.steps", 4, "a step taken again and again this many times as long as the usual one is of"
          + " another thing kept in the same cell: Willy's row goes by 32 in the cell of his column"))
      .knob(Knob.of("own.leap.share", 0.02, "the share of the changes such a step has to be"))
      .knob(Knob.of("table.rows", 4, "a table of shots or enemies: as many cells as this that pass at one same distance;"
          + " the player's column is in none, Exolon's and Rex's shots fill tables of dozens"))
      .knob(Knob.of("table.stride", 64, "the longest distance between rows of a table looked for"));

  /** a range of so many values has no two sides to leap between. */
  private static final int FEW = 8;

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Timeline timeline = capture.timeline();
    if (timeline == null)
      return Result.noData("this run has no timeline: how a cell moves is told by its sequence over time");
    Map<Integer, String> human = new TreeMap<>();
    for (int cell = Screen.END; cell < 0x10000; cell++)
      if (timeline.changesOf(cell).length >= DECL.knob("changes.minimum").value()) {
        String said = human(timeline.trail(cell));
        if (said != null)
          human.put(cell, said);
      }
    Set<Integer> inTables = new HashSet<>();
    for (int cell : human.keySet())
      if (rowsAlike(cell, human.keySet()) >= DECL.knob("table.rows").value())
        inTables.add(cell);
    List<Fact> facts = new ArrayList<>();
    human.forEach((cell, said) -> facts.add(Fact.of(2, DECL.name(), inTables.contains(cell) ? "human_in_a_table" : "human_moves", String.format("%04X", cell), cell, cell, Proof.proven(said))));
    Map<String, Object> data = new LinkedHashMap<>();
    data.put("human", facts.size() - inTables.size());
    data.put("in tables", inTables.size());
    return Result.of(facts, data, String.format("===== HUMAN MOVES =====%n  %d cells, %d more in tables%n", facts.size() - inTables.size(), inTables.size()));
  }

  /** The cells a person moves in a game played, those in tables apart; none without a timeline. */
  public static Set<Integer> cells(Timeline timeline) {
    if (timeline == null)
      return Set.of();
    Set<Integer> cells = new HashSet<>();
    for (Fact fact : new HumanMoves().run(Capture.ofTimeline(timeline), Blackboard.EMPTY).facts())
      if (fact.type().equals("human_moves"))
        cells.add(fact.lo());
    return cells;
  }

  /**
   * The cells of enough stretches, the one whose moves are the least to be foretold first, with how little they are: the new
   * phrases the stretches bring -each the longest run seen before and one stretch more- by the logarithm of how many
   * stretches there are, over how many. What goes at random brings phrases to the end; a patrol, however long, hardly any.
   * Cells that only repeat one another are together, as they move the same. None without a timeline.
   */
  public static Map<Integer, Double> byHowUnpredictable(Timeline timeline) {
    if (timeline == null)
      return Map.of();
    Map<Integer, Double> found = new TreeMap<>();
    for (int cell = Screen.END; cell < 0x10000; cell++)
      if (timeline.changesOf(cell).length >= DECL.knob("stretches.minimum").value()) {
        List<Integer> stretches = stretchesOf(timeline.trail(cell));
        if (enough(stretches))
          found.put(cell, phrases(stretches) * Math.log(stretches.size()) / Math.log(2) / stretches.size());
      }
    Map<Integer, Double> ordered = new LinkedHashMap<>();
    found.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).forEach(each -> ordered.put(each.getKey(), each.getValue()));
    return ordered;
  }

  /** The stretches of the values or, when they are two things kept in one, a step of the greater being a leap of the smaller, those of the smaller. */
  private static List<Integer> stretchesOf(int[] values) {
    int greater = stepOfTheGreater(values);
    List<Integer> smaller = greater == 0 ? List.of() : stretches(Arrays.stream(values).map(value -> value % greater).toArray());
    return enough(smaller) ? smaller : stretches(values);
  }

  private static boolean enough(List<Integer> stretches) {
    return stretches.size() >= DECL.knob("stretches.minimum").value();
  }

  /** The long step most often taken, the shortest of those taken as much, when it is so again and again; 0 when there is none. */
  private static int stepOfTheGreater(int[] values) {
    List<Integer> steps = IntStream.range(1, values.length).filter(tick -> values[tick] != values[tick - 1])
        .mapToObj(tick -> Math.abs((byte) (values[tick] - values[tick - 1]))).toList();
    Map<Integer, Integer> times = times(steps);
    double least = Math.max(FEW, DECL.knob("own.leap.steps").value() * mostOften(steps)),
        often = Math.max(DECL.knob("stretches.minimum").value(), DECL.knob("own.leap.share").value() * steps.size());
    return times.keySet().stream().filter(step -> step >= least && times.get(step) >= often)
        .max(Comparator.<Integer>comparingInt(times::get).thenComparing(Comparator.reverseOrder())).orElse(0);
  }

  /**
   * Each stretch one way as a number that says which way, how long, and how long the rest that ended it: a rest ends one only
   * when it is long for the pace of the cell. Long stretches and rests are told less finely: no person repeats one exactly.
   */
  private static List<Integer> stretches(int[] values) {
    int leap = leapOver(values);
    int[] steps = IntStream.range(1, values.length).filter(tick -> values[tick] != values[tick - 1] && Math.abs(values[tick] - values[tick - 1]) <= leap).toArray();
    if (steps.length < DECL.knob("stretches.minimum").value())
      return List.of();
    double pause = DECL.knob("pause.paces").value() * mostOften(IntStream.range(1, steps.length).mapToObj(i -> steps[i] - steps[i - 1]).toList());
    List<Integer> stretches = new ArrayList<>();
    int way = 0, stretch = 0;
    for (int i = 0; i < steps.length; i++) {
      int now = (byte) (values[steps[i]] - values[steps[i] - 1]) > 0 ? 1 : 0, rest = i == 0 ? 0 : steps[i] - steps[i - 1] - 1;
      if (stretch > 0 && (now != way || rest > pause)) {
        stretches.add(stretch(way, stretch, rest > pause ? rest : 0));
        stretch = 0;
      }
      way = now;
      stretch++;
    }
    stretches.add(stretch(way, stretch, 0));
    return stretches;
  }

  private static int stretch(int way, int steps, int rest) {
    return ((steps > 4 ? steps / 2 : steps) << 5 | 31 - Integer.numberOfLeadingZeros(rest + 1)) << 1 | way;
  }

  /** How many phrases never seen before they are made of, from the first on. */
  private static int phrases(List<Integer> stretches) {
    Map<Long, Integer> longer = new HashMap<>();
    int seen = 0;
    for (int stretch : stretches) {
      Integer next = longer.putIfAbsent((long) seen << 32 | stretch, longer.size() + 1);
      seen = next == null ? 0 : next;
    }
    return longer.size() + (seen > 0 ? 1 : 0);
  }

  /** how many times each is there, in the order they first are. */
  private static Map<Integer, Integer> times(List<Integer> values) {
    Map<Integer, Integer> times = new LinkedHashMap<>();
    values.forEach(value -> times.merge(value, 1, Integer::sum));
    return times;
  }

  /** the first of those there most times; 0 when there is none. */
  private static int mostOften(List<Integer> values) {
    return times(values).entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(0);
  }

  /** stretches one way, cut by a turn or a leap from one side of the room to the other, and rests between steps; a leap is neither a step nor the end of a rest. */
  private record Moves(List<Integer> stretches, List<Integer> rests) {
    static Moves of(int[] values) {
      int leap = leapOver(values), stretch = 0, way = 0, rest = 0;
      boolean moved = false;
      List<Integer> stretches = new ArrayList<>(), rests = new ArrayList<>();
      for (int tick = 1; tick < values.length; tick++) {
        int step = (byte) (values[tick] - values[tick - 1]);
        if (step == 0) {
          rest += moved ? 1 : 0;
          continue;
        }
        if (Math.abs(values[tick] - values[tick - 1]) > leap) {
          if (stretch > 0)
            stretches.add(stretch);
          stretch = 0;
          continue;
        }
        if (rest > 0)
          rests.add(rest);
        moved = true;
        rest = 0;
        if (stretch > 0 && Integer.signum(step) != way) {
          stretches.add(stretch);
          stretch = 0;
        }
        way = Integer.signum(step);
        stretch++;
      }
      if (stretch > 0)
        stretches.add(stretch);
      return new Moves(stretches, rests);
    }

    boolean restsVaried() {
      return !rests.isEmpty() && distinct(rests) >= DECL.knob("rest.lengths").value();
    }
  }

  /**
   * a change longer than this is a leap from one side of the room to the other: half the range the values go about, once those
   * seldom taken at either end are left out -the menu's, a death's-. No change is, when the range is of a few values.
   */
  private static int leapOver(int[] values) {
    int[] times = new int[256];
    int min = values[0], max = values[0], changes = 0;
    for (int tick = 1; tick < values.length; tick++)
      if (values[tick] != values[tick - 1]) {
        times[values[tick]]++;
        changes++;
        min = Math.min(min, values[tick]);
        max = Math.max(max, values[tick]);
      }
    if (max - min <= FEW)
      return 255;
    double strays = changes * DECL.knob("strays.most").value();
    int first = min, last = max;
    while (first < last && times[first] < strays)
      first++;
    while (last > first && times[last] < strays)
      last--;
    return (last - first > FEW ? last - first : max - min) / 2;
  }

  /** whether the rests between the moves of these values take as many lengths as a person's: when a person pleases. */
  static boolean restsVaried(int[] values) {
    return Moves.of(values).restsVaried();
  }

  /** what is human in how the values go, or null. */
  private static String human(int[] values) {
    Moves moves = Moves.of(values);
    List<Integer> stretches = moves.stretches(), rests = moves.rests();
    if (stretches.size() < DECL.knob("stretches.minimum").value() || rests.isEmpty())
      return null;
    double lengths = distinct(stretches), restLengths = distinct(rests);
    int repeated = 0;
    for (int i = 1; i < stretches.size(); i++)
      repeated += stretches.get(i).equals(stretches.get(i - 1)) ? 1 : 0;
    double repeats = (double) repeated / (stretches.size() - 1);
    return lengths >= DECL.knob("stretch.lengths").value() && moves.restsVaried() && repeats <= DECL.knob("repeats.most").value()
        ? String.format("%d stretches of %d lengths (%.2f), rests of %d lengths (%.2f), %.0f%% as long as the one before",
        stretches.size(), new HashSet<>(stretches).size(), lengths, new HashSet<>(rests).size(), restLengths, repeats * 100) : null;
  }

  /** distinct values over log2 of how many there are. */
  private static double distinct(List<Integer> lengths) {
    return new HashSet<>(lengths).size() / (Math.log(lengths.size() + 1) / Math.log(2));
  }

  /** the most cells of the set, this one among them, at one same distance from each other. */
  private static int rowsAlike(int cell, Set<Integer> cells) {
    int most = 1;
    for (int stride = 2; stride <= DECL.knob("table.stride").value(); stride++) {
      int rows = 1;
      for (int at = cell + stride; cells.contains(at); at += stride)
        rows++;
      for (int at = cell - stride; cells.contains(at); at -= stride)
        rows++;
      most = Math.max(most, rows);
    }
    return most;
  }
}
