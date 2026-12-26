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
import java.util.TreeSet;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * What each cell does, by changing it. The recording is played once, kept every so many frames; from there it is taken back to
 * several moments of each cell and played on a little with the cell changed and without, and without the keys, to know which
 * drawing they move. A cell that keeps the player across moves that drawing sideways as much as was added to it.
 */
final class CellTrials {
  /** What a cell was seen to do: X and Y one axis, BOTH the two, COPY that the game writes over what was added. */
  enum Role {X, Y, BOTH, COPY, NOTHING, DOUBTFUL}

  /** How a cell stands after being changed; the numbers rounded as they are told, which is what they are compared by. */
  record Tried(int cell, Role role, int moments, double perUnit, double player, double reach, double purity, int obeys, int letGo) {
  }

  /** One change of a cell at a moment, and the shift of the screen in each frame looked at; null where it did not change. */
  record Change(int cell, int frame, int sum, List<ScreenShift> shifts) {
  }

  /** All that was tried in a pass, and where the drawing each cell moves was. */
  record Pass(List<Tried> cells, List<Change> changes, Map<Integer, DrawnAt> drawn) {
    Pass(List<Tried> cells, List<Change> changes) {
      this(cells, changes, Map.of());
    }
  }

  /** The drawing a change moved, where it was without the change and what the cell held then; {@code unit}: the pixels moved for each unit added. */
  record Sight(double unit, boolean across, int value, int from, int size) {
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

  private static final int EVERY = 25, ON = 24, NEIGHBOURS = 4;
  /** how many it takes to say where a drawing is. */
  private static final int SIGHTS = 3;
  private static final int[] LOOK_AT = {2, 4, 6, 8, 12, 16, 20, 24}, SUMS = {1, 4, 8, -8}, A_ROW = {32, -32};

  /** Played on from a moment: the screen in each frame of {@link #LOOK_AT}, and the cells frame by frame. */
  private static final class Run {
    private final long[][] screens = new long[LOOK_AT.length][];
    private final int[][] values = new int[ON + 1][];
    private final int[] writes = new int[ON + 1];
    private boolean whole;
  }

  private final RewindableReplay replay;
  private final int[] cells;
  private final int asked, frames, moments;
  private final int[][] values;
  private final List<RewindableReplay.Moment> kept = new ArrayList<>();
  private final Map<Integer, Run> asPlayed = new HashMap<>(), withoutKeys = new HashMap<>();
  private final List<Change> changes = new ArrayList<>();
  private final Map<Integer, List<Sight>> sights = new HashMap<>();
  private int last;

  private CellTrials(RzxFile recording, RecordingStart start, int upTo, int[] cells, int moments, BooleanSupplier goOn) {
    replay = new RewindableReplay(recording, start, upTo, goOn);
    asked = cells.length;
    this.cells = withNeighbours(cells);
    this.moments = moments;
    frames = Math.min(upTo, replay.frames() - 1);
    values = new int[frames + 1][];
  }

  /** Tries the cells, and those next to one that turns out to move the player across, in case the other axis was not among them. */
  static Pass of(RzxFile recording, RecordingStart start, int frames, int[] cells, int moments, BooleanSupplier goOn, Consumer<String> doing) {
    CellTrials trials = new CellTrials(recording, start, frames, cells, moments, goOn);
    trials.play();
    return trials.all(doing);
  }

