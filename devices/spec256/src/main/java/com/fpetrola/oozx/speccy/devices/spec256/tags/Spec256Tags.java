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
package com.fpetrola.oozx.speccy.devices.spec256.tags;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Where zones of memory are on the screen, frame by frame, as Spec256 carries them, given as the boxes by tag of
 * {@code libs/zx-map-techniques}: the zones go eight to a run (see {@link TaggedRun}), each run on a recording of its
 * own and in a folder of its own, and the runs - independent - on as many threads as said. Each run is a whole machine
 * and nine processors; two at a time fit in a JVM of 512 MB.
 * <p>
 * How it is meant to be asked: first the RAM in zones of 1 KB ({@code new Zone(0x4000, 0x10000).slices(1024)}, six
 * runs), then {@link #narrowed} only inside the zone that was chosen, and over a short stretch. Closed, its threads go.
 */
public final class Spec256Tags implements AutoCloseable {
  private final Supplier<Recording> recordings;
  private final Path work;
  private final ExecutorService pool;
  /** Held while a run makes its machine and lays its colours: see {@link TaggedRun#on}. */
  private final Object settingUp = new Object();

  /**
   * @param recordings a new recording, at its first frame, each time it is asked
   * @param work       where each run makes the folder it leaves its colours in while it plays
   * @param threads    how many runs at a time
   */
  public Spec256Tags(Supplier<Recording> recordings, Path work, int threads) {
    if (threads < 1) throw new IllegalArgumentException("runs need a thread at least");
    this.recordings = recordings;
    this.work = work;
    this.pool = Executors.newFixedThreadPool(threads);
  }

  /** The boxes of these zones, and of each complemented, in the frames of the stretch. */
  public Tagged boxesOf(List<Zone> zones, Stretch stretch) {
    try {
      Files.createDirectories(work);
      List<Future<Tagged>> running = new ArrayList<>();
      for (int at = 0; at < zones.size(); at += TaggedRun.MOST) {
        TaggedRun run = new TaggedRun(zones.subList(at, Math.min(zones.size(), at + TaggedRun.MOST)), stretch);
        Path folder = Files.createTempDirectory(work, "run-");
        running.add(pool.submit(() -> run.on(recordings, folder, settingUp)));
      }
      Tagged all = new Tagged();
      for (Future<Tagged> run : running) all.take(run.get());
      return all;
    } catch (IOException cannot) {
      throw new UncheckedIOException(cannot);
    } catch (InterruptedException stopped) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("stopped while the tags ran", stopped);
    } catch (ExecutionException failed) {
      throw failed.getCause() instanceof RuntimeException thrown ? thrown : new IllegalStateException(failed.getCause());
    }
  }

  /**
   * A zone cut in eight, and again inside the part chosen, down to a byte or until nothing is chosen: one run a step,
   * 1 KB to a byte in four. What to choose - the part whose box moves as the keys say, say - is the asker's.
   *
   * @return the last zone chosen, or the one given when none of its parts was
   */
  public Zone narrowed(Zone zone, Stretch stretch, Function<Tagged, Optional<Zone>> choice) {
    Zone chosen = zone;
    while (chosen.length() > 1) {
      Optional<Zone> part = choice.apply(boxesOf(chosen.parts(TaggedRun.MOST), stretch));
      if (part.isEmpty()) break;
      chosen = part.get();
    }
    return chosen;
  }

  @Override
  public void close() {
    pool.shutdownNow();
  }
}
