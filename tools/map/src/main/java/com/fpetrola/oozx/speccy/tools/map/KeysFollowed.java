/*
 * Copyright (c) 2023-2026 Fernando Damian Petrola
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.rzx.RzxRecorder;
import com.fpetrola.z80.analysis.KeyTrace;
import com.fpetrola.z80.analysis.KeyedTrace;
import com.fpetrola.z80.analysis.HeldAtEachFrame;
import com.fpetrola.z80.analysis.PlayerByTrial;
import com.fpetrola.z80.analysis.RecordCells;
import com.fpetrola.z80.analysis.RecordCells.Labelled;
import com.fpetrola.z80.analysis.Trials;
import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.DrawnAt;
import com.fpetrola.z80.method.techniques.PlaceInAMap;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.HumanMoves;
import com.fpetrola.z80.method.techniques.HumanPlace;
import com.fpetrola.z80.method.techniques.HumanPlace.InRecord;
import com.fpetrola.z80.method.techniques.MovedByKeys;
import com.fpetrola.z80.method.techniques.PlayerByKeys;

import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Who the player is by following the keys through the game's code to the cells they move, and changing those one by
 * one to see which moves the player ({@link PlayerByTrial}, "version 4"); or, the old way ({@link #OLD}), to the address of what is
 * drawn. It is the game as recorded so far, replayed several times on bare processors, so it takes
 * about as long as was played: it is done on a thread of its own, one at a time, and again only once twice as
 * much has been played as the last time.
 */
final class KeysFollowed {
  /**
   * The cells the keys say keep the player: the X always, and the Y when some row is drawn enough with it. By trial they may be
   * bytes of a record that goes from row to row: see {@link #records}.
   *
   * @param y empty when the keys say the X alone
   */
  record Player(int x, OptionalInt y) {
    Player(int x, int y) {
      this(x, OptionalInt.of(y));
    }

    /** The X alone. */
    Player(int x) {
      this(x, OptionalInt.empty());
    }

    /** The cells said, one or two. */
    Set<Integer> cells() {
      return y.isEmpty() ? Set.of(x) : Set.copyOf(List.of(x, y.getAsInt()));
    }
  }

  /** -Doozx.map.keys=old: the way before trying the cells, to compare. */
  static final String OLD = "oozx.map.keys";
  /** Unless -Doozx.map.unpredictable.first=false, in the first search the {@link LeastForetold} are tried while the keys are followed, and what they say is told until those answer. */
  static final String UNPREDICTABLE_FIRST = "oozx.map.unpredictable.first";
  /** By trial, the frames played before the first search, and the most of them looked at. */
  static final int FIRST = 3000, MOST = 15000;
  private final RzxRecorder recorder;
  private final boolean byTrial;
  /** the game as played so far, to tell how its cells move. */
  private final Supplier<Timeline> played;
  /** what the last search that answered tried, and how much was played when it was last chosen from. */
  private volatile Trials trials;
  private volatile int chosenAt;
  private volatile Player player;
  private volatile boolean stopped, saidNothing;
  /** one search at a time, whoever asks for it. */
  private final AtomicBoolean following = new AtomicBoolean();
  /** told each time a search is over. */
  private volatile Runnable over = () -> {
  };
  /** the frames the last search began with, and those of the last one done to the end. */
  private volatile int followed, lookedAt;
  /** why the last one could not be done; and, when there was a sure answer without it, only how far was looked. */
  private volatile String failed = "", noFurther = "";

  /** By what was said by trial, the cells that passed; empty when nothing was, or the old way. */
  private volatile List<Integer> passed = List.of();
  /** Whether those cells were sure before the last search and it said them again with nothing in doubt: that others passed too does not count then. */
  private volatile boolean saidAgain;
  /** the X with its Y that each search said and was taken, by the frames it looked at; without the weak Ys, that wait for another. */
  private final Map<Integer, Player> taken = new ConcurrentHashMap<>();
  /** whether the Y is one kept from an earlier search, what else is in doubt, and the search the X came from. */
  private volatile boolean olderY;
  private volatile Set<PlayerByTrial.Doubt> doubts = Set.of();
  private volatile PlayerByTrial.Way way = PlayerByTrial.Way.USUAL;
  private volatile DrawnAt across = DrawnAt.UNKNOWN, down = DrawnAt.UNKNOWN;
  private volatile PlaceInAMap place;
  private final RecordCells records = new RecordCells();
  /** those a cell found turned out to be of, by the screen; and how many of those in one row are tried. */
  private final Map<Labelled, Set<PlayerByTrial.Doubt>> seen = new ConcurrentHashMap<>();
  private static final int TRIED = 3;
  /** the player's own cell by each working copy of it found, and what was left in doubt of those of him seen on the screen. */
  private final Map<Integer, Integer> ownBy = new ConcurrentHashMap<>();
  private final Map<Player, Set<PlayerByTrial.Doubt>> ownSeen = new ConcurrentHashMap<>();
  /** held while what was said is taken or told in another way. */
  private final Object saying = new Object();
  /** the frames there were when the tables of the game were last looked at, and whether it is being done. */
  private volatile int tablesLookedAt;
  private final AtomicBoolean lookingAtTheTables = new AtomicBoolean();
  private volatile String doing = "", said = "";

