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

import java.util.ArrayList;
import java.util.List;

/**
 * What one frame tells of the player's drawing: the call that read the colour zone and drew in the player's box (the reader),
 * the call above it that still is the player alone (the object, and why the climb stopped there), and the memory read under it.
 */
public final class PlayerDrawing {
  /** what one read address under the object tells: how many reads, whether the frame wrote it before. */
  public interface AddressVisitor {
    void address(int address, int reads, boolean writtenThisFrame);
  }

  /** the reads under the object, by address: kept only while the frame is looked at. */
  static final class Reads {
    private final int[] reads = new int[0x10000];
    private final boolean[] written = new boolean[0x10000];

    void add(int address, boolean writtenThisFrame) {
      reads[address]++;
      written[address] |= writtenThisFrame;
    }
  }

  private final Invocation reader;
  private final Climb climb;
  private final ScreenPatch drawing;
  /** the addresses read, in order, with their counts and marks (sparse: a frame reads a few hundred bytes). */
  private final int[] addresses;
  private final int[] counts;
  private final boolean[] marks;

  PlayerDrawing(Invocation reader, Climb climb, ScreenPatch drawing, Reads reads) {
    this.reader = reader;
    this.climb = climb;
    this.drawing = drawing;
    int n = 0;
    for (int a = 0; a < 0x10000; a++)
      if (reads.reads[a] > 0)
        n++;
    addresses = new int[n];
    counts = new int[n];
    marks = new boolean[n];
    for (int a = 0, i = 0; a < 0x10000; a++)
      if (reads.reads[a] > 0) {
        addresses[i] = a;
        counts[i] = reads.reads[a];
        marks[i++] = reads.written[a];
      }
  }

  /** a frame where no call that read the zone drew in the box. */
  PlayerDrawing() {
    this(null, null, new ScreenPatch(), new Reads());
  }

  public boolean found() {
    return reader != null;
  }

  public Invocation reader() {
    return reader;
  }

  public Invocation object() {
    return climb == null ? null : climb.object();
  }

  public Climb.Stop stop() {
    return climb == null ? null : climb.stop();
  }

  /** what the object and every call under it drew on the screen's pixels (empty when not found). */
  public ScreenPatch drawing() {
    return drawing;
  }

  /** each address read under the object, in order. */
  public void forEachAddress(AddressVisitor visitor) {
    for (int i = 0; i < addresses.length; i++)
      visitor.address(addresses[i], counts[i], marks[i]);
  }

  /** the memory read under the object, in runs of contiguous addresses with the same mark, by address. */
  public List<MemoryPart> parts() {
    List<MemoryPart> parts = new ArrayList<>();
    for (int i = 0; i < addresses.length; ) {
      int from = addresses[i], count = 0, a = from;
      boolean mark = marks[i];
      while (i < addresses.length && addresses[i] == a && marks[i] == mark) {
        count += counts[i++];
        a++;
      }
      parts.add(new MemoryPart(from, a, count, mark));
    }
    return parts;
  }

  @Override
  public String toString() {
    return found() ? reader + " -> " + climb.object() + " (" + climb.stop() + ") " + parts() : "not found";
  }
}
