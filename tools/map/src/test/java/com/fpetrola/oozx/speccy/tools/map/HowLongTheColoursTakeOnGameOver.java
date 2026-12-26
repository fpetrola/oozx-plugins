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

import com.fpetrola.oozx.speccy.devices.spec256.tags.Spec256ColouredBoxes;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/** Measures, does not judge: how long the colours take over a stretch of Game Over, part by part. */
@Tag("games")
class HowLongTheColoursTakeOnGameOver {
  private static final File RECORDING = new File(System.getenv("HOME"), ".oozx/downloads/www.rzxarchive.co.uk/g/gameover.zip/game-over1.rzx");

  @TempDir
  Path kept;

  @Test
  void measure() {
    Assumptions.assumeTrue(RECORDING.isFile());
    int to = Integer.getInteger("to", 2500), from = to - ByColour.STRETCH;
    long start = System.nanoTime();
    var boxes = new Spec256ColouredBoxes().of(RECORDING, from, to);
    long afterBoxes = System.nanoTime();
    ByColour.Played played = new ReplayedRecording().of(RECORDING, from, to);
    long afterReplay = System.nanoTime();
    ColourCache cache = TheColoursAreOneMoreSourceTest.keptIn(kept, "game over");
    cache.keep(from, to, boxes, false);
    var said = new ByColour(() -> List.of(new Spec256ColouredBoxes()), (r, f, t) -> played).find(RECORDING, cache, from, to, Set.of());
    long end = System.nanoTime();
    System.out.printf("MEASURE frames %d-%d: boxes %.1f s, replay %.1f s, matching %.1f s, total %.1f s; said %s%n", from, to,
        (afterBoxes - start) / 1e9, (afterReplay - afterBoxes) / 1e9, (end - afterReplay) / 1e9, (end - start) / 1e9, said);
  }
}