  /** The old way. */
  KeysFollowed(RzxRecorder recorder) {
    this(recorder, false, () -> null);
  }

  KeysFollowed(RzxRecorder recorder, boolean byTrial, Supplier<Timeline> played) {
    this.played = played;
    this.recorder = recorder;
    this.byTrial = byTrial;
  }

  /** The way asked for: by trial unless {@link #OLD} says the old one. */
  static KeysFollowed asked(RzxRecorder recorder, Supplier<Timeline> played) {
    return new KeysFollowed(recorder, !"old".equals(System.getProperty(OLD)), played);
  }

  /** Whether the cells are found by trying them: their answer is taken over the screen's. */
  boolean byTrial() {
    return byTrial;
  }

  /** How sure the answer by trial is; empty without one. */
  String sureness() {
    if (passed.isEmpty() && doubts.isEmpty()) return "";
    String several = passed.size() <= 1 ? "" : ", " + passed.size() + " cells passed: " + hex(passed), far = !doubts.contains(PlayerByTrial.Doubt.FAR_Y) ? "" : ", the Y is far from the X",
        last = !lastResort() ? "" : ", the Y is a last resort",
        noKey = !doubts.contains(PlayerByTrial.Doubt.BY_NO_KEY) ? "" : ", no key was seen to move the Y",
        itsRecord = !doubts.contains(PlayerByTrial.Doubt.OF_ITS_RECORD) ? "" : ", the Y is its record's by how it moves and was not seen on the screen",
        back = !doubts.contains(PlayerByTrial.Doubt.PUT_BACK) ? "" : ", the game puts the Y back",
        list = !doubts.contains(PlayerByTrial.Doubt.IN_A_LIST) ? "" : ", one of a list of things alike",
        moves = !doubts.contains(PlayerByTrial.Doubt.BY_ITS_MOVES) ? "" : ", chosen by how it moves",
        map = !doubts.contains(PlayerByTrial.Doubt.OWN_MAP) ? "" : ", one place in a map of its own",
        hardly = !doubts.contains(PlayerByTrial.Doubt.HARDLY_OBEYS) ? "" : ", the X hardly obeys the keys",
        copy = !doubts.contains(PlayerByTrial.Doubt.SEEN_BY_A_COPY) ? "" : ", only a copy of them was seen to move the player",
        partly = !doubts.contains(PlayerByTrial.Doubt.PARTLY_THE_PLAYER) ? "" : ", the X is the player only part of the time",
        another = otherY().isEmpty() ? "" : ", another search said another Y: " + hex(otherY()),
        older = olderY ? ", the Y is from an earlier search" : "", search = switch (way) {
      case USUAL -> "";
      case BY_LAPS -> ", by the second search: the keys counted in laps of the game";
      case BY_LABEL -> ", by the third search: the cells followed by a label";
      case BY_ITS_MOVES -> ", found by how it moves and not confirmed by the keys";
    }, all = search + several + copy + partly + hardly + moves + far + last + noKey + itsRecord + back + list + map + another + older;
    return all.isEmpty() ? "sure" : (certainty() == Certainty.SURE ? "sure" : "to check") + all;
  }

  /** The same as {@link #sureness}, as something to go by. */
  Certainty certainty() {
    return player == null ? Certainty.SEARCHING
        : (passed.size() <= 1 || saidAgain) && doubts.isEmpty() && !olderY && way == PlayerByTrial.Way.USUAL && otherY().isEmpty() ? Certainty.SURE : Certainty.TO_CHECK;
  }

  /** Those of an X that may be another's, or go from one thing to another: the player seen by it may leap to somebody else. */
  private static final Set<PlayerByTrial.Doubt> OF_WHO_IT_IS = Set.of(PlayerByTrial.Doubt.SEEN_BY_A_COPY, PlayerByTrial.Doubt.HARDLY_OBEYS, PlayerByTrial.Doubt.IN_A_LIST, PlayerByTrial.Doubt.PARTLY_THE_PLAYER);

  /** Whether the player will hardly turn out to be another: sure, or two searches said the same cells and nothing doubts of who it is. */
  boolean isSteady() {
    Player now = player;
    return certainty() == Certainty.SURE
        || now != null && taken.values().stream().filter(now::equals).count() > 1 && doubts.stream().noneMatch(OF_WHO_IT_IS::contains);
  }

  /** The other Ys said of this X, while no two searches said the one there is. */
  private List<Integer> otherY() {
    Player now = player;
    if (now == null || taken.values().stream().filter(now::equals).count() > 1) return List.of();
    return taken.values().stream().filter(said -> said.x() == now.x() && !said.equals(now)).map(said -> said.y().getAsInt()).distinct().sorted().toList();
  }

  /** Whether the cells said are one place in a map that is not the screen's: they are right, and no line of the screen reads them: see {@link #place}. */
  boolean inAMapOfItsOwn() {
    return doubts.contains(PlayerByTrial.Doubt.OWN_MAP);
  }

