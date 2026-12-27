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
package com.fpetrola.z80.analysis;

import com.fpetrola.oozx.rzx.RecordingStart;
import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.method.DrawnAt;
import com.fpetrola.z80.method.DrawnInAMap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * What each cell does, by changing it. The recording is played once, kept every so many frames; from there it is taken back to
 * several moments of each cell and played on a little with the cell changed and without, and without the keys, to know which
 * drawing they move. A cell that keeps the player across moves that drawing sideways as much as was added to it.
 */
final class CellTrials {
  /** What a cell was seen to do: X and Y one axis, BOTH the two, COPY that the game writes over what was added. */
  enum Role {X, Y, BOTH, COPY, NOTHING, DOUBTFUL}

  /**
   * How a cell stands after being changed; the numbers rounded as they are told, which is what they are compared by.
   *
   * @param copied whether it is a copy as the frame begins, and moves the drawing only changed right after it is written
   */
  record Tried(int cell, Role role, int moments, double perUnit, double player, double reach, double purity, int obeys, int letGo, boolean copied) {
    Tried(int cell, Role role, int moments, double perUnit, double player, double reach, double purity, int obeys, int letGo) {
      this(cell, role, moments, perUnit, player, reach, purity, obeys, letGo, false);
    }
  }

  /** One change of a cell at a moment, and the shift of the screen in each frame looked at; null where it did not change. */
  record Change(int cell, int frame, int sum, List<ScreenShift> shifts) {
  }

  /** The cells that keep apart the column and the row of a place in a map. */
  record Parts(int column, int row) {
  }

  /** The map a cell is a place in, when it is not the screen's own of 32 columns by lines of 8: how many cells a row has and the pixels it is high; {@code parts} null when they are not kept apart. */
  record Grid(int width, int height, Parts parts) {
  }

  /** All that was tried in a pass, where the drawing each cell moves was, and the maps of those that are a place in one, with where the drawing was in it. */
  record Pass(List<Tried> cells, List<Change> changes, Map<Integer, DrawnAt> drawn, Map<Integer, Grid> grids, Map<Integer, DrawnInAMap> places) {
    Pass(List<Tried> cells, List<Change> changes, Map<Integer, DrawnAt> drawn, Map<Integer, Grid> grids) {
      this(cells, changes, drawn, grids, Map.of());
    }

    Pass(List<Tried> cells, List<Change> changes) {
      this(cells, changes, Map.of(), Map.of());
    }
  }

  /** The drawing a change moved, where it was without the change and what the cell held then; {@code unit}: the pixels moved for each unit added. */
  record Sight(double unit, boolean across, int value, int from, int size) {
  }

  /** A sight, and the frame it was in. */
  private record Shown(Sight sight, int frame) {
  }

  record Vote(Role role, int total) {
  }

  /** A good shift in one frame, or none at 0,0; {@code player}: how much of what moved is what the keys move, -1 when not known. */
  record Seen(int dx, int dy, double player) {
  }

  /** What came of a sum at a moment. */
  record Outcome(boolean copy, List<Seen> seen, boolean same, List<ScreenShift> shifts) {
  }

  record AtAMoment(Role role, double unit, int seen, double player, double purity) {
  }

  private static final int EVERY = 25, ON = 24, NEIGHBOURS = 4, STUCK = 2;
  /** how many it takes to say where a drawing is. */
  private static final int SIGHTS = 3;
  /** how many times a step has to be seen each way to be taken for a row. */
  private static final int ROWS_SEEN = 3;
  private static final int[] LOOK_AT = {2, 4, 6, 8, 12, 16, 20, 24}, SUMS = {1, 4, 8, -8}, A_ROW = {32, -32};

  /** Played on from a moment: the screen in each frame of {@link #LOOK_AT}, and the cells frame by frame. */
  private static final class Run {
    private final long[][] screens = new long[LOOK_AT.length][];
    private final int[][] values = new int[ON + 1][];
    private final int[] writes = new int[ON + 1];
    private boolean whole;
  }

  private final RewindableReplay replay;
  private final RecordCells records;
  private final int[] cells;
  private final int asked, frames, moments;
  private final int[][] values;
  private final List<RewindableReplay.Moment> kept = new ArrayList<>();
  private final Map<Integer, Run> asPlayed = new HashMap<>(), withoutKeys = new HashMap<>();
  private final List<Change> changes = new ArrayList<>();
  private final Map<Integer, List<Sight>> sights = new HashMap<>();
  private final Map<Integer, List<Shown>> shown = new HashMap<>();
  /** the cells only looked at as it was played, to find which keep a column or a row; what each held in each frame. */
  private final int[] beside;
  private final byte[][] besideHeld;
  private final Map<Integer, int[]> rowSteps = new HashMap<>();
  private int last;

