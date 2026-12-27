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

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * The runs one way of a place by threes in a row, whatever the values and the ticks: a copy that comes late, starts from
 * another number or misses a run has most of them the same, and no two different moves do.
 */
record Runs(Set<List<Integer>> threes) {
  private static final int CHANGES = 10, RUNS = 8, FEWEST = 5, STEP = 8;

  static Runs of(Changes changes) {
    int[] steps = IntStream.rangeClosed(1, changes.count()).map(changes::step).toArray();
    double longest = Math.max(STEP, 2 * OtherCoordinate.at(Arrays.stream(steps).map(Math::abs).sorted().toArray(), 0.5));
    int[] taken = Arrays.stream(steps).filter(step -> Math.abs(step) <= longest).toArray(), runs = new int[taken.length];
    int count = 0;
    for (int i = 0; i < taken.length; i++) {
      int way = Integer.signum(taken[i]);
      if (i > 0 && way == Integer.signum(taken[i - 1]))
        runs[count - 1] += way;
      else
        runs[count++] = way;
    }
    Set<List<Integer>> threes = new HashSet<>();
    if (taken.length >= CHANGES && count >= RUNS)
      for (int i = 2; i < count; i++)
        threes.add(List.of(runs[i - 2], runs[i - 1], runs[i]));
    return new Runs(threes);
  }

  boolean sameAs(Runs other) {
    int fewer = Math.min(threes.size(), other.threes.size()), more = Math.max(threes.size(), other.threes.size());
    if (fewer < FEWEST || fewer * 2 < more)
      return false;
    Runs small = threes.size() == fewer ? this : other, large = small == this ? other : this;
    return small.threes.stream().filter(large.threes::contains).count() * 2 >= fewer;
  }
}
