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

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.rzx.RzxRecorder;
import com.fpetrola.oozx.games.TheGame;
import java.util.Optional;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.colour.ColouredBoxes;
import com.fpetrola.z80.method.techniques.PlaceInAMap;
import com.fpetrola.z80.method.techniques.PlayerAndRoom;
import com.fpetrola.z80.method.techniques.PlayerPosition;
import com.fpetrola.oozx.speccy.modules.z80.PcTraps;

/**
 * The map of a game being played: made as the game goes and, once the player is believed, made
 * again from the start on a twin machine that plays what was recorded since this began, knowing
 * what the game has taught - and once more whenever what has been learnt since differs, the
 * player or the bytes that are the room, once the last twin has caught up and as much has been
 * played since as catching up took: no longer is spent replaying than playing. The last twin's
 * map to catch up is the one shown.
 */
final class LiveMap {
  /** What a twin is told and what becomes of it: left to follow the game on a thread of its own unless said otherwise. */
  interface Twins {
    default Mapper.Listener listener() {
      return new Mapper.Listener() {
      };
    }

    default void started(Twin twin) {
      twin.follow();
    }

    /** Who answers the boxes by colour, one more source of the player's cells ({@link ByColour}); nobody unless said, as they cost tens of seconds. */
    default List<ColouredBoxes> colouredBoxes() {
      return List.of();
    }

    /** The game on the machine, which what takes long to work out is kept with; none unless said. */
    default Optional<TheGame> game() {
      return Optional.empty();
    }

    /** Whether the player's cells found by colour are taken over the map's own pick when there are some; not unless said. */
    default boolean takesTheColours() {
      return false;
    }
  }

  private final Speccy machine;
  final Rooms rooms = new Rooms();
  final RoomVariable roomVariable;
  final PlayerVariable playerVariable;
  private final InputsSeen inputs;
  private final Mapper mapper;
  private final RzxRecorder recorder;
  private final Twins twins;
  private final PcTraps.Watch watching;
  private volatile Twin twin;
  /** What the trace of what was played says, once it has been deduced; null until then. */
  private volatile Deduced deduced;
  private volatile String deductionFailed;
  private volatile boolean deducing;
  /** The map of the last twin that caught up with the game: what is shown while a newer one is still catching up. */
  private volatile Rooms caughtUp;
  private long frame = -1;
  /** The game's timeline as it is played, by the keyboard read of its main loop: what the map by leaps is made from. */
  private final Timeline.Clocks clocks;
  /** Two threads by trial, for the answer not to wait for what the screen says; the first alone the old way. */
  private final Thread leaping, watchingTheScreen;
  /** How long the map by leaps waits before it is made again: it is made from the whole timeline each time; only a cell of the player not given up for its copy is held from the leaps before ({@link HeldAnswer}). */
  private static final int LEAPS_EVERY_MILLIS = 500;
  /** An answer of the screen may be wrong: it is not left longer than this without being asked again. */
  private static final int RESTS_AT_MOST_MILLIS = 15_000;
  /** What the screen last said, of how many ticks, and what was made of it. */
  private PlayerAndRoom screenSaid;
  private volatile PlayerAndRoom shownByTheScreen;
  private int screenSaidOf;
  private volatile int screenAsked;
  private final Object turn = new Object();
  private boolean due;
  private volatile LeapMap leaps;
  private volatile PlayerPosition.Kept kept;
  /** What the cells of {@link #kept} are, as the player's may not be of the memory but of a record that goes from row to row. */
  private volatile CellsFollowed follows;
  /** The answer the map by leaps is made from, leap after leap. */
  private final HeldAnswer held = new HeldAnswer();
  private volatile String leapsTold = "";
  /** Who the player is by another way: see {@link #asksTheKeys}. */
  final KeysFollowed keys;
  /** The player's cells by colour: told beside the map's, and taken instead only when the twins say so (see {@link ByColour}). */
  private final ByColour colours;
  private volatile boolean settled, copied;
  private volatile String foundBy = "", roomCells = "[]";
  /** What is wrong with the cells found by trial read as a place: the map is not theirs, or may be wrong; empty when nothing is. */
  private volatile String unreadable = "";
  /** Whether the map there is is the one of the cells found by trial: the screen is not asked then. */
  private volatile boolean readByTrial;
  private final Object trying = new Object();
  static final String BY_TRIAL = "version 4", LOOKING = "looking for the player", FOR_NOW = "the screen, for now";
  /** The cells that tell the room, for the sight to remember where the player went in each; none while there are none. */
  private volatile int[] roomHeldIn = new int[0];

