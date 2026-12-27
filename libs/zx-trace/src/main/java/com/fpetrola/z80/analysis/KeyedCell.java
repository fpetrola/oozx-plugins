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

import com.fpetrola.oozx.rzx.RecordingStart;
import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.instructions.types.Instruction;
import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.spy.ExecutionListener;

import java.util.BitSet;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.function.BooleanSupplier;

/**
 * A byte the keys moved by itself, and how: its steps, how many were small, up and down, how many values it took, and the
 * steps up and down with one key alone pressed. The writes are counted as they happen and none is kept.
 */
record KeyedCell(int address, int steps, int small, int up, int down, int values, int[] upBy, int[] downBy) {
  private static final int KEYS = 64, AT_ONCE = 4096, SMALL = 8;

  /** What is known of a byte so far. */
  private static final class Counting {
    private int steps, small, up, down;
    private final BitSet values = new BitSet(256);
    private final int[] upBy = new int[KEYS], downBy = new int[KEYS];

    private void step(int from, int to, int key) {
      values.set(from);
      values.set(to);
      int step = (byte) (to - from);
      if (step == 0)
        return;
      steps++;
      if (Math.abs(step) <= SMALL)
        small++;
      if (step > 0)
        up++;
      else
        down++;
      if (key >= 0)
        (step > 0 ? upBy : downBy)[key]++;
    }
  }

  /** The cells, in the order they were first moved; and those each instruction moves. */
  static final class Counts {
    private final Map<Integer, Counting> cells = new LinkedHashMap<>();
    private final Map<Integer, Set<Integer>> byPc = new HashMap<>();
    private final boolean fromAnywhere;

    /** @param fromAnywhere whether the writes that do not come from the cell's own value count too, but those on the screen */
    Counts(boolean fromAnywhere) {
      this.fromAnywhere = fromAnywhere;
    }

    void take(List<KeyWrite> writes) {
      for (KeyWrite write : writes)
        if ((write.self() || fromAnywhere) && write.keys() != 0)
          for (int i = 0; i < write.width(); i++) {
            int cell = write.address() + i & 0xffff;
            if (fromAnywhere && cell >= 0x4000 && cell < 0x5b00)
              continue;
            byPc.computeIfAbsent(write.pc(), pc -> new HashSet<>()).add(cell);
            cells.computeIfAbsent(cell, k -> new Counting())
                .step(write.before() >> 8 * i & 0xff, write.after() >> 8 * i & 0xff, write.onlyPressedKey());
          }
    }

    /** Those only written in bulk go last, as in {@link KeyTrace#candidates}. */
    List<KeyedCell> cells() {
      Map<Integer, Integer> bulk = new HashMap<>();
      byPc.values().forEach(moved -> moved.forEach(cell -> bulk.merge(cell, moved.size(), Math::min)));
      return cells.entrySet().stream().sorted(Comparator.comparingInt(e -> bulk.get(e.getKey()))).map(e -> {
        Counting it = e.getValue();
        return new KeyedCell(e.getKey(), it.steps, it.small, it.up, it.down, it.values.cardinality(), it.upBy, it.downBy);
      }).toList();
    }
  }

  /** What following the keys told: the cells they move by themselves, and those they write from anywhere. */
  record Moved(List<KeyedCell> own, List<KeyedCell> fromAnywhere, KeyFlowByLaps flow) {
  }

  /** The code of the first frames of a recording, mapped in a replay of them. */
  static CodeMap map(RzxFile recording, RecordingStart start, int frames, BooleanSupplier goOn) {
    Z80Replay mapping = new Z80Replay(recording, start, frames);
    CodeMap map = new CodeMap(mapping.state());
    play(mapping, map, goOn);
    return map;
  }

  /**
   * The cells the keys move in the first frames of a recording, in another replay of them.
   *
   * @param memoryByLaps as in {@link KeyFlowByLaps}
   * @param labelled     the same: with cells here, only those are told
   */
  static Moved of(RzxFile recording, RecordingStart start, int frames, CodeMap map, boolean memoryByLaps, int[] labelled, BooleanSupplier goOn) {
    Z80Replay following = new Z80Replay(recording, start, frames);
    KeyFlowByLaps flow = new KeyFlowByLaps(following.state(), map, following::frame, memoryByLaps, labelled);
    Counts own = new Counts(false), fromAnywhere = new Counts(true);
    List<KeyWrite> writes = flow.writes();
    ExecutionListener listener = new ExecutionListener() {
      @Override
      public void beforeExecution(Instruction instruction) {
        flow.beforeExecution(instruction);
      }

      @Override
      public void afterExecution(Instruction instruction) {
        flow.afterExecution(instruction);
        if (writes.size() >= AT_ONCE)
          take();
      }

      private void take() {
        own.take(writes);
        fromAnywhere.take(writes);
        writes.clear();
      }
    };
    play(following, listener, goOn);
    own.take(writes);
    fromAnywhere.take(writes);
    return new Moved(own.cells(), fromAnywhere.cells(), flow);
  }

  private static void play(Z80Replay replay, ExecutionListener listener, BooleanSupplier goOn) {
    replay.play(listener, goOn);
    if (!goOn.getAsBoolean())
      throw new CancellationException("told not to go on");
  }

  /** The keys, a bit each, that take it up -or down- by the same rule: three steps or more, and at least two to one that way. */
  long keysOneWay(boolean upwards) {
    int[] one = upwards ? upBy : downBy, other = upwards ? downBy : upBy;
    long keys = 0;
    for (int key = 0; key < one.length; key++)
      if (one[key] >= 3 && one[key] >= 2 * other[key])
        keys |= 1L << key;
    return keys;
  }

  /** The keys that moved it at all. */
  long keysAtAll() {
    long keys = 0;
    for (int key = 0; key < upBy.length; key++)
      if (upBy[key] + downBy[key] > 0)
        keys |= 1L << key;
    return keys;
  }

  /** How surely one key takes it up and another down: the fewer steps of the two, each key at least two to one its way; 0 if none does. */
  int upAndDownByKeys() {
    int most = 0, least = 0;
    for (int key = 0; key < upBy.length; key++) {
      int a = upBy[key], b = downBy[key];
      if (a >= 3 && a >= 2 * b)
        most = Math.max(most, a);
      if (b >= 3 && b >= 2 * a)
        least = Math.max(least, b);
    }
    return Math.min(most, least);
  }

  int upAndDown() {
    return Math.min(up, down);
  }
}
