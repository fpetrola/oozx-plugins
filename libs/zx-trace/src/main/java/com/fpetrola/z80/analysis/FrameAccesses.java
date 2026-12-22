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

import java.util.Arrays;

/**
 * One frame of memory reads and screen writes, each with the {@link Invocation} that did it (phase 2
 * of the player's full drawing). A write to RAM outside the screen fills a buffer slot; when the last
 * read before a screen write is such a slot, the screen write also names who filled it (double
 * buffer, LDIR to screen). Reads of bytes written earlier in the frame are marked, not dropped: they
 * are probably variables rather than graphics. Nothing survives {@link #newFrame()}.
 */
public final class FrameAccesses {
  /** what one read tells: the address, who read it, and whether the frame wrote it before. */
  public interface ReadVisitor {
    void read(int address, Invocation by, boolean writtenThisFrame);
  }

  /** what one screen write tells: the screen byte, who wrote it, who filled its buffer (or null). */
  public interface ScreenWriteVisitor {
    void write(int address, Invocation by, Invocation bufferFiller);
  }

  private static final int SCREEN_START = 0x4000;
  private static final int SCREEN_END = 0x5b00; // pixels + attributes

  private int[] readAddress = new int[4096];
  private Invocation[] readBy = new Invocation[4096];
  private boolean[] readWritten = new boolean[4096];
  private int reads;

  private int[] screenAddress = new int[1024];
  private Invocation[] screenBy = new Invocation[1024];
  private Invocation[] screenFiller = new Invocation[1024];
  private int screenWrites;

  private final Invocation[] filledBy = new Invocation[0x10000];
  private final boolean[] written = new boolean[0x10000];
  private int[] touched = new int[1024];
  private int touchedCount;
  private int lastRead = -1;

  /** heard by the {@link TraceListener}: one data read. */
  void read(int address, Invocation by) {
    int a = address & 0xffff;
    if (reads == readAddress.length) {
      int n = reads * 2;
      readAddress = Arrays.copyOf(readAddress, n);
      readBy = Arrays.copyOf(readBy, n);
      readWritten = Arrays.copyOf(readWritten, n);
    }
    readAddress[reads] = a;
    readBy[reads] = by;
    readWritten[reads] = written[a];
    reads++;
    lastRead = a;
  }

  /** heard by the {@link TraceListener}: one data write; only the last read before a screen write names its buffer filler. */
  void write(int address, Invocation by) {
    int a = address & 0xffff;
    if (a >= SCREEN_START && a < SCREEN_END) {
      if (screenWrites == screenAddress.length) {
        int n = screenWrites * 2;
        screenAddress = Arrays.copyOf(screenAddress, n);
        screenBy = Arrays.copyOf(screenBy, n);
        screenFiller = Arrays.copyOf(screenFiller, n);
      }
      screenAddress[screenWrites] = a;
      screenBy[screenWrites] = by;
      screenFiller[screenWrites] = lastRead >= 0 ? filledBy[lastRead] : null;
      screenWrites++;
    } else
      filledBy[a] = by;
    if (!written[a]) {
      written[a] = true;
      if (touchedCount == touched.length)
        touched = Arrays.copyOf(touched, touchedCount * 2);
      touched[touchedCount++] = a;
    }
  }

  public void forEachRead(ReadVisitor visitor) {
    for (int i = 0; i < reads; i++)
      visitor.read(readAddress[i], readBy[i], readWritten[i]);
  }

  public void forEachScreenWrite(ScreenWriteVisitor visitor) {
    for (int i = 0; i < screenWrites; i++)
      visitor.write(screenAddress[i], screenBy[i], screenFiller[i]);
  }

  /** forgets the frame; drops the invocations so the old tree can go. */
  public void newFrame() {
    Arrays.fill(readBy, 0, reads, null);
    Arrays.fill(screenBy, 0, screenWrites, null);
    Arrays.fill(screenFiller, 0, screenWrites, null);
    for (int i = 0; i < touchedCount; i++) {
      written[touched[i]] = false;
      filledBy[touched[i]] = null;
    }
    reads = screenWrites = touchedCount = 0;
    lastRead = -1;
  }
}
