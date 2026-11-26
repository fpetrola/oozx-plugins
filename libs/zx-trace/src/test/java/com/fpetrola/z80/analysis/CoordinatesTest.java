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
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.CoordinatesScenario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Where the player is kept, deduced from whole recordings by how memory and the screen change. */
class CoordinatesTest {
  @AfterEach
  void theProcessorItWas() {
    dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", null);
  }

  @Test
  void willyIsKeptAsAColumnPackedInAnAddressAndTwiceHisRow() {
    thePlayerOf("detodo/spectrum/jsw/jsw-full.rzx", 0x85D3, 0x85CF, "8420 proven");
  }

  @Test
  void danIsKeptAsAColumnAndARow() {
    thePlayerOf("detodo/spectrum/rzx/dynamitedan.rzx", 0xC873, 0xC872, "CFCA proven");
  }

  @Test
  void dizzyKeepsItsHeightFromTheBottom() {
    // six ways out and one door walked twice: the cell is the right one, and too little was walked to prove it
    thePlayerOf("detodo/spectrum/dizzy_r1-ext2.rzx", 0xE76D, 0xE76F, "D1EC AMBIGUOUS");
  }

  private static void thePlayerOf(String path, int x, int y, String room) {
    File recording = new File(System.getenv("HOME"), path);
    assumeTrue(recording.isFile(), "needs " + recording);
    dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", "Generated");
    long started = System.currentTimeMillis();
    Timeline timeline = RecordedTimeline.of(recording);
    long recorded = System.currentTimeMillis();
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(timeline));
    System.out.printf("%s: timeline %d ms, deduction %d ms, %d rounds, falls %s, broken %s%n", recording.getName(), recorded - started,
        System.currentTimeMillis() - recorded, run.rounds(), run.falls(), run.brokenChecks());
    assertTrue(run.clean(), "the run fell or broke a check");
    List<Fact> xs = run.board().ofType("player_x"), ys = run.board().ofType("player_y");
    assertEquals(1, xs.size(), "one X");
    assertEquals(1, ys.size(), "one Y");
    assertEquals(String.format("%04X proven", x), String.format("%04X %s", xs.get(0).lo(), xs.get(0).proof().holds() ? "proven" : xs.get(0).proof().reason()));
    assertEquals(String.format("%04X proven", y), String.format("%04X %s", ys.get(0).lo(), ys.get(0).proof().holds() ? "proven" : ys.get(0).proof().reason()));
    List<Fact> rooms = run.board().ofType("room_cell");
    assertEquals(room, rooms.isEmpty() ? "none" : String.format("%04X %s", rooms.get(0).lo(), rooms.get(0).proof().holds() ? "proven" : rooms.get(0).proof().verdict()), "the room cell");
  }
}