  /** How the place in a map of its own is read; null when there is none, or it does not agree with where the player was seen. */
  PlaceInAMap place() {
    return place;
  }

  /** By trial, the pixels the player moves for each unit of the X and of the Y; 0 what is not known. */
  double[] steps() {
    return new double[]{across.step(), down.step()};
  }

  /** By trial, where the player was seen drawn by the X; not known before an answer. */
  DrawnAt across() {
    return across;
  }

  /** The same by the Y. */
  DrawnAt down() {
    return down;
  }

  private String hex(List<Integer> cells) {
    return String.join(" ", cells.stream().map(records::name).toList());
  }

  /** What the cells of the player are that are none of the memory. */
  RecordCells records() {
    return records;
  }

  /** The last answer; null while there is none. */
  Player player() {
    return player;
  }

  /** Twice as much as the last time; by trial, not before {@link #FIRST} frames nor again once {@link #MOST} were looked at. */
  static boolean worthIt(boolean byTrial, int played, int followed) {
    return byTrial ? followed < MOST && played >= Math.max(FIRST, Math.min(2 * followed, MOST)) : played >= 2 * followed;
  }

  /** Whether nothing more is to be searched by trial: the most frames there are to look at were, and the last search is over. */
  boolean finished() {
    return finished(followed, following.get() || !doing.isEmpty());
  }

  /** Whether a search is being done now. */
  boolean searching() {
    return following.get();
  }

  static boolean finished(int followed, boolean searching) {
    return followed >= MOST && !searching;
  }

  /** When the player is looked for again after a search of so many frames; empty when it is not, or none was done. */
  static String next(int followed) {
    return followed <= 0 || followed >= MOST ? "" : "; looked for again at " + Math.min(2 * followed, MOST) + " frames";
  }

  /** How many of the frames played to look at: the first search by trial few, for the answer not to take longer when it is played at full speed. */
  static int toLookAt(boolean byTrial, int played, int followed) {
    return !byTrial ? played : Math.min(played, followed == 0 ? FIRST : MOST);
  }

  /** To be told each time a search is over, whatever it said. */
  void whenOver(Runnable told) {
    over = told;
  }

  /** Follows what has been recorded so far, if it is worth it yet. */
  void again() {
    if (stopped || !recorder.started()) return;
    lookAtTheTablesAgain();
    if (following.get()) return;
    boolean search = worthIt(byTrial, recorder.frames(), followed);
    if (!search && !worthChoosing(recorder.frames())) return;
    if (!following.compareAndSet(false, true)) return;
    Thread thread = new Thread(() -> {
      try {
        if (search) follow();
        else chooseAgain();
      } finally {
        following.set(false);
        over.run();
      }
    }, "map-keys");
    thread.setDaemon(true);
    thread.setPriority(Thread.MIN_PRIORITY);
    thread.start();
  }

  /** While the player is a cell, each time a quarter more was played: the search under way may take long to say the cell is of a record. */
  private void lookAtTheTablesAgain() {
    if (!byTrial || !maybeInATable() || recorder.frames() < tablesLookedAt * 5L / 4 || !lookingAtTheTables.compareAndSet(false, true)) return;
    Thread thread = new Thread(() -> {
      try {
        if (toldByItsRecord()) over.run();
      } finally {
        lookingAtTheTables.set(false);
      }
    }, "map-tables");
    thread.setDaemon(true);
    thread.setPriority(Thread.MIN_PRIORITY);
    thread.start();
  }

  private boolean maybeInATable() {
    Player now = player;
    return now != null && !RecordCells.isOne(now.x()) && !inAMapOfItsOwn();
  }

  /** What the screen says of a record, told by its byte x and all that are to be tried: what is doubted of it as the player, null when it is not him. */
  interface Seen {
    Set<PlayerByTrial.Doubt> of(int x, int[] cells);
  }

  /** What two cells hold as each frame begins, for each pair. */
  interface EachFrame {
    List<HeldAtEachFrame.Apart> of(List<int[]> pairs);
  }

  /** What the screen says of two cells as the player: what is doubted of them, null when changing them does not move him. */
  interface OwnSeen {
    Set<PlayerByTrial.Doubt> of(int x, OptionalInt y);
  }

