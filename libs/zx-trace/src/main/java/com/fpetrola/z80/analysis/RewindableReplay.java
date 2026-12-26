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
import com.fpetrola.z80.cpu.DefaultInstructionExecutor;
import com.fpetrola.z80.cpu.DefaultInstructionFetcher;
import com.fpetrola.z80.cpu.IO;
import com.fpetrola.z80.cpu.OOZ80;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.ide.rzx.InputRecordingBlock;
import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.instructions.factory.DefaultInstructionFactory;
import com.fpetrola.z80.minizx.emulation.MockedMemory;
import com.fpetrola.z80.minizx.emulation.ObservableRRegister;
import com.fpetrola.z80.registers.DefaultRegisterBankFactory;
import com.fpetrola.z80.registers.Register;
import com.fpetrola.z80.registers.RegisterName;
import com.fpetrola.z80.spy.ObservableRegister;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.function.BooleanSupplier;

/**
 * A recording on a bare processor, as {@link Z80Replay}, that can be kept and taken back to as any frame begins. The first
 * time through notes what port each frame read and what it answered; from then on each read is given what that port answered
 * in that frame, so a change that alters how many times the game reads does not move the keys to another half row.
 */
final class RewindableReplay implements IO {
  private static final RegisterName[] REGISTERS = {RegisterName.AF, RegisterName.BC, RegisterName.DE, RegisterName.HL, RegisterName.AFx,
      RegisterName.BCx, RegisterName.DEx, RegisterName.HLx, RegisterName.IX, RegisterName.IY, RegisterName.PC, RegisterName.SP,
      RegisterName.I, RegisterName.R, RegisterName.MEMPTR};

  /** once the ROM is in, what is written below 4000 goes nowhere. */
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

  /** The machine as a frame begins, before its interrupt goes in. */
  record Moment(int frame, int fetched, byte[] memory, int[] registers, boolean iff1, boolean iff2, boolean halted, boolean flagQ, boolean pendingEI,
                State.InterruptionMode mode, PagedBanks banks, byte lastRead, Map<Integer, Integer> byPort) {
  }

  private final BooleanSupplier goOn;
  private final State state;
  private final OOZ80 cpu;
  private final int[] data;
  private final List<InputRecordingBlock.Frame> frames;
  private final Register[] registers;
  private PagedBanks banks;
  private int frame, fetches, began, length, reads;
  private byte lastRead;
  /** of each frame, the ports read in order and what each answered; null past what was noted. */
  private final int[][] ports, values;
  private int[] portsNow = new int[64], valuesNow = new int[64];
  private boolean noting = true, keysLetGo;
  private Map<Integer, Integer> byPort = new HashMap<>();
  /** how far each port got in what it answers this frame. */
  private final Map<Integer, Integer> portAt = new HashMap<>();
  private final int[] writes = new int[0x10000];
  /** what is owed to a cell: added as soon as the game writes it, as if it had written another value; -1 when nothing is. */
  private int owedTo = -1, owed, owedWrites;
  private boolean owedWritten, owedToAWord;

  RewindableReplay(RzxFile recording, RecordingStart start, int upTo, BooleanSupplier goOn) {
    this.goOn = goOn;
    var bank = new DefaultRegisterBankFactory() {
      @Override
      protected Register createRRegister() {
        return new ObservableRRegister();
      }
    }.createBank();
    MemoryWithRom memory = new MemoryWithRom();
    state = new State(this, bank, memory);
    cpu = new OOZ80(state, new DefaultInstructionFetcher(state, new DefaultInstructionFactory(state), false, false), new DefaultInstructionExecutor(state, false));
    cpu.getInstructionFetcher().setClone(false);
    start.startOn(state);
    memory.romIn = true;
    banks = start.banks();
    data = memory.getData();
    frames = recording.getInputRecordingBlock().frames;
    int noted = Math.min(upTo, frames.size()) + 1;
    ports = new int[noted][];
    values = new int[noted][];
    registers = Arrays.stream(REGISTERS).map(state::getRegister).toArray(Register[]::new);
    ObservableRegister r = (ObservableRegister) state.getRegisterR();
    r.addRegisterWriteListener((value, increment) -> {
      if (increment)
        fetches++;
    });
    r.setListening(true);
    memory.addMemoryWriteListener((address, value) -> {
      writes[address & 0xffff]++;
      if ((address & 0xffff) == owedTo)
        owedWritten = true;
    });
    length = frames.get(0).fetchCounter;
  }

