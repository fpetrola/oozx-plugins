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

import com.fpetrola.oozx.rzx.PagedBanks;
import com.fpetrola.oozx.rzx.RecordingStart;
import com.fpetrola.z80.cpu.OOZ80;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.ide.rzx.RzxParser;
import com.fpetrola.z80.memory.Memory;
import com.fpetrola.z80.minizx.RZXPlayerIO;
import com.fpetrola.z80.minizx.emulation.DefaultEmulator;
import com.fpetrola.z80.minizx.emulation.MockedMemory;

import java.util.function.BooleanSupplier;

/**
 * The original game playing its recording on a bare OOZ80: 64K of memory, the recorded inputs,
 * no screen and no machine around it. What the trace hears of it is said by
 * {@link #listen}; the replay itself writes nothing anywhere.
 *
 * <p>A recording of a machine that pages its memory -a 128K- pages those 64K on OUT (7FFD) as the
 * machine does ({@link PagedBanks}). What follows memory by address -the trace, the labels of
 * {@link KeyFlow}- follows the address the processor sees: a bank paged in takes the place of the
 * one that left under the same addresses, and what was said of those addresses stays with them.
 */
public final class Z80Replay {
  private final RZXPlayerIO io = new RZXPlayerIO();
  private final State state;
  private final OOZ80 ooz80;
  private final int frames;
  /** -Dmax.frames=N: only the first N frames, so a long recording of a heavy game can be tried in a fraction of the time. */
  private final int cap;

  /** the memory of the machine: once the ROM is in, what is written below 4000 goes nowhere. */
  private static final class MemoryWithRom extends MockedMemory {
    private boolean romIn;

    private MemoryWithRom() {
      super(true);
    }

    @Override
    public void write(int address, int value) {
      if (!romIn || (address & 0xffff) >= 0x4000)
        super.write(address, value);
    }
  }

  public Z80Replay(String rzxPath) throws Exception {
    this(new RzxParser().parseFile(rzxPath), null, rzxPath);
  }

  /** a recording already in memory: what a recorder holds, copied so it no longer grows. */
  public Z80Replay(RzxFile recording) {
    this(recording, RecordingStart.of(recording));
  }

  /** the same, its start already read: reading it builds a whole machine, so who replays it many times reads it once. */
  Z80Replay(RzxFile recording, RecordingStart start) {
    this(recording, start, "a recording in memory");
  }

  /** the same, only its first frames. */
  Z80Replay(RzxFile recording, RecordingStart start, int frames) {
    this(recording, start, "a recording in memory", frames);
  }

  private Z80Replay(RzxFile recording, RecordingStart start, String name) {
    this(recording, start, name, Integer.getInteger("max.frames", Integer.MAX_VALUE));
  }

  private Z80Replay(RzxFile recording, RecordingStart start, String name, int most) {
    // el banco con el R que avisa su incremento: sin eso el rzx no avanza (ObservableRRegister)
    var bank = new com.fpetrola.z80.registers.DefaultRegisterBankFactory() {
      @Override
      protected com.fpetrola.z80.registers.Register createRRegister() {
        return new com.fpetrola.z80.minizx.emulation.ObservableRRegister();
      }
    }.createBank();
    MemoryWithRom memory = new MemoryWithRom();
    state = new State(io, bank, memory);
    io.setPc(state.getPc());
    io.setAcceptsInterrupt(state::isIff1);
    // Z80Factory no existe en alu: la CPU se arma a mano. Clone y prefetch van en false por el
    // constructor del fetcher: con el prefetch puesto, el fetcher adelanta instrucciones y los
    // oidos de la traza las ven fuera de orden.
    var factory = new com.fpetrola.z80.instructions.factory.DefaultInstructionFactory(state);
    ooz80 = new OOZ80(state, new com.fpetrola.z80.cpu.DefaultInstructionFetcher(state, factory, false, false),
        new com.fpetrola.z80.cpu.DefaultInstructionExecutor(state, false));
    ooz80.getInstructionFetcher().setClone(false);
    // the recording's start read by the emulator's own snapshot path (oozx-plugins), z80, szx or sna by its extension
    // with no start given it was read from a file, named by its path: a snapshot it leaves out is beside it
    if (start == null)
      start = RecordingStart.of(recording, new java.io.File(name));
    start.startOn(state);
    memory.romIn = true;
    io.setup(recording);
    PagedBanks banks = start.banks();
    if (banks != null)
      io.addOutListener((port, value) -> banks.out(port, value, state.getMemory().getData()));
    frames = recording.getInputRecordingBlock().frames.size();
    cap = Math.min(frames, most);
    System.out.println("RZX: " + name + " (" + frames + " frames"
        + (cap < frames ? ", analizando primeros " + cap : "") + ")");
  }