  /** Looks whether the cells found are only where the game copies the player to move him: then his own are told, sure only once seen on the screen too. */
  void lookForWorkingCopies(PlayerByTrial.Answer answer, EachFrame eachFrame, OwnSeen onTheScreen) {
    if (answer.x().isEmpty() || RecordCells.isOne(answer.x().getAsInt()) || answer.doubts().contains(PlayerByTrial.Doubt.OWN_MAP)) return;
    try {
      Timeline game = played.get();
      if (game == null) return;
      List<int[]> pairs = IntStream.concat(answer.x().stream(), answer.y().stream()).distinct().filter(cell -> !RecordCells.isOne(cell) && !ownBy.containsKey(cell)).boxed()
          .flatMap(cell -> Arrays.stream(WorkingCopy.alike(game, cell)).mapToObj(other -> new int[]{cell, other})).toList();
      if (!pairs.isEmpty()) {
        List<HeldAtEachFrame.Apart> apart = eachFrame.of(pairs);
        IntStream.range(0, pairs.size()).filter(i -> WorkingCopy.isOne(apart.get(i))).boxed().sorted(Comparator.comparingInt(i -> apart.get(i).changesOfTheOther()))
            .forEach(i -> ownBy.putIfAbsent(pairs.get(i)[0], pairs.get(i)[1]));
      }
      Player found = new Player(answer.x().getAsInt(), answer.y()), own = ownOf(found);
      if (own.equals(found) || ownSeen.containsKey(own)) return;
      Set<PlayerByTrial.Doubt> left = onTheScreen.of(own.x(), own.y());
      if (left != null) ownSeen.put(own, left);
    } catch (CancellationException | OutOfMemoryError tooLong) {
      // not seen this time
    }
  }

  private Player ownOf(Player one) {
    return new Player(ownOf(one.x()), one.y().isEmpty() ? one.y() : OptionalInt.of(ownOf(one.y().getAsInt())));
  }

  private int ownOf(int cell) {
    return ownBy.getOrDefault(cell, cell);
  }

  /** The answer by the player's own cells, when it was of working copies of them: they hold the same as they are moved, so he is drawn at the same place by them. */
  private PlayerByTrial.Answer byItsOwn(PlayerByTrial.Answer answer) {
    if (answer.x().isEmpty() || answer.doubts().contains(PlayerByTrial.Doubt.OWN_MAP)) return answer;
    Player found = new Player(answer.x().getAsInt(), answer.y()), own = ownOf(found);
    if (own.equals(found)) return answer;
    EnumSet<PlayerByTrial.Doubt> all = EnumSet.noneOf(PlayerByTrial.Doubt.class);
    all.addAll(answer.doubts());
    all.addAll(ownSeen.getOrDefault(own, Set.of(PlayerByTrial.Doubt.SEEN_BY_A_COPY)));
    return new PlayerByTrial.Answer(OptionalInt.of(own.x()), own.y(), answer.across(), answer.down(), answer.pass(), answer.note(), answer.passed().stream().map(this::ownOf).distinct().toList(), all, answer.way(), answer.place());
  }

  /** Looks whether an X found, a cell, is of a record that {@link HumanMoves#places} leaves out: one seen to be the player is as good as those it tells. */
  void lookForItsRecord(PlayerByTrial.Answer answer, Seen onTheScreen) {
    if (answer.x().isEmpty() || RecordCells.isOne(answer.x().getAsInt()) || answer.doubts().contains(PlayerByTrial.Doubt.OWN_MAP)) return;
    int x = answer.x().getAsInt();
    synchronized (seen) {
      try {
        Timeline game = played.get();
        List<InRecord> all = HumanMoves.records(game);
        // the row was several things', and the player need not be the one that was there the most
        List<Labelled> there = all.stream().filter(its -> isIn(LeastForetold.labelled(its), its.offset(), x)).map(LeastForetold::labelled).distinct()
            .filter(record -> CellsFollowed.ticksIn(game, record, x) > 0 && CellsFollowed.leavesTheRowOf(game, record, x)).sorted(Comparator.comparingInt(record -> -CellsFollowed.ticksIn(game, record, x))).limit(TRIED).toList();
        if (there.stream().anyMatch(record -> isSeen(game, record))) return;
        for (Labelled record : there) {
          int its = records.cellOf(record, record.offsetOf(x));
          Set<PlayerByTrial.Doubt> itsDoubts = onTheScreen.of(its, bytesOf(record, its, all));
          if (itsDoubts != null) {
            seen.put(record, itsDoubts);
            return;
          }
        }
      } catch (CancellationException | OutOfMemoryError tooLong) {
        // not seen this time
      }
    }
  }

  private static boolean isIn(Labelled record, int offset, int cell) {
    return record.goesOver(cell) && record.offsetOf(cell) == offset;
  }

  private boolean isSeen(Timeline game, Labelled record) {
    return itsOwnDoubts(game, record) != null;
  }

  /** Those its own trial left; null when it was not seen to be the player. */
  private Set<PlayerByTrial.Doubt> itsOwnDoubts(Timeline game, Labelled record) {
    return seen.entrySet().stream().filter(one -> one.getKey().equals(record) || CellsFollowed.isTheSame(game, one.getKey(), record)).map(Map.Entry::getValue).findFirst().orElse(null);
  }

  /** That one first, and what else of its record moves as a person or as the other coordinate. */
  private int[] bytesOf(Labelled record, int first, List<InRecord> all) {
    return IntStream.concat(IntStream.of(first), all.stream().filter(its -> LeastForetold.labelled(its).equals(record)).flatMapToInt(its -> its.y() < 0 ? IntStream.of(its.offset()) : IntStream.of(its.offset(), its.y()))
        .map(offset -> records.cellOf(record, offset))).distinct().toArray();
  }

