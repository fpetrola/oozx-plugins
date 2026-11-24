/*
 * Copyright (c) 2023-2026 Fernando Damian Petrola
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.z80.analysis.AnalysisDB;
import com.fpetrola.z80.analysis.AnalysisTrace;
import com.fpetrola.z80.analysis.Z80Trace;
import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Engine;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Store;
import com.fpetrola.z80.method.techniques.MapScenario;

import java.util.List;
import java.util.Map;

/**
 * What the trace of the game played so far says about the map, deduced rather than watched: the
 * game replayed on a bare processor, the trace of it in memory, and the map's techniques over that.
 * Nothing is written anywhere. For now it is a witness: what it says is held against what the map
 * found, and replaces nothing.
 */
final class Deduced {
  /** Says nothing while it works: the facts are what it leaves. */
  private static final Store QUIET = new Store() {
    public void intermediates(int round, Blackboard board) {
    }

    public void result(String technique, Map<String, Object> data) {
    }

    public void report(String text) {
    }
  };

  private final Blackboard board;
  /** How long the trace and the deduction took, in milliseconds. */
  final long took;

  private Deduced(Blackboard board, long took) {
    this.board = board;
    this.took = took;
  }

  /** The recording, traced and deduced; one at a time, because the tracer is one per process. */
  static Deduced of(RzxFile recording) throws Exception {
    long started = System.currentTimeMillis();
    synchronized (Deduced.class) {
      AnalysisDB trace = new Z80Trace(recording).into(new AnalysisDB(MapScenario.TABLES));
      Store.Run run = Engine.run(new MapScenario(QUIET), Capture.onlyTrace(new AnalysisTrace(trace)));
      return new Deduced(run.board(), System.currentTimeMillis() - started);
    }
  }

  /** The cells whose value picks which room is built: more than one when the trace cannot tell them apart. */
  List<Integer> selectors() {
    return cellsOf("selector");
  }

  /** The bytes the game compares with the keyboard. */
  List<Integer> keys() {
    return cellsOf("key_data");
  }

  /** Whether the map found its room among the cells the trace says select one. */
  boolean agreesWith(RoomVariable room) {
    return room.survivors().stream().anyMatch(selectors()::contains);
  }

  private List<Integer> cellsOf(String type) {
    return board.standing().stream().filter(f -> f.type().equals(type)).map(Fact::lo).distinct().sorted().toList();
  }
}
