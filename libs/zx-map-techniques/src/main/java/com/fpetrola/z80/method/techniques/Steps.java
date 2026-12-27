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
package com.fpetrola.z80.method.techniques;

/** Steps one after the other: when each was taken and how far it went. */
final class Steps {
  static final Steps NONE = new Steps(0);

  /** as much of the steps as this being a walk is a walk whole. */
  private static final double WALKED = 0.25;

  private final int[] ticks, sizes;
  private int count;

  Steps(int most) {
    ticks = new int[most];
    sizes = new int[most];
  }

  void add(int tick, int size) {
    ticks[count] = tick;
    sizes[count++] = size;
  }

  int count() {
    return count;
  }

  int size(int step) {
    return sizes[step];
  }

  /** the ticks from the step before, for any but the first. */
  int wait(int step) {
    return ticks[step] - ticks[step - 1];
  }

  /**
   * How much of a walk they are, from 0 to 1: a step is walked when it goes with two others in a row, all one way, of a size
   * -or one more, when it speeds up- and at an even pace. What only takes values at random hardly ever does so.
   */
  double walking() {
    boolean[] walked = new boolean[count];
    for (int i = 2; i < count; i++) {
      int wait = wait(i), before = wait(i - 1);
      if (alike(sizes[i], sizes[i - 1]) && alike(sizes[i - 1], sizes[i - 2]) && Math.abs(wait - before) <= 1 + Math.min(wait, before) / 2)
        walked[i] = walked[i - 1] = walked[i - 2] = true;
    }
    int all = 0;
    for (boolean one : walked)
      all += one ? 1 : 0;
    return count == 0 ? 0 : Math.min(1, (double) all / count / WALKED);
  }

  private static boolean alike(int one, int other) {
    return one == other || one > 0 == other > 0 && Math.abs(one - other) <= 1;
  }
}