  private CellTrials(RzxFile recording, RecordingStart start, int upTo, int[] cells, int[] beside, int moments, RecordCells records, BooleanSupplier goOn) {
    this.records = records;
    replay = new RewindableReplay(recording, start, upTo, goOn);
    asked = cells.length;
    this.cells = withNeighbours(cells, records);
    this.moments = moments;
    frames = Math.min(upTo, replay.frames() - 1);
    values = new int[frames + 1][];
    this.beside = Arrays.stream(beside).filter(cell -> Arrays.stream(this.cells).noneMatch(each -> each == cell)).distinct().toArray();
    besideHeld = new byte[frames + 1][];
  }

  /**
   * Tries the cells, and those next to one that turns out to move the player across, in case the other axis was not among them.
   *
   * @param beside others that may keep the column or the row of a place, that are not tried
   */
  static Pass of(RzxFile recording, RecordingStart start, int frames, int[] cells, int[] beside, int moments, BooleanSupplier goOn, Consumer<String> doing) {
    return of(recording, start, frames, cells, beside, moments, new RecordCells(), goOn, doing);
  }

  /** @param records of those cells that are a byte of a record: each is changed where its record is at the moment, and what is seen in one row and another is of one cell */
  static Pass of(RzxFile recording, RecordingStart start, int frames, int[] cells, int[] beside, int moments, RecordCells records, BooleanSupplier goOn, Consumer<String> doing) {
    CellTrials trials = new CellTrials(recording, start, frames, cells, beside, moments, records, goOn);
    trials.play();
    return trials.all(doing);
  }

  /** Tries those near an X that has no Y, that change though no key was seen to move them: see {@link CellsToTry#near}. */
  static Pass near(RzxFile recording, RecordingStart start, int frames, int x, Set<Integer> tried, int moments, RecordCells records, BooleanSupplier goOn, Consumer<String> doing) {
    int[] around = IntStream.rangeClosed(x - CellsToTry.NEAR, x + CellsToTry.NEAR).filter(cell -> RecordCells.isOne(x) ? records.holds(cell) : cell >= 0x5b00 && !RecordCells.isOne(cell)).toArray();
    CellTrials trials = new CellTrials(recording, start, frames, around, new int[0], moments, records, goOn);
    trials.play();
    List<Result> results = new ArrayList<>();
    for (int cell : CellsToTry.near(x, trials.changing(), tried)) {
      doing.accept("changing the cells near " + records.name(x));
      results.add(trials.tried(trials.indexOf(cell)));
    }
    return trials.pass(results, doing);
  }

  private List<CellsToTry.Changing> changing() {
    return IntStream.range(0, asked).mapToObj(k -> new CellsToTry.Changing(cells[k], distinct(k), steps(k), smallSteps(k))).toList();
  }

  private int smallSteps(int k) {
    return (int) IntStream.range(1, last).map(f -> (byte) (values[f + 1][k] - values[f][k])).filter(step -> step != 0 && Math.abs(step) <= 8).count();
  }

  private void play() {
    for (int f = 1; f <= frames && replay.playTo(f); f++) {
      values[f] = held(f == 1 ? new int[cells.length] : values[f - 1]);
      besideHeld[f] = new byte[beside.length];
      for (int k = 0; k < beside.length; k++)
        besideHeld[f][k] = (byte) replay.read(beside[k]);
      last = f;
      if (f % EVERY == 0)
        kept.add(replay.moment());
    }
    replay.noted();
  }

  private Pass all(Consumer<String> doing) {
    List<Result> results = new ArrayList<>();
    Set<Integer> done = new HashSet<>();
    for (int k = 0; k < asked; k++) {
      doing.accept("changing cell " + (k + 1) + " of " + asked);
      results.add(tried(k));
      done.add(k);
    }
    for (Result result : List.copyOf(results))
      if (result.across())
        for (int k = asked; k < cells.length; k++)
          if (!done.contains(k) && changesEnough(cells[k] - cells[result.k], distinct(k), steps(k))) {
            doing.accept("changing the cells beside " + records.name(cells[result.k]));
            done.add(k);
            results.add(tried(k));
          }
    return pass(results, doing);
  }

  private Pass pass(List<Result> results, Consumer<String> doing) {
    doing.accept("letting go of the keys");
    int letGo[] = keysHeld(), obeys[] = obey(letGo);
    Map<Integer, Grid> grids = grids(results);
    Map<Integer, DrawnAt> drawn = drawn(results);
    for (Result result : results) {
      Grid grid = grids.get(cells[result.k]);
      if (grid != null && grid.parts != null) {
        drawn.putIfAbsent(grid.parts.column, drawnBy(true, 8, seen(result.k, true, 8, f -> heldAt(grid.parts.column, f))));
        drawn.putIfAbsent(grid.parts.row, drawnBy(false, grid.height, seen(result.k, false, grid.height / (double) grid.width, f -> heldAt(grid.parts.row, f))));
      }
    }
    return new Pass(results.stream().map(it -> new Tried(cells[it.k], it.vote.role, it.vote.total, it.unit, it.player < 0 ? -1 : rounded("%.2f", it.player),
        rounded("%.0f", distinct(it.k) * Math.abs(it.unit)), rounded("%.2f", it.purity), obeys[it.k], letGo.length, it.copied)).toList(), changes, drawn, grids, places(results, grids));
  }