  int frames() {
    return frames.size();
  }

  int read(int cell) {
    return data[cell];
  }

  void add(int cell, int sum) {
    data[cell] = data[cell] + sum & 0xff;
  }

  /** The same to the cell and the one after it, that is its high byte. */
  void addToWord(int cell, int sum) {
    addToWord(data, cell, sum);
  }

  static void addToWord(int[] memory, int cell, int sum) {
    int word = (memory[cell] & 0xff | (memory[cell + 1] & 0xff) << 8) + sum;
    memory[cell] = word & 0xff;
    memory[cell + 1] = word >> 8 & 0xff;
  }

  /** Adds to the cell -or to the word it is the low byte of- right after the game next writes it. */
  void addOnceWritten(int cell, int sum, boolean word) {
    owedToAWord = word;
    owedTo = cell;
    owed = sum;
    owedWrites = writes[cell];
    owedWritten = false;
  }

  /** How many times the game wrote the cell since this began. */
  int writes(int cell) {
    return writes[cell];
  }

  void letGoOfTheKeys(boolean letGo) {
    keysLetGo = letGo;
  }

  private void step() {
    cpu.execute();
    if (owedWritten) {
      if (owedToAWord)
        addToWord(owedTo, owed);
      else
        add(owedTo, owed);
      writes[owedTo] = owedWrites;
      owedTo = -1;
      owedWritten = false;
    }
  }

  @Override
  public int in(int port) {
    port &= 0xffff;
    byte value;
    if (noting) {
      byte[] answers = frames.get(frame).returnValues;
      value = reads < answers.length ? lastRead = answers[reads] : lastRead;
      if (reads == portsNow.length) {
        portsNow = Arrays.copyOf(portsNow, 2 * reads);
        valuesNow = Arrays.copyOf(valuesNow, 2 * reads);
      }
      portsNow[reads] = port;
      valuesNow[reads++] = value;
      byPort.put(port, (int) value);
      return value;
    }
    int[] read = ports[frame], answered = values[frame];
    int at = portAt.getOrDefault(port, 0);
    while (at < read.length && read[at] != port)
      at++;
    if (at < read.length) {
      value = (byte) answered[at];
      portAt.put(port, at + 1);
      byPort.put(port, (int) value);
      lastRead = value;
    } else {
      portAt.put(port, at);
      value = (byte) (int) byPort.getOrDefault(port, (int) lastRead);
    }
    return keysLetGo ? letGo(port, value) : value;
  }

  @Override
  public void out(int port, int value) {
    if (banks != null)
      banks.out(port, value, data);
  }

  private static byte letGo(int port, byte value) {
    return (byte) ((port & 1) == 0 ? value | 0x1f : (port & 0x21) == 1 && (value & 0xE0) == 0 ? 0 : value);
  }

  private static boolean pressed(int port, int value) {
    return (port & 1) == 0 ? (value & 0x1f) != 0x1f : (port & 0x21) == 1 && (value & 0xE0) == 0 && (value & 0x1f) != 0;
  }

  /** Whether the game read a key pressed in that frame. */
  boolean readsAKey(int frame) {
    for (int k = 0; k < ports[frame].length; k++)
      if (pressed(ports[frame][k], values[frame][k]))
        return true;
    return false;
  }

  /** In which of the first frames a key is held, by the last each port answered: many games do not read in every frame. */
  boolean[] held(int upTo) {
    return held(ports, values, upTo);
  }