  LiveMap(Speccy machine, Twins twins) {
    // whatever was seen of a game before is not this one's
    Sighting.lost();
    this.machine = machine;
    this.twins = twins;
    inputs = new InputsSeen(machine);
    roomVariable = new RoomVariable(machine.memory::peek);
    playerVariable = new PlayerVariable(machine.memory::peek);
    recorder = new RzxRecorder(machine);
    keys = KeysFollowed.asked(recorder, this::played);
    if (keys.byTrial()) keys.whenOver(this::leapNow);
    colours = new ByColour(twins::colouredBoxes);
    mapper = new Mapper(roomVariable, playerVariable, rooms, new Mapper.Listener() {
    });
    clocks = new Timeline.Clocks(address -> machine.memory.peek(address) & 0xff, true, site -> true);
    inputs.hearing((pc, port, value) -> clocks.heard(() -> pc, port, value, (int) frame));
    watching = machine.cpu.beforeFetch().watch(0x0000, 0xffff, pc -> lookAtTheScreen());
    leaping = new Thread(this::leapAgainAndAgain, "map-by-leaps");
    leaping.setDaemon(true);
    leaping.setPriority(Thread.MIN_PRIORITY);
    leaping.start();
    watchingTheScreen = new Thread(this::watchTheScreenAgainAndAgain, "map-by-the-screen");
    watchingTheScreen.setDaemon(true);
    watchingTheScreen.setPriority(Thread.MIN_PRIORITY);
    if (keys.byTrial()) watchingTheScreen.start();
  }

  /** Once a frame, the first time the processor fetches in a new one: the screen as the last left it and the keys the game saw. */
  private void lookAtTheScreen() {
    long now = machine.machine.current.frameCount();
    if (now == frame) return;
    if (frame >= 0) clocks.frameEnded((int) frame);
    frame = now;
    byte[] screen = Screens.of(machine.memory::peek);
    mapper.frame(screen, inputs.frame());
    PlayerPosition.Kept where = kept;
    CellsFollowed by = follows;
    // while the record of the player is not to be found there is no place
    IntUnaryOperator memory = where == null ? null : by.in(address -> machine.memory.peek(address));
    if (memory != null) {
      int[] box = where.boxIn(memory);
      int[] cells = roomHeldIn;
      // as the map numbers its rooms: the first cell the low byte
      long room = cells.length == 0 ? -1 : 0;
      for (int cell = 0; cell < cells.length; cell++)
        room |= (long) (memory.applyAsInt(cells[cell]) & 0xff) << 8 * cell;
      synchronized (told) {
        if (!stopped && where == kept && by == follows && cells == roomHeldIn) // not where the cells just left say
          Sighting.at(now, box[0] * 8, box[2], box[1] * 8, box[3], room);
      }
    }
    Twin again = twin;
    if (again != null && again.caughtUp()) {
      caughtUp = again.rooms;
      if (again.caughtUpAt < 0) again.caughtUpAt = recorder.frames();
    }
    mapAgainIfReady();
    // as soon as there are frames enough, whatever the map is at
    if (keys.byTrial()) keys.again();
  }

  /** The next leap is due now, not when its turn comes: there is an answer to show. */
  private void leapNow() {
    synchronized (turn) {
      due = true;
      turn.notifyAll();
    }
  }

  private void waitForTheTurn() throws InterruptedException {
    synchronized (turn) {
      if (!due) turn.wait(LEAPS_EVERY_MILLIS);
      due = false;
    }
  }