  private Map<Integer, DrawnInAMap> places(List<Result> results, Map<Integer, Grid> grids) {
    Map<Integer, DrawnInAMap> places = new HashMap<>();
    for (Result result : results) {
      Grid grid = grids.get(cells[result.k]);
      if (grid == null || grid.parts != null)
        continue;
      int[] held = words(result.k);
      places.put(cells[result.k], new DrawnInAMap(cells[result.k], isAWord(heldBy(result.k), highOf(result.k)), grid.width, grid.height,
          seen(result.k, true, 8, f -> held[f - 1]), seen(result.k, false, grid.height / (double) grid.width, f -> held[f - 1])));
    }
    return places;
  }

  /** Where the drawing was by the sights of a cell moving it that way by that unit, and what was held in those frames. */
  private List<DrawnInAMap.Seen> seen(int k, boolean across, double unit, IntUnaryOperator held) {
    return shown.getOrDefault(k, List.of()).stream().filter(it -> it.sight.across == across && it.sight.unit == unit)
        .map(it -> new DrawnInAMap.Seen(held.applyAsInt(it.frame), it.sight.from, it.sight.size)).toList();
  }

  /** Where it is drawn by the column or the row kept apart, though those were not the ones changed. */
  private static DrawnAt drawnBy(boolean across, int unit, List<DrawnInAMap.Seen> seen) {
    return drawnAt(unit, across, seen.stream().map(it -> new Sight(unit, across, it.held(), it.from(), it.size())).toList());
  }

  /** What a cell tried or looked at held in that frame, as it was played. */
  private int heldAt(int cell, int frame) {
    int k = indexOf(cell);
    if (k >= 0)
      return values[frame][k];
    for (int other = 0; other < beside.length; other++)
      if (beside[other] == cell)
        return besideHeld[frame][other] & 0xff;
    throw new IllegalArgumentException(String.format("%04X is not looked at", cell));
  }

  private int indexOf(int cell) {
    for (int k = 0; k < cells.length; k++)
      if (cells[k] == cell)
        return k;
    return -1;
  }

  /** Whether one that many bytes from an X is worth trying: a row takes few values, and of one stuck to the X fewer are asked. */
  static boolean changesEnough(int away, int distinct, int steps) {
    return Math.abs(away) <= NEIGHBOURS && distinct >= (Math.abs(away) <= STUCK ? 4 : 8) && steps >= 10;
  }

  private Map<Integer, Grid> grids(List<Result> results) {
    Map<Integer, Grid> grids = new HashMap<>();
    for (Result result : results)
      if (result.vote.role == Role.BOTH && result.row.width != 0 && !(result.row.width == A_ROW[0] && result.row.height == A_ROW[0] / 4)) {
        Map<Integer, int[]> held = new TreeMap<>();
        for (int k = 0; k < cells.length; k++)
          held.put(cells[k], heldBy(k));
        for (int k = 0; k < beside.length; k++) {
          int[] its = new int[last];
          for (int f = 1; f <= last; f++)
            its[f - 1] = besideHeld[f][k] & 0xff;
          held.put(beside[k], its);
        }
        grids.put(cells[result.k], new Grid(result.row.width, result.row.height, parts(cells[result.k], words(result.k), result.row.width, held)));
      }
    return grids;
  }

  private int[] heldBy(int k) {
    int[] held = new int[last];
    for (int f = 1; f <= last; f++)
      held[f - 1] = values[f][k];
    return held;
  }

  /** What the cell held in each frame, with its high byte when it has one. */
  private int[] words(int k) {
    int[] low = heldBy(k), high = highOf(k);
    if (isAWord(low, high))
      for (int f = 0; f < low.length; f++)
        low[f] |= high[f] << 8;
    return low;
  }

  /** What the byte after held; all 0 at the end of the memory. */
  private int[] highOf(int k) {
    int after = indexOf(cells[k] + 1);
    return after < 0 ? new int[last] : heldBy(after);
  }

  // ---------------- a place in a map of its own ----------------

  /** Whether the byte after goes as the high one of the same number: it changes only as this one does, and mostly by a carry. */
  static boolean isAWord(int[] low, int[] high) {
    int changes = 0, together = 0, near = 0;
    for (int f = 1; f < low.length; f++)
      if (high[f] != high[f - 1]) {
        changes++;
        if (low[f] != low[f - 1])
          together++;
        if (low[f] != low[f - 1] && Math.abs((short) ((high[f] << 8 | low[f]) - (high[f - 1] << 8 | low[f - 1]))) < 128)
          near++;
      }
    return changes > 0 && together >= .9 * changes && 2 * near > changes;
  }