  /** Whether the player, a cell till now, turns out to be a record that was there. */
  boolean toldByItsRecord() {
    tablesLookedAt = framesPlayed();
    Timeline game;
    List<InRecord> now;
    try {
      game = played.get();
      now = recordsIn(game);
    } catch (OutOfMemoryError tooLong) {
      return false;
    }
    synchronized (saying) {
      if (!maybeInATable()) return false;
      tellByTheirRecords(game, now);
      if (maybeInATable()) return false;
      said += "; it is " + hex(player.y().isEmpty() ? List.of(player.x()) : List.of(player.x(), player.y().getAsInt()));
      return true;
    }
  }

  private int framesPlayed() {
    return recorder == null || !recorder.started() ? 0 : recorder.frames();
  }

  /** Once nothing more is searched, what was tried is chosen from again each time twice as much was played: how a cell moves takes long to tell. */
  private boolean worthChoosing(int frames) {
    return byTrial && followed >= MOST && frames >= 2 * chosenAt && trials != null && trials.contested();
  }

  private synchronized void chooseAgain() {
    try {
      doing = "looking at how the cells move";
      choseAgain(recorder.frames());
    } catch (RuntimeException | LinkageError broken) {
      failed = "how the cells move could not be told: " + broken;
    } finally {
      doing = "";
    }
  }

  void choseAgain(int frames) {
    chosenAt = frames;
    answered(trials.choose(HumanMoves.cells(played.get())), followed);
  }

  /** What a search found, kept to choose from it again. */
  void found(PlayerByTrial.Found found, int frames) {
    if (found.answer().x().isPresent())
      trials = found.trials();
    answered(found.answer(), frames);
  }

  /** The same, here and now, after the one being done if there is any. */
  synchronized void follow() {
    RzxFile recording = recorder.recordedSoFar();
    int frames = recording.getInputRecordingBlock().frames.size();
    // before the frames followed: the search is not over because the last one begins
    if (byTrial) doing = "starting";
    followed = Math.max(1, toLookAt(byTrial, frames, followed));
    noFurther = "";
    try {
      if (byTrial) {
        chosenAt = frames;
        Supplier<PlayerByTrial.Found> byTheKeys = () -> PlayerByTrial.of(recording, followed, () -> HumanMoves.cells(played.get()), this::goesOn, what -> doing = what);
        if (unpredictableFirst(lookedAt))
          QuickAndSure.search(goOn -> {
            PlayerByTrial.Found first = byItsMoves(recording, goOn);
            if (first != null) lookForItsRecord(first.answer(), onTheScreen(() -> goOn.getAsBoolean() && goesOn()));
            return first;
          }, byTheKeys, first -> {
            found(first, followed);
            over.run();
          }, this::foundByTheKeys);
        else
          foundByTheKeys(byTheKeys.get());
        lookForTheYOfItsRecord();
      } else
        answered(in(new KeyTrace(recording, this::goesOn)));
      failed = "";
      lookedAt = followed;
    } catch (CancellationException gaveUp) {
      if (stopped) failed = "";
      else outOfMemory(lookedAt, followed);
    } catch (RuntimeException | LinkageError broken) {
      failed = "the keys could not be followed: " + broken;
    } finally {
      doing = "";
    }
  }

  /** Through how many frames a record is followed on the screen: as many as were played by now, the most there are to look at. */
  static int toSeeARecordIn(int played, int followed) {
    return Math.max(followed, Math.min(played, MOST));
  }

  private void foundByTheKeys(PlayerByTrial.Found found) {
    lookForWorkingCopies(found.answer(), pairs -> {
      doing = "looking for the player's own cells";
      RzxFile recording = recorder.recordedSoFar();
      return HeldAtEachFrame.of(recording, framesToSeeARecordIn(recording), pairs, this::goesOn);
    }, (x, y) -> {
      RzxFile recording = recorder.recordedSoFar();
      return PlayerByTrial.ofThese(x, y, recording, framesToSeeARecordIn(recording), this::goesOn, what -> doing = what);
    });
    lookForItsRecord(byItsOwn(found.answer()), onTheScreen(this::goesOn));
    found(found, followed);
  }

  private Seen onTheScreen(BooleanSupplier goOn) {
    return (x, cells) -> {
      RzxFile recording = recorder.recordedSoFar();
      return PlayerByTrial.ofTheRecord(x, cells, records, recording, framesToSeeARecordIn(recording), goOn, what -> doing = what);
    };
  }

  private int framesToSeeARecordIn(RzxFile recording) {
    return toSeeARecordIn(recording.getInputRecordingBlock().frames.size(), followed);
  }

  /** Only in the first search: those after follow the keys, and say the same or something else. */
  static boolean unpredictableFirst(int lookedAt) {
    return lookedAt == 0 && !"false".equals(System.getProperty(UNPREDICTABLE_FIRST));
  }

  /** Null when none of them is the player. */
  private PlayerByTrial.Found byItsMoves(RzxFile recording, BooleanSupplier goOn) {
    int[] cells;
    try {
      cells = LeastForetold.cells(played.get(), records);
    } catch (OutOfMemoryError tooLong) {
      return null;
    }
    return PlayerByTrial.ofThese(cells, records, recording, followed, () -> goOn.getAsBoolean() && goesOn(), what -> {
    });
  }

