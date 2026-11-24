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

import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.method.Trace.Placed;

import java.util.List;

/**
 * The keys of a recording, followed: one replay to map the code ({@link CodeMap}), a second to follow
 * the keys through it ({@link KeyFlow}). Nothing is written anywhere.
 */
public final class KeyTrace {
  private final RzxFile recording;

  public KeyTrace(RzxFile recording) {
    this.recording = recording;
  }

  public KeyTrace(String recording) {
    this(new com.fpetrola.z80.ide.rzx.RzxParser().parseFile(recording));
  }

  /** every write to memory the keys reached, in the order they happened. */
  public List<KeyWrite> writes() {
    Z80Replay mapping = new Z80Replay(recording);
    CodeMap map = new CodeMap(mapping.state());
    mapping.play(map);
    Z80Replay following = new Z80Replay(recording);
    KeyFlow flow = new KeyFlow(following.state(), map, following::frame);
    following.play(flow);
    return flow.writes();
  }

  /** every screen write made of one of the cells, in the order they happened. */
  public List<Placed> placements(int... cells) {
    Z80Replay replay = new Z80Replay(recording);
    PlaceFlow flow = new PlaceFlow(replay.state(), replay::frame, cells);
    replay.play(flow);
    return flow.placements();
  }
}
