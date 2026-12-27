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

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;

/**
 * The cells that keep the player, found by trying: the keys are followed to the cells they move ({@link KeyFlowByLaps}), and
 * those are changed one by one, on machines of its own, to see which moves the drawing the keys move ({@link CellTrials}).
 * A second list of cells is tried when the first gives no X, and more moments of each when something is left in doubt.
 */
public final class PlayerByTrial {
  private static final int MOMENTS = 8, MORE_MOMENTS = 24;

  /**
   * @param x       empty when it is not known who the player is
   * @param y       empty when only the X, or nothing, is known
   * @param across  where the player is drawn by the X; its step is 0 when not known
   * @param down    the same by the Y; not known also when both are the same cell
   * @param pass    1 or 2, the list it came from, 3 when it took more moments, or 4 when only with them came an X; 0 when nothing came
   * @param note    what there is to say of it
   * @param passed  every cell that passed the trial as X: one alone is a sure answer
   * @param doubts  why it is not sure, though one passed alone
   * @param way     the search it came from: only the usual one gives a sure answer
   * @param place   where the player was seen drawn when X and Y are one place in a map of the game's own; null when they are not
   */
  public record Answer(OptionalInt x, OptionalInt y, DrawnAt across, DrawnAt down, int pass, String note, List<Integer> passed, Set<Doubt> doubts, Way way, DrawnInAMap place) {
    public Answer(OptionalInt x, OptionalInt y, DrawnAt across, DrawnAt down, int pass, String note, List<Integer> passed, Set<Doubt> doubts, Way way) {
      this(x, y, across, down, pass, note, passed, doubts, way, null);
    }

    public Answer(OptionalInt x, OptionalInt y, DrawnAt across, DrawnAt down, int pass, String note, List<Integer> passed) {
      this(x, y, across, down, pass, note, passed, Set.of(), Way.USUAL);
    }

    public boolean sure() {
      return passed.size() == 1 && doubts.isEmpty() && way == Way.USUAL;
    }
  }

  public enum Doubt {
    /** the Y is one far from the X, taken as the last resort. */
    FAR_Y,
    /** no Y passed: the one near the X that comes closest to it. */
    LAST_RESORT,
    /** the Y is one beside the X that moves the drawing though the game puts it back at once: it may be only a copy. */
    PUT_BACK,
    /** the X is one of a list of things alike, and the player may be another of them. */
    IN_A_LIST,
    /** several passed, and how they move over the whole game chose others than the trial alone. */
    BY_ITS_MOVES,
    /** letting go of the keys seldom changes what the X does: it may be an enemy that is drawn to the player. */
    HARDLY_OBEYS,
    /** no Y passed: it is one near the X that no key was seen to move. */
    BY_NO_KEY,
    /** no Y passed: it is the other coordinate of the record the X is of, by how it moves, and the screen did not show it. */
    OF_ITS_RECORD,
    /** the X does not pass: what it moves is the player only part of the time, as when he goes from one thing of a list to another. */
    PARTLY_THE_PLAYER,
    /** X and Y are one place in a map that is not as wide as the screen, or whose rows are higher: it is not read as the others are. */
    OWN_MAP,
    /** the cells are the player's own, found by a working copy of them that was seen to move him: changing them was not. */
    SEEN_BY_A_COPY
  }

  /** The searches. */
  public enum Way {
    USUAL(""),
    /** what the keys left in memory lasts a lap of the game and not a frame. */
    BY_LAPS(" by laps"),
    /** the cells that carry a label of their own tell whether what is stored in them comes from themselves. */
    BY_LABEL(" by label"),
    /** some cells given, chosen by how they move and not by the keys. */
    BY_ITS_MOVES(" by how they move");

    private final String told;

    Way(String told) {
      this.told = told;
    }
  }

  /** Those that follow the keys, in the order they are made: each only when the ones before gave no X. */
  static final List<Way> BY_THE_KEYS = List.of(Way.USUAL, Way.BY_LAPS, Way.BY_LABEL);

  /** What a labelled cell gave: the steps its label came back with, whether a key takes it up and another down, and how many bytes the label was in. */
  record Labelled(int cell, int steps, int upAndDown, int bytesReached) {
  }

  /** Told of what is done, to measure it. */
  interface Watcher {
    /** @param keyed out of how many cells the pass chose what to try */
    default void tried(Way way, int pass, int keyed, CellTrials.Pass tried) {
    }

    default void labelled(List<Labelled> cells) {
    }
  }