  /** a fresh {@link Tracer} hearing every instruction and every data access of this replay. */
  public TraceListener listen(boolean track) {
    Tracer.reset();
    Tracer.initDone();
    TraceListener listener = new TraceListener(state, io, track);
    if (!"false".equals(System.getProperty("z80.hook")))
      ooz80.getInstructionExecutor().setExecutionListener(listener);
    Memory memory = state.getMemory();
    hearReads(memory, listener);
    hearWrites(memory, listener, track);
    if (track)
      listener.initShadow(memory);
    return listener;
  }

  /**
   * en alu el listener perdio `delta`: la memoria siempre notifica con delta=0. Immediate operands
   * re-read their bytes inside [pc, pc+len) because DefaultMemory's disableReadListener is a no-op
   * (canDisable=false): they are part of the instruction encoding, not data -- the Java translation
   * folds them into code.
   */
  static void hearReads(Memory memory, TraceListener listener) {
    memory.addMemoryReadListener((address, value, fetching) -> {
      if (!listener.inExecution || (listener.suppress && !listener.block) || fetching != 0)
        return;
      int a = address;
      if (a >= listener.curPc && a < listener.curPc + listener.curLen) {
        if (listener.operandsRead)
          listener.read(a); // a drawing compiled into code (LD (HL),n): its operands are the graphic
        return;
      }
      if (a >= 0 && a <= 0xffff) {
        listener.read(a);
        if (listener.suppress)
          return;
        Tracer.rd(Tracer.currentPc, a, value);
        TrackLog.onRead(Tracer.currentPc, a);
      }
    });
  }

  static void hearWrites(Memory memory, TraceListener listener, boolean track) {
    memory.addMemoryWriteListener((address, value) -> {
      int a = address;
      if (a < 0 || a > 0xffff)
        return;
      if (track)
        listener.shadowMem[a] = value; // block copies included
      if (listener.inExecution && (!listener.suppress || listener.block))
        listener.write(a); // a block copy byte by byte: the frame's accesses want each one
      if (listener.inExecution && !listener.suppress) {
        Tracer.wr(Tracer.currentPc, a, value);
        TrackLog.onWrite(Tracer.currentPc, a);
      }
    });
  }

  /** the machine playing the recording, for whoever listens to it. */
  public State state() {
    return state;
  }

  /** the frame of the recording being played. */
  public int frame() {
    return io.getCurrentFrameIndex();
  }

  /** whether every frame so far read the ports as many times as the recorded one. */
  boolean exact() {
    return io.firstDesync < 0;
  }

  /** plays the recording to its end, or to the cap, telling {@code listener} each instruction. */
  public void play(com.fpetrola.z80.spy.ExecutionListener listener) {
    play(listener, () -> true);
  }

  /** the same, asking as each frame begins whether to go on. */
  void play(com.fpetrola.z80.spy.ExecutionListener listener, BooleanSupplier goOn) {
    int[] asked = {-1};
    boolean[] on = {true};
    ooz80.getInstructionExecutor().setExecutionListener(listener);
    DefaultEmulator emulator = new DefaultEmulator();
    emulator.setup(ooz80, -1, 1,
        i -> goesOn(asked, on, goOn) && io.getCurrentFrameIndex() < cap && state.getRunState() != State.RunState.STATE_STOPPED_BREAK,
        io.getInterruptionCondition()::test);
    try {
      emulator.emulate();
    } catch (RuntimeException e) {
      System.out.println("Run ended: " + e.getMessage());
    }
    if (listener instanceof TraceListener trace)
      trace.finish(); // the last frame is told too
  }

  private boolean goesOn(int[] asked, boolean[] on, BooleanSupplier goOn) {
    if (asked[0] != io.getCurrentFrameIndex()) {
      asked[0] = io.getCurrentFrameIndex();
      on[0] = goOn.getAsBoolean();
    }
    return on[0];
  }

  /** plays the recording to its end, or to the cap. */
  public void run(TraceListener listener) {
    long start = System.currentTimeMillis();
    DefaultEmulator emulator = new DefaultEmulator();
    emulator.setup(ooz80, -1, 1,
        i -> io.getCurrentFrameIndex() < cap && state.getRunState() != State.RunState.STATE_STOPPED_BREAK,
        io.getInterruptionCondition()::test);
    try {
      emulator.emulate();
    } catch (RuntimeException e) {
      System.out.println("Run ended: " + e.getMessage());
    }
    listener.finish(); // the last frame is told too
    System.out.println("Elapsed: " + (System.currentTimeMillis() - start) / 1000 + "s, frames: "
        + io.getCurrentFrameIndex() + "/" + frames + ", sites: " + listener.catalog.size());
  }

  /** the 64K as they stand now: right after construction, the cassette; after {@link #run}, the settled image. */
  public byte[] memoryImage() {
    byte[] image = new byte[0x10000];
    int[] data = state.getMemory().getData();
    for (int i = 0; i < image.length; i++)
      image[i] = (byte) data[i];
    return image;
  }
}
