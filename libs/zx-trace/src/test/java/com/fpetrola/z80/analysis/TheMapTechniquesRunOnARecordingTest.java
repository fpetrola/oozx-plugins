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

import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Engine;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Store;
import com.fpetrola.z80.method.techniques.MapScenario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * A recording to the map's facts with nothing written anywhere: the trace in memory, holding only the
 * tables the map's techniques read, and those techniques over it. Jet Set Willy's room is the cell 0x8420.
 */
class TheMapTechniquesRunOnARecordingTest {
  static final File JET_SET_WILLY = new File(System.getenv("HOME"), "detodo/spectrum/jsw/jsw-full.rzx");

  @AfterEach
  void forget() {
    Tracer.reset();
  }

  @Test
  void jetSetWillysRoomAndKeysComeOutOfItsRecording() throws Exception {
    assumeTrue(JET_SET_WILLY.isFile(), "needs " + JET_SET_WILLY);
    AnalysisDB trace = new Z80Trace(JET_SET_WILLY.getPath()).into(new AnalysisDB(MapScenario.TABLES));
    Store.Run run = Engine.run(new MapScenario(Store.CONSOLE), Capture.onlyTrace(new AnalysisTrace(trace)));
    List<Integer> selectors = run.board().standing().stream().filter(f -> f.type().equals("selector"))
        .map(Fact::lo).toList();
    assertTrue(selectors.contains(0x8420), "selectors: " + selectors);
    assertTrue(run.board().standing().stream().anyMatch(f -> f.type().equals("key_data")), "no key data");
    assertTrue(trace.writeSamples.isEmpty() && trace.siteCallers.isEmpty(), "it kept tables nobody reads");
  }
}