  /**
   * What the game adds and takes away the most to go a row down or up: the steps of more than one repeated the most both ways, at
   * least {@link #ROWS_SEEN} times each; a second one when it is repeated half as much -a row and a column at once is seldom less-.
   */
  static int[] rowSteps(int[] low, int[] high) {
    boolean word = isAWord(low, high);
    Map<Integer, int[]> times = new TreeMap<>();
    for (int f = 1; f < low.length; f++) {
      int step = word ? (short) ((high[f] << 8 | low[f]) - (high[f - 1] << 8 | low[f - 1])) : (byte) (low[f] - low[f - 1]);
      if (Math.abs(step) > 1 && Math.abs(step) < 128)
        times.computeIfAbsent(Math.abs(step), each -> new int[2])[step > 0 ? 0 : 1]++;
    }
    List<Integer> steps = times.keySet().stream().filter(step -> bothWays(times.get(step)) >= ROWS_SEEN).sorted(Comparator.comparingInt(step -> -bothWays(times.get(step)))).toList();
    return steps.stream().limit(2).filter(step -> 2 * bothWays(times.get(step)) >= bothWays(times.get(steps.get(0)))).mapToInt(step -> step).toArray();
  }

  private static int bothWays(int[] times) {
    return Math.min(times[0], times[1]);
  }

  /**
   * How many pixels down a row added takes the drawing, by what adding it and taking it away did: the same twice or more, with
   * nothing aside; 0 when it is no row. The outcomes: of the sum and of the same taken away.
   */
  static int heightOfARow(int width, List<Outcome> outcomes) {
    Map<Integer, Integer> times = new TreeMap<>();
    for (int i = 0; i < outcomes.size(); i++)
      for (Seen seen : outcomes.get(i).seen)
        if (seen.dx == 0 && seen.dy != 0)
          times.merge(i == 0 ? seen.dy : -seen.dy, 1, Integer::sum);
    int most = times.values().stream().mapToInt(n -> n).max().orElse(0);
    List<Integer> heights = times.keySet().stream().filter(height -> times.get(height) == most).toList();
    return most >= 2 && heights.size() == 1 ? heights.get(0) : 0;
  }

  /** The vote with the moments a row of its own was seen; when those are too few to be both, the vote without them: an X is not lost for it. */
  static Vote withRows(List<Role> votes) {
    Vote vote = majority(votes);
    return vote.role == Role.BOTH ? vote : majority(votes.stream().map(role -> role == Role.BOTH ? Role.X : role).toList());
  }

  /**
   * The two cells that add up to the place in nearly every frame -place = column + width * row, and something that does not
   * change-; the nearest to it of those that hold the same. Null when there are none.
   */
  static Parts parts(int cell, int[] place, int width, Map<Integer, int[]> held) {
    List<Integer> columns = new ArrayList<>(), rows = new ArrayList<>();
    held.forEach((other, its) -> {
      if (other == cell)
        return;
      if (goesWith(place, its, 1))
        columns.add(other);
      if (goesWith(place, its, width))
        rows.add(other);
    });
    Comparator<Integer> nearest = Comparator.comparingInt(other -> Math.abs(other - cell));
    columns.sort(nearest);
    rows.sort(nearest);
    for (int column : columns)
      for (int row : rows)
        if (column != row && addsUp(place, held.get(column), held.get(row), width))
          return new Parts(column, row);
    return null;
  }

  /** Whether the other goes one up or down as the place goes that much, nearly always. */
  private static boolean goesWith(int[] place, int[] other, int step) {
    int times = 0, together = 0;
    for (int f = 1; f < place.length; f++) {
      int moved = place[f] - place[f - 1];
      if (Math.abs(moved) == step) {
        times++;
        if ((byte) (other[f] - other[f - 1]) == Integer.signum(moved))
          together++;
      }
    }
    return times >= ROWS_SEEN && together >= .8 * times;
  }

  private static boolean addsUp(int[] place, int[] column, int[] row, int width) {
    Map<Integer, Integer> rest = new HashMap<>();
    for (int f = 0; f < place.length; f++)
      rest.merge(place[f] - column[f] - width * row[f] & 0xffff, 1, Integer::sum);
    return Collections.max(rest.values()) >= .9 * place.length;
  }

  private Map<Integer, DrawnAt> drawn(List<Result> results) {
    Map<Integer, DrawnAt> drawn = new HashMap<>();
    for (Result result : results)
      if (result.vote.role == Role.X || result.vote.role == Role.Y)
        drawn.put(cells[result.k], drawnAt(result.unit, result.vote.role == Role.X, sights.getOrDefault(result.k, List.of())));
    return drawn;
  }

