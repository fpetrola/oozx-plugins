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

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.techniques.Rebuilds;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * THE SELECTOR, in its two shapes. A game that COPIES each room's record into a fixed window
 * (Jet Set Willy) and one that DRAWS each room walking tables its value indexes (Dynamite Dan).
 */
class RebuildsTest {
  private static final int ROOM = 33824, PAINTED_ROOM = 25250;

  /** the cell 0..60, read by one site whose value builds the source of a 256-byte copy into one window */
  static TraceStub copyingRooms(int dstMax) {
    return new TraceStub().write(38029, ROOM, ROOM, 47).read(36200, ROOM, ROOM, 133, 0, 60)
        .edge(36200, 36210, "ADDR").copies(36210, 133, 49152, 49152 + 60 * 256, 32768, dstMax, 256);
  }

  /** the cell 1..80, whose value builds the address of reads over two cold tables */
  static TraceStub drawingRooms(int tables) {
    TraceStub trace = new TraceStub().write(25264, PAINTED_ROOM, PAINTED_ROOM, 80)
        .read(25255, PAINTED_ROOM, PAINTED_ROOM, 80, 1, 80)
        .read(25294, 30000, 30255, 100).edge(25255, 25294, "ADDR");
    return tables < 2 ? trace : trace.read(25300, 31000, 31127, 50).edge(25255, 25300, "ADDR");
  }

  static Technique.Result rebuilds(TraceStub trace) {
    return new Rebuilds().run(trace.capture(), Blackboard.EMPTY);
  }

  static List<Integer> selectors(Technique.Result result) {
    return result.facts().stream().filter(f -> f.type().equals("selector")).map(Fact::lo).toList();
  }

  @Test
  void aCellWhoseValueBuildsTheSourceOfACopyIntoOneWindowIsTheSelector() {
    Technique.Result result = rebuilds(copyingRooms(32768));
    assertEquals(List.of(ROOM), selectors(result));
    assertEquals(1, result.data().get("selectores_por_copia"));
    assertTrue(result.data().toString().contains("source = 49152 + selector*256"), result.data().toString());
  }

  /** a copy whose destination travels too stamps successive records: nothing is rebuilt */
  @Test
  void aCopyWhoseDestinationTravelsRebuildsNothing() {
    assertEquals(List.of(), selectors(rebuilds(copyingRooms(40000))));
  }

  @Test
  void aCellWhoseValueIndexesTablesTheGameDrawsFromIsTheSelector() {
    Technique.Result result = rebuilds(drawingRooms(2));
    assertEquals(List.of(PAINTED_ROOM), selectors(result));
    assertEquals(1, result.data().get("selectores_por_dibujo"));
  }

  /** one casual lookup is not a rebuild */
  @Test
  void oneTableIsNotARebuild() {
    assertEquals(List.of(), selectors(rebuilds(drawingRooms(1))));
  }

  @Test
  void withoutTheTraceItSaysSo() {
    assertTrue(new Rebuilds().run(Capture.onlyTrace(null), Blackboard.EMPTY).noData() != null);
  }
}
