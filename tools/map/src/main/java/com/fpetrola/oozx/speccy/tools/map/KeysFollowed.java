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
import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.techniques.MovedByKeys;
import com.fpetrola.z80.method.techniques.PlayerByKeys;

import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.concurrent.CancellationException;

/**
 * Who the player is by following the keys through the game's code, from the port they are read at to the address
 * of what is drawn. It is the game as recorded so far, replayed several times on bare processors, so it takes
 * about as long as was played: it is done on a thread of its own, one at a time, and again only once twice as
 * much has been played as the last time.
 */
final class KeysFollowed {
  /**
   * The cells the keys say keep the player: the X always, and the Y when some row is drawn enough with it.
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

  /** The share of the memory in use past which following is given up: what is left is the emulator's. */
  private static final double FULL = 7 / 8.0;
  private final RzxRecorder recorder;
  private volatile Player player;
  private volatile boolean following, stopped, saidNothing;
  private volatile int followed;
  private volatile String failed = "";

  KeysFollowed(RzxRecorder recorder) {
    this.recorder = recorder;
  }

  /** The last answer; null while there is none. */
  Player player() {
    return player;
  }

  /** Follows what has been recorded so far, if it is worth it yet. */
  void again() {
    if (following || stopped || !recorder.started() || recorder.frames() < 2 * followed) return;
    following = true;
    Thread thread = new Thread(() -> {
      try {
        follow();
      } finally {
        following = false;
      }
    }, "map-keys");
    thread.setDaemon(true);
    thread.setPriority(Thread.MIN_PRIORITY);
    thread.start();
  }

  /** The same, here and now, after the one being done if there is any. */
  synchronized void follow() {
    RzxFile recording = recorder.recordedSoFar();
    followed = Math.max(1, recording.getInputRecordingBlock().frames.size());
    try {
      answered(in(new KeyTrace(recording, () -> !stopped && !full())));
      failed = "";
    } catch (CancellationException gaveUp) {
      failed = stopped ? "" : "not enough memory to follow the keys through " + followed + " frames";
    } catch (RuntimeException | LinkageError broken) {
      failed = "the keys could not be followed: " + broken;
    }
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

  private static boolean full() {
    Runtime memory = Runtime.getRuntime();
    return memory.totalMemory() - memory.freeMemory() > FULL * memory.maxMemory();
  }

  /** What is worth saying of it: that it is being done, or why it could not be. */
  String told() {
    return following ? "following the keys" : failed;
  }

  void stop() {
    stopped = true;
  }
}
