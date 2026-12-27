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
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/**
 * The other coordinate of a record whose column is known: of the bytes that go with it and are not that column a little late,
 * one that takes many values, mostly by short steps, and does not leap back to a same value; the one that moves the most.
 */
final class OtherCoordinate {
  private static final int RANGE = 16, SHORT = 8, LATE = 3;
  private static final double SHORT_STEPS = 0.4, SAME_LANDING = 0.05, COPY = 0.7;

  private OtherCoordinate() {
  }

  /** @param record the bytes of one record, by offset; the offset of the coordinate, or -1 */
  static int of(FollowedRecords.Followed column, List<FollowedRecords.Followed> record) {
    int length = record.stream().mapToInt(each -> last(each.changes())).max().orElse(0) + 2 * LATE + 2;
    byte[] columns = column.changes().trail(length);
    return record.stream().filter(each -> each.offset() != column.offset() && movesAsOne(each.changes()))
        .sorted(Comparator.comparingInt(each -> -each.changes().count()))
        .filter(each -> !copies(columns, each.changes().trail(length))).findFirst().map(FollowedRecords.Followed::offset).orElse(-1);
  }

  private static int last(Changes changes) {
    return changes.tick(changes.count());
  }

  private static boolean movesAsOne(Changes changes) {
    int[] steps = IntStream.rangeClosed(1, changes.count()).map(i -> Math.abs(changes.value(i) - changes.value(i - 1))).toArray();
    int[] ordered = IntStream.rangeClosed(1, changes.count()).map(changes::value).sorted().toArray();
    if (at(ordered, 0.98) - at(ordered, 0.02) < RANGE || Arrays.stream(steps).filter(step -> step <= SHORT).count() < SHORT_STEPS * steps.length)
      return false;
    double leap = Math.max(SHORT, 2 * at(Arrays.stream(steps).sorted().toArray(), 0.5));
    int[] landings = new int[256];
    for (int i = 0; i < steps.length; i++)
      if (steps[i] > leap)
        landings[changes.value(i + 1)]++;
    return Arrays.stream(landings).max().orElse(0) < SAME_LANDING * steps.length;
  }

  /** the value so much of the way up, between the two nearest. */
  static double at(int[] ordered, double part) {
    double where = part * (ordered.length - 1);
    int below = (int) where;
    return below + 1 == ordered.length ? ordered[below] : ordered[below] + (where - below) * (ordered[below + 1] - ordered[below]);
  }

  private static boolean copies(byte[] one, byte[] other) {
    for (int late = -LATE; late <= LATE; late++) {
      int same = 0;
      for (int tick = LATE; tick < one.length - LATE; tick++)
        same += one[tick] == other[tick - late] ? 1 : 0;
      if (same > COPY * (one.length - 2 * LATE))
        return true;
    }
    return false;
  }
}