  private void leapAgainAndAgain() {
    while (!Thread.currentThread().isInterrupted())
      try {
        waitForTheTurn();
        if (keys.byTrial()) leapByTrial();
        else leapByTheScreen();
        if (asksTheKeys(settled, copied, keys)) keys.again();
        colours.again(recorder, twins::game, keyWritten(keys));
      } catch (InterruptedException stopped) {
        return;
      } catch (Exception | LinkageError failed) {
        leapsTold = "the map by leaps could not be made: " + failed;
      }
  }

  /** How long the screen is let be before it is asked again: once there is a map, while the search goes on, most of the time is the search's. */
  static long rest(boolean shown, boolean searching, long took) {
    return shown && searching ? Math.max(LEAPS_EVERY_MILLIS, Math.min(3 * took, RESTS_AT_MOST_MILLIS)) : LEAPS_EVERY_MILLIS;
  }

  /**
   * What to show for now: not what is not settled in the place of what was, until the search has ended without a player and
   * nothing else is to come.
   */
  static PlayerAndRoom keepingTheSettled(PlayerAndRoom before, PlayerAndRoom now, boolean finished) {
    return !finished && before != null && before.settled() && (now == null || !now.settled()) ? before : now;
  }

  /** How many times the screen was asked who the player is. */
  int timesTheScreenWasAsked() {
    return screenAsked;
  }

  private void watchTheScreenAgainAndAgain() {
    long took = 0;
    while (!Thread.currentThread().isInterrupted())
      try {
        Thread.sleep(rest(leaps != null, keys.searching(), took));
        long from = System.nanoTime();
        leapByTheScreen();
        took = (System.nanoTime() - from) / 1_000_000;
      } catch (InterruptedException stopped) {
        return;
      } catch (Exception | LinkageError failed) {
        leapsTold = "the map by leaps could not be made: " + failed;
      }
  }

  /**
   * Whether the keys are to be followed: while the screen does not settle who the player is, again each time twice as
   * much was played; settled, only while a cell of the player has a copy -of the two, they tell the player's- and they
   * have not answered yet: when they said nothing -Draconus- the recording is not replayed again until a new game.
   * The X alone counts as having answered: settled, they are not asked again for the Y.
   * Nor when they said nothing before the screen settled it: that answer counts, and nothing is tried after.
   * By trial they are followed always, as their answer is taken over the screen's.
   */
  static boolean asksTheKeys(boolean settled, boolean copied, KeysFollowed keys) {
    return keys.byTrial() || !settled || (copied && keys.player() == null && !keys.saidNothing());
  }

  /**
   * The map by the player's leaps, made again from the whole timeline played so far: where the player
   * is kept, deduced from it, and the map those two give. Where watching the screen does not settle who the
   * player is, the keys are followed besides, and what they say counts from when it is known; settled, they
   * are followed too while a cell of the player has a copy, to tell the two apart. One thing is held from the
   * leaps before, so the map depends on when this ran besides on what was played: a cell of the player is not
   * given up for its copy unless the keys say that copy ({@link HeldAnswer}). Until the keys answer -minutes, as
   * long as was played- a game whose screen first takes the copy -Three Weeks in Paradise's 6CBF- keeps it, and
   * the sight leaps with it. By trial all of that is only for now: the answer of the search takes its place.
   */
  void leapAgain() {
    if (!leapByTrial()) leapByTheScreen();
  }

  /** The map by the cells found by trial, when there are both and the screen can be read by them; whether it was made. */
  boolean leapByTrial() {
    synchronized (trying) {
      KeysFollowed.Player byKeys = keys.player();
      Timeline timeline = !keys.byTrial() || byKeys == null || byKeys.y().isEmpty() ? null : clocks.build();
      CellsFollowed cells = timeline == null || timeline.ticks() < 2 ? null : CellsFollowed.of(timeline, byKeys, keys.records());
      PlayerAndRoom byTrial = cells == null ? null : byTrial(cells, byKeys);
      if (byTrial == null || leftToTheScreen(keys, shownByTheScreen)) {
        readByTrial = false;
        return false;
      }
      made(cells, byTrial, () -> BY_TRIAL + ", " + keys.sureness(), true, certainty(byKeys));
      return true;
    }
  }

