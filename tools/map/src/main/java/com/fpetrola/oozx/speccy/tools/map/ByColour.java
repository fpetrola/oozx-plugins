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
import com.fpetrola.oozx.rzx.RzxRecorder;
import com.fpetrola.z80.method.colour.BoxesByTag;
import com.fpetrola.z80.method.colour.ColouredBoxes;
import com.fpetrola.z80.method.colour.ControlKeys;
import com.fpetrola.z80.method.colour.HeldKeys;
import com.fpetrola.z80.method.colour.NarrowedBoxes;
import com.fpetrola.z80.method.colour.PlayerCells;
import com.fpetrola.z80.method.colour.ZoneTag;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.IntConsumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * The player's cells by colour: one more source beside the screen and the keys, never instead of them. The boxes of the RAM
 * by colour come from whoever answers {@link ColouredBoxes} among the plugins - Spec256 - for a short stretch of the recording,
 * and are kept for the game ({@link ColourCache}); the memory and the keys of the same frames come from playing the recording
 * once more; {@link PlayerCells} says which cells those are. What it says is told beside what the map holds, agreeing or not:
 * which of the two is right is for measuring to settle (plan "cajas por color", phase 6).
 * <p>
 * It costs tens of seconds: in the background, one at a time, of low priority, and again only once twice as much was played.
 * Stopped, what it was reading is neither kept nor told.
 */
final class ByColour {
  /** The frames read: the last ones played, a short stretch (1000 to 3500 frames; the cost is in playing them all from the start). */
  static final int STRETCH = 1000;
  /** Not asked before this much is played: a game's first frames are its menu. */
  static final int FIRST = 1500;
  /**
   * Zones of 1 KB that hold the player's drawing and an enemy's follow neither (Saboteur 2, Abu Simbel, Jet Set Willy): the zones
   * that follow the keys most are cut in eight and asked again, this many a step - each one a run, some 12 s over the stretch -
   * down to parts of {@link #SMALLEST} bytes (1 KB, 128, 16: two steps), and for no more than {@link #CUTTING} ms: about as
   * long again as the pass of 1 KB.
   */
  private static final int CANDIDATES = 4, SMALLEST = 16;
  private static final long CUTTING = 120_000;
  /** Heap the producer needs free to run: a machine and nine processors, and the memory of the stretch as played. */
  private static final long ROOM = 600L << 20;

  /** The memory as the recording played it, and the keys it read, frame by frame. */
  interface Played extends PlayerCells.Played {
    HeldKeys keys();

    int[] cells();
  }

  /** Plays a recording's frames [from, to) for their memory and keys. */
  interface Replays {
    Played of(File recording, int from, int to);

    /** The same, telling how many frames of the recording were played so far as it goes. */
    default Played of(File recording, int from, int to, IntConsumer played) {
      return of(recording, from, to);
    }
  }

  /** A recording on the disk, where its boxes are kept, and whether it is to go once read. */
  record Recorded(File file, ColourCache kept, boolean temporary) {
  }

  private final Supplier<List<ColouredBoxes>> answerers;
  private final Replays replays;
  private volatile PlayerCells.Answer<ZoneTag> answer;
  private final LongSupplier free;
  /** Why there is no answer yet, always something: whether nobody answers, it waits for frames or memory, searches or failed. */
  private volatile String status = "colours: not asked yet";
  private volatile boolean running, stopped;
  /** How far the search running went, told while it runs. */
  private volatile String progress = "colours: searching\u2026";
  private volatile Thread reading;
  /** How much was played when it was last asked, answered or not: it is not asked again until twice as much was. */
  private volatile int asked;

  ByColour(Supplier<List<ColouredBoxes>> answerers, Replays replays) {
    this(answerers, replays, ByColour::freeHeap);
  }

  /** @param free the heap free now, in bytes */
  ByColour(Supplier<List<ColouredBoxes>> answerers, Replays replays, LongSupplier free) {
    this.answerers = answerers;
    this.replays = replays;
    this.free = free;
  }

  /** With the plugins given, playing the recording on a quiet session. */
  ByColour(Supplier<List<ColouredBoxes>> answerers) {
    this(answerers, new ReplayedRecording());
  }

  /**
   * What the colours say of the player in frames [from, to) of the recording, held as the last answer; nothing when nobody answers
   * or no box follows the keys. Stopped meanwhile, nothing is kept, held or played.
   */
  Optional<PlayerCells.Answer<ZoneTag>> find(File recording, ColourCache kept, int from, int to, Set<Integer> keyWritten) {
    Optional<BoxesByTag<ZoneTag>> boxes = kept.of(from, to);
    List<ColouredBoxes> found = List.of();
    if (boxes.isEmpty()) {
      found = answerers.get();
      if (found.isEmpty()) return Optional.empty();
      searching("reading the boxes by colour");
      BoxesByTag<ZoneTag> asked = found.get(0).of(recording, from, to);
      if (stopped) return Optional.empty();
      kept.keep(from, to, asked, false);
      boxes = Optional.of(asked);
    }
    if (stopped) return Optional.empty();
    searching(String.format("replaying 0/%d frames", to));
    Played played = replays.of(recording, from, to, frames -> searching(String.format("replaying %d/%d frames", frames, to)));
    if (!kept.cutTried(from, to)) {
      if (found.isEmpty()) found = answerers.get();
      if (!found.isEmpty() && !found.get(0).cuts()) searching("the zones cannot be cut by who answers");
      else if (!found.isEmpty()) {
        ColouredBoxes answerer = found.get(0);
        searching("cutting the zones that follow the keys most");
        BoxesByTag<ZoneTag> cut = new NarrowedBoxes(ControlKeys.USUAL, CANDIDATES, SMALLEST, System::currentTimeMillis, CUTTING)
            .of(boxes.get(), played.keys(), from, to, zones -> stopped ? new BoxesByTag<>() : answerer.of(recording, from, to, zones));
        if (stopped) return Optional.empty();
        kept.keep(from, to, cut, true);
        boxes = Optional.of(cut);
      }
    }
    searching("matching the boxes with the keys");
    Optional<PlayerCells.Answer<ZoneTag>> said = new PlayerCells(ControlKeys.USUAL).of(boxes.get(), played.keys(), played, played.cells(), from, to, keyWritten);
    if (stopped) return Optional.empty();
    said.ifPresent(it -> answer = it);
    return said;
  }

