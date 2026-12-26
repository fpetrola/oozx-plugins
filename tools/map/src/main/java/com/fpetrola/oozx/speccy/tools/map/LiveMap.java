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

import com.fpetrola.oozx.games.TheGame;
import java.util.Optional;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.rzx.RzxRecorder;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.colour.ColouredBoxes;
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
  private final Thread leaping;
  /** How long the map by leaps waits before it is made again: it is made from the whole timeline each time; only a cell of the player not given up for its copy is held from the leaps before ({@link HeldAnswer}). */
  private static final int LEAPS_EVERY_MILLIS = 500;
  private volatile LeapMap leaps;
  private volatile PlayerPosition.Kept kept;
  /** The answer the map by leaps is made from, leap after leap. */
  private final HeldAnswer held = new HeldAnswer();
  private volatile String leapsTold = "";
  /** Who the player is by another way: see {@link #asksTheKeys}. */
  private final KeysFollowed keys;
  /** The player's cells by colour: told beside the map's, and taken instead only when the twins say so (see {@link ByColour}). */
  private final ByColour colours;
  private volatile boolean settled, copied;
  private volatile String foundBy = "", roomCells = "[]";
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
    keys = new KeysFollowed(recorder);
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
    if (where != null) {
      int[] box = where.boxIn(address -> machine.memory.peek(address));
      int[] cells = roomHeldIn;
      // as the map numbers its rooms: the first cell the low byte
      long room = cells.length == 0 ? -1 : 0;
      for (int cell = 0; cell < cells.length; cell++)
        room |= (long) (machine.memory.peek(cells[cell]) & 0xff) << 8 * cell;
      synchronized (told) {
        if (!stopped)
          Sighting.at(now, box[0] * 8, box[2], box[1] * 8, box[3], room);
      }
    }
    Twin again = twin;
    if (again != null && again.caughtUp()) {
      caughtUp = again.rooms;
      if (again.caughtUpAt < 0) again.caughtUpAt = recorder.frames();
    }
    mapAgainIfReady();
  }

  private void leapAgainAndAgain() {
    while (!Thread.currentThread().isInterrupted())
      try {
        Thread.sleep(LEAPS_EVERY_MILLIS);
        leapAgain();
        if (asksTheKeys(settled, copied, keys)) keys.again();
        colours.again(recorder, twins::game, keyWritten(keys));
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
   */
  static boolean asksTheKeys(boolean settled, boolean copied, KeysFollowed keys) {
    return !settled || (copied && keys.player() == null && !keys.saidNothing());
  }

  /**
   * The map by the player's leaps, made again from the whole timeline played so far: where the player
   * is kept, deduced from it, and the map those two give. Where watching the screen does not settle who the
   * player is, the keys are followed besides, and what they say counts from when it is known; settled, they
   * are followed too while a cell of the player has a copy, to tell the two apart. One thing is held from the
   * leaps before, so the map depends on when this ran besides on what was played: a cell of the player is not
   * given up for its copy unless the keys say that copy ({@link HeldAnswer}). Until the keys answer -minutes, as
   * long as was played- a game whose screen first takes the copy -Three Weeks in Paradise's 6CBF- keeps it, and
   * the sight leaps with it.
   */
  synchronized void leapAgain() {
    Timeline timeline = clocks.build();
    if (timeline == null || timeline.ticks() < 2) return;
    KeysFollowed.Player byKeys = keys.player();
    PlayerAndRoom byTheScreen = byKeys == null ? PlayerAndRoom.byTheScreen(timeline, Deduced.QUIET)
        : PlayerAndRoom.byTheScreen(timeline, Deduced.QUIET, byKeys.x(), byKeys.y().orElse(-1));
    PlayerAndRoom found = withTheKeys(byTheScreen, byKeys, (x, y) -> PlayerAndRoom.told(timeline, Deduced.QUIET, x, y));
    settled = byTheScreen.settled();
    copied = byTheScreen.hasACopy();
    PlayerAndRoom heldChosen = held.choose(found, byKeys);
    PlayerAndRoom chosen = colours.preferred(twins.takesTheColours(), heldChosen, (x, y) -> {
      PlayerAndRoom given = PlayerAndRoom.told(timeline, Deduced.QUIET, x, y);
      return given.kept() == null ? null : given;
    });
    if (chosen == null) {
      leapsTold = "the player is not found yet in the " + timeline.ticks() + " ticks played";
      return;
    }
    LeapMap map = new LeapMap(timeline, chosen.kept(), chosen.room());
    while (map.advance()) {
    }
    foundBy = chosen != heldChosen ? "the colours" : chosen == byTheScreen ? "the screen" : chosen == found ? "the keys" : foundBy;
    held.made(chosen);
    found = chosen;
    kept = found.kept();
    roomHeldIn = found.room().clone();
    roomCells = Arrays.stream(found.room()).mapToObj(cell -> String.format("%04X", cell)).toList().toString();
    leaps = map;
    // a map made while this was stopped is not told: what is seen was forgotten, and stays so
    synchronized (told) {
      if (!stopped)
        Sighting.mapped(map);
    }
  }

  /**
   * What the screen says, or where it does not settle who the player is, the better of that and the map made from the
   * two cells the keys say. The X alone makes no map: it counts only in what the screen is asked with.
   */
  static PlayerAndRoom withTheKeys(PlayerAndRoom byTheScreen, KeysFollowed.Player byKeys, BiFunction<Integer, Integer, PlayerAndRoom> told) {
    return byKeys == null || byKeys.y().isEmpty() || byTheScreen.settled() ? byTheScreen
        : byTheScreen.against(told.apply(byKeys.x(), byKeys.y().getAsInt()));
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
    return (map == null || where == null ? leapsTold : String.format("player at %04X and %04X by %s; %s", where.xCell(), where.yCell(), foundBy, map.told()))
        + (byColour.isEmpty() ? "" : "; " + byColour);
  }

  /** What the map found, for a panel to show: nothing is claimed that is not known yet. */
  MapFound found() {
    LeapMap map = leaps;
    PlayerPosition.Kept where = kept;
    Rooms shown = shown();
    Twin again = twin;
    return new MapFound(where == null ? "" : String.format("%04X", where.xCell()), where == null ? "" : String.format("%04X", where.yCell()),
        where == null ? "" : foundBy, roomCells, shown.rooms().size(), map == null ? 0 : map.rooms(), map == null ? 0 : map.exits(),
        shown.lastWayOut(), map == null ? new int[0] : map.playArea(), playerKnown(),
        again == null || again.caughtUp() ? "" : again.frame() + " of " + (again.frame() + again.behind()), deduction(), byColour());
  }

  /** The cells the map by leaps takes the room from, in hexadecimal; none when it tells rooms by their looks. */
  String roomCells() {
    return roomCells;
  }

  /** What is being done to know the player better, or why it could not be; empty when there is nothing to ask. */
  String asking() {
    return asksTheKeys(settled, copied, keys) ? keys.told() : "";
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
