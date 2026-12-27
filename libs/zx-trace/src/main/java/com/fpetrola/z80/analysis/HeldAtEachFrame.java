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

import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.oozx.rzx.RecordingStart;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.IntStream;

/** What cells hold as each frame of a recording begins, which is when whoever looks at the game from outside reads them, and not when the game does. */
public final class HeldAtEachFrame {
  /** those of the start of a recording are not looked at. */
  private static final int FROM = 500;

  /** How two cells went: the frames looked at, those they held something else in, and how many times each changed from one frame to the next. */
  public record Apart(int frames, int differed, int changes, int changesOfTheOther) {
  }

  private HeldAtEachFrame() {
  }

  /** @param pairs two cells each; what is told is of each, in the same order */
  public static List<Apart> of(RzxFile recording, int frames, List<int[]> pairs, BooleanSupplier goOn) {
    RewindableReplay replay = new RewindableReplay(recording, RecordingStart.of(recording), frames, goOn);
    int[][] held = new int[pairs.size()][2], changes = new int[pairs.size()][2];
    int[] differed = new int[pairs.size()];
    int looked = 0;
    for (int f = 1; f <= Math.min(frames, replay.frames() - 1) && replay.playTo(f); f++) {
      if (f < FROM) continue;
      for (int i = 0; i < held.length; i++) {
        for (int side = 0; side < 2; side++) {
          int now = replay.read(pairs.get(i)[side]) & 0xff;
          changes[i][side] += looked > 0 && now != held[i][side] ? 1 : 0;
          held[i][side] = now;
        }
        differed[i] += held[i][0] != held[i][1] ? 1 : 0;
      }
      looked++;
    }
    int all = looked;
    return IntStream.range(0, held.length).mapToObj(i -> new Apart(all, differed[i], changes[i][0], changes[i][1])).toList();
  }
}
