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

import com.fpetrola.z80.method.Keys;
import com.fpetrola.z80.method.Timeline;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** A timeline keeps what changed tick by tick, and whole recordings give the same one every time. */
class RecordedTimelineTest {
  @AfterEach
  void theProcessorItWas() {
    dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", null);
  }

  @Test
  void aSampleWhereNothingChangedIsNoTick() throws IOException {
    int[] memory = new int[0x10000];
    memory[0x8000] = 7;
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    memory[0x8000] = 8;
    memory[0x4000] = 0xFF;
    assertTrue(builder.sample(1L << 25, 3, address -> memory[address]));
    assertFalse(builder.sample(0, 4, address -> memory[address]));
    memory[0x8000] = 9;
    assertTrue(builder.sample(0, 5, address -> memory[address]));
    Timeline timeline = builder.build();

    assertEquals(2, timeline.ticks());
    assertEquals(7, timeline.initial(0x8000));
    assertArrayEquals(new int[]{8, 9}, timeline.trail(0x8000));
    assertArrayEquals(new int[]{0xFF, 0xFF}, timeline.trail(0x4000));
    assertEquals(1L << 25, timeline.keys(0));
    assertEquals(5, timeline.frame(1));
    assertEquals(2, timeline.firstChange(1));

    Timeline read = Timeline.read(new ByteArrayInputStream(bytesOf(timeline)));
    assertEquals("by hand", read.clock());
    assertArrayEquals(bytesOf(timeline), bytesOf(read));
  }

  @Test
  void aReadSaysWhichKeysItSaw() {
    assertEquals(1L << 25, Keys.seen(0xDFFE, 0b11110), "P alone on its half row");
    assertEquals(1L << 25 | 1L << 10, Keys.seen(0xDBFE, 0b11110), "two half rows read at once answer in the same bit");
    assertEquals(1L << 40, Keys.seen(0x001F, 1), "Kempston right");
    assertEquals(0, Keys.seen(0x001F, 0xFF), "no interface on the bus");
    assertEquals(1L << 41, Keys.seen(0x00DF, 2), "the Kempston answers whenever A5 is low: Phantomas reads it at DF");
    assertEquals("KEMPSTON FIRE", Keys.name(44));
  }

  @Test
  void aGamePlayedWithTheJoystickTicksWhereItReadsIt() {
    Timeline.Clocks clocks = new Timeline.Clocks(address -> 0, false, site -> false);
    clocks.heard(() -> 0x8011, 0xEFFE, 0xFF, 0);
    for (int frame = 1; frame < 4; frame++)
      clocks.heard(() -> 0x82EF, 0x001F, 0x01, frame);
    assertEquals(0x82EF, clocks.winner(), "Wanted: Monty Mole reads the Kempston at 82EF in game and the keyboard only in its menu");
  }

  @Test
  void jetSetWillyTicksAtItsMainLoop() throws IOException {
    theSameEveryTime("detodo/spectrum/jsw/jsw-full.rzx");
  }

  @Test
  void dynamiteDanTicksAtItsMainLoop() throws IOException {
    theSameEveryTime("detodo/spectrum/rzx/dynamitedan.rzx");
  }

  @Test
  void dizzyTicksOnceAFrame() throws IOException {
    theSameEveryTime("detodo/spectrum/dizzy_r1-ext2.rzx");
  }

  private static void theSameEveryTime(String path) throws IOException {
    File recording = new File(System.getenv("HOME"), path);
    assumeTrue(recording.isFile(), "needs " + recording);
    dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", "Generated");
    long started = System.currentTimeMillis();
    Timeline timeline = RecordedTimeline.of(recording);
    long took = System.currentTimeMillis() - started;
    int[] lasting = new int[8];
    for (int tick = 1; tick < timeline.ticks(); tick++)
      lasting[Math.min(7, timeline.frame(tick) - timeline.frame(tick - 1))]++;
    System.out.printf("%s: %d ticks by %s, %d changes, %d KB, %d ms; frames a tick (0..6, more): %s%n", recording.getName(),
        timeline.ticks(), timeline.clock(), timeline.changes(), bytesOf(timeline).length >> 10, took, java.util.Arrays.toString(lasting));
    assertArrayEquals(bytesOf(timeline), bytesOf(RecordedTimeline.of(recording)), "the same recording, the same timeline");
  }

  private static byte[] bytesOf(Timeline timeline) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    timeline.write(bytes);
    return bytes.toByteArray();
  }
}