  private void play() {
    for (int f = 1; f <= frames && replay.playTo(f); f++) {
      values[f] = held();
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
          if (Math.abs(cells[k] - cells[result.k]) <= NEIGHBOURS && !done.contains(k) && distinct(k) >= 8 && steps(k) >= 10) {
            doing.accept("changing the cells beside " + String.format("%04X", cells[result.k]));
            done.add(k);
            results.add(tried(k));
          }
    doing.accept("letting go of the keys");
    int letGo[] = keysHeld(), obeys[] = obey(letGo);
    return new Pass(results.stream().map(it -> new Tried(cells[it.k], it.vote.role, it.vote.total, it.unit, it.player < 0 ? -1 : rounded("%.2f", it.player),
        rounded("%.0f", distinct(it.k) * Math.abs(it.unit)), rounded("%.2f", it.purity), obeys[it.k], letGo.length)).toList(), changes, drawn(results));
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

  private int[] held() {
    return Arrays.stream(cells).map(replay::read).toArray();
  }

  // ---------------- one cell ----------------

  private record Result(int k, Vote vote, double unit, double player, double reach, double purity) {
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
    if (before.moves() || before.vote.role == Role.NOTHING || before.vote.total < 3)
      return before;
    Result after = tried(k, true);
    return after.moves() ? after : before;
  }

  private Result tried(int k, boolean onceWritten) {
    List<Role> votes = new ArrayList<>();
    List<AtAMoment> at = new ArrayList<>();
    for (int f : momentsOf(k)) {
      if (!prepared(f))
        continue;
      AtAMoment moment = moment(SUMS, changed(f, k, SUMS, onceWritten));
      Role role = moment.role;
      // a cell that is an address of the screen: a row added takes it 8 down, as one takes it 8 across
      if (role == Role.X && Math.abs(moment.unit) == 8 && distinct(k) > 40 && isARow(changed(f, k, A_ROW, onceWritten)))
        role = Role.BOTH;
      votes.add(role);
      at.add(moment);
    }
    Vote vote = majority(votes);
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
    return new Result(k, vote, unit, players.isEmpty() ? -1 : mean(players), distinct(k) * Math.abs(unit), mean(purities));
  }

  private static double mean(List<Double> numbers) {
    return numbers.stream().mapToDouble(n -> n).average().orElse(0);
  }

  private List<Outcome> changed(int f, int k, int[] sums, boolean onceWritten) {
    List<Outcome> outcomes = new ArrayList<>();
    for (int sum : sums) {
      goTo(f);
      if (onceWritten)
        replay.addOnceWritten(cells[k], sum);
      else
        replay.add(cells[k], sum);
      Run played = asPlayed.get(f), after = playOn(f, cells[k]);
      Outcome outcome = judged(sum, k, played, after, withoutKeys.get(f));
      for (int j = 0; j < LOOK_AT.length; j++) {
        Sight sight = sight(outcome.shifts.get(j), played.screens[j], after.screens[j], sum, played.values[LOOK_AT[j]][k]);
        if (sight != null)
          sights.computeIfAbsent(k, each -> new ArrayList<>()).add(sight);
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

  /** Frames in which the cell changes a little with a key pressed in that frame, or up to 25 before when those are not enough: a jump. */
  private List<Integer> momentsOf(int k) {
    List<Integer> now = new ArrayList<>(), lately = new ArrayList<>();
    int key = -999;
    for (int f = 1; f < last - ON - 1; f++) {
      if (replay.readsAKey(f))
        key = f;
      int step = (byte) (values[f + 1][k] - values[f][k]);
      if (f < 2 * EVERY || step == 0 || Math.abs(step) > 8)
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
    int look = 0, written = cell < 0 ? 0 : replay.writes(cell);
    for (int k = 1; k <= ON; k++) {
      if (!replay.playTo(from + k))
        return run;
      run.values[k] = held();
      if (cell >= 0) {
        run.writes[k] = replay.writes(cell) - written;
        written = replay.writes(cell);
      }
      if (k == LOOK_AT[look])
        run.screens[look++] = replay.screen();
    }
    run.whole = true;
    return run;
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
    LinkedHashSet<Integer> all = new LinkedHashSet<>();
    for (int cell : cells)
      all.add(cell);
    for (int cell : cells)
      for (int d = 1; d <= NEIGHBOURS; d++)
        for (int beside : new int[]{cell + d, cell - d})
          if (beside >= 0x4000 && beside < 0x10000)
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