  /** Where the drawing begins when the cell holds 0, by the middle one of the sights of it moving by that unit: a frame of animation is narrower than another. */
  static DrawnAt drawnAt(double unit, boolean across, List<Sight> sights) {
    List<Sight> its = sights.stream().filter(sight -> sight.across == across && sight.unit == unit).toList();
    if (its.size() < SIGHTS)
      return new DrawnAt(unit, 0, 0);
    int[] from = its.stream().mapToInt(sight -> (int) Math.floor(sight.from - unit * sight.value)).sorted().toArray(), size = its.stream().mapToInt(Sight::size).sorted().toArray();
    return new DrawnAt(unit, from[from.length / 2], size[size.length / 2]);
  }

  /** What a good shift that goes along one way tells of where the drawing was, by the pixels it explains: nothing else that moved counts. Null when it does not. */
  static Sight sight(ScreenShift shift, long[] before, long[] after, int sum, int value) {
    if (shift == null || !shift.good() || (shift.dx() == 0) == (shift.dy() == 0))
      return null;
    boolean across = shift.dx() != 0;
    long[] moves = shift.explained(before, after);
    int moved = shift.dx() + shift.dy(), first = Integer.MAX_VALUE, last = -1;
    for (int i = 0; i < ScreenShift.WORDS; i++) {
      long changed = moves[i];
      if (changed != 0) {
        first = Math.min(first, across ? (i & 3) * 64 + Long.numberOfLeadingZeros(changed) : i >> 2);
        last = Math.max(last, across ? (i & 3) * 64 + 63 - Long.numberOfTrailingZeros(changed) : i >> 2);
      }
    }
    // what changed goes from where it was to where it went
    return new Sight(moved / (double) sum, across, value, moved > 0 ? first : first - moved, last - first + 1 - Math.abs(moved));
  }

  static double rounded(String format, double number) {
    return Double.parseDouble(String.format(Locale.ROOT, format, number));
  }

  /** @param before what each held: what one goes on holding while its record is not to be found */
  private int[] held(int[] before) {
    return IntStream.range(0, cells.length).map(k -> {
      int at = records.address(cells[k], replay::read);
      return at < 0 ? before[k] : replay.read(at);
    }).toArray();
  }

  // ---------------- one cell ----------------

  /** The row a cell was seen to go by when it is a place in a map; 0 when none was. */
  private record Row(int width, int height) {
  }

  private record Result(int k, Vote vote, double unit, double player, double reach, double purity, Row row, boolean copied) {
    private Result whenCopied(boolean copied) {
      return new Result(k, vote, unit, player, reach, purity, row, copied);
    }

    private boolean moves() {
      return vote.role == Role.X || vote.role == Role.Y || vote.role == Role.BOTH;
    }

    private boolean across() {
      return vote.role != Role.Y && moves() && reach >= 24;
    }
  }

  /**
   * First as the frame begins; when so it moves nothing, right after the game writes it: a cell kept at the end of a lap and
   * loaded at the start of the next loses what was added in between, and looks a copy without being one.
   */
  private Result tried(int k) {
    Result before = tried(k, false);
    // a record is written whole as it goes to another row: what the game writes there next may be another's
    if (before.moves() || before.vote.role == Role.NOTHING || before.vote.total < 3 || RecordCells.isOne(cells[k]))
      return before;
    Result after = tried(k, true);
    return after.moves() ? after.whenCopied(before.vote.role == Role.COPY) : before;
  }

  private Result tried(int k, boolean onceWritten) {
    List<Role> votes = new ArrayList<>();
    List<AtAMoment> at = new ArrayList<>();
    Map<Row, Integer> rows = new HashMap<>();
    for (int f : momentsOf(k)) {
      if (!prepared(f))
        continue;
      AtAMoment moment = moment(SUMS, changed(f, k, SUMS, onceWritten));
      Role role = moment.role;
      // a cell that is an address of the screen: a row added takes it 8 down, as one takes it 8 across
      if (role == Role.X && Math.abs(moment.unit) == 8 && distinct(k) > 40)
        if (isARow(changed(f, k, A_ROW, onceWritten))) {
          role = Role.BOTH;
          rows.merge(new Row(A_ROW[0], A_ROW[0] / 4), 1, Integer::sum);
        } else {
          Row own = ownRow(f, k, onceWritten);
          if (own != null) {
            role = Role.BOTH;
            rows.merge(own, 1, Integer::sum);
          }
        }
      votes.add(role);
      at.add(moment);
    }
    Vote vote = rows.keySet().stream().allMatch(row -> row.width == A_ROW[0] && row.height == A_ROW[0] / 4) ? majority(votes) : withRows(votes);
    if (vote.role != Role.BOTH && !rows.isEmpty() && vote.equals(withRows(votes)))
      votes.replaceAll(role -> role == Role.BOTH ? Role.X : role);
    List<Double> units = new ArrayList<>(), players = new ArrayList<>(), purities = new ArrayList<>();
    for (int i = 0; i < at.size(); i++)
      if (at.get(i).seen > 0 && (votes.get(i) == vote.role || vote.role == Role.BOTH)) {
        units.add(at.get(i).unit);
        purities.add(at.get(i).purity);
        if (at.get(i).player >= 0)
          players.add(at.get(i).player);
      }
    Collections.sort(units);
    double unit = units.isEmpty() ? 0 : units.get(units.size() / 2);
    Row row = rows.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(new Row(0, 0));
    if (vote.role == Role.X && Math.abs(unit) == 8 && distinct(k) > 40) {
      Row gone = rowWhereItGoes(k, onceWritten);
      if (gone != null) {
        vote = new Vote(Role.BOTH, vote.total);
        row = gone;
      }
    }
    return new Result(k, vote, unit, players.isEmpty() ? -1 : mean(players), distinct(k) * Math.abs(unit), mean(purities), row, false);
  }