  /** Whether the screen's player stays though there is one found by trial: it is settled, and the Y of the other is only the last resort. */
  static boolean leftToTheScreen(KeysFollowed keys, PlayerAndRoom byTheScreen) {
    return keys.lastResort() && byTheScreen != null && byTheScreen.settled();
  }

  /** The map by the player the screen tells, or the old way the keys; not once the one found by trial is read, unless its Y is only the last resort and the screen's gets settled. */
  synchronized void leapByTheScreen() {
    if (readByTrial && !keys.lastResort()) return;
    Timeline timeline = clocks.build();
    if (timeline == null || timeline.ticks() < 2) return;
    // by trial the screen is asked by itself: an X found without its Y is no reason to give up the two cells there are -Saboteur's-
    KeysFollowed.Player byKeys = keys.byTrial() ? null : keys.player();
    // by trial, with nothing more played it says the same: paused, or the recording over, the search is not held up for it
    boolean same = keys.byTrial() && screenSaid != null && screenSaidOf == timeline.ticks();
    if (!same) screenAsked++;
    PlayerAndRoom byTheScreen = same ? screenSaid : byKeys == null ? PlayerAndRoom.byTheScreen(timeline, Deduced.QUIET)
        : PlayerAndRoom.byTheScreen(timeline, Deduced.QUIET, byKeys.x(), byKeys.y().orElse(-1));
    screenSaid = byTheScreen;
    screenSaidOf = timeline.ticks();
    PlayerAndRoom found = withTheKeys(byTheScreen, byKeys, (x, y) -> PlayerAndRoom.told(timeline, Deduced.QUIET, x, y));
    settled = byTheScreen.settled();
    copied = byTheScreen.hasACopy();
    PlayerAndRoom now = held.choose(found, byKeys), heldChosen = keys.byTrial() ? keepingTheSettled(shownByTheScreen, now, keys.finished()) : now;
    shownByTheScreen = heldChosen;
    if (readByTrial && !leftToTheScreen(keys, heldChosen)) return;
    PlayerAndRoom chosen = colours.preferred(twins.takesTheColours(), heldChosen, (x, y) -> {
      PlayerAndRoom given = PlayerAndRoom.told(timeline, Deduced.QUIET, x, y);
      return given.kept() == null ? null : given;
    });
    if (chosen == null) {
      leapsTold = "the player is not found yet in the " + timeline.ticks() + " ticks played";
      return;
    }
    made(CellsFollowed.asTheyAre(timeline), chosen, () -> chosen != heldChosen ? "the colours"
        : chosen == byTheScreen || keys.byTrial() ? byTheScreen(keys, chosen.kept().xCell(), keys.finished(), unreadable.isEmpty()) : chosen == found ? "the keys" : foundBy, false, certainty(chosen));
    held.made(chosen);
  }

  /** The map of an answer takes the place of the one there was; but the screen's, that takes long to tell, not that of one found by trial meanwhile. */
  private void made(CellsFollowed cells, PlayerAndRoom chosen, Supplier<String> by, boolean byTrial, Certainty certainty) {
    LeapMap map = new LeapMap(cells.timeline(), chosen.kept(), chosen.room());
    while (map.advance()) {
    }
    synchronized (told) {
      if (!byTrial && readByTrial && !leftToTheScreen(keys, shownByTheScreen)) return;
      readByTrial = byTrial;
      foundBy = by.get();
      boolean same = kept != null && isTheSamePlace(follows, kept, cells, chosen.kept());
      follows = cells;
      kept = chosen.kept();
      roomHeldIn = chosen.room().clone();
      roomCells = Arrays.stream(chosen.room()).mapToObj(cells::name).toList().toString();
      leaps = map;
      // a map made while this was stopped is not told: what is seen was forgotten, and stays so
      if (stopped) return;
      // a record that goes to another row is the same cells, and so is a cell that turns out to be of one: what was seen by them stays
      if (same) Sighting.renamed(cells.told(kept.xCell()), cells.told(kept.yCell()));
      Sighting.cells(cells.told(kept.xCell()), cells.told(kept.yCell()), Arrays.stream(roomHeldIn).map(cells::told).toArray());
      Sighting.known(certainty, certainty == Certainty.SURE || byTrial && unreadable.isEmpty() && keys.isSteady());
      Sighting.mapped(map);
    }
  }

