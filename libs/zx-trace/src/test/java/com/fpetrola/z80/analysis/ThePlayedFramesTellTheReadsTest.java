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

import com.fpetrola.z80.method.Trace.Played;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Each frame played says whether the game read the keys in the one before: the keyboard always, the Kempston unless the bus answered. */
class ThePlayedFramesTellTheReadsTest {
  private static List<Boolean> reads(KeyTrace.Frames frames) {
    return frames.played().stream().map(Played::read).toList();
  }

  @Test
  void aGameThatReadsEveryThirdFrameIsReadOnlyInThose() {
    KeyTrace.Frames frames = new KeyTrace.Frames();
    for (int frame = 0; frame < 7; frame++) {
      frames.begin(new int[0]);
      if (frame % 3 == 0)
        frames.in(0xFDFE, 0xFF); // A half row, no key held: a read all the same
    }
    assertEquals(List.of(true, true, false, false, true, false, false), reads(frames), "the first frame has none before to say otherwise");
  }

  @Test
  void aReadOfAnotherPortIsNoRead() {
    KeyTrace.Frames frames = new KeyTrace.Frames();
    frames.begin(new int[0]);
    frames.in(0xFFFD, 0x00); // the AY
    frames.begin(new int[0]);
    assertEquals(List.of(true, false), reads(frames));
  }

  @Test
  void theKempstonReadsUnlessTheBusAnswers() {
    KeyTrace.Frames frames = new KeyTrace.Frames();
    frames.begin(new int[0]);
    frames.in(0x001F, 0xFF);
    frames.begin(new int[0]);
    frames.in(0x001F, 0x01);
    frames.begin(new int[0]);
    assertEquals(List.of(true, false, true), reads(frames));
    assertEquals(1L << com.fpetrola.z80.method.Keys.KEMPSTON, frames.played().get(2).keys());
  }

  @Test
  void aGameThatReadsEveryFrameIsReadInAllOfThem() {
    KeyTrace.Frames frames = new KeyTrace.Frames();
    for (int frame = 0; frame < 5; frame++) {
      frames.begin(new int[0]);
      frames.in(0xFEFE, 0xFF);
    }
    assertEquals(List.of(true, true, true, true, true), reads(frames));
  }

  @Test
  void theKeyboardAndAnUnansweredKempstonInOneFrameAreARead() {
    KeyTrace.Frames frames = new KeyTrace.Frames();
    frames.begin(new int[0]);
    frames.in(0x001F, 0xFF);
    frames.in(0xFDFE, 0xFE); // A held
    frames.in(0x001F, 0xFF);
    frames.begin(new int[0]);
    assertEquals(true, frames.played().get(1).read());
    assertEquals(com.fpetrola.z80.method.Keys.seen(0xFDFE, 0xFE), frames.played().get(1).keys());
  }
}