  /** What a port answered over ten frames ago no longer counts. */
  static boolean[] held(int[][] ports, int[][] values, int upTo) {
    boolean[] held = new boolean[upTo];
    Map<Integer, int[]> last = new HashMap<>();
    for (int f = 0; f < upTo; f++) {
      if (ports[f] != null)
        for (int k = 0; k < ports[f].length; k++)
          last.put(ports[f][k], new int[]{values[f][k], f});
      for (Map.Entry<Integer, int[]> e : last.entrySet())
        if (f - e.getValue()[1] <= 10 && pressed(e.getKey(), e.getValue()[0]))
          held[f] = true;
    }
    return held;
  }

  /** Plays until that frame is about to begin; false when the processor stopped or the recording ran out. */
  boolean playTo(int until) {
    while (true) {
      if (fetches - began + 1 > length) {
        if (!goOn.getAsBoolean())
          throw new CancellationException("told not to go on");
        if (frame + 1 >= until)
          return true;
        if (!nextFrame())
          return false;
        state.setINTLine(true);
        step();
        state.setINTLine(false);
      } else
        step();
      if (state.getRunState() == State.RunState.STATE_STOPPED_BREAK)
        return false;
    }
  }

  private boolean nextFrame() {
    if (noting)
      note();
    reads = 0;
    portAt.clear();
    if (++frame >= frames.size())
      return false;
    length = frames.get(frame).fetchCounter;
    began = fetches + (state.isIff1() ? 1 : 0);
    return true;
  }

  private void note() {
    ports[frame] = Arrays.copyOf(portsNow, reads);
    values[frame] = Arrays.copyOf(valuesNow, reads);
  }

  /** The first time through is over: what the last frame read is still to be noted. */
  void noted() {
    note();
    noting = false;
  }

  /** Only between frames, after {@link #playTo}. */
  Moment moment() {
    byte[] memory = new byte[0x10000];
    for (int i = 0; i < memory.length; i++)
      memory[i] = (byte) data[i];
    return new Moment(frame, fetches - began, memory, Arrays.stream(registers).mapToInt(Register::read).toArray(), state.isIff1(), state.isIff2(), state.isHalted(),
        state.isFlagQ(), state.isPendingEI(), state.getInterruptionMode(), banks == null ? null : banks.copy(), lastRead, new HashMap<>(byPort));
  }

  void backTo(Moment moment) {
    owedTo = -1;
    owedWritten = false;
    frame = moment.frame;
    for (int i = 0; i < 0x10000; i++)
      data[i] = moment.memory[i] & 0xff;
    for (int k = 0; k < registers.length; k++)
      registers[k].write(moment.registers[k]);
    state.setIff1(moment.iff1);
    state.setIff2(moment.iff2);
    state.setHalted(moment.halted);
    state.setFlagQ(moment.flagQ);
    state.setIntMode(moment.mode);
    state.setINTLine(false);
    state.setPendingEI(moment.pendingEI);
    banks = moment.banks == null ? null : moment.banks.copy();
    lastRead = moment.lastRead;
    byPort = new HashMap<>(moment.byPort);
    portAt.clear();
    reads = 0;
    fetches = 0;
    began = -moment.fetched;
    length = frames.get(frame).fetchCounter;
    keysLetGo = false;
  }

  /** The pixels of the screen that is seen, without colours. */
  long[] screen() {
    long[] screen = new long[ScreenShift.WORDS];
    for (int y = 0; y < 192; y++) {
      int row = (y & 0xC0) << 5 | (y & 7) << 8 | (y & 0x38) << 2;
      for (int column = 0; column < 32; column++) {
        int bits = banks == null ? data[0x4000 + row + column] : banks.screenByte(row + column, data);
        screen[y * 4 + (column >> 3)] |= (long) bits << 56 - (column & 7) * 8;
      }
    }
    return screen;
  }
}