  /** Whether the player's cells there were and those there are now are in the same place of the memory, though told in another way. */
  private boolean isTheSamePlace(CellsFollowed before, PlayerPosition.Kept was, CellsFollowed now, PlayerPosition.Kept is) {
    IntUnaryOperator memory = address -> machine.memory.peek(address);
    int x = before.address(was.xCell(), memory), y = before.address(was.yCell(), memory);
    return x >= 0 && x == now.address(is.xCell(), memory) && y == now.address(is.yCell(), memory);
  }

  /** Of the player found by trial: not sure when the place may be read wrong, nor when the search has just said another. */
  private Certainty certainty(KeysFollowed.Player byKeys) {
    return unreadable.isEmpty() && byKeys.equals(keys.player()) ? keys.certainty() : Certainty.TO_CHECK;
  }

  /** Of the screen's: by trial, what there is until the search ends, and then in doubt; the old way, as the screen settles it. */
  private Certainty certainty(PlayerAndRoom byTheScreen) {
    return keys.byTrial() ? keys.finished() ? Certainty.TO_CHECK : Certainty.SEARCHING : byTheScreen.settled() ? Certainty.SURE : Certainty.TO_CHECK;
  }

  /**
   * What the screen says, or where it does not settle who the player is, the better of that and the map made from the
   * two cells the keys say. The X alone makes no map: it counts only in what the screen is asked with.
   */
  static PlayerAndRoom withTheKeys(PlayerAndRoom byTheScreen, KeysFollowed.Player byKeys, BiFunction<Integer, Integer, PlayerAndRoom> told) {
    return byKeys == null || byKeys.y().isEmpty() || byTheScreen.settled() ? byTheScreen
        : byTheScreen.against(told.apply(byKeys.x(), byKeys.y().getAsInt()));
  }

  /**
   * How the screen's player is told: by trial it is what there is for now; or in doubt when the search ended without one, or with
   * cells that cannot be read. An X found without its Y does not put it in doubt: it is told beside.
   *
   * @param x        the X the screen tells
   * @param finished whether nothing more is to be searched
   * @param readable whether the cells said, if any, are not known to be impossible to read
   */
  static String byTheScreen(KeysFollowed keys, int x, boolean finished, boolean readable) {
    KeysFollowed.Player byKeys = keys.player();
    if (!keys.byTrial()) return "the screen";
    if (byKeys == null) return finished ? "the screen, doubtful: " + BY_TRIAL + " found no player" : FOR_NOW;
    if (byKeys.y().isEmpty())
      return byKeys.x() == x ? BY_TRIAL + " the X, " + keys.sureness() + "; the screen the Y" : String.format("the screen; %s found an X alone, %s", BY_TRIAL, keys.records().name(byKeys.x()));
    if (readable && keys.lastResort()) return String.format("the screen; %s found %s and, as a last resort, %s", BY_TRIAL, keys.records().name(byKeys.x()), keys.records().name(byKeys.y().getAsInt()));
    return readable ? FOR_NOW : "the screen, doubtful: the cells of " + BY_TRIAL + " cannot be read";
  }

  /** Whether the player is still being looked for by trial and there is none to show meanwhile. */
  boolean looking() {
    return kept == null && keys.byTrial() && !keys.finished();
  }

