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
import java.util.Arrays;
import java.util.BitSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * THE CELLS THE SCREEN FOLLOWS, one way at a time: a cell such that, whenever it changes, the screen
 * changes at the column -or at the row- its value names, read through one line. Whatever is drawn
 * where a number says is found this way, the player and everything else that moves, each with how
 * its number is read and how wide or high the drawing is.
 *
 * <p>A cell that never takes the drawing further than its own size is not offered: read flat enough,
 * any small number stays inside a band where something is always drawn. Up to twice its size is still a
 * place -Saboteur's ninja, tall, in a level of few floors-; what is always drawn there is told apart by
 * the box moved elsewhere, as the pairs do.
 *
 * <p>It says nothing yet of which column goes with which row, nor of whose they are: a counter that
 * only moves while something is drawn near one edge passes for a column. {@link OnScreenPairs} is
 * what tells.
 */
public final class ScreenAxis implements Technique {
  static final int MIDDLE = 4096;
  private static final Decl DECL = Decl.phase(4)
      .name("screen axis")
      .says("a cell whose every change comes with a change of the screen at the column, or the row, a line"
          + " over its value names, places something on the screen along that way")
      .witness("jsw", "9 cells by columns and 8 by rows: the x and y of the eight entities and Willy's,"
          + " column = v & 31 and row = v / 2; Dizzy keeps its height from the bottom, row = -v + 181")
      .knob(Knob.of("changes.minimum", 20, "with fewer changes than this a line through them is an accident"))
      .knob(Knob.of("values.minimum", 4, "a place that takes fewer values than this has not moved further than what is drawn there is wide"))
      .knob(Knob.of("support.worth.pairing", 0.9, "below this share of its changes the cell is not offered as a"
          + " column or a row at all; from here to all of them it is ambiguous, and only all of them is proven"))
      .knob(Knob.of("drawn.share", 0.9, "a column or row next to the best one belongs to the drawing when the screen"
          + " changes there nearly as often: a sprite does not change every one of its rows at every step"))
      .knob(Knob.of("pixels.tolerance", 2, "a box exact to the pixel still moves up to two either way with the same value:"
          + " the empty edges of a sprite and its frames of animation -Draconus, Three Weeks, Renegade, Saboteur 2-"))
      .knob(Knob.of("pixels.screen.samples", 8, "a screen with fewer changes than this fits any b of its own: it keeps the one b of all"))
      .knob(Knob.of("pixels.screen.gain", 0.1, "a b by screen is taken only when it follows this share of the changes more than one b"
          + " does: a b for every screen always follows a few more, by chance"))
      .caution("a thing that never goes further along a way than twice its own size is offered but makes no pair: a jump"
          + " of sixteen pixels by a sprite twelve high leaves no place far enough to move the box to and compare with")
      .caution("measured by video frames instead of the game's ticks the same cells reach 0.64 to 0.81: the drawing lands a frame or two after the value")
      .frozenIn("CoordinatesTest");

  /** a knob of this technique, for whoever reckons its lines over other evidence: {@link LandedLine}. */
  static double knob(String name) {
    return DECL.knob(name).value();
  }

  private final Screen.Remembered remembered = new Screen.Remembered();
  /** the only cells asked about; null when all are. */
  private final BitSet only;

  public ScreenAxis() {
    only = null;
  }