  /**
   * The row of a cell that walking only goes across: many games put a player that walks back on the floor, and a row added to it is
   * gone at once. So it is added where the game itself goes from a row to another, with a key. Null when that says no row.
   */
  private Row rowWhereItGoes(int k, boolean onceWritten) {
    int[] low = heldBy(k), high = highOf(k);
    boolean word = isAWord(low, high);
    for (int width : ownSteps(k)) {
      List<Integer> heights = new ArrayList<>();
      for (int f : momentsOf(f -> Math.abs(word ? (short) ((high[f] << 8 | low[f]) - (high[f - 1] << 8 | low[f - 1])) : (byte) (low[f] - low[f - 1])) == width))
        if (prepared(f))
          heights.add(heightOfARow(width, changed(f, k, new int[]{width, -width}, onceWritten, word)));
      int height = agreed(heights);
      if (height != 0)
        return new Row(width, height);
    }
    return null;
  }

  /** The height that three moments or more say, and twice as many as say another; 0 when none, as is each that says nothing. */
  static int agreed(List<Integer> heights) {
    List<Integer> said = heights.stream().filter(height -> height != 0).toList();
    for (int height : said) {
      int its = Collections.frequency(said, height);
      if (its >= 3 && its >= 2 * (said.size() - its))
        return height;
    }
    return 0;
  }

  private int[] ownSteps(int k) {
    return rowSteps.computeIfAbsent(k, each -> rowSteps(heldBy(k), highOf(k)));
  }

  /** The row the game itself goes by, when adding it takes the drawing up or down; null when not. */
  private Row ownRow(int f, int k, boolean onceWritten) {
    boolean word = isAWord(heldBy(k), highOf(k));
    for (int width : ownSteps(k)) {
      int height = heightOfARow(width, changed(f, k, new int[]{width, -width}, onceWritten, word));
      if (height != 0)
        return new Row(width, height);
    }
    return null;
  }

  private static double mean(List<Double> numbers) {
    return numbers.stream().mapToDouble(n -> n).average().orElse(0);
  }

  private List<Outcome> changed(int f, int k, int[] sums, boolean onceWritten) {
    return changed(f, k, sums, onceWritten, false);
  }

  private List<Outcome> changed(int f, int k, int[] sums, boolean onceWritten, boolean word) {
    List<Outcome> outcomes = new ArrayList<>();
    for (int sum : sums) {
      goTo(f);
      int at = records.address(cells[k], replay::read);
      if (onceWritten)
        replay.addOnceWritten(at, sum, word);
      else if (at >= 0 && word)
        replay.addToWord(at, sum);
      else if (at >= 0)
        replay.add(at, sum);
      Run played = asPlayed.get(f), after = playOn(f, cells[k]);
      Outcome outcome = judged(sum, k, played, after, withoutKeys.get(f));
      for (int j = 0; j < LOOK_AT.length; j++) {
        Sight sight = sight(outcome.shifts.get(j), played.screens[j], after.screens[j], sum, played.values[LOOK_AT[j]][k]);
        if (sight != null) {
          sights.computeIfAbsent(k, each -> new ArrayList<>()).add(sight);
          shown.computeIfAbsent(k, each -> new ArrayList<>()).add(new Shown(sight, f + LOOK_AT[j]));
        }
      }
      changes.add(new Change(cells[k], f, sum, outcome.shifts));
      outcomes.add(outcome);
    }
    return outcomes;
  }

  private static Outcome judged(int sum, int k, Run played, Run changed, Run withoutKeys) {
    int[] apart = new int[ON], writes = new int[ON];
    for (int q = 1; q <= ON; q++)
      if (changed.values[q] != null) {
        apart[q - 1] = (byte) (changed.values[q][k] - played.values[q][k]);
        writes[q - 1] = changed.writes[q];
      }
    List<Seen> seen = new ArrayList<>();
    List<ScreenShift> shifts = new ArrayList<>();
    boolean same = true;
    for (int j = 0; j < LOOK_AT.length; j++) {
      ScreenShift shift = changed.screens[j] == null ? null : ScreenShift.between(played.screens[j], changed.screens[j]);
      shifts.add(shift);
      same &= changed.screens[j] != null && shift == null;
      if (shift != null)
        seen.add(new Seen(shift.good() ? shift.dx() : 0, shift.good() ? shift.dy() : 0,
            withoutKeys.screens[j] == null ? -1 : ScreenShift.ofTheKeys(played.screens[j], changed.screens[j], withoutKeys.screens[j])));
    }
    return new Outcome(isWrittenOver(sum, apart, writes), seen, same, shifts);
  }

