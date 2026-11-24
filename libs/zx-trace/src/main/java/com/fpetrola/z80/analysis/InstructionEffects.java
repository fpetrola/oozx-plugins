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

import com.fpetrola.z80.cpu.State;

import java.util.ArrayList;
import java.util.List;

/**
 * What one instruction did to memory while it ran: the bytes it read, with their values, and the
 * bytes it stored, with the value each held before. Kept beside a mirror of memory, so that the
 * value before a store is known without asking the machine.
 */
final class InstructionEffects {
  final int[] mirror = new int[0x10000];
  /** {address, value} read, in order; the instruction's own bytes included. */
  final List<int[]> reads = new ArrayList<>();
  /** {address, value, value before}, in order. */
  final List<int[]> stores = new ArrayList<>();
  private boolean inside;
  private int pc, length;

  InstructionEffects(State state) {
    int[] data = state.getMemory().getData();
    System.arraycopy(data, 0, mirror, 0, Math.min(data.length, mirror.length));
    state.getMemory().addMemoryReadListener((address, value, fetching) -> {
      if (inside && fetching == 0 && address >= 0 && address <= 0xffff)
        reads.add(new int[]{address, value & 0xff});
    });
    state.getMemory().addMemoryWriteListener((address, value) -> {
      if (address < 0 || address > 0xffff)
        return;
      if (inside)
        stores.add(new int[]{address, value & 0xff, mirror[address]});
      mirror[address] = value & 0xff;
    });
  }

  void begin(int pc, int length) {
    this.pc = pc;
    this.length = length;
    reads.clear();
    stores.clear();
    inside = true;
  }

  void end() {
    inside = false;
  }

  /** whether a read was of the instruction's own bytes: an immediate, not data. */
  boolean ofTheInstruction(int[] read) {
    return read[0] >= pc && read[0] < pc + length;
  }

  /** the reads of data, those outside the instruction's own bytes. */
  List<int[]> dataReads() {
    List<int[]> data = new ArrayList<>();
    for (int[] read : reads)
      if (!ofTheInstruction(read))
        data.add(read);
    return data;
  }
}
