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
import com.fpetrola.z80.method.techniques.Screen.Line;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * WHAT MOVES ON THE SCREEN, as a column cell and a row cell that name ONE place: whenever either
 * changes, a pixel changes inside the box the two name together -in that tick, or in one after while
 * they stay there: the drawing has to show before the place moves again-. A change the screen never
 * shows, after which the place leaps further than the thing is big, is not held against the pair: it
 * is the step that killed, undone before it was drawn, and it is counted apart. A column of one thing and a row of
 * another do not: Willy's column with a guardian's row names a box where nothing is. Against it, the
 * same box moved to another column the first took, and to another row the second took, each on its own:
 * cells that only change when half the screen does are answered there just as well, and so is a "row"
 * that is no row -any small number read flat enough lands on a band where something is always drawn-.
 */
public final class OnScreenPairs implements Technique {
  private static final Decl DECL = Decl.phase(5)
      .name("on screen pairs")
      .says("a column cell and a row cell such that, whenever either changes, the screen changes inside the box"
          + " they name together -and seldom inside the box other values of theirs name- are the place of one thing")
      .witness("jsw", "6 pairs: five guardians, each x with its own y, and Willy, 85D3 with 85CF, in all of"
          + " 9588 changes with the far box changing in 8%; in Dynamite Dan C873 with C872 in all of 6080")
      .knob(Knob.of("samples.minimum", 20, "with fewer changes than this, or fewer far boxes to compare with, a box is hit by accident"))
      .knob(Knob.of("support.worth.keeping", 0.98, "below this share the pair is not kept at all; from here to"
          + " all of them it is ambiguous -a thing hidden now and then-, and only all of them is proven"))
      .knob(Knob.of("drawn.within", 8, "ticks the drawing may take to show while the pair stays where it went: it has"
          + " to show before the place moves again, and this caps the wait for a place that then rests; Bruce Lee"
          + " reads the keyboard every frame and draws up to three frames later"))
      .knob(Knob.of("unshown.most", 0.001, "the share of its changes a pair may go unshown and still be proven, decided"
          + " by Fernando on 2026-11-24: what stays unexplained in pairs checked by eye is 1 in 7063 in Manic Miner, 3 in"
          + " 25248 in Exolon and 4 in 15593 in Monty on the Run; Bruce Lee, 5 in 2834, and Dynamite Dan II, 49 in 8028, stay ambiguous"))
      .knob(Knob.of("away.most", 0.02, "the share of its changes a pair may take off the screen: a player is put away"
          + " there only while a room is drawn -King's Valley, Switchblade-, once a room; a wrong reading of the cells puts"
          + " the box off the screen most of the time"))
      .knob(Knob.of("hidden.most", 24, "changes in a row the screen may not show while the place goes on step by step, shown"
          + " before and after where it says: the thing walks behind what is drawn in front of it. Dynamite Dan behind a"
          + " pillar or a tree trunk, Rex behind water or barrels: a few columns walked a step at a time"))
      .knob(Knob.of("far.box.most", 0.5, "how often the box moved to another column, or to another row, the cells took may change: measured 0.01 to"
          + " 0.34 for what is really followed and 0.9 and more for cells that only move in big redraws, with far boxes twice the"
          + " size away; since 2026-12-20 a far box only has to touch none of the boxes the thing is in from the tick before to the"
          + " end of the window, so what is drawn right beside the thing counts too -to be measured again-"))
      .frozenIn("CoordinatesTest");

  private final Screen.Remembered remembered = new Screen.Remembered();

  public Decl decl() {
    return DECL;
  }

  /**
   * a pair that stood the test: the two cells, how each is read, and the numbers; and, for each cell, whether most of its
   * changes come while a room or a screen is drawn.
   */
  private record Pair(Fact x, Fact y, int hits, int samples, double far, double waited, int undrawn, int hidden, boolean xInRedraws, boolean yInRedraws) {
    double margin() {
      return (double) hits / samples - far;
    }

    /**
     * Of two pairs that share a cell, the one the screen follows in every one of its changes is the
     * place: a copy made as the thing is drawn is followed sooner, and holds other words at times
     * (Chuckie Egg pushes its player's place on the stack). Alike in that, the one whose other cell
     * moves with the thing, against one whose other cell changes mostly while a room is drawn: Saboteur 2
     * keeps a cell, 664E, that changes in 83 of its 111 changes as a room is drawn and reads as a band 61
     * rows tall where the ninja always is, followed a little sooner than his row. Alike in that too, the one
     * the screen follows sooner: the other cell of the later one is where the thing means to go, or where
     * it was. And then the clearer.
     */
    boolean wins(Pair other) {
      if ((hits == samples) != (other.hits == other.samples))
        return hits == samples;
      boolean byRooms = unshared(other), itsByRooms = other.unshared(this);
      if (byRooms != itsByRooms)
        return itsByRooms;
      return waited != other.waited ? waited < other.waited : margin() > other.margin();
    }

