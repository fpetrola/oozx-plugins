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

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.method.techniques.MovedByKeys;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.File;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** The keys of whole recordings, followed to the cells they move. */
class KeysOfTheGamesTest {
  @AfterEach
  void forget() {
    Tracer.reset();
  }

  static Technique.Result moved(File recording) {
    assumeTrue(recording.isFile(), "needs " + recording);
    long started = System.currentTimeMillis();
    List<KeyWrite> writes = new KeyTrace(recording.getPath()).writes();
    Runtime runtime = Runtime.getRuntime();
    System.out.printf("%s: %d writes reached by keys, %d s, %d MB%n", recording.getName(), writes.size(),
        (System.currentTimeMillis() - started) / 1000, (runtime.totalMemory() - runtime.freeMemory()) >> 20);
    for (String cell : System.getProperty("keys.cells", "").split(",")) {
      if (cell.isBlank())
        continue;
      int address = Integer.parseInt(cell, 16);
      java.util.Map<String, Integer> seen = new java.util.TreeMap<>();
      for (KeyWrite w : writes)
        if (w.address() == address)
          seen.merge(names(w.pressed()) + " delta " + w.delta() + " stores " + w.hops(), 1, Integer::sum);
      System.out.println("cell " + cell + ": " + seen);
    }
    Technique.Result result = new MovedByKeys().run(Capture.onlyTrace(new KeyedTrace(new AnalysisDB(), writes)), Blackboard.EMPTY);
    System.out.println(result.report());
    return result;
  }

  static String names(long keys) {
    StringBuilder out = new StringBuilder("[");
    for (long rest = keys; rest != 0; rest &= rest - 1)
      out.append(out.length() > 1 ? " " : "").append(MovedByKeys.keyName(Long.numberOfTrailingZeros(rest)));
    return out.append("]").toString();
  }

  @Test
  @Timeout(value = 20, unit = TimeUnit.MINUTES)
  void jetSetWilly() {
    System.setProperty("keys.cells", "85D3,85CF,85D2");
    moved(new File(System.getenv("HOME"), "detodo/spectrum/jsw/jsw-full.rzx"));
  }

  @Test
  @Timeout(value = 20, unit = TimeUnit.MINUTES)
  void dynamiteDan() {
    System.setProperty("keys.cells", "C873,C872,C875");
    moved(new File(System.getenv("HOME"), "detodo/spectrum/rzx/dynamitedan.rzx"));
  }
}
