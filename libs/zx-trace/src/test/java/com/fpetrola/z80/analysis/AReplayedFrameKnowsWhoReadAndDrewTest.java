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

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The tree and the accesses wired into the replay: each read and screen write names its call. */
class AReplayedFrameKnowsWhoReadAndDrewTest {
  @Test
  void aBlockCopyToTheScreenIsHeardByteByByteInItsRoutineAndHandedOverAtTheFrameEnd() {
    Tracer.reset();
    Tracer.initDone();
    TinyZ80 z = new TinyZ80(0xCD, 0x00, 0x90, 0x00, 0x76);
    z.load(0x9000, 0x21, 0x00, 0xA0, 0x11, 0x00, 0x40, 0x01, 0x03, 0x00, 0xED, 0xB0, 0xC9);
    TraceListener listener = new TraceListener(z.state, null, false, () -> z.frame);
    Z80Replay.hearReads(z.state.getMemory(), listener);
    Z80Replay.hearWrites(z.state.getMemory(), listener, false);
    z.listen(listener);
    List<String> reads = new ArrayList<>(), screen = new ArrayList<>();
    int[] endedFrame = {-1};
    listener.onFrameEnd((frame, calls, accesses) -> {
      endedFrame[0] = frame;
      accesses.forEachRead((a, by, written) -> reads.add(String.format("%04X %s", a, by)));
      accesses.forEachScreenWrite((a, by, filler) -> screen.add(String.format("%04X %s", a, by)));
    });
    z.run();
    assertEquals(-1, endedFrame[0]); // the frame has not ended yet
    z.run();
    assertEquals(0, endedFrame[0]);
    assertTrue(reads.containsAll(List.of("A000 #1 $9000", "A001 #1 $9000", "A002 #1 $9000")), reads.toString());
    assertEquals(List.of("4000 #1 $9000", "4001 #1 $9000", "4002 #1 $9000"), screen);
  }

  /** a sprite compiled into code: CALL 9000; HALT, and at 9000 LD HL,4000; LD (HL),AA; RET. */
  private List<String> readsOfACompiledSprite(boolean operandsRead) {
    Tracer.reset();
    Tracer.initDone();
    TinyZ80 z = new TinyZ80(0xCD, 0x00, 0x90, 0x76);
    z.load(0x9000, 0x21, 0x00, 0x40, 0x36, 0xAA, 0xC9);
    TraceListener listener = new TraceListener(z.state, null, false, () -> z.frame);
    listener.operandsRead = operandsRead;
    Z80Replay.hearReads(z.state.getMemory(), listener);
    Z80Replay.hearWrites(z.state.getMemory(), listener, false);
    z.listen(listener);
    List<String> reads = new ArrayList<>();
    listener.onFrameEnd((frame, calls, accesses) -> accesses.forEachRead((a, by, written) -> reads.add(String.format("%04X %s", a, by))));
    z.run();
    z.run();
    return reads;
  }

  @Test
  void theOperandsOfACompiledSpriteAreReadsOnlyWhenAsked() {
    assertFalse(readsOfACompiledSprite(false).contains("9004 #1 $9000"));
    assertTrue(readsOfACompiledSprite(true).contains("9004 #1 $9000"), readsOfACompiledSprite(true).toString());
  }

  /** a sprite moved with the stack: CALL 9000; HALT, and at 9000 LD SP,A000; POP HL; LD SP,4002; PUSH HL; LD SP,FF00; RET-less JP back. */
  private List<String> accessesOfAStackBlit(boolean stackData) {
    Tracer.reset();
    Tracer.initDone();
    TinyZ80 z = new TinyZ80(0xC3, 0x00, 0x90, 0x76);
    z.load(0x9000, 0x31, 0x00, 0xA0, 0xE1, 0x31, 0x02, 0x40, 0xE5, 0x31, 0x00, 0xFF, 0xC3, 0x03, 0x80);
    TraceListener listener = new TraceListener(z.state, null, false, () -> z.frame);
    listener.stackData = stackData;
    Z80Replay.hearReads(z.state.getMemory(), listener);
    Z80Replay.hearWrites(z.state.getMemory(), listener, false);
    z.listen(listener);
    List<String> heard = new ArrayList<>();
    listener.onFrameEnd((frame, calls, accesses) -> {
      accesses.forEachRead((a, by, written) -> heard.add(String.format("read %04X", a)));
      accesses.forEachScreenWrite((a, by, filler) -> heard.add(String.format("screen %04X", a)));
    });
    z.run();
    z.run();
    return heard;
  }

  @Test
  void aPopAndPushMovingASpriteAreAccessesOnlyWhenAsked() {
    assertFalse(accessesOfAStackBlit(false).contains("read A000"));
    List<String> heard = accessesOfAStackBlit(true);
    assertTrue(heard.containsAll(List.of("read A000", "read A001", "screen 4000", "screen 4001")), heard.toString());
  }
}