    /** whether the cell this pair does not share with the other changes mostly while a room is drawn. */
    private boolean unshared(Pair other) {
      return x.lo() == other.x.lo() ? yInRedraws : xInRedraws;
    }
  }

  public Result run(Capture capture, Blackboard board) {
    Timeline timeline = capture.timeline();
    if (timeline == null)
      return Result.noData("this run has no timeline: a pair is told by where the screen changes as two cells change");
    List<Fact> columns = board.ofType("screen_column"), rows = board.ofType("screen_row");
    return remembered.unless(List.of(columns, rows, board.ofType("redraw")), () -> paired(timeline, board, columns, rows));
  }

  private Result paired(Timeline timeline, Blackboard board, List<Fact> columns, List<Fact> rows) {
    boolean[] redrawn = Redraws.around(board, timeline.ticks());
    Screen screen = Screen.of(timeline);
    Map<Fact, int[]> trails = new IdentityHashMap<>();
    List<Pair> pairs = new ArrayList<>();
    for (Fact x : columns)
      for (Fact y : rows) {
        if (x.lo() == y.lo())
          continue;
        Pair pair = together(x, y, trails.computeIfAbsent(x, f -> Line.of(f).trail(timeline, f.lo())), trails.computeIfAbsent(y, f -> Line.of(f).trail(timeline, f.lo())), redrawn, screen);
        if (pair != null)
          pairs.add(pair);
      }
    List<Fact> facts = new ArrayList<>();
    StringBuilder report = new StringBuilder("===== ON SCREEN PAIRS =====\n");
    for (Pair pair : pairs) {
      boolean theBest = pairs.stream().noneMatch(other -> other != pair && (other.x.lo() == pair.x.lo() || other.y.lo() == pair.y.lo())
          && other.wins(pair));
      if (!theBest)
        continue;
      String said = String.format("%04X (%s) with %04X (%s)", pair.x.lo(), Line.of(pair.x).said(), pair.y.lo(), Line.of(pair.y).said());
      Proof proof = pair.hits == pair.samples ? Proof.proven("the screen changes in their box in every one of " + pair.samples + " changes")
          : pair.samples - pair.hits <= pair.samples * DECL.knob("unshown.most").value()
          ? Proof.proven("the screen changes in their box in " + pair.hits + " of " + pair.samples + " changes")
          : Proof.ambiguous("the screen changes in their box in " + pair.hits + " of " + pair.samples + " changes");
      facts.add(Fact.of(5, DECL.name(), "on_screen", String.format("%04X@%04X", pair.x.lo(), pair.y.lo()), pair.x.lo(), pair.x.lo(),
          proof.with("x", pair.x.lo()).with("y", pair.y.lo()).with("hits", pair.hits).with("samples", pair.samples).with("far", pair.far).with("waited", pair.waited).with("undrawn", pair.undrawn).with("hidden", pair.hidden)));
      report.append(String.format("  %s: %s, %.2f ticks after on average, the far box in %.0f%%%s%n", said, proof.reason(), pair.waited, pair.far * 100,
          pair.hidden > 0 ? ", " + pair.hidden + " changes hidden behind something" : ""));
    }
    Map<String, Object> data = new LinkedHashMap<>();
    data.put("pairs", facts.size());
    return Result.of(facts, data, report.toString());
  }