  /** The X found alone, or with a Y in doubt, by the row its record was in: its Y may be seen following the record. */
  private void lookForTheYOfItsRecord() {
    Player now = player;
    if (now == null || !RecordCells.isOne(now.x()) || now.y().isPresent() && !isWeak(doubts)) return;
    try {
      Labelled record = records.record(now.x());
      List<InRecord> its = recordsIn(played.get()).stream().filter(each -> LeastForetold.labelled(each).equals(record)).toList();
      OptionalInt likely = its.stream().filter(each -> each.y() >= 0).mapToInt(each -> records.cellOf(record, each.y())).findFirst();
      int[] cells = bytesOf(record, now.x(), its);
      RzxFile recording = recorder.recordedSoFar();
      PlayerByTrial.Answer was = new PlayerByTrial.Answer(OptionalInt.of(now.x()), now.y(), across, down, 0, "", passed, doubts, way);
      withItsY(now, was, PlayerByTrial.withTheYOfItsRecord(was, cells, likely, records, recording, framesToSeeARecordIn(recording), this::goesOn, what -> doing = what), followed);
    } catch (CancellationException | OutOfMemoryError tooLong) {
      // what was found stays as it is
    }
  }

  /** The Y looked for on its own, unless something else was said meanwhile. */
  void withItsY(Player of, PlayerByTrial.Answer was, PlayerByTrial.Answer found, int frames) {
    synchronized (saying) {
      if (found == was || !of.equals(player)) return;
      player = new Player(of.x(), found.y());
      across = found.across();
      down = found.down();
      doubts = found.doubts();
      olderY = false;
      if (!isWeak(doubts)) taken.put(frames, player);
      said = hex(List.of(of.x())) + " and " + hex(List.of(found.y().getAsInt())) + " in " + frames + " frames: " + found.note();
    }
  }

  private boolean goesOn() {
    return !stopped && !MemoryLeft.isFull();
  }

  /** The search through so many frames was given up for there was no memory: no failure when there is a sure answer from fewer. */
  void outOfMemory(int lookedAt, int followed) {
    boolean sure = certainty() == Certainty.SURE;
    noFurther = sure ? "; not looked at past " + lookedAt + " frames" : "";
    failed = sure ? "" : "not enough memory to follow the keys through " + followed + " frames";
  }

  /**
   * What following said: the player, or nothing -kept apart from not having followed yet, or having failed-. An
   * answer takes the place of the one before whole, the X alone too: it comes from a longer recording, that has more
   * to tell by, and a Y it does not tell does not live on. Nothing said keeps the one before.
   */
  void answered(Player found) {
    if (found != null)
      player = found;
    else
      saidNothing = true;
  }

  /**
   * The same by trial, where a longer search does not make the answer worse: the X it had, now without a Y, keeps the Y it
   * had, and another X counts only when it comes with its own, or when how the cells move chose it and not the one before.
   */
  void answered(PlayerByTrial.Answer answer, int frames) {
    synchronized (saying) {
      taken(inItsRecord(byItsOwn(answer)), frames);
    }
  }

  private void taken(PlayerByTrial.Answer answer, int frames) {
    Player before = player;
    if (before != null && answer.y().isPresent()
        && (before.x() == answer.x().getAsInt() ? before.y().isPresent() && isWeak(answer.doubts()) && !isWeak(doubts)
        : answer.doubts().contains(PlayerByTrial.Doubt.LAST_RESORT) && !answer.doubts().contains(PlayerByTrial.Doubt.BY_ITS_MOVES)))
      answer = withoutItsY(answer);
    Player found = answer.x().isEmpty() ? null : new Player(answer.x().getAsInt(), answer.y());
    said = (found == null ? "not known in " + frames + " frames"
        : hex(List.of(found.x())) + (found.y().isEmpty() ? ", the Y not known" : " and " + hex(List.of(found.y().getAsInt()))) + " in " + frames + " frames")
        + (answer.note().isEmpty() ? "" : ": " + answer.note());
    boolean partly = answer.doubts().contains(PlayerByTrial.Doubt.PARTLY_THE_PLAYER), wasPartly = doubts.contains(PlayerByTrial.Doubt.PARTLY_THE_PLAYER),
        better = found != null && wasPartly && !partly;
    boolean less = before != null && (found == null || found.y().isEmpty()), sameX = less && found != null && found.x() == before.x(),
        weaker = before != null && found != null && found.x() != before.x() && (partly && !wasPartly || answer.way() != PlayerByTrial.Way.USUAL && way == PlayerByTrial.Way.USUAL),
        moves = found != null && answer.doubts().contains(PlayerByTrial.Doubt.BY_ITS_MOVES) && !doubts.contains(PlayerByTrial.Doubt.BY_ITS_MOVES);
    if (!better && (less && !sameX && !moves || weaker)) {
      said += "; kept the answer of before, " + hex(before.y().isEmpty() ? List.of(before.x()) : List.of(before.x(), before.y().getAsInt()));
      return;
    }
    if (before != null && found != null && way == PlayerByTrial.Way.BY_ITS_MOVES && found.x() != before.x())
      said += "; in the place of " + hex(List.of(before.x())) + ", found by how it moves";
    if (found != null) {
      boolean keepsY = sameX && before.y().isPresent();
      if (keepsY) {
        found = before;
        said += "; kept the Y of before, " + hex(List.of(before.y().getAsInt()));
      }
      saidAgain = certainty() == Certainty.SURE && found.y().isPresent() && !keepsY && found.equals(before);
      passed = answer.passed();
      across = answer.across();
      place = answer.place() == null ? null : PlaceInAMap.of(answer.place());
      if (!keepsY) down = answer.down();
      boolean farY = (keepsY ? doubts : answer.doubts()).contains(PlayerByTrial.Doubt.FAR_Y);
      EnumSet<PlayerByTrial.Doubt> now = EnumSet.noneOf(PlayerByTrial.Doubt.class);
      now.addAll(answer.doubts());
      if (farY) now.add(PlayerByTrial.Doubt.FAR_Y);
      if (keepsY) doubts.stream().filter(OF_A_WEAK_Y::contains).forEach(now::add);
      doubts = now;
      olderY = keepsY;
      way = answer.way();
      if (!keepsY && found.y().isPresent() && !isWeak(answer.doubts())) taken.put(frames, found);
    }
    answered(found);
  }

