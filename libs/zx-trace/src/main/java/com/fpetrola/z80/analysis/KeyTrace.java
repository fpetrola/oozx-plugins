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
import com.fpetrola.z80.method.Keys;
import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.method.Trace.Played;
import com.fpetrola.z80.method.Trace.Landed;
import com.fpetrola.z80.method.Trace.ScreenReach;
import com.fpetrola.z80.registers.RegisterName;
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
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.function.BooleanSupplier;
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
  private final BooleanSupplier goOn;
  private RecordingStart start;
  private CodeMap map;
  private List<KeyWrite> writes;

  public KeyTrace(RzxFile recording) {
    this(recording, () -> true);
  }

  /** {@code goOn} is asked at every frame replayed; once it says no, what was asked for ends in a {@link CancellationException}. */
  public KeyTrace(RzxFile recording, BooleanSupplier goOn) {
    this.recording = recording;
    this.goOn = goOn;
  }

  public KeyTrace(String recording) {
    this(new com.fpetrola.z80.ide.rzx.RzxParser().parseFile(recording));
    recordedFile = new java.io.File(recording);
  }

  /** Where the recording was read from, if it was: a snapshot it leaves out is looked for beside it. */
  private java.io.File recordedFile;

  /** The game at the start of the recording, read once for all the replays. */
  private synchronized Z80Replay replay() {
    if (start == null)
      start = RecordingStart.of(recording, recordedFile);
    return new Z80Replay(recording, start);
  }

  private void play(Z80Replay replay, ExecutionListener listener) {
    replay.play(listener, goOn);
    if (!goOn.getAsBoolean())
      throw new CancellationException("told not to go on");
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
      Z80Replay mapping = replay();
      map = new CodeMap(mapping.state());
      play(mapping, map);
    }
    Z80Replay following = replay();
    KeyFlow flow = new KeyFlow(following.state(), map, following::frame, cells, cells.length == 0 ? cells : movedBits(writes(), cells));
    if (!keepingWrites)
      flow.forgetWrites();
    play(following, flow);
    return flow;
  }

  /** every write to memory the keys reached, in the order they happened. */
  public List<KeyWrite> writes() {
    if (writes == null)
      writes = List.copyOf(follow(true).writes());
    return writes;
  }

  /** what the batches reached, how many cells were left out, and where what they brought with no axis landed: {@link Landed}. */
  public record Reached(List<ScreenReach> reaches, int unexamined, List<Landed> landed) {
    public Reached(List<ScreenReach> reaches, int unexamined) {
      this(reaches, unexamined, List.of());
    }
  }

  static List<int[]> batches(int[] cells) {
    List<int[]> batches = new ArrayList<>();
    for (int from = 0; from < cells.length && batches.size() < MAX_BATCHES; from += KeyFlow.PLACES)
      batches.add(Arrays.copyOfRange(cells, from, Math.min(cells.length, from + KeyFlow.PLACES)));
    return batches;
  }

  static Reached reached(int[] cells, Function<int[], List<ScreenReach>> replay) {
    return followed(cells, batch -> new Reached(replay.apply(batch), 0));
  }

  /** each batch replayed at the same time as the others; their reaches and landings joined in the order of the batches. */
  static Reached followed(int[] cells, Function<int[], Reached> replay) {
    List<int[]> batches = batches(cells);
    List<ScreenReach> reaches = new ArrayList<>();
    List<Landed> landed = new ArrayList<>();
    ForkJoinPool pool = new ForkJoinPool(Math.max(1, Math.min(AT_ONCE, batches.size())));
    try {
      for (Reached each : pool.submit(() -> batches.parallelStream().map(replay).toList()).get()) {
        reaches.addAll(each.reaches());
        landed.addAll(each.landed());
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException(e);
    } catch (ExecutionException e) {
      if (e.getCause() instanceof CancellationException stopped)
        throw stopped;
      throw new IllegalStateException(e.getCause());
    } finally {
      pool.shutdown();
    }
    return new Reached(reaches, cells.length - batches.stream().mapToInt(batch -> batch.length).sum(), landed);
  }

  /** one more replay, looking at those bytes as each frame starts: {frame, value of each} where any had changed. */
  public List<int[]> held(int... cells) {
    Z80Replay replay = replay();
    List<int[]> held = new ArrayList<>();
    int[] memory = replay.state().getMemory().getData();
    play(replay, new ExecutionListener() {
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

  /** one more replay: every frame as it began, with the keys the game was told were held during the one before. */
  public List<Played> played(int... cells) {
    Z80Replay replay = replay();
    Frames frames = new Frames();
    int[] memory = replay.state().getMemory().getData();
    play(replay, new ExecutionListener() {
      private int frame = -1, port = -1, into;

      @Override
      public void beforeExecution(Instruction instruction) {
        if (replay.frame() != frame) {
          frame = replay.frame();
          frames.begin(Arrays.stream(cells).map(cell -> memory[cell & 0xffff] & 0xff).toArray());
        }
        int pc = replay.state().getPc().read() & 0xffff, opcode = memory[pc] & 0xff, next = memory[pc + 1 & 0xffff] & 0xff;
        port = -1;
        if (opcode == 0xDB) {
          port = register(RegisterName.A) << 8 | next;
          into = 7;
        } else if (opcode == 0xED && (next & 0xC7) == 0x40 && next != 0x70) {
          port = register(RegisterName.B) << 8 | register(RegisterName.C);
          into = next >> 3 & 7;
        }
      }

      @Override
      public void afterExecution(Instruction instruction) {
        if (port >= 0)
          frames.in(port, register(IN_R[into]));
      }

      private int register(RegisterName name) {
        return replay.state().getRegister(name).read() & 0xff;
      }
    });
    return frames.played();
  }

  /** The frames as they begin, and the reads of the ports in each: what a frame was told comes with the next one. */
  static final class Frames {
    private final List<Played> played = new ArrayList<>();
    private long held;
    /** the first frame has none before it to say the keys went unread: it counts as read. */
    private boolean read = true;

    void begin(int[] cells) {
      played.add(new Played(held, cells, read));
      held = 0;
      read = false;
    }

    void in(int port, int value) {
      held |= Keys.seen(port, value);
      read |= Keys.read(port, value);
    }

    List<Played> played() {
      return played;
    }
  }

  private static final RegisterName[] IN_R = {RegisterName.B, RegisterName.C, RegisterName.D, RegisterName.E,
      RegisterName.H, RegisterName.L, null, RegisterName.A};

  public Reached screenReaches() {
    int[] cells = candidates(writes());
    map.joinOf(0); // the joins are worked out once, before the batches share the map
    return followed(cells, batch -> {
      KeyFlow flow = follow(false, batch);
      return new Reached(flow.screenReaches(), 0, flow.landed());
    });
  }
}