  /** What was added is gone the first time the game writes the cell. {@code apart}: how far the cell is from what it was, frame by frame. */
  static boolean isWrittenOver(int sum, int[] apart, int[] writes) {
    for (int k = 0; k < apart.length; k++)
      if (writes[k] > 0)
        return apart[k] != sum;
    return false;
  }

  /**
   * A moment, its sums together: the drawing moves the same for each unit added in two sums, seen three times or more and twice
   * in one of them. Purity: of the times the screen changed, how many it was just by that; a speed or the phase of a jump only
   * do it now and then.
   */
  static AtAMoment moment(int[] sums, List<Outcome> outcomes) {
    Map<String, List<Seen>> byUnit = new HashMap<>();
    Map<String, Map<Integer, Integer>> bySum = new HashMap<>();
    int copies = 0, all = 0;
    boolean nothing = true;
    for (int i = 0; i < outcomes.size(); i++) {
      Outcome outcome = outcomes.get(i);
      if (outcome.copy) {
        copies++;
        continue;
      }
      nothing &= outcome.same;
      all += outcome.seen.size();
      for (Seen seen : outcome.seen)
        if ((seen.dx == 0) != (seen.dy == 0)) {
          String unit = (seen.dx != 0 ? "x " : "y ") + (seen.dx + seen.dy) / (double) sums[i];
          byUnit.computeIfAbsent(unit, k -> new ArrayList<>()).add(seen);
          bySum.computeIfAbsent(unit, k -> new HashMap<>()).merge(sums[i], 1, Integer::sum);
        }
    }
    String best = null;
    for (String unit : byUnit.keySet())
      if (bySum.get(unit).size() >= 2 && byUnit.get(unit).size() >= 3 && Collections.max(bySum.get(unit).values()) >= 2
          && (best == null || byUnit.get(unit).size() > byUnit.get(best).size()))
        best = unit;
    if (best == null)
      return new AtAMoment(copies * 2 > outcomes.size() ? Role.COPY : nothing ? Role.NOTHING : Role.DOUBTFUL, 0, 0, -1, 0);
    List<Seen> seen = byUnit.get(best);
    return new AtAMoment(best.startsWith("x") ? Role.X : Role.Y, Double.parseDouble(best.substring(2)), seen.size(),
        seen.stream().mapToDouble(Seen::player).filter(part -> part >= 0).average().orElse(-1), seen.size() / (double) all);
  }

  private static boolean isARow(List<Outcome> outcomes) {
    int n = 0;
    for (int i = 0; i < outcomes.size(); i++)
      for (Seen seen : outcomes.get(i).seen)
        if (seen.dx == 0 && seen.dy == A_ROW[i] / 4)
          n++;
    return n >= 2;
  }

  /**
   * The moments that say something of the drawing rule: three alike and twice as many as against. Nothing is not against, as
   * nothing moves against a wall either.
   */
  static Vote majority(List<Role> votes) {
    int x = Collections.frequency(votes, Role.X), y = Collections.frequency(votes, Role.Y), both = Collections.frequency(votes, Role.BOTH),
        copy = Collections.frequency(votes, Role.COPY), nothing = Collections.frequency(votes, Role.NOTHING), total = votes.size();
    Role role = Role.DOUBTFUL;
    if (total >= 3)
      if (both >= 3 && both >= 2 * Math.abs(x - y))
        role = Role.BOTH;
      else if (x >= 3 && x >= 2 * (y + both))
        role = Role.X;
      else if (y >= 3 && y >= 2 * (x + both))
        role = Role.Y;
      else if (copy > total / 2 && x + y + both <= copy / 3)
        role = Role.COPY;
      else if (x + y + both == 0 && nothing + copy == total)
        role = nothing >= copy ? Role.NOTHING : Role.COPY;
    return new Vote(role, total);
  }

  // ---------------- the moments ----------------

  /** Those in which the cell changes a little. */
  private List<Integer> momentsOf(int k) {
    return momentsOf(f -> {
      int step = (byte) (values[f + 1][k] - values[f][k]);
      return step != 0 && Math.abs(step) <= 8;
    });
  }

  /** Frames before that change with a key pressed in that frame, or up to 25 before when those are not enough: a jump. */
  private List<Integer> momentsOf(IntPredicate changes) {
    List<Integer> now = new ArrayList<>(), lately = new ArrayList<>();
    int key = -999;
    for (int f = 1; f < last - ON - 1; f++) {
      if (replay.readsAKey(f))
        key = f;
      if (f < 2 * EVERY || !changes.test(f))
        continue;
      if (key == f)
        now.add(f);
      if (f - key <= 25)
        lately.add(f);
    }
    return spread(now.size() >= moments ? now : lately, moments);
  }

