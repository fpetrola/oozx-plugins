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

/** The line of the screen two cells point to, this one the high part and the one before it the low. */
final class ScreenLineReading implements Reading {
  private static final int FIRST = 64, LAST = 87, STRAYS = 20, LONGEST = 96, TO_THE_NEXT_THIRD = 7, AGAIN = 10;

  public String name() {
    return "line of a pointer to the screen";
  }

  public Steps of(Changes high, Changes low) {
    if (low == null || !pointsToTheScreen(high))
      return Steps.NONE;
    Steps steps = new Steps(high.count() + low.count());
    int line = -1, crossed = 0, both = 0;
    for (int h = 0, l = 0; h < high.count() || l < low.count(); ) {
      int nextHigh = h < high.count() ? high.tick(h + 1) : Integer.MAX_VALUE, nextLow = l < low.count() ? low.tick(l + 1) : Integer.MAX_VALUE, tick = Math.min(nextHigh, nextLow);
      int highBefore = high.value(h), lowBefore = low.value(l);
      h += nextHigh == tick ? 1 : 0;
      l += nextLow == tick ? 1 : 0;
      if (Math.abs(high.value(h) - highBefore) == TO_THE_NEXT_THIRD) {
        crossed++;
        both += low.value(l) != lowBefore && (low.value(l) - lowBefore & 31) == 0 ? 1 : 0;
      }
      int now = (high.value(h) & 24) * 8 + ((low.value(l) & 224) >> 2) + (high.value(h) & 7);
      if (line >= 0 && now != line && Math.abs(now - line) <= LONGEST)
        steps.add(tick, now - line);
      line = now;
    }
    return crossed >= AGAIN && both * 2 >= crossed ? steps : Steps.NONE;
  }

  private static boolean pointsToTheScreen(Changes high) {
    int out = 0;
    for (int i = 1; i <= high.count(); i++)
      out += high.value(i) < FIRST || high.value(i) > LAST ? 1 : 0;
    return out * STRAYS <= high.count();
  }
}