  /** The map's cells found by trial, taken over the screen's; null when it did not find both, or the screen cannot be read by them. */
  private PlayerAndRoom byTrial(CellsFollowed cells, KeysFollowed.Player byKeys) {
    Timeline timeline = cells.timeline();
    IntFunction<String> name = keys.records()::name;
    if (keys.inAMapOfItsOwn()) {
      PlaceInAMap place = keys.place();
      unreadable = place != null ? "" : String.format("%s is a place in a map of the game's own, and where the player was seen does not agree with it: the map is the screen's", name.apply(byKeys.x()));
      return place == null ? null : PlayerAndRoom.told(timeline, Deduced.QUIET, place);
    }
    PlayerAndRoom told = PlayerAndRoom.told(timeline, Deduced.QUIET, cells.cell(byKeys.x()), cells.cell(byKeys.y().getAsInt()), keys.across(), keys.down());
    unreadable = told.kept() != null ? misread(told.kept(), keys.steps(), cells::name)
        : String.format("%s and %s cannot be read as a place on the screen, the map is the screen's", name.apply(byKeys.x()), name.apply(byKeys.y().getAsInt()));
    return told.kept() == null ? null : told;
  }

  /** Whether the place is read at another scale than the player was seen to move at: a cell of squares taken for one of pixels. */
  static String misread(PlayerPosition.Kept kept, double[] steps) {
    return misread(kept, steps, cell -> String.format("%04X", cell));
  }

  private static String misread(PlayerPosition.Kept kept, double[] steps, IntFunction<String> name) {
    for (int way = 0; way < 2; way++) {
      int cell = way == 0 ? kept.xCell() : kept.yCell(), at = way * 2, pixels = way == 0 ? 8 : 1;
      int[] places = new int[3];
      for (int k = 0; k < places.length; k++) {
        int held = 8 + 8 * k;
        places[k] = kept.boxIn(address -> address == cell ? held : 0)[at] * pixels;
      }
      double read = Math.abs(places[1] - places[0]) / 8.0, moved = Math.abs(steps[way]);
      // a cell that is part of an address goes by no even step: nothing to compare
      if (moved != 0 && read != 0 && places[1] - places[0] == places[2] - places[1] && (moved >= 2 * read || read >= 2 * moved))
        return String.format("%s is right but the map reads it at %s pixels a step and it moves %s: the map may be drawn wrong", name.apply(cell), read, moved);
    }
    return "";
  }

  /** What the search by trial does or said, and what became of it; empty the old way. */
  private String search() {
    return !keys.byTrial() ? "" : unreadable.isEmpty() ? keys.told() : unreadable + "; " + keys.told();
  }

  /** Held while the map is told to what is seen, or what is seen is forgotten: the two never cross. */
  private final Object told = new Object();
  private volatile boolean stopped;

  /** The cells the keys write, as followed so far: what breaks a tie by colour between a cell and its copy. */
  static Set<Integer> keyWritten(KeysFollowed keys) {
    KeysFollowed.Player byKeys = keys.player();
    return byKeys == null ? Set.of() : byKeys.cells();
  }

  /** What the colours say of the player's cells, beside the map's; empty while they said nothing. */
  String byColour() {
    PlayerPosition.Kept where = kept;
    return where == null ? colours.told(-1, -1) : colours.told(where.xCell(), where.yCell());
  }

  /** Who the player is by the keys, followed through all that was played, here and now. */
  void followTheKeys() {
    keys.follow();
  }

  /** The game's timeline as played so far. */
  Timeline played() {
    return clocks.build();
  }

  /** The map by the player's leaps, following the game; null while there is none. */
  LeapMap leaps() {
    return leaps;
  }

  /** What the map by leaps says of itself: where the player is kept, how many rooms and blocks; empty until it was tried. */
  String leapsTold() {
    LeapMap map = leaps;
    PlayerPosition.Kept where = kept;
    String byColour = byColour();
    return (map == null || where == null ? leapsTold : String.format("player at %s and %s by %s; %s", follows.name(where.xCell()), follows.name(where.yCell()), foundBy, map.told()))
        + (byColour.isEmpty() ? "" : "; " + byColour);
  }

  /** A cell of the player as the panel tells it: its address, or the table its record goes about and how far in the record it is. */
  private String told(int cell) {
    String name = follows.name(cell);
    return name.contains("+") ? "record at " + name.replace("+", ", +") : name;
  }

