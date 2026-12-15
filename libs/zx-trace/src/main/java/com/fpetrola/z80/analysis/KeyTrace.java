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
import com.fpetrola.z80.instructions.types.Instruction;
import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.method.Trace.ScreenReach;
import com.fpetrola.z80.spy.ExecutionListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.function.Function;

/**
 * The keys of a recording, followed: one replay to map the code ({@link CodeMap}), a second to follow
 * the keys through it ({@link KeyFlow}). Nothing is written anywhere.
 */
public final class KeyTrace {
  static final int MAX_BATCHES = 32;
  /** how many batches are followed at once: each one is a replay of its own. */
  static final int AT_ONCE = Integer.getInteger("keytrace.threads", 3);
  private final RzxFile recording;
  private CodeMap map;
  private List<KeyWrite> writes;

  public KeyTrace(RzxFile recording) {
    this.recording = recording;
  }

  public KeyTrace(String recording) {
    this(new com.fpetrola.z80.ide.rzx.RzxParser().parseFile(recording));
  }

  static int[] candidates(List<KeyWrite> writes) {
    Set<Integer> bytes = new LinkedHashSet<>();
    Map<Integer, Set<Integer>> byPc = new HashMap<>();
    for (KeyWrite write : writes)
      if (write.self() && write.keys() != 0)
        for (int i = 0; i < write.width(); i++) {
          int cell = write.address() + i & 0xffff;
          bytes.add(cell);
          byPc.computeIfAbsent(write.pc(), pc -> new HashSet<>()).add(cell);
        }
    // a cell counts by the instruction moving the fewest cells that moves it: the ones only written in bulk (a buffer, a scroll) go last
    Map<Integer, Integer> bulk = new HashMap<>();
    byPc.values().forEach(cells -> cells.forEach(cell -> bulk.merge(cell, cells.size(), Math::min)));
    return bytes.stream().sorted(Comparator.comparingInt(bulk::get)).mapToInt(Integer::intValue).toArray();
  }

  /**
   * The bits of each of the {@code cells} the keys moved: what changed in it in the writes of its own
   * value that the keys reached. A pair written at once gives each of its bytes its own bits.
   */
  static int[] movedBits(List<KeyWrite> writes, int[] cells) {
    int[] moved = new int[0x10000];
    for (KeyWrite write : writes)
      if (write.self() && write.keys() != 0)
        for (int i = 0; i < write.width(); i++)
          moved[write.address() + i & 0xffff] |= (write.before() ^ write.after()) >> 8 * i & 0xff;
    return Arrays.stream(cells).map(cell -> moved[cell]).toArray();
  }

  private KeyFlow follow(boolean keepingWrites, int... cells) {
    if (map == null) {
      Z80Replay mapping = new Z80Replay(recording);
      map = new CodeMap(mapping.state());
      mapping.play(map);
    }
    Z80Replay following = new Z80Replay(recording);
    KeyFlow flow = new KeyFlow(following.state(), map, following::frame, cells, cells.length == 0 ? cells : movedBits(writes(), cells));
    if (!keepingWrites)
      flow.forgetWrites();
    following.play(flow);
    return flow;
  }

  /** every write to memory the keys reached, in the order they happened. */
  public List<KeyWrite> writes() {
    if (writes == null)
      writes = List.copyOf(follow(true).writes());
    return writes;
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
    List<int[]> batches = batches(cells);
    List<ScreenReach> reaches = new ArrayList<>();
    ForkJoinPool pool = new ForkJoinPool(Math.max(1, Math.min(AT_ONCE, batches.size())));
    try {
      pool.submit(() -> batches.parallelStream().map(replay).toList()).get().forEach(reaches::addAll);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException(e);
    } catch (ExecutionException e) {
      throw new IllegalStateException(e.getCause());
    } finally {
      pool.shutdown();
    }
    return new Reached(reaches, cells.length - batches.stream().mapToInt(batch -> batch.length).sum());
  }

  /** one more replay, looking at those bytes as each frame starts: {frame, value of each} where any had changed. */
  public List<int[]> held(int... cells) {
    Z80Replay replay = new Z80Replay(recording);
    List<int[]> held = new ArrayList<>();
    int[] memory = replay.state().getMemory().getData();
    replay.play(new ExecutionListener() {
      private int frame = -1;

      @Override
      public void beforeExecution(Instruction instruction) {
        if (replay.frame() == frame)
          return;
        frame = replay.frame();
        int[] now = new int[cells.length + 1];
        now[0] = frame;
        for (int i = 0; i < cells.length; i++)
          now[i + 1] = memory[cells[i] & 0xffff] & 0xff;
        if (held.isEmpty() || !Arrays.equals(held.get(held.size() - 1), 1, now.length, now, 1, now.length))
          held.add(now);
      }
    });
    return held;
  }

  public Reached screenReaches() {
    int[] cells = candidates(writes());
    map.joinOf(0); // the joins are worked out once, before the batches share the map
    return reached(cells, batch -> follow(false, batch).screenReaches());
  }
}
