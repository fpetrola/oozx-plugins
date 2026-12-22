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

import com.fpetrola.z80.method.colour.Box;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Phase 4 of the player's full drawing: the frames' drawings joined. Each frame is folded in as it ends (its calls do not outlive
 * the frame): the reads under the player's call add up by address, with the frames each byte was read in and whether a frame
 * wrote it before reading it. Parts are runs of contiguous addresses with the same mark; a part whose most-seen byte was read in
 * fewer than {@code fewFrames} frames is doubtful (marked, not dropped). Each frame keeps where the climb stopped and the box of
 * what the chosen call drew beside the colour box.
 */
public final class WholeDrawing {
  /** [from, to), reads in all frames, the most frames a byte of it was read in, written by a frame before being read, doubtful. */
  public record Part(int from, int to, int reads, int frames, boolean writtenThisFrame, boolean doubtful) {
    @Override
    public String toString() {
      return String.format("%04X-%04X x%d in %d%s%s", from, to, reads, frames, writtenThisFrame ? " (written)" : "", doubtful ? " (doubtful)" : "");
    }
  }

  /** one frame: whether the call was found, where the climb stopped, what it drew (pixels box, or null) and the colour box. */
  public record Seen(int frame, Climb.Stop stop, Box drawing, Box colourBox) {
    public boolean found() {
      return stop != null;
    }

    /** the drawing's area over the colour box's: well below 1 is a drawing much smaller than the player (one row, one part). */
    public double coverage() {
      return drawing == null ? 0 : (double) area(drawing) / area(colourBox);
    }

    private static int area(Box b) {
      return (b.right() - b.left() + 1) * (b.bottom() - b.top() + 1);
    }
  }

  private final int fewFrames;
  private final long[] reads = new long[0x10000];
  private final int[] frames = new int[0x10000];
  private final boolean[] written = new boolean[0x10000];
  private final List<Seen> seen = new ArrayList<>();

  /** fewFrames: a part seen in fewer frames than this is doubtful. */
  public WholeDrawing(int fewFrames) {
    this.fewFrames = fewFrames;
  }

  /** a frame's drawing, folded in now: call it before the frame's calls are forgotten. */
  public void add(int frame, PlayerDrawing drawing, Box colourBox) {
    seen.add(new Seen(frame, drawing.stop(), drawing.drawing().box(), colourBox));
    drawing.forEachAddress((address, count, writtenThisFrame) -> {
      reads[address] += count;
      frames[address]++;
      written[address] |= writtenThisFrame;
    });
  }

  public List<Part> parts() {
    List<Part> parts = new ArrayList<>();
    for (int a = 0; a < 0x10000; ) {
      if (frames[a] == 0) {
        a++;
        continue;
      }
      int from = a, most = 0;
      long count = 0;
      boolean mark = written[a];
      while (a < 0x10000 && frames[a] > 0 && written[a] == mark) {
        count += reads[a];
        most = Math.max(most, frames[a++]);
      }
      parts.add(new Part(from, a, (int) Math.min(Integer.MAX_VALUE, count), most, mark, most < fewFrames));
    }
    return parts;
  }

  /** every frame added, in order. */
  public List<Seen> frames() {
    return List.copyOf(seen);
  }

  /** how many frames had the call. */
  public int found() {
    return (int) seen.stream().filter(Seen::found).count();
  }

  /** how many found frames stopped for each reason. */
  public Map<Climb.Stop, Integer> stops() {
    Map<Climb.Stop, Integer> stops = new EnumMap<>(Climb.Stop.class);
    for (Seen s : seen)
      if (s.found())
        stops.merge(s.stop(), 1, Integer::sum);
    return stops;
  }
}