  /** At most n of them, spread over the time and not over the list: the nearest to each of n even points. */
  static List<Integer> spread(List<Integer> frames, int n) {
    if (frames.size() <= n)
      return frames;
    TreeSet<Integer> chosen = new TreeSet<>(), left = new TreeSet<>(frames);
    double from = frames.get(0), to = frames.get(frames.size() - 1);
    for (int k = 0; k < n; k++) {
      double at = from + (to - from) * k / Math.max(1, n - 1);
      int nearest = left.stream().min(Comparator.comparingDouble(f -> Math.abs(f - at))).orElseThrow();
      chosen.add(nearest);
      left.remove(nearest);
    }
    return new ArrayList<>(chosen);
  }

  private void goTo(int f) {
    replay.backTo(kept.get(f / EVERY - 1));
    replay.playTo(f);
  }

  /** From where the machine is; {@code cell} is the one whose writes are counted, -1 for none. */
  private Run playOn(int from, int cell) {
    Run run = new Run();
    int look = 0, places[] = cell < 0 ? new int[0] : records.addresses(cell), written[] = writes(places);
    for (int k = 1; k <= ON; k++) {
      if (!replay.playTo(from + k))
        return run;
      run.values[k] = held(k == 1 ? values[from] : run.values[k - 1]);
      if (cell >= 0) {
        int at = records.address(cell, replay::read), now[] = writes(places);
        for (int row = 0; row < places.length; row++)
          if (places[row] == at)
            run.writes[k] = now[row] - written[row];
        written = now;
      }
      if (k == LOOK_AT[look])
        run.screens[look++] = replay.screen();
    }
    run.whole = true;
    return run;
  }

  private int[] writes(int[] places) {
    return Arrays.stream(places).map(replay::writes).toArray();
  }

  /** What to compare with at that moment: played as it was, and with the keys let go from a little before. Whether it can be compared. */
  private boolean prepared(int f) {
    if (!asPlayed.containsKey(f)) {
      goTo(f);
      asPlayed.put(f, playOn(f, -1));
      replay.backTo(kept.get(f / EVERY - 2));
      replay.letGoOfTheKeys(true);
      replay.playTo(f);
      withoutKeys.put(f, playOn(f, -1));
      replay.letGoOfTheKeys(false);
    }
    return asPlayed.get(f).whole;
  }

  // ---------------- who obeys the keys ----------------

  /** Moments with a key held for a while. */
  private int[] keysHeld() {
    boolean[] held = replay.held(last + 1);
    List<Integer> frames = new ArrayList<>();
    for (int f = 2 * EVERY; f < last - ON - 2; f++) {
      boolean all = true;
      for (int q = 0; q < 8; q++)
        all &= held[f + q];
      if (all)
        frames.add(f);
    }
    return spread(frames, 24).stream().mapToInt(f -> f).toArray();
  }

  /** In how many of them each cell does something else when the keys are let go: the player's place obeys, an enemy or a shot does not. */
  private int[] obey(int[] moments) {
    int[] obeys = new int[cells.length];
    for (int f : moments) {
      goTo(f);
      replay.letGoOfTheKeys(true);
      Run run = playOn(f, -1);
      replay.letGoOfTheKeys(false);
      for (int k = 0; k < cells.length; k++)
        for (int q = 1; q <= ON; q++)
          if (run.values[q] != null && run.values[q][k] != values[f + q][k]) {
            obeys[k]++;
            break;
          }
    }
    return obeys;
  }

  // ---------------- the cells ----------------

  /** Those up to four bytes away are watched too, in case they have to be tried. */
  static int[] withNeighbours(int[] cells) {
    return withNeighbours(cells, new RecordCells());
  }

  private static int[] withNeighbours(int[] cells, RecordCells records) {
    LinkedHashSet<Integer> all = new LinkedHashSet<>();
    for (int cell : cells)
      all.add(cell);
    for (int cell : cells)
      for (int d = 1; d <= NEIGHBOURS; d++)
        for (int beside : new int[]{cell + d, cell - d})
          if (RecordCells.isOne(cell) ? records.holds(beside) : beside >= 0x4000 && !RecordCells.isOne(beside))
            all.add(beside);
    return all.stream().mapToInt(Integer::intValue).toArray();
  }

  private int distinct(int k) {
    BitSet seen = new BitSet();
    for (int f = 1; f <= last; f++)
      seen.set(values[f][k]);
    return seen.cardinality();
  }

  private int steps(int k) {
    int n = 0;
    for (int f = 1; f < last; f++)
      if (values[f][k] != values[f + 1][k])
        n++;
    return n;
  }
}