  /** Asked only of some cells, and it says of them the same: to go over the whole memory grows with what was played -half a minute-. */
  public ScreenAxis(int... cells) {
    only = new BitSet(0x10000);
    for (int cell : cells)
      only.set(cell & 0xffff);
  }

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Timeline timeline = capture.timeline();
    if (timeline == null)
      return Result.noData("this run has no timeline: where the screen changes as a value changes is read off it");
    if (board.ofType(ScreenCopies.TOLD).isEmpty())
      return Result.of(List.of(), Map.of(), "");
    return remembered.unless(List.of(board.ofType("screen_copy"), board.ofType("redraw")), () -> followed(timeline, board));
  }

  private Result followed(Timeline timeline, Blackboard board) {
    BitSet copies = new BitSet(0x10000);
    for (Fact copy : board.ofType("screen_copy"))
      copies.set(copy.lo(), copy.hi() + 1);
    boolean[] redrawn = Redraws.around(board, timeline.ticks());
    Screen screen = Screen.of(timeline);
    List<Fact> facts = new ArrayList<>();
    StringBuilder report = new StringBuilder("===== SCREEN AXIS =====\n");
    Map<Integer, int[]> told = new LinkedHashMap<>();
    for (int cell = Screen.END; cell < 0x10000; cell++) {
      int[] changes = timeline.changesOf(cell);
      if (only != null && !only.get(cell) && !holdsWhatOneAskedHolds(timeline, cell, changes))
        continue;
      if (copies.get(cell) || changes.length < DECL.knob("changes.minimum").value() || valuesOf(changes) < DECL.knob("values.minimum").value())
        continue;
      int same = -1;
      for (Map.Entry<Integer, int[]> earlier : told.entrySet())
        if (Arrays.equals(earlier.getValue(), changes))
          same = earlier.getKey();
      if (same >= 0) {
        report.append(String.format("  %04X always holds what %04X holds%n", cell, same));
        continue;
      }
      for (boolean rows : new boolean[]{false, true}) {
        Fact fact = fit(cell, changes, rows ? timeline.trail(cell - 1) : null, redrawn, screen);
        if (fact == null)
          continue;
        facts.add(fact);
        told.put(cell, changes);
        report.append(String.format("  %04X  %-34s %s%n", cell, Line.of(fact).said(), fact.proof().reason()));
      }
    }
    Map<String, Object> data = new LinkedHashMap<>();
    data.put("columns", facts.stream().filter(f -> f.type().equals("screen_column")).count());
    data.put("rows", facts.stream().filter(f -> f.type().equals("screen_row")).count());
    return Result.of(facts, data, report.toString());
  }

  /** whether it always holds what a later cell asked about holds: then that one is not offered, for this one is. */
  private boolean holdsWhatOneAskedHolds(Timeline timeline, int cell, int[] changes) {
    return only.stream().anyMatch(asked -> asked > cell && Arrays.equals(timeline.changesOf(asked), changes));
  }

  /**
   * HOW A CELL KNOWN TO BE A PLACE IS READ: the line the screen follows it best by, however seldom, as the same
   * fact this technique offers. That the screen answers nearly every change is asked of a cell to take it for a
   * place; whoever already knows it is one -the keys move it and it reaches the address of what is drawn- only
   * asks which of the lines is its own. Crimbo, drawn at three of every four steps, follows v / 8 in 0.76 and no
   * other line in more than 0.51. Nor does it matter that an earlier cell always holds the same -Bomb Jack-.
   * A place does not cross the screen by a step: the changes at which a packed column goes round the end of its
   * line while the cell has moved by less than half of it do not speak for that line -Horace's X, drawn wide, is
   * followed as often by v & 31 as by v / 8-. Null when it never changes but as the whole screen is drawn again.
   */
  public static Fact placeOf(Timeline timeline, Blackboard board, int cell, boolean rows) {
    return lineOf(true, cell, timeline.changesOf(cell), rows ? timeline.trail(cell - 1) : null, Redraws.around(board, timeline.ticks()), Screen.of(timeline));
  }

  private static int valuesOf(int[] changes) {
    BitSet values = new BitSet(256);
    for (int change : changes)
      values.set(change & 0xff);
    return values.cardinality();
  }

  /** the line the screen follows best along one way, as a fact; null when none is worth offering. Rows come with the cell before, which a packed row reads too. */
  private static Fact fit(int cell, int[] changes, int[] before, boolean[] redrawn, Screen screen) {
    boolean rows = before != null;
    int[][] hits = new int[Line.SLOPES_AND_PACKED][2 * MIDDLE];
    if (changes.length > 400 && best(hits, tally(false, changes, changes.length / 200, before, redrawn, screen, hits))[2] < DECL.knob("support.worth.pairing").value() * 1000)
      return null;
    Fact fact = lineOf(false, cell, changes, before, redrawn, screen);
    if (fact == null)
      return null;
    int samples = (Integer) fact.proof().evidence().get("samples"), most = (Integer) fact.proof().evidence().get("hits");
    if (samples < DECL.knob("changes.minimum").value() || 1000L * most / samples < DECL.knob("support.worth.pairing").value() * 1000)
      return null;
    Line line = Line.of(fact);
    int nearest = Integer.MAX_VALUE, furthest = Integer.MIN_VALUE;
    for (int change : changes) {
      int at = line.at(Line.read(rows, line.slope(), change & 0xff, rows ? before[change >>> 8] : 0));
      nearest = Math.min(nearest, at);
      furthest = Math.max(furthest, at);
    }
    return furthest - nearest <= line.size() ? null : fact;
  }

  /** the line the screen follows best along one way and how often it does, worth offering or not; null when there is no change to ask about. */
  private static Fact lineOf(boolean aPlace, int cell, int[] changes, int[] before, boolean[] redrawn, Screen screen) {
    boolean rows = before != null;
    int[][] hits = new int[Line.SLOPES_AND_PACKED][2 * MIDDLE];
    int samples = tally(aPlace, changes, 1, before, redrawn, screen, hits);
    int[] best = best(hits, samples);
    if (samples == 0 || best[2] == 0)
      return null;
    int most = hits[best[0]][best[1]], first = best[1], size = 1;
    double drawn = most * DECL.knob("drawn.share").value();
    while (hits[best[0]][first - 1] >= drawn)
      first--;
    while (hits[best[0]][first + size] >= drawn)
      size++;
    Line line = new Line(rows, best[0], first - MIDDLE, size);
    Proof proof = most == samples ? Proof.proven("the screen changes there in every one of its " + samples + " changes")
        : Proof.ambiguous("the screen changes there in " + most + " of its " + samples + " changes");
    return Fact.of(4, DECL.name(), rows ? "screen_row" : "screen_column", String.format("%04X", cell), cell, cell,
        proof.with("slope", line.slope()).with("offset", line.offset()).with("size", line.size()).with("hits", most).with("samples", samples));
  }

  /** counts, for every line, the changes the screen answers at each offset from it; returns how many changes were asked. */
  private static int tally(boolean aPlace, int[] changes, int step, int[] before, boolean[] redrawn, Screen screen, int[][] hits) {
    boolean rows = before != null;
    int samples = 0;
    for (int k = 0; k < changes.length; k += step) {
      int tick = changes[k] >>> 8, value = changes[k] & 0xff;
      if (redrawn[tick] || redrawn[tick + 1])
        continue;
      samples++;
      int was = k == 0 ? value : changes[k - 1] & 0xff;
      boolean round = aPlace && !rows && Math.abs(value - was) < Screen.COLUMNS / 2 && Math.abs((value & 31) - (was & 31)) >= Screen.COLUMNS / 2;
      for (int word = 0; word < (rows ? 3 : 1); word++)
        for (long changed = rows ? screen.rowsAround(tick, word) : screen.columnsAround(tick) & 0xFFFFFFFFL; changed != 0; changed &= changed - 1) {
          int place = word * 64 + Long.numberOfTrailingZeros(changed);
          for (int slope = 0; slope < (round ? Line.PACKED : hits.length); slope++) {
            int read = Line.read(rows, slope, value, rows ? before[tick] : 0), at = Line.bare(rows, slope, read), going = going(rows, slope, read);
            hits[slope][place - at + MIDDLE]++;
            if (going != at)
              hits[slope][place - going + MIDDLE]++;
          }
        }
    }
    return samples;
  }

  /**
   * the value as the slope reads it going round as a byte does, when it is read past the far end of the screen -with no
   * offset yet- and back on it below zero: Draconus's column of -1 is 255, drawn cut at column 0, which v & 31 would put at
   * 31. Whether it goes round is not known before the offset is: a row kept as v + 90 crosses 191 and is no place going
   * round. So the change is counted at both offsets, as read and going round, and the one the screen follows wins. A packed
   * reading -the low five bits, a row of a screen address- does not go round.
   */
  static int going(boolean rows, int slope, int read) {
    int at = Line.bare(rows, slope, read), far = rows ? 191 : 31;
    if (slope == Line.PACKED || at <= far)
      return at;
    int round = Line.bare(rows, slope, read - 256);
    return round > -far ? round : at;
  }

  /** the slope and offset with the most hits, the plainest slope and the lowest offset on a tie, and its support in thousandths. */
  static int[] best(int[][] hits, int samples) {
    int slope = 0, offset = 0;
    for (int s = 0; s < hits.length; s++)
      for (int o = 0; o < hits[s].length; o++)
        if (hits[s][o] > hits[slope][offset]) {
          slope = s;
          offset = o;
        }
    return new int[]{slope, offset, samples == 0 ? 0 : (int) (1000L * hits[slope][offset] / samples)};
  }
}