  private static Pair together(Fact x, Fact y, int[] xs, int[] ys, boolean[] redrawn, Screen screen) {
    Line column = Line.of(x), row = Line.of(y);
    int ticks = xs.length, hits = 0, samples = 0, misses = 0, waited = 0, undrawn = 0, hidden = 0, behind = 0, away = 0;
    boolean shown = false, steady = true;
    int[] far = new int[2], farHits = new int[2];
    for (int tick = 1; tick < ticks; tick++) {
      if (xs[tick] == xs[tick - 1] && ys[tick] == ys[tick - 1] || redrawn[tick] || redrawn[tick + 1])
        continue;
      int atColumn = place(column, xs[tick], 31), atRow = place(row, ys[tick], 191), stays = tick + 1, patience = (int) DECL.knob("drawn.within").value();
      while (stays < ticks && stays < tick + patience && xs[stays] == xs[tick] && ys[stays] == ys[tick])
        stays++;
      stays = Math.max(stays, tick + 2);
      // a player put away off the screen -King's Valley, Switchblade, while the next room is drawn- is drawn nowhere
      if (atColumn > 31 || atColumn + column.size() <= 0 || atRow > 191 || atRow + row.size() <= 0) {
        away++;
        continue;
      }
      samples++;
      if (screen.changedIn(tick, stays, atColumn, column.size(), atRow, row.size())) {
        hits++;
        if (behind > 0 && shown && steady && behind <= DECL.knob("hidden.most").value()) {
          misses -= behind;
          samples -= behind;
          hidden += behind;
        }
        behind = 0;
        steady = shown = true;
        for (int at = tick; !screen.changedIn(at, at + 1, atColumn, column.size(), atRow, row.size()); at++)
          waited++;
      }
      else if (stays < ticks && (Math.abs(place(column, xs[stays], 31) - atColumn) >= column.size() || Math.abs(place(row, ys[stays], 191) - atRow) >= row.size())) {
        samples--;
        undrawn++;
        continue;
      } else {
        misses++;
        behind++;
        steady &= Math.abs(atColumn - place(column, xs[tick - 1], 31)) < column.size() && Math.abs(atRow - place(row, ys[tick - 1], 191)) < row.size();
        if (misses - behind > samples * (1 - DECL.knob("support.worth.keeping").value()) + 4)
          return null;
      }
      // a far box touches none of the boxes the thing is in from the tick before to the last tick of the window the screen is
      // looked in -it may take its next step inside it, and a box one column wide beside it would catch that step-. A tall thing in a band narrower than twice its height -Renegade's fighters,
      // some 36 rows in a street of 77- has no box twice its height away, and has these
      int other = (int) ((tick * 7919L + 13) % ticks), farColumn = place(column, xs[other], 31), farRow = place(row, ys[other], 191);
      if (apart(column, xs, 31, farColumn, tick - 1, stays - 1)) {
        far[0]++;
        farHits[0] += screen.changedIn(tick, stays, farColumn, column.size(), atRow, row.size()) ? 1 : 0;
      }
      if (apart(row, ys, 191, farRow, tick - 1, stays - 1)) {
        far[1]++;
        farHits[1] += screen.changedIn(tick, stays, atColumn, column.size(), farRow, row.size()) ? 1 : 0;
      }
    }
    double minimum = DECL.knob("samples.minimum").value(), most = DECL.knob("far.box.most").value();
    if (samples < minimum || away > (samples + away) * DECL.knob("away.most").value() || far[0] < minimum || far[1] < minimum || hits < samples * DECL.knob("support.worth.keeping").value()
        || farHits[0] > far[0] * most || farHits[1] > far[1] * most)
      return null;
    return new Pair(x, y, hits, samples, Math.max((double) farHits[0] / far[0], (double) farHits[1] / far[1]), (double) waited / hits, undrawn, hidden,
        inRedraws(xs, redrawn), inRedraws(ys, redrawn));
  }

  /** whether more than half of the changes of a cell come while a room or a screen is drawn. */
  private static boolean inRedraws(int[] values, boolean[] redrawn) {
    int changes = 0, drawn = 0;
    for (int tick = 1; tick < values.length; tick++)
      if (values[tick] != values[tick - 1]) {
        changes++;
        drawn += redrawn[tick] || redrawn[tick + 1] ? 1 : 0;
      }
    return drawn * 2 > changes;
  }

  /** whether the box at far touches none of the boxes the cell puts the thing in from one tick to another, both included. */
  private static boolean apart(Line line, int[] values, int end, int far, int from, int to) {
    for (int tick = from; tick <= to && tick < values.length; tick++)
      if (Math.abs(far - place(line, values[tick], end)) < line.size())
        return false;
    return true;
  }

  /**
   * where a value of a cell puts the box: a byte that tells a place going round names, past the far end, one before the near end,
   * when the box read so still touches the screen -Draconus's y of 230 is 26 rows above it-. Every reading of the pair goes through here,
   * and ScreenAxis counts a change going round too; other readings of a place do not go round yet: ScreenAxis's check of how far
   * a line takes the drawing, PlayerPosition.withTheColumn and GovernedByKeys.
   */
  private static int place(Line line, int value, int far) {
    int at = line.at(value);
    // a packed reading -the low five bits, a row of a screen address- does not go round as a number does
    if (line.slope() == Line.PACKED)
      return at;
    int round = line.at(value - 256);
    return at > far && round + line.size() > 0 ? round : at;
  }
}