  /** Where the search goes, told while it runs. */
  private void searching(String what) {
    progress = "colours: searching\u2026 " + what;
  }

  /** The last answer told beside the map's cells, whether they agree; empty while there is none, or why there could be none. */
  String told(int x, int y) {
    PlayerCells.Answer<ZoneTag> said = answer;
    if (stopped) return "";
    if (said == null) return running ? progress : status;
    boolean agrees = said.x() == x && said.y() == y;
    return String.format("colours: %s: %s", said, agrees ? "agrees with the map" : String.format("differs from the map's %04X and %04X", x, y));
  }

  /** The last answer; null while there is none. */
  PlayerCells.Answer<ZoneTag> answer() {
    return answer;
  }

  /**
   * Asks again over the last frames played, on a thread of its own, if it is worth it yet: someone answers, enough was played and
   * twice as much as the last time, and the heap has room for it.
   *
   * @param game the one on the machine, told when it is asked: what takes long is kept with it even if another comes meanwhile
   * @param keyWritten the cells the keys write, as followed so far; none while they said nothing
   */
  void again(RzxRecorder recorder, Supplier<Optional<TheGame>> game, Set<Integer> keyWritten) {
    int played = recorder.started() ? recorder.frames() : 0;
    if (!worthAsking(played)) return;
    // counted as asked before it is answered: a stretch that failed or said nothing is not asked again until twice as much was played
    asked = played;
    Optional<TheGame> playing = game.get();
    inBackground(() -> written(recorder, playing), Math.max(0, played - STRETCH), played, keyWritten);
  }

  /** Whether it is worth asking with this much played; when it is not, why is what {@link #told} says while there is no answer. */
  boolean worthAsking(int played) {
    if (running || stopped || played < 2 * asked) return false;
    if (answerers.get().isEmpty()) return not("colours: nobody answers");
    if (played < FIRST) return not(String.format("colours: waiting for frames (%d/%d)", played, FIRST));
    long room = free.getAsLong();
    if (room <= ROOM) return not(String.format("colours: not enough memory (free %d MB, needs %d)", room >> 20, ROOM >> 20));
    return true;
  }

  private boolean not(String why) {
    status = why;
    return false;
  }

  /**
   * The map's own pick, or, when told to take the colours and they answered, what their cells give: the map's again if those keep
   * nobody (null).
   */
  <T> T preferred(boolean takeTheColours, T mapsOwn, BiFunction<Integer, Integer, T> byCells) {
    PlayerCells.Answer<ZoneTag> said = answer;
    if (!takeTheColours || said == null) return mapsOwn;
    T given = byCells.apply(said.x(), said.y());
    return given == null ? mapsOwn : given;
  }

  private Recorded written(RzxRecorder recorder, Optional<TheGame> game) {
    try {
      Path file = Files.createTempFile("map-colours-", ".rzx");
      recorder.writeTo(file);
      return new Recorded(file.toFile(), ColourCache.of(game, recorder.recordedSoFar().getSnapshotBlock().getSnapshotData()), true);
    } catch (IOException cannot) {
      throw new UncheckedIOException(cannot);
    }
  }

  /** Reads the recording given on a thread of its own, of low priority; the thread, for whoever waits for it. */
  Thread inBackground(Supplier<Recorded> recorded, int from, int to, Set<Integer> keyWritten) {
    progress = "colours: searching\u2026";
    running = true;
    Thread thread = new Thread(() -> {
      Recorded what = null;
      try {
        what = recorded.get();
        Optional<PlayerCells.Answer<ZoneTag>> found = find(what.file(), what.kept(), from, to, keyWritten);
        if (!stopped && found.isEmpty() && answer == null) status = "colours: failed: no box by colour moves as the keys say";
      } catch (Exception | LinkageError broken) {
        if (!stopped) status = "colours: failed: " + broken;
      } finally {
        running = false;
        if (what != null && what.temporary()) what.file().delete();
      }
    }, "map-colours");
    thread.setDaemon(true);
    thread.setPriority(Thread.MIN_PRIORITY);
    reading = thread;
    thread.start();
    return thread;
  }

  private static long freeHeap() {
    Runtime memory = Runtime.getRuntime();
    return memory.maxMemory() - (memory.totalMemory() - memory.freeMemory());
  }

  /** Stops reading: what is being read is let go, and nothing more is asked. */
  void stop() {
    stopped = true;
    Thread thread = reading;
    if (thread != null) thread.interrupt();
  }
}
