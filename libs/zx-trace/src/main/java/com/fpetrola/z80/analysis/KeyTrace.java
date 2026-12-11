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
import com.fpetrola.z80.method.Trace.ScreenReach;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * The keys of a recording, followed: one replay to map the code ({@link CodeMap}), a second to follow
 * the keys through it ({@link KeyFlow}). Nothing is written anywhere.
 */
public final class KeyTrace {
  static final int MAX_BATCHES = 32;
  private final RzxFile recording;
  private CodeMap map;

  public KeyTrace(RzxFile recording) {
    this.recording = recording;
  }

  public KeyTrace(String recording) {
    this(new com.fpetrola.z80.ide.rzx.RzxParser().parseFile(recording));
  }

  static int[] candidates(List<KeyWrite> writes) {
    Set<Integer> bytes = new LinkedHashSet<>();
    for (KeyWrite write : writes)
      if (write.self() && write.keys() != 0)
        for (int i = 0; i < write.width(); i++)
          bytes.add(write.address() + i & 0xffff);
    return bytes.stream().mapToInt(Integer::intValue).toArray();
  }

  private KeyFlow follow(boolean keepingWrites, int... cells) {
    if (map == null) {
      Z80Replay mapping = new Z80Replay(recording);
      map = new CodeMap(mapping.state());
      mapping.play(map);
    }
    Z80Replay following = new Z80Replay(recording);
    KeyFlow flow = new KeyFlow(following.state(), map, following::frame, cells);
    if (!keepingWrites)
      flow.forgetWrites();
    following.play(flow);
    return flow;
  }

  /** every write to memory the keys reached, in the order they happened. */
  public List<KeyWrite> writes() {
    return follow(true).writes();
  }

  public record Reached(List<ScreenReach> reaches, int unexamined) {
  }

  static List<int[]> batches(int[] cells) {
    List<int[]> batches = new ArrayList<>();
    for (int from = 0; from < cells.length && batches.size() < MAX_BATCHES; from += KeyFlow.PLACES)
      batches.add(Arrays.copyOfRange(cells, from, Math.min(cells.length, from + KeyFlow.PLACES)));
    return batches;
  }

  static Reached reached(int[] cells, Function<int[], List<ScreenReach>> replay) {
    List<ScreenReach> reaches = new ArrayList<>();
    List<int[]> batches = batches(cells);
    for (int[] batch : batches)
      reaches.addAll(replay.apply(batch));
    return new Reached(reaches, cells.length - batches.stream().mapToInt(batch -> batch.length).sum());
  }

  public Reached screenReaches() {
    return reached(candidates(writes()), cells -> follow(false, cells).screenReaches());
  }
}
