package com.fpetrola.z80.analysis;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Phase 2: each memory read and each screen write of a frame remembers the invocation that did it. */
class EachAccessKnowsItsCallTest {
  private final Invocation root = new Invocation(0x8000, null, -1, 0xff00, 0);
  private final Invocation drawPlayer = new Invocation(0x9000, root, 0x8003, 0xfefe, 0);
  private final Invocation copyBuffer = new Invocation(0x9100, root, 0x8006, 0xfefe, 1);

  private List<String> reads(FrameAccesses a) {
    List<String> out = new ArrayList<>();
    a.forEachRead((address, by, writtenThisFrame) ->
        out.add(Integer.toHexString(address) + " " + Integer.toHexString(by.routine()) + " " + writtenThisFrame));
    return out;
  }

  private List<String> screen(FrameAccesses a) {
    List<String> out = new ArrayList<>();
    a.forEachScreenWrite((address, by, filler) ->
        out.add(Integer.toHexString(address) + " " + Integer.toHexString(by.routine()) + " "
            + (filler == null ? "-" : Integer.toHexString(filler.routine()))));
    return out;
  }

  @Test
  void readsAndScreenWritesKeepTheirInvocation() {
    FrameAccesses a = new FrameAccesses();
    a.read(0xc000, drawPlayer);
    a.write(0x4000, drawPlayer);
    a.write(0x6000, drawPlayer); // not screen
    assertEquals(List.of("c000 9000 false"), reads(a));
    assertEquals(List.of("4000 9000 -"), screen(a));
  }

  @Test
  void readsOfWhatWasWrittenThisFrameAreMarkedNotDropped() {
    FrameAccesses a = new FrameAccesses();
    a.write(0x5f00, root);
    a.read(0x5f00, drawPlayer);
    assertEquals(List.of("5f00 9000 true"), reads(a));
  }

  @Test
  void aBufferCopiedToTheScreenAlsoNamesWhoFilledIt() {
    FrameAccesses a = new FrameAccesses();
    a.write(0x6000, drawPlayer);   // draws into the back buffer
    a.read(0x6000, copyBuffer);    // LDIR: read the buffer...
    a.write(0x4000, copyBuffer);   // ...write the screen
    a.read(0x4001, copyBuffer);    // a screen read (masking) is not a buffer
    a.write(0x4001, copyBuffer);
    assertEquals(List.of("4000 9100 9000", "4001 9100 -"), screen(a));
  }

  @Test
  void aNewFrameForgetsEverything() {
    FrameAccesses a = new FrameAccesses();
    a.write(0x6000, drawPlayer);
    a.read(0x6000, copyBuffer);
    a.newFrame();
    a.read(0x6000, copyBuffer);
    a.write(0x4000, copyBuffer);
    assertEquals(List.of("6000 9100 false"), reads(a));
    assertEquals(List.of("4000 9100 -"), screen(a));
  }

  @Test
  void growsPastItsFirstCapacity() {
    FrameAccesses a = new FrameAccesses();
    for (int i = 0; i < 100_000; i++)
      a.read(0xc000 + (i & 0xff), drawPlayer);
    assertEquals(100_000, reads(a).size());
  }
}
