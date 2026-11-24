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
import com.fpetrola.z80.instructions.impl.Ex;
import com.fpetrola.z80.instructions.impl.Exx;
import com.fpetrola.z80.instructions.impl.Ld;
import com.fpetrola.z80.instructions.impl.Pop;
import com.fpetrola.z80.instructions.impl.Push;
import com.fpetrola.z80.instructions.types.Instruction;
import com.fpetrola.z80.method.Trace.Placed;
import com.fpetrola.z80.opcodeinfo.Channels;
import com.fpetrola.z80.opcodeinfo.Z80OpcodeInfo;
import com.fpetrola.z80.spy.ExecutionListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;

/**
 * WHERE A DRAWING COMES FROM, on two planes. What a value is made of: every register and every byte
 * carries the cells it came from -a cell read adds itself and what made it; the address a register
 * is loaded from adds what made it, so a table entry carries its index; the address a byte is stored
 * at does not, that is where it went-. Where a byte was put: what made the
 * address it was stored at; a copy, by a block move or by a load and a store, keeps where the byte
 * copied was put, so a drawing copied from a buffer to the screen is still placed by what placed it
 * in the buffer. Each cell goes with the value it had when it was read -a buffer copied later is
 * still placed by the values that placed it-, and only {@link #KEPT} are kept: the cells read by the
 * instruction first, then those of its values, then those of its address, then what made what it read.
 *
 * <p>What it leaves is every write to the screen put where a watched cell says ({@link Placed}), and
 * what each cell was ever made of: the cells of the values stored in it, and of the addresses it was
 * read through -a table entry read at an index is made of the index-.
 */
public final class PlaceFlow implements ExecutionListener {
  static final int KEPT = 16;
  private static final int SLOTS = Channels.REG_SLOTS;
  private static final int[] NONE = {};
  private static final int[][] SWAPS = {{Channels.R_B, Channels.R_BX}, {Channels.R_C, Channels.R_CX},
      {Channels.R_D, Channels.R_DX}, {Channels.R_E, Channels.R_EX}, {Channels.R_H, Channels.R_HX}, {Channels.R_L, Channels.R_LX}};

  private final State state;
  private final IntSupplier frame;
  private final int[] watched;
  private final InstructionEffects effects;
  private final Map<Integer, Z80OpcodeInfo> catalog = new HashMap<>();
  private final int[][] regCells = new int[SLOTS][], memCells = new int[0x10000][];
  private final int[][] regPut = new int[SLOTS][], memPut = new int[0x10000][];
  private final int[][] madeOf = new int[0x10000][];
  private final List<Placed> placed = new ArrayList<>();
  private int pc;

  public PlaceFlow(State state, IntSupplier frame, int... watched) {
    this.state = state;
    this.frame = frame;
    this.watched = watched.clone();
    Arrays.sort(this.watched);
    this.effects = new InstructionEffects(state);
    Arrays.fill(regCells, NONE);
    Arrays.fill(memCells, NONE);
    Arrays.fill(regPut, NONE);
    Arrays.fill(memPut, NONE);
    Arrays.fill(madeOf, NONE);
  }

  /** every write to the screen a watched cell reached, in the order they happened. */
  public List<Placed> placements() {
    return placed;
  }

  /** cell -> the cells it was ever made of. */
  public Map<Integer, int[]> madeOf() {
    Map<Integer, int[]> out = new HashMap<>();
    for (int cell = 0; cell < madeOf.length; cell++)
      if (madeOf[cell].length > 0)
        out.put(cell, Arrays.stream(madeOf[cell]).map(c -> c >>> 8).toArray());
    return out;
  }

  @Override
  public void beforeExecution(Instruction instruction) {
    pc = state.getPc().read();
    effects.begin(pc, Math.max(1, instruction.getLength()));
  }

  @Override
  public void afterExecution(Instruction instruction) {
    effects.end();
    Z80OpcodeInfo info = catalog.computeIfAbsent(pc, k -> Z80OpcodeInfo.of(instruction));
    if (instruction instanceof Exx)
      swap(SWAPS);
    else if (instruction instanceof Ex && effects.stores.isEmpty() && writes(info, Channels.R_D) && writes(info, Channels.R_H))
      swap(new int[][]{{Channels.R_D, Channels.R_H}, {Channels.R_E, Channels.R_L}});
    else if (info.bulk)
      copy();
    else if (!movedAPair(info, instruction))
      flow(info, instruction instanceof Ld);
  }

  private static boolean writes(Z80OpcodeInfo info, int slot) {
    for (int s : info.writeSlots)
      if (s == slot)
        return true;
    return false;
  }

  private void swap(int[][] pairs) {
    for (int[] pair : pairs)
      for (int[][] plane : new int[][][]{regCells, regPut}) {
        int[] cells = plane[pair[0]];
        plane[pair[0]] = plane[pair[1]];
        plane[pair[1]] = cells;
      }
  }

  /** a block copy: each byte stored is what it came from, and where it was put. */
  private void copy() {
    List<int[]> data = effects.dataReads();
    for (int i = 0; i < effects.stores.size(); i++) {
      int from = i < data.size() ? data.get(i)[0] : -1;
      store(effects.stores.get(i)[0], from < 0 ? NONE : memCells[from], from < 0 ? NONE : memPut[from]);
    }
  }

  /** made of every value and address read; put where the address registers say, or where a loaded byte was. */
  private static final int[][] PAIRS = {{Channels.R_B, Channels.R_C}, {Channels.R_D, Channels.R_E},
      {Channels.R_H, Channels.R_L}, {Channels.R_IXH, Channels.R_IXL}, {Channels.R_IYH, Channels.R_IYL}};