  private final RzxFile recording;
  private final RecordingStart start;
  private final int frames;
  private final BooleanSupplier goOn;
  private final Consumer<String> doing;
  private RecordCells records = new RecordCells();
  private final Watcher watcher;
  private final Supplier<Set<Integer>> asAPerson;
  private Set<Integer> people;
  private Map<Integer, CellTrials.Pass> passes;
  private Way way;
  private CodeMap map;
  /** what the usual search was told by the keys. */
  private KeyedCell.Moved usual;
  private List<KeyedCell> cells;

  private PlayerByTrial(RzxFile recording, int frames, Supplier<Set<Integer>> asAPerson, BooleanSupplier goOn, Consumer<String> doing, Watcher watcher) {
    this.asAPerson = asAPerson;
    this.watcher = watcher;
    this.recording = recording;
    this.start = RecordingStart.of(recording);
    this.frames = frames;
    this.goOn = goOn;
    this.doing = doing;
  }

  /** What a search ended in, and what it tried, to choose again when more is known of how the cells move. */
  public record Found(Answer answer, Trials trials) {
  }

  /**
   * @param frames    how many of the recording's first frames to look at
   * @param asAPerson the cells known to move as a person moves them, asked only when there are several to choose from
   * @param goOn      asked at every frame replayed: once it says no, this ends in a {@link java.util.concurrent.CancellationException}
   * @param doing     told what is being done
   */
  public static Found of(RzxFile recording, int frames, Supplier<Set<Integer>> asAPerson, BooleanSupplier goOn, Consumer<String> doing) {
    return of(recording, frames, asAPerson, goOn, doing, new Watcher() {
    });
  }

  static Found of(RzxFile recording, int frames, Supplier<Set<Integer>> asAPerson, BooleanSupplier goOn, Consumer<String> doing, Watcher watcher) {
    PlayerByTrial search = new PlayerByTrial(recording, frames, asAPerson, goOn, doing, watcher);
    return search.withAY(firstWithAnX(search::search));
  }

  /**
   * Those cells alone, without following the keys to any: it takes much less, and nothing says yet that a key moves them. Null
   * when what comes of them is not {@link #isEnough enough}.
   *
   * @param records of those cells that are a byte of a record
   */
  public static Found ofThese(int[] cells, RecordCells records, RzxFile recording, int frames, BooleanSupplier goOn, Consumer<String> doing) {
    PlayerByTrial search = new PlayerByTrial(recording, frames, Set::of, goOn, doing, new Watcher() {
    });
    search.records = records;
    Found found = search.withAY(search.these(cells));
    return isEnough(found.answer()) ? found : null;
  }

  /**
   * The answer with a Y found in the record its X is a byte of, changing those bytes wherever the record is; as it was when none is.
   *
   * @param cells  the bytes to try, the X among them
   * @param likely the one that moves as the other coordinate, empty when none does
   */
  public static Answer withTheYOfItsRecord(Answer answer, int[] cells, OptionalInt likely, RecordCells records, RzxFile recording, int frames, BooleanSupplier goOn, Consumer<String> doing) {
    return withTheYOf(answer, CellTrials.of(recording, RecordingStart.of(recording), frames, cells, new int[0], MOMENTS, records, goOn, what -> doing.accept("the Y of its record, " + what)), likely);
  }

  /** What is doubted of a record as the player, once its byte x, changed wherever the record is, was seen to take across what the keys move; null when it was not. */
  public static Set<Doubt> ofTheRecord(int x, int[] cells, RecordCells records, RzxFile recording, int frames, BooleanSupplier goOn, Consumer<String> doing) {
    return ofTheRecord(x, CellTrials.of(recording, RecordingStart.of(recording), frames, cells, new int[0], MOMENTS, records, goOn, what -> doing.accept("its record, " + what)));
  }

  static Set<Doubt> ofTheRecord(int x, CellTrials.Pass record) {
    return !passes(x, record) ? null : PlayerChoice.hardlyObeys(x, List.of(record)) ? Set.of(Doubt.HARDLY_OBEYS) : Set.of();
  }

  /** What is doubted of two cells as the player, once changing each was seen to take him its way; null when it was not. */
  public static Set<Doubt> ofThese(int x, OptionalInt y, RzxFile recording, int frames, BooleanSupplier goOn, Consumer<String> doing) {
    int[] cells = y.isEmpty() || y.getAsInt() == x ? new int[]{x} : new int[]{x, y.getAsInt()};
    return ofThese(x, y, CellTrials.of(recording, RecordingStart.of(recording), frames, cells, new int[0], MOMENTS, goOn, what -> doing.accept("the player's own cells, " + what)));
  }

