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

package com.fpetrola.z80.method;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The two things every technique ends up doing to a list of address ranges: fusing the ones
 * that are close enough to be one, and asking whether two of them overlap.
 *
 * <p>It is here, in the vocabulary, because it is arithmetic over ranges and not knowledge
 * about a game - and because it was already written twice on the way up: once in the trace
 * pipeline's mapper and once inside the segment partition.
 */
public final class Ranges {
  private Ranges() {
  }

  /**
   * Fuses the ranges separated by at most {@code maxGap} bytes into one. The gap is the
   * technique's call: two zones 16 bytes apart are the same table for whoever walks it and two
   * different ones for whoever owns them.
   */
  public static List<int[]> merge(List<int[]> ranges, int maxGap) {
    List<int[]> sorted = new ArrayList<>(ranges);
    sorted.sort(Comparator.comparingInt(a -> a[0]));
    List<int[]> out = new ArrayList<>();
    for (int[] r : sorted) {
      if (!out.isEmpty() && r[0] <= out.get(out.size() - 1)[1] + maxGap + 1)
        out.get(out.size() - 1)[1] = Math.max(out.get(out.size() - 1)[1], r[1]);
      else
        out.add(new int[]{r[0], r[1]});
    }
    return out;
  }

  public static boolean intersect(int lo1, int hi1, int lo2, int hi2) {
    return lo1 <= hi2 && lo2 <= hi1;
  }

  /** the overlap itself, or null when there is none: what the two ranges say TOGETHER. */
  public static int[] intersection(int lo1, int hi1, int lo2, int hi2) {
    int lo = Math.max(lo1, lo2), hi = Math.min(hi1, hi2);
    return lo <= hi ? new int[]{lo, hi} : null;
  }
}
