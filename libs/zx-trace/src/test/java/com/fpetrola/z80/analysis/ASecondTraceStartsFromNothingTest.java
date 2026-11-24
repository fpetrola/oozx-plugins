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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tracing twice in one process, as the map does every time it deduces again: the second trace owes
 * nothing to the first. A jump from where the first ended to where the second began was in it.
 */
class ASecondTraceStartsFromNothingTest {
  @BeforeEach
  void forget() {
    Tracer.reset();
  }

  @Test
  void theFirstInstructionOfASecondTraceComesFromNowhere() {
    Tracer.currentPc = 37365;
    Tracer.target(37365, "A", 7);
    Tracer.reset();
    Tracer.boundary(34738);
    Tracer.currentPc = 34738;
    Tracer.boundary(34740);
    long[] jumps = {0};
    Tracer.cfg.forEach((src, dst, ch, count) -> jumps[0]++);
    assertEquals(1, jumps[0], "only 34738 -> 34740");
    assertEquals(0, Tracer.tgtCount[37365]);
  }

  /** the callers are walked in the order a first trace walks them, whatever the trace before grew */
  @Test
  void theCallersOfASecondTraceComeInTheOrderOfAFirst() {
    java.util.List<Long> first = callersAfterAFewCalls();
    for (int caller = 0; caller < 5000; caller++)
      Tracer.callerStats.put((long) caller << 20, null);
    Tracer.reset();
    assertEquals(first, callersAfterAFewCalls());
  }

  private static java.util.List<Long> callersAfterAFewCalls() {
    Tracer.reset();
    for (long key : new long[]{77L << 33, 3L << 40, 91L << 17, 5L, 1L << 50})
      Tracer.callerStats.put(key, null);
    return java.util.List.copyOf(Tracer.callerStats.keySet());
  }
}
