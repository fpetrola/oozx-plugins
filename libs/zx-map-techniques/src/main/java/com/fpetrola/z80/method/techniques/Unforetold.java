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

/**
 * How little the next stretch of some steps can be foretold by those before: the new phrases the stretches bring -each the
 * longest run seen before and one stretch more- by the logarithm of how many stretches there are, over how many; and less so,
 * the less of a walk the steps are. What goes at random brings phrases to the end; a patrol, however long, hardly any.
 *
 * @param alike the same for places whose stretches are the very same
 */
record Unforetold(double score, long alike) {
  static final Unforetold NOTHING = new Unforetold(0, 0);

  /** with fewer stretches their order says nothing. */
  private static final int STRETCHES = 5;
  /** a wait is of the walk when it comes in this share of the steps, and no less than this many times. */
  private static final double OF_THE_WALK = 0.05;
  private static final int AGAIN = 3;
  /** a rest ends a stretch when it is so many times the longest wait of the walk, and no less than so many ticks. */
  private static final double PAUSE = 1.5, SHORTEST_PAUSE = 4;
  private static final int LONGEST_WAIT = 256, LONGEST_COUNTED = 100000;

  static Unforetold of(Steps steps) {
    if (steps.count() < Changes.LEAST)
      return NOTHING;
    int[] stretches = stretches(steps);
    if (stretches.length < STRETCHES)
      return NOTHING;
    double score = phrases(stretches) * (Math.log(stretches.length) / Math.log(2)) / stretches.length * steps.walking();
    return new Unforetold(score, alike(stretches));
  }

  /**
   * Each stretch one way as a number that says which way, how long, and how long the rest that ended it: a rest ends one only
   * when it is long for the pace of the place. Long stretches and rests are told less finely: no person repeats one exactly.
   */
  private static int[] stretches(Steps steps) {
    double pause = Math.max(PAUSE * pace(steps), SHORTEST_PAUSE);
    int[] stretches = new int[steps.count()];
    int found = 0, length = 1;
    boolean forth = steps.size(0) > 0;
    for (int i = 1; i < steps.count(); i++) {
      boolean now = steps.size(i) > 0, rested = steps.wait(i) - 1 > pause;
      if (now != forth || rested) {
        stretches[found++] = stretch(forth, length > 4 ? length / 2 : length, rested ? 31 - Integer.numberOfLeadingZeros(steps.wait(i)) : 0);
        length = 0;
      }
      forth = now;
      length++;
    }
    stretches[found++] = stretch(forth, length, 0);
    return Arrays.copyOf(stretches, found);
  }

  private static int stretch(boolean forth, int length, int rest) {
    return (length << 5 | rest) << 1 | (forth ? 1 : 0);
  }

  /** The longest wait that is part of the walk; when none comes again and again, the commonest, the first of them. */
  private static int pace(Steps steps) {
    int[] times = new int[LONGEST_WAIT];
    for (int i = 1; i < steps.count(); i++)
      if (steps.wait(i) < LONGEST_WAIT)
        times[steps.wait(i)]++;
    for (int wait = LONGEST_WAIT - 1; wait > 0; wait--)
      if (times[wait] >= AGAIN && times[wait] >= OF_THE_WALK * (steps.count() - 1))
        return wait;
    return commonest(steps);
  }

  private static int commonest(Steps steps) {
    int longest = 0;
    for (int i = 1; i < steps.count(); i++)
      longest = Math.max(longest, counted(steps, i));
    int[] times = new int[longest + 1];
    for (int i = 1; i < steps.count(); i++)
      times[counted(steps, i)]++;
    int most = counted(steps, 1);
    for (int i = 2; i < steps.count(); i++)
      if (times[counted(steps, i)] > times[most])
        most = counted(steps, i);
    return most;
  }

  private static int counted(Steps steps, int step) {
    return Math.min(steps.wait(step), LONGEST_COUNTED);
  }

  /** How many phrases never seen before they are made of, from the first on, the last though it be not ended. */
  private static int phrases(int[] stretches) {
    int room = Integer.highestOneBit(stretches.length * 3) * 2, seen = 0, phrases = 0;
    long[] longer = new long[room];
    int[] next = new int[room];
    for (int stretch : stretches) {
      long phrase = (long) seen << 32 | stretch & 0xFFFFFFFFL;
      int at = (int) (phrase * 0x9E3779B97F4A7C15L >>> 20) & room - 1;
      while (next[at] != 0 && longer[at] != phrase)
        at = at + 1 & room - 1;
      seen = next[at];
      if (seen == 0) {
        longer[at] = phrase;
        next[at] = ++phrases;
      }
    }
    return phrases + (seen > 0 ? 1 : 0);
  }

  private static long alike(int[] stretches) {
    long alike = 1469598103934665603L;
    for (int stretch : stretches) {
      alike = (alike ^ stretch) * 1099511628211L;
      alike ^= alike >>> 29;
    }
    return alike;
  }
}
