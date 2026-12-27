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

import com.fpetrola.z80.method.Timeline;

import java.util.Arrays;
import java.util.stream.IntStream;

/** What a place held change by change: the first of its values, and each one after with the tick it came in. */
final class Changes {
  /** with fewer than these nothing is told of how a place moves. */
  static final int LEAST = 10;

  private final int first, from;
  private final int[] all;

  /** @param all each as {@code tick << 8 | value}, those to skip before the first told by from */
  private Changes(int first, int[] all, int from) {
    this.first = first;
    this.all = all;
    this.from = from;
  }

  Changes(int first, int[] all) {
    this(first, all, 0);
  }

  /** What it took in the first tick is what it held to begin with. The timeline's own index is what is read: nothing is copied. */
  static Changes of(Timeline timeline, int cell) {
    int[] all = timeline.changesOf(cell);
    boolean atFirst = all.length > 0 && all[0] >>> 8 == 0;
    return new Changes(atFirst ? all[0] & 0xFF : timeline.initial(cell), all, atFirst ? 1 : 0);
  }

  int count() {
    return all.length - from;
  }

  /** the tick of a change, from 1 on. */
  int tick(int change) {
    return all[from + change - 1] >>> 8;
  }

  /** what it held after so many changes. */
  int value(int changes) {
    return changes == 0 ? first : all[from + changes - 1] & 0xFF;
  }

  /** all it held, one after the other. */
  int[] values() {
    return IntStream.rangeClosed(0, count()).map(this::value).toArray();
  }

  boolean enough() {
    return count() >= LEAST;
  }

  /** how far it went in a change, from 1 on, the byte going round. */
  int step(int change) {
    return (byte) (value(change) - value(change - 1));
  }

  /** what it held in each of the first ticks. */
  byte[] trail(int length) {
    byte[] trail = new byte[length];
    for (int i = 0; i <= count(); i++)
      Arrays.fill(trail, i == 0 ? 0 : tick(i), i < count() ? tick(i + 1) : length, (byte) value(i));
    return trail;
  }
}