  /** What the map found, for a panel to show: nothing is claimed that is not known yet. */
  MapFound found() {
    LeapMap map = leaps;
    PlayerPosition.Kept where = kept;
    Rooms shown = shown();
    Twin again = twin;
    return new MapFound(where == null ? "" : told(where.xCell()), where == null ? "" : told(where.yCell()),
        where != null ? foundBy : looking() ? LOOKING : "", roomCells, shown.rooms().size(), map == null ? 0 : map.rooms(), map == null ? 0 : map.exits(),
        shown.lastWayOut(), map == null ? new int[0] : map.playArea(), playerKnown(),
        again == null || again.caughtUp() ? "" : again.frame() + " of " + (again.frame() + again.behind()), deduction(), byColour(), search());
  }

  /** The cells the map by leaps takes the room from, in hexadecimal; none when it tells rooms by their looks. */
  String roomCells() {
    return roomCells;
  }

  /** What is being done to know the player better, or why it could not be; empty when there is nothing to ask. */
  String asking() {
    return keys.byTrial() ? BY_TRIAL + ": " + search() : asksTheKeys(settled, copied, keys) ? keys.told() : "";
  }

  private void mapAgainIfReady() {
    if (!recorder.started() || !playerVariable.trusted()) return;
    Twin again = twin;
    if (again != null && (again.caughtUpAt < 0 || recorder.frames() - again.caughtUpAt < again.caughtUpAt - again.startedAt
        || again.taught.equals(playerVariable.taught()) && again.identity.equals(roomVariable.survivors()))) return;
    if (again != null) again.stop();
    twin = again = new Twin(recorder, roomVariable, playerVariable, twins.listener());
    twins.started(again);
    deduceAgain();
  }

  /** The trace of what was recorded so far, deduced on a thread of its own and of low priority, one at a time. */
  private void deduceAgain() {
    if (deducing) return;
    deducing = true;
    com.fpetrola.z80.ide.rzx.RzxFile soFar = recorder.recordedSoFar();
    Thread deduction = new Thread(() -> {
      try {
        deduced = Deduced.of(soFar);
        deductionFailed = null;
      } catch (Exception | LinkageError failed) {
        deductionFailed = String.valueOf(failed);
      } finally {
        deducing = false;
      }
    }, "map-deduction");
    deduction.setDaemon(true);
    deduction.setPriority(Thread.MIN_PRIORITY);
    deduction.start();
  }

  /** What the trace says of the room, held against the map: empty until something has been deduced. */
  String deduction() {
    Deduced said = deduced;
    if (deductionFailed != null) return "the trace could not be deduced: " + deductionFailed;
    if (said == null) return deducing ? "deducing from the trace" : "";
    List<Integer> selectors = said.selectors();
    if (selectors.isEmpty()) return "the trace names no room cell";
    return "room cell by the trace: " + selectors.stream().map(cell -> String.format("%04X", cell)).toList()
        + (said.agreesWith(roomVariable) ? ", as the map found" : ", not the one the map found");
  }

  /** The twin mapping the game again from the start, or null until the player is believed. */
  Twin twin() {
    return twin;
  }

  /** Whether what is drawn is a twin's map rather than the one made as the game went. */
  boolean showsATwin() {
    return caughtUp != null;
  }

  boolean playerKnown() {
    return playerVariable.known();
  }

  /** The rooms to draw: the latest map made again from the start that has caught up with the game, or the one made as the game went until there is one. */
  Rooms shown() {
    Rooms made = caughtUp;
    return made != null ? made : rooms;
  }

  /** The game as recorded since this began, as a file a session elsewhere plays: what the map was made from, to be looked at again. */
  void save(Path out) throws IOException {
    recorder.writeTo(out);
  }

  void stop() {
    watching.off();
    leaping.interrupt();
    watchingTheScreen.interrupt();
    synchronized (told) {
      stopped = true;
      Sighting.lost();
    }
    keys.stop();
    colours.stop();
    inputs.off();
    recorder.stop();
    Twin again = twin;
    twin = null;
    if (again != null) again.stop();
  }
}