  static Set<Doubt> ofThese(int x, OptionalInt y, CellTrials.Pass tried) {
    boolean down = y.isEmpty() || tried.cells().stream().anyMatch(cell -> cell.cell() == y.getAsInt() && cell.role() == (y.getAsInt() == x ? CellTrials.Role.BOTH : CellTrials.Role.Y));
    return !down || tried.cells().stream().noneMatch(cell -> cell.cell() == x && PlayerChoice.passesAsX(cell)) ? null
        : PlayerChoice.hardlyObeys(x, List.of(tried)) ? Set.of(Doubt.HARDLY_OBEYS) : Set.of();
  }

  private static boolean passes(int x, CellTrials.Pass record) {
    return record.cells().stream().anyMatch(cell -> cell.cell() == x && cell.role() == CellTrials.Role.X && PlayerChoice.passesAsX(cell));
  }

  /** A Y there was is changed only for one that passes; with none, the likely one is told though it was not seen, unless what was seen is that it is no Y. */
  static Answer withTheYOf(Answer answer, CellTrials.Pass record, OptionalInt likely) {
    Map<Integer, CellTrials.Tried> tried = new TreeMap<>();
    record.cells().forEach(cell -> tried.put(cell.cell(), cell));
    CellTrials.Tried x = tried.get(answer.x().getAsInt());
    if (x == null || x.role() != CellTrials.Role.X || !PlayerChoice.mayBeX(x))
      return answer; // the record is not seen to be the player
    PlayerChoice.Chosen y = PlayerChoice.y(record.cells(), x, cell -> PlayerChoice.exact(record.changes(), cell), PlayerChoice.FAR, Set.of());
    if (y.cell() != null && (y.doubt() == null || answer.y().isEmpty()))
      return withY(answer, record, y.cell().cell(), y.doubt(), y.note().isEmpty() ? "la Y de su ficha" : "la Y de su ficha, " + y.note());
    CellTrials.Tried told = likely.isEmpty() ? null : tried.get(likely.getAsInt());
    return answer.y().isPresent() || told == null || told == x || told.role() != CellTrials.Role.COPY && told.role() != CellTrials.Role.DOUBTFUL ? answer
        : withY(answer, record, told.cell(), Doubt.OF_ITS_RECORD, "la Y de su ficha, por como se mueve: en pantalla no se vio");
  }

  private static Answer withY(Answer answer, CellTrials.Pass record, int y, Doubt doubt, String note) {
    Set<Doubt> doubts = new HashSet<>(answer.doubts());
    doubts.removeAll(Set.of(Doubt.LAST_RESORT, Doubt.PUT_BACK, Doubt.BY_NO_KEY, Doubt.OF_ITS_RECORD, Doubt.FAR_Y));
    if (doubt != null)
      doubts.add(doubt);
    return new Answer(answer.x(), OptionalInt.of(y), record.drawn().getOrDefault(answer.x().getAsInt(), answer.across()), record.drawn().getOrDefault(y, DrawnAt.UNKNOWN),
        answer.pass(), note, answer.passed(), Set.copyOf(doubts), answer.way(), answer.place());
  }

  private Found these(int[] chosen) {
    way = Way.BY_ITS_MOVES;
    passes = new TreeMap<>();
    cells = List.of();
    people = Set.of(); // they were chosen by that already
    make(1, chosen, MOMENTS);
    Trials trials = new Trials(way, passes, cells);
    if (trials.resolved(people).again() != 0)
      make(Trials.WITH_MORE, chosen, MORE_MOMENTS);
    return new Found(trials.choose(people), trials);
  }

  /** An X with its Y, that does something else when the keys are let go: if not it may be an enemy, as the keys were not followed to it. */
  static boolean isEnough(Answer answer) {
    return answer.x().isPresent() && answer.y().isPresent() && !answer.doubts().contains(Doubt.HARDLY_OBEYS);
  }

  /** With an X and no Y, those near the X are tried too. */
  private Found withAY(Found found) {
    if (found.answer().x().isEmpty() || found.answer().y().isPresent())
      return found;
    CellTrials.Pass near = CellTrials.near(recording, start, frames, found.answer().x().getAsInt(), found.trials().cellsTried(), MOMENTS, records, goOn, what -> doing.accept("the Y, " + what));
    watcher.tried(found.answer().way(), Trials.NEAR, near.cells().size(), near);
    found.trials().tried(near);
    return new Found(found.trials().choose(moving()), found.trials());
  }

