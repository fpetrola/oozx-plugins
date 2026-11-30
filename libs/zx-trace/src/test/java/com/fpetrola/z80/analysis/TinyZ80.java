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

import com.fpetrola.z80.cpu.IO;
import com.fpetrola.z80.cpu.OOZ80;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.minizx.emulation.MockedMemory;
import com.fpetrola.z80.registers.RegisterName;
import com.fpetrola.z80.spy.ExecutionListener;

import java.util.function.IntUnaryOperator;

/**
 * A program of a few bytes on a bare processor, with a keyboard that answers what the test says:
 * the smallest machine a technique over a run can be tried on. Each {@link #run} is a frame: the
 * program runs until it comes back to its first byte, as a game's loop does, or to a HALT, after
 * which the next frame starts it again.
 */
final class TinyZ80 {
  static final int ORIGIN = 0x8000, STACK = 0xFF00;
  final State state;
  final OOZ80 cpu;
  private IntUnaryOperator keyboard = port -> 0xff;
  private final java.util.Set<Integer> interruptsAt = new java.util.HashSet<>();
  int frame;

  TinyZ80(int... program) {
    IO io = new IO() {
      public int in(int port) {
        return keyboard.applyAsInt(port);
      }

      public void out(int port, int value) {
      }
    };
    state = new State(io, new MockedMemory(true));
    var factory = new com.fpetrola.z80.instructions.factory.DefaultInstructionFactory(state);
    cpu = new OOZ80(state, new com.fpetrola.z80.cpu.DefaultInstructionFetcher(state, factory, false, false),
        new com.fpetrola.z80.cpu.DefaultInstructionExecutor(state, false));
    cpu.getInstructionFetcher().setClone(false);
    load(ORIGIN, program);
    state.getRegister(RegisterName.PC).write(ORIGIN);
    state.getRegister(RegisterName.SP).write(STACK);
  }

  TinyZ80 load(int at, int... bytes) {
    int[] data = state.getMemory().getData();
    for (int i = 0; i < bytes.length; i++)
      data[at + i] = bytes[i] & 0xff;
    return this;
  }

  TinyZ80 listen(ExecutionListener listener) {
    cpu.getInstructionExecutor().setExecutionListener(listener);
    return this;
  }

  /** the keyboard for the next runs: what a port answers. */
  TinyZ80 keys(IntUnaryOperator answer) {
    keyboard = answer;
    return this;
  }

  /** the addresses where an interrupt lands each time the program gets there: before the instruction there, after the HALT if it is one. */
  TinyZ80 interruptsAt(int... addresses) {
    for (int address : addresses)
      interruptsAt.add(address);
    return this;
  }

  private void interrupt() {
    int sp = state.getRegister(RegisterName.SP).read();
    cpu.interruption();
    for (int steps = 0; steps < 10000 && state.getRegister(RegisterName.SP).read() != sp; steps++)
      cpu.execute();
  }

  /** the program from its first byte to its HALT: one frame. */
  TinyZ80 run() {
    int[] data = state.getMemory().getData();
    for (int steps = 0; steps < 10000; steps++) {
      int pc = state.getPc().read();
      if (interruptsAt.contains(pc)) {
        if (data[pc] == 0x76)
          cpu.execute();
        interrupt();
      } else if (data[pc] == 0x76)
        break;
      cpu.execute();
      if (state.getPc().read() == ORIGIN)
        break;
    }
    if (data[state.getPc().read()] == 0x76) {
      state.getRegister(RegisterName.PC).write(ORIGIN);
      state.getRegister(RegisterName.SP).write(STACK);
    }
    frame++;
    return this;
  }

  int peek(int address) {
    return state.getMemory().getData()[address];
  }
}
