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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * WHAT MOVES AS A PERSON MOVES IT: a person holds a key as long as they please and rests as long as they
 * please, so the place they walk takes stretches one way of many lengths, seldom the length of the last
 * one again, and rests of many lengths; a guardian patrols the same stretch over and over, a counter never
 * rests. Lengths are counted against the logarithm of how many there are, as new ones come ever more
 * seldom. The shots a player fires and what chases him move as humanly as he does, but are many, alike,
 * in a table: a cell with three or more like it at one same distance from each other is told apart, as
 * a row of a table -which of the rows the player is, if any, only the keys tell-.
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
      .knob(Knob.of("table.rows", 4, "a table of shots or enemies: as many cells as this that pass at one same distance;"
          + " the player's column is in none, Exolon's and Rex's shots fill tables of dozens"))
      .knob(Knob.of("table.stride", 64, "the longest distance between rows of a table looked for"));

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

  /** stretches one way, cut by a turn or a leap from one end to the other, and rests between steps; a leap is neither a step nor the end of a rest. */
  private record Moves(List<Integer> stretches, List<Integer> rests) {
    static Moves of(int[] values) {
      int min = 255, max = 0;
      for (int value : values) {
        min = Math.min(min, value);
        max = Math.max(max, value);
      }
      int span = Math.max(1, max - min), stretch = 0, way = 0, rest = 0;
      boolean moved = false;
      List<Integer> stretches = new ArrayList<>(), rests = new ArrayList<>();
      for (int tick = 1; tick < values.length; tick++) {
        int step = (byte) (values[tick] - values[tick - 1]);
        if (step == 0) {
          rest += moved ? 1 : 0;
          continue;
        }
        if (Math.abs(values[tick] - values[tick - 1]) > span / 2 && span > 8) {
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
