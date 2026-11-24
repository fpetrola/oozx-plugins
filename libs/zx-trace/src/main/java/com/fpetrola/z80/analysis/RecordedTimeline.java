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

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.z80.method.Keys;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.registers.Register;
import com.fpetrola.z80.registers.RegisterName;

import java.io.File;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.IntUnaryOperator;

/**
 * A recording as a {@link Timeline}: played once on the machine, whichever processor it has, with
 * memory looked at each time the game comes back to the keyboard read of its main loop. That read is
 * found first, in a replay of its own: of the places in RAM that read the keyboard, the one that does
 * so in the most frames -a menu polls far more often, but only while it shows-. A game that only
 * reads the keyboard from the ROM has no such place, and its tick is the video frame.
 */
public final class RecordedTimeline {
  private RecordedTimeline() {
  }

  public static Timeline of(File recording) {
    int site = clockOf(recording);
    RzxSession session = RzxSession.open(recording).quiet();
    Speccy speccy = session.getSpeccy();
    IntUnaryOperator memory = address -> speccy.memory.peek(address) & 0xff;
    Register pc = speccy.cpu.getOoz80().getState().getRegister(RegisterName.PC);
    Timeline.Builder builder = new Timeline.Builder(
        site < 0 ? "every video frame" : String.format("the keyboard read at %04X, once a frame at most", site), memory);
    long[] keys = {0};
    int[] frame = {0}, tickedAt = {-1};
    session.hearingPortReads((port, value) -> {
      if (Keys.ofTheKeyboard(port) && frame[0] != tickedAt[0] && pc.read() == site
          && builder.sample(keys[0], frame[0], memory)) {
        tickedAt[0] = frame[0];
        keys[0] = 0;
      }
      keys[0] |= Keys.seen(port, value);
    });
    while (session.playFrame()) {
      if (site < 0 && builder.sample(keys[0], frame[0], memory))
        keys[0] = 0;
      frame[0]++;
    }
    session.release();
    return builder.build();
  }

  /** The keyboard read in RAM seen in the most frames, the lowest of them when several tie; -1 when there is none. */
  static int clockOf(File recording) {
    RzxSession session = RzxSession.open(recording).quiet();
    Register pc = session.getSpeccy().cpu.getOoz80().getState().getRegister(RegisterName.PC);
    Map<Integer, int[]> framesOf = new TreeMap<>();
    int[] frame = {0};
    session.hearingPortReads((port, value) -> {
      if (!Keys.ofTheKeyboard(port) || pc.read() < Timeline.FROM)
        return;
      int[] seen = framesOf.computeIfAbsent(pc.read(), site -> new int[]{0, -1});
      if (seen[1] != frame[0]) {
        seen[1] = frame[0];
        seen[0]++;
      }
    });
    while (session.playFrame())
      frame[0]++;
    session.release();
    int best = -1;
    for (Map.Entry<Integer, int[]> site : framesOf.entrySet())
      if (best < 0 || site.getValue()[0] > framesOf.get(best)[0])
        best = site.getKey();
    return best;
  }
}