  /** The records that go from row to row and move as a person does, by the game played so far: those the order tells, or else those seen to be the player. */
  private List<InRecord> recordsIn(Timeline game) {
    List<InRecord> told = toldInOrder(game);
    if (!told.isEmpty() || seen.isEmpty()) return told;
    List<InRecord> all = HumanMoves.records(game);
    Set<Labelled> his = all.stream().map(LeastForetold::labelled).distinct().filter(record -> isSeen(game, record)).collect(Collectors.toSet());
    return all.stream().filter(its -> his.contains(LeastForetold.labelled(its))).toList();
  }

  private static List<InRecord> toldInOrder(Timeline game) {
    return HumanMoves.places(game).stream().filter(HumanPlace::human).map(HumanPlace::where).filter(InRecord.class::isInstance).map(InRecord.class::cast).toList();
  }

  /**
   * The answer as it is, but for a cell of a table whose records go from row to row: then the player is the record that was in
   * that row, and its cells are the bytes of it wherever it goes; those of other rows that passed are the same one. As more is
   * played a table is better known, or there turns out to be one: the player there was, and those said before, are told by it too.
   */
  private PlayerByTrial.Answer inItsRecord(PlayerByTrial.Answer answer) {
    tablesLookedAt = framesPlayed();
    Timeline game;
    List<InRecord> now;
    try {
      game = played.get();
      now = recordsIn(game);
    } catch (OutOfMemoryError tooLong) {
      return answer;
    }
    tellByTheirRecords(game, now);
    if (answer.x().isEmpty() || answer.doubts().contains(PlayerByTrial.Doubt.OWN_MAP))
      return answer;
    Player its = inItsRecord(new Player(answer.x().getAsInt(), answer.y()), game, now);
    if (!RecordCells.isOne(its.x()))
      return answer;
    Labelled record = records.record(its.x());
    boolean onItsOwn = !RecordCells.isOne(answer.x().getAsInt()) && passedOnItsOwn(game, record, answer.doubts());
    return new PlayerByTrial.Answer(OptionalInt.of(its.x()), its.y(), answer.across(), answer.down(), answer.pass(), answer.note(),
        onItsOwn ? withItself(its.x(), inRecord(record, answer.passed())) : inRecord(record, answer.passed()), onItsOwn ? doubtsOf(game, record, answer.doubts()) : answer.doubts(), answer.way(), answer.place());
  }

  /** Whether the cell was the player only while this record was in it, and the record passed where the cell did not. */
  private boolean passedOnItsOwn(Timeline game, Labelled record, Set<PlayerByTrial.Doubt> ofTheCell) {
    return ofTheCell.contains(PlayerByTrial.Doubt.PARTLY_THE_PLAYER) && isSeen(game, record);
  }

  private static List<Integer> withItself(int x, List<Integer> passed) {
    return Stream.concat(passed.stream(), Stream.of(x)).distinct().toList();
  }

  /** Those of the cell, with what the record's own trial left in doubt in the place of being the player only part of the time. */
  private Set<PlayerByTrial.Doubt> doubtsOf(Timeline game, Labelled record, Set<PlayerByTrial.Doubt> ofTheCell) {
    EnumSet<PlayerByTrial.Doubt> all = EnumSet.copyOf(ofTheCell);
    all.remove(PlayerByTrial.Doubt.PARTLY_THE_PLAYER);
    all.addAll(itsOwnDoubts(game, record));
    return all;
  }