  /** the pair whose two halves are among the slots, as {high, low}; null when there is none. */
  private static int[] pairIn(int[] slots, int mask) {
    for (int[] pair : PAIRS) {
      boolean high = false, low = false;
      for (int slot : slots)
        if (slot < SLOTS && (mask >> slot & 1) == 1) {
          high |= slot == pair[0];
          low |= slot == pair[1];
        }
      if (high && low)
        return pair;
    }
    return null;
  }

  /**
   * A pair moved whole between registers and two bytes -PUSH, POP, LD (nn),rr, LD rr,(nn)-: each byte
   * goes with its own half, the low one at the lower address. False when the instruction is not that.
   */
  private boolean movedAPair(Z80OpcodeInfo info, Instruction instruction) {
    if (!(instruction instanceof Ld || instruction instanceof Push || instruction instanceof Pop))
      return false;
    int[] address = NONE;
    for (int slot : info.readSlots)
      if (slot < SLOTS && (info.addrReads >> slot & 1) == 1)
        address = union(address, regCells[slot]);
    List<int[]> stores = effects.stores, data = effects.dataReads();
    int[] from = pairIn(info.readSlots, info.valReads);
    if (stores.size() == 2 && from != null) {
      int low = stores.get(0)[0] <= stores.get(1)[0] ? 0 : 1;
      for (int half = 0; half < 2; half++) {
        int slot = from[half == 0 ? 1 : 0];
        int at = stores.get(half == 0 ? low : 1 - low)[0];
        madeOf[at] = mixedIn(madeOf[at], regCells[slot], at);
        store(at, regCells[slot], union(address, regPut[slot]));
      }
      return true;
    }
    int[] into = pairIn(info.writeSlots, -1);
    if (data.size() == 2 && stores.isEmpty() && into != null) {
      int low = data.get(0)[0] <= data.get(1)[0] ? 0 : 1;
      for (int half = 0; half < 2; half++) {
        int[] read = data.get(half == 0 ? low : 1 - low);
        int slot = into[half == 0 ? 1 : 0];
        madeOf[read[0]] = mixedIn(madeOf[read[0]], address, read[0]);
        regCells[slot] = union(union(new int[]{read[0] << 8 | read[1]}, address), memCells[read[0]]);
        regPut[slot] = memPut[read[0]];
      }
      return true;
    }
    return false;
  }

  private void flow(Z80OpcodeInfo info, boolean load) {
    int[] address = NONE, read = NONE, history = NONE, put = NONE;
    for (int slot : info.readSlots)
      if (slot < SLOTS && (info.addrReads >> slot & 1) == 1)
        address = union(address, regCells[slot]);
    List<int[]> data = effects.dataReads();
    for (int[] r : data)
      read = union(read, new int[]{r[0] << 8 | r[1]});
    for (int slot : info.readSlots)
      if (slot < SLOTS && (info.valReads >> slot & 1) == 1) {
        read = union(read, regCells[slot]);
        if (load)
          put = union(put, regPut[slot]);
      }
    for (int[] r : data) {
      madeOf[r[0]] = mixedIn(madeOf[r[0]], address, r[0]);
      history = union(history, memCells[r[0]]);
      if (load)
        put = union(put, memPut[r[0]]);
    }
    int[] loaded = union(union(read, address), history), stored = union(read, history);
    for (int slot : info.writeSlots)
      if (slot < SLOTS) {
        regCells[slot] = loaded;
        regPut[slot] = put;
      }
    for (int[] store : effects.stores) {
      madeOf[store[0]] = mixedIn(madeOf[store[0]], stored, store[0]);
      store(store[0], stored, union(address, put));
    }
  }


  /** the cells of b, without their values and without the cell itself, added to a; a when none is new. */
  private static int[] mixedIn(int[] a, int[] b, int itself) {
    int[] out = null;
    int n = a.length;
    for (int entry : b) {
      int cell = entry >>> 8;
      if (cell == itself || n >= KEPT)
        continue;
      boolean seen = false;
      for (int i = 0; i < n && !seen; i++)
        seen = (out == null ? a[i] : out[i]) >>> 8 == cell;
      if (seen)
        continue;
      if (out == null)
        out = Arrays.copyOf(a, KEPT);
      out[n++] = cell << 8;
    }
    return out == null ? a : Arrays.copyOf(out, n);
  }

  private void store(int address, int[] cells, int[] put) {
    memCells[address] = cells;
    memPut[address] = put;
    if (address >= 0x4000 && address < 0x5B00 && touchesWatched(put)) {
      int[] where = new int[put.length], values = new int[put.length], made = new int[cells.length];
      for (int i = 0; i < put.length; i++) {
        where[i] = put[i] >>> 8;
        values[i] = put[i] & 0xff;
      }
      for (int i = 0; i < cells.length; i++)
        made[i] = cells[i] >>> 8;
      placed.add(new Placed(frame.getAsInt(), pc, address, where, values, made));
    }
  }

  private boolean touchesWatched(int[] cells) {
    for (int cell : cells)
      if (Arrays.binarySearch(watched, cell >>> 8) >= 0)
        return true;
    return false;
  }

  /** a's cells, then b's whose cell is not in a -each cell once, with its most direct value-, up to {@link #KEPT}. */
  static int[] union(int[] a, int[] b) {
    if (b.length == 0 || a == b || a.length >= KEPT)
      return a;
    if (a.length == 0)
      return b;
    int[] out = Arrays.copyOf(a, Math.min(KEPT, a.length + b.length));
    int n = a.length;
    for (int cell : b) {
      if (n == out.length)
        break;
      boolean seen = false;
      for (int i = 0; i < n && !seen; i++)
        seen = out[i] >>> 8 == cell >>> 8;
      if (!seen)
        out[n++] = cell;
    }
    return n == a.length ? a : n == out.length ? out : Arrays.copyOf(out, n);
  }
}
