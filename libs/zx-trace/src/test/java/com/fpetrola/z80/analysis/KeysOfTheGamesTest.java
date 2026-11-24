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
import com.fpetrola.z80.method.Trace.Placed;
import com.fpetrola.z80.method.techniques.MovedByKeys;
import com.fpetrola.z80.method.techniques.PlacedOnScreen;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.File;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** The keys of whole recordings, followed to the cells they move: Willy's pointer and Dan's X. */
class KeysOfTheGamesTest {
  @AfterEach
  void forget() {
    Tracer.reset();
  }

  private static List<KeyWrite> keyWrites;

  /** where the drawing of the cell goes, from one more replay that follows what places the screen writes. */
  static Technique.Result placed(File recording, Technique.Result moved, int cell) {
    long started = System.currentTimeMillis();
    PlaceFlow places = new KeyTrace(recording.getPath()).places(cell);
    List<Placed> placements = places.placements();
    System.out.printf("%s: %d screen writes made of %04X, %d s%n", recording.getName(), placements.size(), cell,
        (System.currentTimeMillis() - started) / 1000);
    Technique.Result result = new PlacedOnScreen().run(Capture.onlyTrace(new KeyedTrace(new AnalysisDB(), keyWrites, places)),
        Blackboard.of(moved.facts().stream().filter(f -> f.lo() == cell).toList()));
    System.out.println(result.report());
    return result;
  }

  static Technique.Result moved(File recording) {
    assumeTrue(recording.isFile(), "needs " + recording);
    long started = System.currentTimeMillis();
    List<KeyWrite> writes = new KeyTrace(recording.getPath()).writes();
    keyWrites = writes;
    Runtime runtime = Runtime.getRuntime();
    System.out.printf("%s: %d writes reached by keys, %d s, %d MB%n", recording.getName(), writes.size(),
        (System.currentTimeMillis() - started) / 1000, (runtime.totalMemory() - runtime.freeMemory()) >> 20);
    Technique.Result result = new MovedByKeys().run(Capture.onlyTrace(new KeyedTrace(new AnalysisDB(), writes)), Blackboard.EMPTY);
    System.out.println(result.report());
    return result;
  }

  @Test
  @Timeout(value = 20, unit = TimeUnit.MINUTES)
  void jetSetWilly() {
    Technique.Result result = moved(new File(System.getenv("HOME"), "detodo/spectrum/jsw/jsw-full.rzx"));
    assertEquals(List.of("O@34259 [-1]", "P@34259 [1]"), movedAt(result, 0x85D3));
    placed(new File(System.getenv("HOME"), "detodo/spectrum/jsw/jsw-full.rzx"), result, 0x85D3);
  }

  @Test
  @Timeout(value = 20, unit = TimeUnit.MINUTES)
  void dynamiteDan() {
    Technique.Result result = moved(new File(System.getenv("HOME"), "detodo/spectrum/rzx/dynamitedan.rzx"));
    assertEquals(List.of("6@51315 [-1]", "7@51315 [1]"), movedAt(result, 0xC873));
    placed(new File(System.getenv("HOME"), "detodo/spectrum/rzx/dynamitedan.rzx"), result, 0xC873);
  }

  static List<String> movedAt(Technique.Result result, int cell) {
    return result.facts().stream().filter(f -> f.type().equals("moved_by_key") && f.key().endsWith("@" + cell))
        .map(f -> f.key() + " " + f.proof().evidence().get("steps")).sorted().toList();
  }
}