  /** The player there is, and those said before. */
  private void tellByTheirRecords(Timeline game, List<InRecord> now) {
    for (Labelled before : records.records())
      now.stream().map(LeastForetold::labelled).distinct().filter(record -> CellsFollowed.isTheSame(game, before, record)).findFirst().ifPresent(record -> records.knownBetter(before, record));
    if (player != null) {
      boolean wasACell = maybeInATable();
      player = inItsRecord(player, game, now);
      if (wasACell && RecordCells.isOne(player.x())) {
        Labelled record = records.record(player.x());
        boolean onItsOwn = passedOnItsOwn(game, record, doubts);
        passed = inRecord(record, passed);
        if (onItsOwn) passed = withItself(player.x(), passed);
        if (onItsOwn) doubts = doubtsOf(game, record, doubts);
      }
    }
    taken.replaceAll((frames, said) -> inItsRecord(said, game, now));
  }

  private List<Integer> inRecord(Labelled record, List<Integer> cells) {
    return cells.stream().map(cell -> inRecord(record, cell)).distinct().toList();
  }

  private Player inItsRecord(Player one, Timeline game, List<InRecord> now) {
    Labelled record = RecordCells.isOne(one.x()) ? records.record(one.x()) : recordOf(one.x(), game, now);
    return record == null || inAMapOfItsOwn() && one.equals(player) ? one
        : new Player(inRecord(record, one.x()), one.y().isEmpty() ? one.y() : OptionalInt.of(inRecord(record, one.y().getAsInt())));
  }

  private int inRecord(Labelled record, int cell) {
    return record.goesOver(cell) ? records.cellOf(record, record.offsetOf(cell)) : cell;
  }

  /** The one seen to be the player, or else that was the most in the row of that X; null when there is none. */
  private Labelled recordOf(int x, Timeline game, List<InRecord> now) {
    Labelled best = null;
    int most = 0;
    for (InRecord its : now) {
      Labelled record = LeastForetold.labelled(its);
      if (isIn(record, its.offset(), x)) {
        if (isSeen(game, record)) return record;
        int there = CellsFollowed.ticksIn(game, record, x);
        if (there > most) {
          best = record;
          most = there;
        }
      }
    }
    return best;
  }

  /** Those of a Y that did not pass: it is left for the next one said of the same X, and takes the place of none that passed. */
  private static final Set<PlayerByTrial.Doubt> OF_A_WEAK_Y = Set.of(PlayerByTrial.Doubt.LAST_RESORT, PlayerByTrial.Doubt.PUT_BACK, PlayerByTrial.Doubt.BY_NO_KEY, PlayerByTrial.Doubt.OF_ITS_RECORD);

  private static boolean isWeak(Set<PlayerByTrial.Doubt> doubts) {
    return doubts.stream().anyMatch(OF_A_WEAK_Y::contains);
  }

  /** The same X alone: a weak Y takes the place of none that passed, and one of last resort does not make another X count. */
  private static PlayerByTrial.Answer withoutItsY(PlayerByTrial.Answer answer) {
    EnumSet<PlayerByTrial.Doubt> doubts = EnumSet.copyOf(answer.doubts());
    doubts.removeAll(OF_A_WEAK_Y);
    return new PlayerByTrial.Answer(answer.x(), OptionalInt.empty(), answer.across(), DrawnAt.UNKNOWN, answer.pass(), "sin Y", answer.passed(), doubts, answer.way());
  }

  /** Whether no Y passed, and the one there is was the nearest to it. */
  boolean lastResort() {
    return doubts.contains(PlayerByTrial.Doubt.LAST_RESORT);
  }

  /** Whether following was done to the end, at some time, and said no player. */
  boolean saidNothing() {
    return saidNothing;
  }

  /** The player the keys of a recording say; null when they say none. */
  static Player in(KeyTrace keys) {
    Capture trace = Capture.onlyTrace(KeyedTrace.of(keys));
    Blackboard positions = Blackboard.of(new MovedByKeys().run(trace, Blackboard.EMPTY).facts());
    return said(new PlayerByKeys().run(trace, positions).data());
  }

  /** The player of what {@link PlayerByKeys} chose, whose -1 is no Y; null when it chose none. */
  static Player said(Map<String, Object> chosen) {
    if (!chosen.containsKey("x")) return null;
    int x = (Integer) chosen.get("x"), y = (Integer) chosen.getOrDefault("y", -1);
    return y < 0 ? new Player(x) : new Player(x, y);
  }

  /** What is worth saying of it: that it is being done, or why it could not be. */
  String told() {
    return byTrial ? toldByTrial() : following.get() ? "following the keys" : failed;
  }

  /** What is being done now, or else what came of the last search, or how long there is to the first. */
  private String toldByTrial() {
    String now = doing;
    if (!now.isEmpty()) return "searching: " + now;
    Player found = player;
    String again = found == null || found.y().isEmpty() || way == PlayerByTrial.Way.BY_ITS_MOVES ? next(followed) : "";
    if (!failed.isEmpty()) return failed + again;
    if (!said.isEmpty()) return said + noFurther + again;
    int played = recorder == null || !recorder.started() ? 0 : recorder.frames();
    return "waiting for frames (" + Math.min(played, FIRST) + "/" + FIRST + ")";
  }

  void stop() {
    stopped = true;
  }
}
