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

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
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
  /** Frames of the game between one map by leaps and the next: each is made from all that was recorded, so it costs more as the game goes. */
  private static final int LEAPS_EVERY = 1500;
  /** The map by the player's leaps made from what was recorded when it was last made, and what it says of itself; null until there is one. */
  private volatile LeapMap leaps;
  private volatile com.fpetrola.z80.method.techniques.PlayerPosition.Kept kept;
  /** Where the player was in each frame since the recording the next map is being made from was written: the new map is brought up to now with them. */
  private final java.util.List<int[]> sinceWritten = new java.util.ArrayList<>();
  private volatile String leapsTold = "";
  private volatile boolean leaping;
  private int leapedAt;

  LiveMap(Speccy machine, Twins twins) {
    this.machine = machine;
    this.twins = twins;
    inputs = new InputsSeen(machine);
    roomVariable = new RoomVariable(machine.memory::peek);
    playerVariable = new PlayerVariable(machine.memory::peek);
    recorder = new RzxRecorder(machine);
    mapper = new Mapper(roomVariable, playerVariable, rooms, new Mapper.Listener() {
    });
    watching = machine.cpu.beforeFetch().watch(0x0000, 0xffff, pc -> lookAtTheScreen());
  }

  /** Once a frame, the first time the processor fetches in a new one: the screen as the last left it and the keys the game saw. */
  private void lookAtTheScreen() {
    long now = machine.machine.current.frameCount();
    if (now == frame) return;
    frame = now;
    byte[] screen = Screens.of(machine.memory::peek);
    mapper.frame(screen, inputs.frame());
    follow(screen);
    Twin again = twin;
    if (again != null && again.caughtUp()) {
      caughtUp = again.rooms;
      if (again.caughtUpAt < 0) again.caughtUpAt = recorder.frames();
    }
    mapAgainIfReady();
    leapAgainIfReady();
  }

  /** The map by leaps follows the game frame by frame between one making of it and the next: the room in play is shown as it is, and a side left by adds the room beside at once. */
  private synchronized void follow(byte[] screen) {
    com.fpetrola.z80.method.techniques.PlayerPosition.Kept where = kept;
    LeapMap map = leaps;
    if (where == null || map == null) return;
    int[] box = where.box(machine.memory.peek(where.xCell()) & 0xff, machine.memory.peek(where.yCell()) & 0xff);
    map.followed(box[0], box[2], screen);
    if (leaping) sinceWritten.add(new int[]{box[0], box[2]});
  }

  /**
   * The map by the player's leaps, made again from the whole recording so far, on a thread of its own:
   * the timeline of what was recorded, where the player is kept deduced from it, and the map those two
   * give. It is a function of what was recorded and of nothing else -not of how fast the game is run,
   * nor of when this happens to be asked-, so the same game gives the same map.
   */
  private void leapAgainIfReady() {
    if (leaping || !recorder.started() || recorder.frames() - leapedAt < LEAPS_EVERY) return;
    synchronized (this) {
      leaping = true;
      sinceWritten.clear();
    }
    leapedAt = recorder.frames();
    Path soFar;
    try {
      soFar = java.nio.file.Files.createTempFile("map-so-far", ".rzx");
      recorder.writeTo(soFar);
    } catch (IOException failed) {
      leapsTold = "what was recorded could not be written: " + failed;
      leaping = false;
      return;
    }
    Thread making = new Thread(() -> {
      try {
        com.fpetrola.z80.method.Timeline timeline = com.fpetrola.z80.analysis.RecordedTimeline.of(soFar.toFile());
        com.fpetrola.z80.method.techniques.PlayerPosition.Kept found = com.fpetrola.z80.method.techniques.PlayerPosition.keptOn(
            com.fpetrola.z80.method.Engine.run(new com.fpetrola.z80.method.techniques.CoordinatesScenario(Deduced.QUIET), com.fpetrola.z80.method.Capture.ofTimeline(timeline)).board());
        if (found == null) {
          leapsTold = "the player is not found yet in what was recorded";
          return;
        }
        LeapMap map = new LeapMap(timeline, found);
        while (map.advance()) {
        }
        // what was played while this was being made: the new map is brought up to where the game is now
        synchronized (this) {
          byte[] screen = Screens.of(machine.memory::peek);
          for (int[] at : sinceWritten) map.followed(at[0], at[1], screen);
          kept = found;
          leaps = map;
          leaping = false;
        }
      } catch (Exception | LinkageError failed) {
        leapsTold = "the map by leaps could not be made: " + failed;
      } finally {
        soFar.toFile().delete();
        leaping = false;
      }
    }, "map-by-leaps");
    making.setDaemon(true);
    making.setPriority(Thread.MIN_PRIORITY);
    making.start();
  }

  /** Whether a map by leaps is being made right now. */
  boolean leaping() {
    return leaping;
  }

  /** The map by the player's leaps, following the game; null while there is none. */
  LeapMap leaps() {
    return leaps;
  }

  /** What the map by leaps says of itself: where the player is kept, how many rooms and blocks; empty until it was tried. */
  String leapsTold() {
    LeapMap map = leaps;
    com.fpetrola.z80.method.techniques.PlayerPosition.Kept where = kept;
    return map == null || where == null ? leapsTold : String.format("player at %04X and %04X; %s", where.xCell(), where.yCell(), map.told());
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
    inputs.off();
    recorder.stop();
    Twin again = twin;
    twin = null;
    if (again != null) again.stop();
  }
}