  /**
   * The searches one after the other until one says an X that passes; when none does, the first that said one that is the player
   * only part of the time, and if none, what the usual one said.
   */
  static Found firstWithAnX(Function<Way, Found> search) {
    Found usual = null, partly = null;
    for (Way way : BY_THE_KEYS) {
      Found found = search.apply(way);
      boolean some = found.answer().x().isPresent();
      if (some && !found.answer().doubts().contains(Doubt.PARTLY_THE_PLAYER))
        return found;
      partly = partly == null && some ? found : partly;
      usual = usual == null ? found : usual;
    }
    return partly == null ? usual : partly;
  }

  private Found search(Way way) {
    this.way = way;
    passes = new TreeMap<>();
    doing.accept("following the keys" + way.told);
    if (map == null)
      map = KeyedCell.map(recording, start, frames, goOn);
    cells = way == Way.BY_LABEL ? labelled() : follow(way == Way.BY_LAPS, new int[0]).own();
    IntFunction<int[]> lists = list -> list == 1 ? CellsToTry.first(cells) : CellsToTry.second(cells);
    make(1, lists.apply(1), MOMENTS);
    Trials trials = new Trials(way, passes, cells);
    PlayerChoice.Resolved resolved = trials.resolved(moving());
    if (resolved.said().x() == null && resolved.again() == 0) {
      make(2, lists.apply(2), MOMENTS);
      resolved = trials.resolved(moving());
    }
    int again = resolved.again();
    if (again != 0) {
      make(Trials.WITH_MORE, lists.apply(again), MORE_MOMENTS);
      resolved = trials.resolved(moving());
    }
    int lastTry = PlayerChoice.lastTry(resolved, lists.apply(2).length, again);
    if (lastTry != 0)
      make(Trials.LAST, lists.apply(lastTry), MORE_MOMENTS);
    return new Found(trials.choose(moving()), trials);
  }

  /** The cells that move as a person moves them, asked once, and only when there is something to choose. */
  private Set<Integer> moving() {
    if (people == null && passes.values().stream().anyMatch(PlayerChoice::contested)) {
      doing.accept("looking at how the cells move");
      people = orNobody(asAPerson);
    }
    return people == null ? Set.of() : people;
  }

  /** None when there is no memory to tell it: what was tried is chosen from without it, and not lost. */
  static Set<Integer> orNobody(Supplier<Set<Integer>> asAPerson) {
    try {
      return asAPerson.get();
    } catch (OutOfMemoryError tooLong) {
      return Set.of();
    }
  }

  private KeyedCell.Moved follow(boolean byLaps, int[] labelled) {
    KeyedCell.Moved moved = KeyedCell.of(recording, start, frames, map, byLaps, labelled, goOn);
    if (usual == null)
      usual = new KeyedCell.Moved(moved.own(), moved.fromAnywhere(), null); // without the flow, that is big
    return moved;
  }

  /** With labels on the cells the keys take up and down in all the writes; none of them, nothing else to try. */
  private List<KeyedCell> labelled() {
    int[] chosen = CellsToTry.toLabel(usual.fromAnywhere());
    if (chosen.length == 0)
      return List.of();
    KeyedCell.Moved moved = follow(false, chosen);
    watcher.labelled(Arrays.stream(chosen).mapToObj(cell -> {
      KeyedCell told = moved.own().stream().filter(each -> each.address() == cell).findFirst().orElse(null);
      return new Labelled(cell, told == null ? 0 : told.steps(), told == null ? 0 : told.upAndDownByKeys(), moved.flow().bytesReached(cell));
    }).toList());
    return moved.own().stream().anyMatch(cell -> cell.upAndDownByKeys() > 0) ? CellsToTry.byLabel(moved.own(), usual.own()) : List.of();
  }

  private void make(int pass, int[] cells, int moments) {
    if (cells.length > 0) {
      CellTrials.Pass tried = CellTrials.of(recording, start, frames, cells, this.cells.stream().mapToInt(KeyedCell::address).toArray(), moments, records, goOn, what -> doing.accept("pass " + pass + way.told + ", " + what));
      passes.put(pass, tried);
      watcher.tried(way, pass, this.cells.size(), tried);
    }
  }
}
