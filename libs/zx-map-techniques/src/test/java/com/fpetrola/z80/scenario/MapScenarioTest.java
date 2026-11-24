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

package com.fpetrola.z80.scenario;

import com.fpetrola.z80.method.Engine;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Store;
import com.fpetrola.z80.method.techniques.MapScenario;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The map's scenario over a trace with a room selector and a key compare: both come out, and it settles. */
class MapScenarioTest {
  @Test
  void theSelectorAndTheKeyComeOutOfOneRun() {
    TraceStub trace = RebuildsTest.copyingRooms(32768).is(35775, "A = in(BC)").edge(35775, 35777, "VAL")
        .is(35777, "A = and(A, 31)").edge(35777, 35779, "VAL").read(35779, 34279, 34279, 12)
        .is(35779, "cp(A, mem[IX + 0])").edge(35779, 35782, "COND");
    Store.Run run = Engine.run(new MapScenario(Store.CONSOLE), trace.capture());
    List<String> found = run.board().standing().stream().map(Fact::type).distinct().sorted().toList();
    assertTrue(found.containsAll(List.of("key_data", "selector")), found.toString());
    assertTrue(run.rounds() <= 2, "rounds: " + run.rounds());
    assertEquals(List.of(), run.falls());
  }
}
