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
import com.fpetrola.z80.instructions.impl.*;
import com.fpetrola.z80.instructions.types.AbstractInstruction;
import com.fpetrola.z80.instructions.types.BitOperation;
import com.fpetrola.z80.instructions.types.ConditionalInstruction;
import com.fpetrola.z80.instructions.types.Instruction;
import com.fpetrola.z80.method.Trace.Decided;
import com.fpetrola.z80.method.Keys;
import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.opcodeinfo.Channels;
import com.fpetrola.z80.opcodeinfo.Z80OpcodeInfo;
import com.fpetrola.z80.opcodes.references.BNotZeroCondition;
import com.fpetrola.z80.opcodes.references.ConditionFlag;
import com.fpetrola.z80.registers.Register;
import com.fpetrola.z80.registers.RegisterName;
import com.fpetrola.z80.spy.ExecutionListener;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntSupplier;
import java.util.stream.LongStream;

/**
 * THE KEYS, FOLLOWED: every bit of every register and every byte of memory carries the keys its
 * value depends on, and which of them were pressed when they were read. A key enters through the
 * IN that reads its half row; it travels by data -bit by bit where the instruction lets it be told
 * (AND, OR, XOR, BIT, the rotations, a load), whole otherwise, the address of a read included- and
 * by control: a decision taken on a flag that carries keys opens a stretch, and everything written
 * there takes those keys too, until the decision's two ways meet again ({@link CodeMap}), its
 * activation is left, or it is taken again. An interrupt suspends the stretches open until it
 * returns, and what its own routine decides governs only inside it: a keyboard read from the
 * interrupt reaches the program through what the routine leaves in memory. What a register or a
 * stretch carries expires once the keys it carries start another lap: when the instruction that had
 * read them reads them again, not when another one reads the same half row in the same lap. What a
 * byte of memory carries expires once its keys are read again by whoever: a key held down is read anew every frame, and
 * what an old reading left in memory is not this frame's doing. A byte of memory written this frame
 * or the last is the exception: a key still held keeps owning it until the key is let go or
 * pressed anew, so a step saved between two readings, or a jump the key started, keep the key. A
 * frame here starts at its first keyboard reading: what is written before it counts as the last
 * frame's, and frames without readings do not count.
 *
 * <p>It is {@link KeyFlow} but for when a mark expires: there any reading of a key ends what registers and stretches
 * carried of it, here only its next lap does. A reader that does not come back tells no lap, and then any reading does.
 *
 * <p>What it leaves is every write the keys reached that took a cell from its own value to another
 * ({@link KeyWrite}): what a key can be said to move. Deciding which ones it does move is a
 * technique's business, not this one's.
 */
public final class KeyFlowByLaps implements ExecutionListener {
  private static final long KEYS = (1L << Keys.COUNT) - 1;
  private static final int SLOTS = Channels.REG_SLOTS, F = Channels.R_F, NONE = Integer.MAX_VALUE, IMMEDIATE = -2;
  private static final int CALLS = 32, READERS = 16;
  private static final RegisterName[] NAMES = {RegisterName.A, RegisterName.F, RegisterName.B, RegisterName.C,
      RegisterName.D, RegisterName.E, RegisterName.H, RegisterName.L, RegisterName.IXH, RegisterName.IXL,
      RegisterName.IYH, RegisterName.IYL};
  /** each 8-bit pair as {high, low}. */
  private static final int[][] PAIRS = {{Channels.R_B, Channels.R_C}, {Channels.R_D, Channels.R_E},
      {Channels.R_H, Channels.R_L}, {Channels.R_IXH, Channels.R_IXL}, {Channels.R_IYH, Channels.R_IYL}};

  /**
   * The laps of each key, told by who reads it: the readers of a key are kept in the order they come in a lap, and a
   * reading by one that is not after the last one that read is the lap starting again. One not seen before goes after
   * the last one, in the lap it was found in; a reading a lap skips changes nothing. Too many readers to keep is no
   * lap to tell: every reading starts one, as when the key itself told it.
   */
  private static final class Laps {
    private final int[][] readers = new int[64][READERS];
    private final int[] known = new int[64], last = new int[64];
    /** the frame each reader last read the key in, beside it. */
    private final int[][] readIn = new int[64][READERS];
    /** whether the same one reading the key again in the frame it had read it in is still in the lap: a loop that reads a half row once for each of its keys. */
    private final boolean aFrameAtLeast;
    private final long[] began = new long[64];
    /** the laps begun, in order: when, and of which keys; with every key that began one, to answer since without a pass over all keys. */
    private long[] at = new long[1024], keys = new long[1024];
    private int count;
    private long ever;

    Laps(boolean aFrameAtLeast) {
      this.aFrameAtLeast = aFrameAtLeast;
    }

    void read(int key, int reader, long serial, int frame) {
      int[] order = readers[key], in = readIn[key];
      int size = known[key], place = 0;
      while (place < size && order[place] != reader)
        place++;
      boolean seen = place < size, again = seen && place <= last[key];
      if (place == size)
        if (size == READERS) {
          order[0] = reader;
          known[key] = 1;
          place = 0;
          again = true;
        } else {
          place = size == 0 ? 0 : last[key] + 1;
          System.arraycopy(order, place, order, place + 1, size - place);
          System.arraycopy(in, place, in, place + 1, size - place);
          order[place] = reader;
          known[key] = size + 1;
        }
      boolean loops = aFrameAtLeast && seen && in[place] == frame;
      in[place] = frame;
      last[key] = place;
      if (again && !loops)
        begin(key, serial);
    }

    private void begin(int key, long serial) {
      began[key] = serial;
      ever |= 1L << key;
      if (count == 0 || at[count - 1] != serial) {
        if (count == at.length) {
          at = Arrays.copyOf(at, count * 2);
          keys = Arrays.copyOf(keys, count * 2);
        }
        at[count++] = serial;
      }
      keys[count - 1] |= 1L << key;
    }

    /** the keys whose lap began after {@code when}. */
    long since(long when) {
      long stale = 0;
      // the last laps first: most questions are about a moment a few readings ago
      for (int i = count - 1, left = 16; i >= 0 && at[i] > when; i--) {
        stale |= keys[i];
        if (stale == ever)
          return stale;
        if (--left == 0) {
          stale = 0;
          for (long all = ever; all != 0; all &= all - 1) {
            int key = Long.numberOfTrailingZeros(all);
            if (began[key] > when)
              stale |= 1L << key;
          }
          return stale;
        }
      }
      return stale;
    }
  }

  /** who reads: the frame it last read in. */
  private static final class Reader {
    private int frame = Integer.MIN_VALUE, took = 1, tookBefore = 1;
    /** when that frame, and the one before in which it read, began. */
    private long thisFrom, lastFrom;

    boolean comesBack(int now) {
      return now - frame <= 2 * Math.min(took, tookBefore);
    }
  }

  /** who read a key, in order: kept only when it is another than the last one. */
  private static final class ReadersOfAKey {
    private long[] at = new long[4];
    private Reader[] who = new Reader[4];
    private int count;

    void read(Reader reader, long serial) {
      if (count > 0 && who[count - 1] == reader)
        return;
      if (count == at.length) {
        at = Arrays.copyOf(at, count * 2);
        who = Arrays.copyOf(who, count * 2);
      }
      at[count] = serial;
      who[count++] = reader;
    }

    Reader lastAt(long when) {
      if (count == 0 || at[0] > when)
        return null;
      if (at[count - 1] <= when)
        return who[count - 1];
      int found = Arrays.binarySearch(at, 0, count, when);
      return who[found >= 0 ? found : -found - 2];
    }
  }

  private final Map<Integer, Reader> whoReads = new HashMap<>();
  private final ReadersOfAKey[] programReads = new ReadersOfAKey[64], anyoneReads = new ReadersOfAKey[64];

  private Reader lapOf(int reader, int f) {
    Reader who = whoReads.computeIfAbsent(reader, k -> new Reader());
    if (who.frame != f) {
      if (who.frame != Integer.MIN_VALUE) {
        who.tookBefore = who.took;
        who.took = f - who.frame;
      }
      who.frame = f;
      who.lastFrom = who.thisFrom;
      who.thisFrom = thisFrameFrom;
    }
    return who;
  }

  private void readBy(Reader who, int key, boolean inside) {
    if (anyoneReads[key] == null) {
      anyoneReads[key] = new ReadersOfAKey();
      programReads[key] = new ReadersOfAKey();
    }
    anyoneReads[key].read(who, serial);
    if (!inside)
      programReads[key].read(who, serial);
  }

  /** who had last read the key then: one of the program's, for what the program wrote. */
  private Reader readerAt(int key, long written) {
    if (anyoneReads[key] == null)
      return null;
    Reader who = (written & 1) == 1 ? null : programReads[key].lastAt(written);
    return who == null ? anyoneReads[key].lastAt(written) : who;
  }

  /** of those keys, the ones a byte written then may keep: written this frame or the last or, {@link #memoryByLaps}, this lap or the last. */
  private long recent(long written, long keys) {
    if (!memoryByLaps)
      return written >= lastFrameFrom ? keys : 0;
    long recent = 0;
    for (long left = keys & KEYS; left != 0; left &= left - 1) {
      int key = Long.numberOfTrailingZeros(left);
      Reader who = readerAt(key, written);
      if (written >= (who == null || !who.comesBack(frameNow) ? lastFrameFrom : who.lastFrom))
        recent |= 1L << key;
    }
    return recent;
  }

  /** a stretch of code a decision on keys governs, and what that decision has been seen to write in registers on its ways. */
  private record Stretch(int decision, int join, int sp, long keys, long pressed, int hops, long opened, Decided decided, BitSet could) {
  }

  private final State state;
  /** the registers of {@link #NAMES} and SP, looked up once: EXX and EX AF,AF' swap their values, not them. */
  private final Register[] registers;
  private final Register stackPointer;
  private final CodeMap map;
  private final IntSupplier frame;
  /**
   * Whether what a key left in memory is counted in laps and not in frames. A lap is that of the instruction that had last read
   * the key when the byte was written, one of the program's for what the program wrote: a routine that reads the keyboard every
   * frame, in a game that looks at the keys every six, does not move it on. A lap is a frame in which it reads. One that does
   * not come back in twice the time it took tells no lap, and then it is the frames with any reading. With it, what a register
   * or a decision carries lasts at least the frame too: the same reader again in one frame is a loop, not another lap.
   */
  private final boolean memoryByLaps;
  /** the most cells that may be labelled: the bits left beside the keys. */
  public static final int LABELS = 64 - Keys.COUNT;
  /** each cell's own label, a bit beside those of the keys, that goes with its value by data and never ends; null when none is labelled. */
  private final long[] label;
  /** by address, the labels that ever were in it. */
  private final long[] reached;
  private final List<KeyWrite> writes = new ArrayList<>();
  /** what each address held the last time it ran: code that is rewritten, or paged, is another instruction in the same place. */
  private record Known(Instruction instruction, Z80OpcodeInfo info) {
  }

  private final Map<Integer, Known> catalog = new HashMap<>();

  private final long[] regKeys = new long[SLOTS * 8], regPressed = new long[SLOTS * 8];
  private final long[][][] regStep = new long[SLOTS][][];
  private int touched = 0xff;
  private final int[] regHops = new int[SLOTS], regOrigin = new int[SLOTS];
  /** the bits of a register that are still those of the cell it was loaded from, as they were. */
  private final int[] regMask = new int[SLOTS];

  /** the other cell a sum came from, and the keys of the rest of it: speed + X is X moved as much as X + speed is. */
  private record Other(int origin, long[][] step) {
  }

  private final Other[] regOther = new Other[SLOTS];
  /** what the next write of this instruction takes as its other cell. */
  private Other other;
  private final long[] regWritten = new long[SLOTS];
  private final long[] memKeys = new long[0x10000 * 8], memPressed = new long[0x10000 * 8];
  private final int[] memHops = new int[0x10000];
  /** where a byte pushed came from, so that what is popped is still the cell it was loaded from. */
  private final int[] memOrigin = new int[0x10000];
  /** whether the byte holds a value a copy from another cell just gave it, not yet one of its own. */
  private final boolean[] given = new boolean[0x10000];
  /** the other cell of a byte pushed: a sum saved while something else runs is still the sum. */
  private final Other[] memOther = new Other[0x10000];
  private final long[] memWritten = new long[0x10000];
  private final long[] keyRead = new long[64];
  /** how each key was found the last time it was read: 0 never read, 1 up, 2 down. */
  private final byte[] keyWas = new byte[64];
  /** when each key was last found changed: let go, or pressed anew. */
  private final long[] keyChanged = new long[64];
  private int frameNow = Integer.MIN_VALUE;
  private long thisFrameFrom, lastFrameFrom;
  /** the keys found down the last time they were read. */
  private long heldDown;
  private long serial;
  /** the readings in order, one per instruction that read keys: when, and which keys; with every key ever read, to answer readSince without a pass over all keys. */
  private long[] readAt = new long[1024], readKeys = new long[1024];
  private int readings;
  private long everRead;
  /** the laps of each key, told by the instructions that read it: those of the program and those of what runs inside an interrupt, apart. */
  private final Laps ofTheProgram, insideTheInterrupt;
  /** the calls not returned from yet: where each left its return address, and the address. */
  private final int[] callAt = new int[CALLS], callBack = new int[CALLS];
  private int pending;

  private final Map<Integer, BitSet> couldWrite = new HashMap<>();
  private ArrayDeque<Stretch> stretches = new ArrayDeque<>();
  /** what the open stretches give together, kept until they change: their keys, pressed keys and fewest hops, and each record of what they could write once. */
  private boolean summed;
  private long sumKeys, sumPressed;
  private int sumHops;
  private BitSet[] coulds = new BitSet[0];
  private final ArrayDeque<ArrayDeque<Stretch>> suspended = new ArrayDeque<>();
  private final ArrayDeque<int[]> interrupts = new ArrayDeque<>();
  private int expected = -1, spAfter = -1;

  private int pc, sp, length;
  /** how far XOR r, AND n, XOR r has got with the instructions just run, and how far it had got before this one. */
  private int merging, merged;
  /** of that merge: r, the mask, and what A carried before it. */
  private int mergeOf, mergeMask;
  private long[] mergeKeys, mergePressed;
  private final int[] before = new int[SLOTS];
  private final InstructionEffects effects;
  private final List<int[]> reads, stores;
  private final int[] mirror;

  public KeyFlowByLaps(State state, CodeMap map, IntSupplier frame) {
    this(state, map, frame, false);
  }

  /** @param memoryByLaps whether what a key left in memory lasts this lap of the game and the next, and not this frame and the next */
  public KeyFlowByLaps(State state, CodeMap map, IntSupplier frame, boolean memoryByLaps) {
    this(state, map, frame, memoryByLaps, new int[0]);
  }

  /**
   * @param labelled with cells here, the writes told are only theirs: those that bring the cell's own label back, with a key.
   *                 No more than {@link #LABELS}
   */
  public KeyFlowByLaps(State state, CodeMap map, IntSupplier frame, boolean memoryByLaps, int[] labelled) {
    if (labelled.length > LABELS)
      throw new IllegalArgumentException(labelled.length + " cells for " + LABELS + " labels");
    this.memoryByLaps = memoryByLaps;
    ofTheProgram = new Laps(memoryByLaps);
    insideTheInterrupt = new Laps(memoryByLaps);
    label = labelled.length == 0 ? null : new long[0x10000];
    reached = labelled.length == 0 ? null : new long[0x10000];
    for (int i = 0; i < labelled.length; i++)
      label[labelled[i]] = 1L << Keys.COUNT + i;
    this.state = state;
    registers = Arrays.stream(NAMES).map(state::getRegister).toArray(Register[]::new);
    stackPointer = state.getRegister(RegisterName.SP);
    this.map = map;
    this.frame = frame;
    Arrays.fill(regHops, NONE);
    Arrays.fill(memHops, NONE);
    Arrays.fill(regOrigin, -1);
    Arrays.fill(memOrigin, -1);
    this.effects = new InstructionEffects(state);
    this.reads = effects.reads;
    this.stores = effects.stores;
    this.mirror = effects.mirror;
  }

  /** how many bytes of memory a cell's label was ever in. */
  int bytesReached(int cell) {
    return (int) Arrays.stream(reached).filter(labels -> (labels & label[cell]) != 0).count();
  }

  boolean labelReached(int cell, int address) {
    return (reached[address] & label[cell]) != 0;
  }

  /** every write the keys reached that took a cell from its own value to another, in the order they happened. */
  public List<KeyWrite> writes() {
    return writes;
  }

  @Override
  public void beforeExecution(Instruction instruction) {
    pc = state.getPc().read();
    sp = stackPointer.read();
    if (expected >= 0 && pc != expected && pc != (expected & 0xffff)) {
      if (interrupts.isEmpty())
        serial++;                        // odd from here: what is written inside an interrupt is told from the program's by its serial
      interrupts.push(new int[]{mirror[sp & 0xffff] | mirror[(sp + 1) & 0xffff] << 8, spAfter});
      suspended.push(stretches);
      stretches = new ArrayDeque<>();
      summed = false;
    }
    if (!interrupts.isEmpty() && pc == interrupts.peek()[0] && sp == interrupts.peek()[1]) {
      interrupts.pop();
      if (interrupts.isEmpty())
        serial++;
      stretches = suspended.pop();
      summed = false;
    }
    closeStretches();
    for (int slot = 0; slot < NAMES.length; slot++)
      before[slot] = registers[slot].read() & 0xff;
    length = Math.max(1, instruction.getLength());
    effects.begin(pc, length);
  }

  /** a stretch ends where its ways meet or its activation is left; a key read again leaves it on its own. */
  private void closeStretches() {
    if (stillOpen())
      return;
    List<Stretch> open = new ArrayList<>(stretches.size()), met = new ArrayList<>();
    for (Stretch s : stretches) {
      long stale = readSince(s.opened, s.keys) & s.keys;
      if (pc == s.decision && sp == s.sp || stale == s.keys)
        continue;
      Stretch left = stale == 0 ? s : new Stretch(s.decision, s.join, s.sp, s.keys & ~stale, s.pressed & ~stale, s.hops, serial, s.decided, s.could);
      (sp > s.sp || s.join >= 0 && pc == s.join && sp >= s.sp ? met : open).add(left);
    }
    stretches.clear();
    stretches.addAll(open);
    summed = false;
    if (!met.isEmpty())
      merging = 0;                     // what a decision left in A where its ways meet is not what the merge started with
    met.forEach(this::wouldHaveWritten);
  }

  /** no stretch ends, meets or loses a key here: nothing to do. */
  private boolean stillOpen() {
    for (Stretch s : stretches) {
      long stale = readSince(s.opened, s.keys) & s.keys;
      if (stale != 0 || stale == s.keys || pc == s.decision && sp == s.sp || sp > s.sp || s.join >= 0 && pc == s.join && sp >= s.sp)
        return false;
    }
    return true;
  }

  /** where the ways of a decision meet, what the way not taken was seen to write in a register kept its value because of the keys. */
  private void wouldHaveWritten(Stretch s) {
    for (int bit = s.could.nextSetBit(0); bit >= 0; bit = s.could.nextSetBit(bit / 8 * 8 + 8)) {
      int slot = bit / 8;
      long stale = readSince(regWritten[slot], whole(regKeys, slot) | whole(regPressed, slot));
      for (int i = 0; i < 8; i++)
        if (s.could.get(slot * 8 + i)) {
          regKeys[slot * 8 + i] = regKeys[slot * 8 + i] & ~stale | s.keys;
          regPressed[slot * 8 + i] = regPressed[slot * 8 + i] & ~stale | s.pressed;
        }
      if (s.pressed != 0 && s.hops != NONE) regHops[slot] = Math.min(regHops[slot], s.hops);
      regWritten[slot] = serial;
    }
  }

  private void couldWrite(int first) {
    sum();
    for (BitSet could : coulds)
      if ((touched & 0xff) == 0xff)
        could.set(first, first + 8);
      else
        for (int bits = touched & 0xff; bits != 0; bits &= bits - 1)
          could.set(first + Integer.numberOfTrailingZeros(bits));
  }

  @Override
  public void afterExecution(Instruction instruction) {
    effects.end();
    int next = ((AbstractInstruction) instruction).getNextPC();
    expected = next != -1 ? next & 0xffff : (pc + length) & 0xffff;
    spAfter = stackPointer.read();
    Known known = catalog.get(pc);
    if (known == null || known.instruction != instruction)
      catalog.put(pc, known = new Known(instruction, Z80OpcodeInfo.of(instruction)));
    Z80OpcodeInfo info = known.info;
    merged = merging;
    merging = 0;
    for (int slot : info.readSlots)
      if (slot < SLOTS)
        expire(slot);
    if (instruction instanceof ConditionalInstruction<?>)
      expire(F);
    if ((instruction instanceof Call || instruction instanceof RST) && spAfter == (sp - 2 & 0xffff))
      called();
    boolean stacked = info.suppressMem && !info.bulk || instruction instanceof Push || instruction instanceof Pop
        || instruction instanceof Call || instruction instanceof RST;
    other = null;
    if (stacked)
      stack(instruction, info);
    else if (instruction instanceof In)
      in(info);
    else if (isBlockRead(instruction) && stores.size() == 1 && Keys.ofThePlayer(before[Channels.R_B] << 8 | before[Channels.R_C]))
      union(instruction, info, keysRead(before[Channels.R_B] << 8 | before[Channels.R_C], stores.get(0)[1] & 0xff));
    else if (instruction instanceof And || instruction instanceof Or || instruction instanceof Xor)
      logic(instruction, info);
    else if (instruction instanceof BIT bit)
      bit(bit, info);
    else if (instruction instanceof BitOperation set)
      setBit(set.getN(), info);
    else if (isRotation(instruction))
      rotation(instruction, info);
    else if (isArithmetic(instruction, info))
      arithmetic(instruction, info);
    else if (instruction instanceof Exx)
      exx();
    else if (instruction instanceof Ex && stores.isEmpty() && dataReads().isEmpty())
      ex(info);
    else if (instruction instanceof Ld && !info.bulk && byteLoad(info) && stores.size() < 2)
      load(info);
    else if (instruction instanceof Ld && !info.bulk)
      loadPair(info);
    else if (instruction instanceof SCF || instruction instanceof CCF)
      setCarry(instruction instanceof CCF);
    else
      union(instruction, info);
    if (instruction instanceof ConditionalInstruction<?> conditional && map.decides(pc))
      decide(conditional, info);
  }

  // ---------------- the stretches a decision on keys governs ----------------

  private void decide(ConditionalInstruction<?> conditional, Z80OpcodeInfo info) {
    long keys = 0, pressed = 0;
    int hops = NONE;
    if (conditional.getCondition() instanceof ConditionFlag flag) {
      int bit = Integer.numberOfTrailingZeros(flag.getFlag());
      keys = regKeys[F * 8 + bit];
      pressed = regPressed[F * 8 + bit];
      hops = regHops[F];
    } else if (conditional.getCondition() instanceof BNotZeroCondition) {
      for (int b = 0; b < 8; b++) {
        keys |= regKeys[Channels.R_B * 8 + b];
        pressed |= regPressed[Channels.R_B * 8 + b];
      }
      hops = regHops[Channels.R_B];
    } else {
      // an unconditional jump decides when its target changed: by the keys of its own bytes, if code
      // rewrote them (JP nn), or of the register it jumps to, as a table indexed by a key gives it (JP (HL))
      for (int[] read : reads)
        if (effects.ofTheInstruction(read)) {
          long[] k = memKeysOf(read[0]), p = memPressedOf(read[0]);
          for (int b = 0; b < 8; b++) {
            keys |= k[b];
            pressed |= p[b];
          }
          if ((whole(k, 0) & KEYS) != 0)
            hops = Math.min(hops, memHops[read[0]]);
        }
      for (int slot : info.readSlots)
        if (slot < SLOTS && (info.addrReads >> slot & 1) == 1) {
          keys |= whole(regKeys, slot);
          pressed |= whole(regPressed, slot);
          if ((whole(regKeys, slot) & KEYS) != 0)
            hops = Math.min(hops, regHops[slot]);
        }
    }
    boolean onAFlag = conditional.getCondition() instanceof ConditionFlag;
    int cell = onAFlag && regMask[F] != 0 ? regOrigin[F] : -1;
    keys &= KEYS;
    if (keys != 0) {
      summed = false;
      stretches.push(new Stretch(pc, map.joinOf(pc), sp, keys, pressed, hops, serial,
          new Decided(pc, expected, cell, cell < 0 ? 0 : regMask[F], cell < 0 ? 0 : mirror[cell] & regMask[F]),
          couldWrite.computeIfAbsent(pc, k -> new BitSet())));
    }
  }

  private void sum() {
    if (summed)
      return;
    long keys = 0, pressed = 0;
    int hops = NONE;
    Set<BitSet> seen = Collections.newSetFromMap(new IdentityHashMap<>());   // a decision taken again in a loop shares what it could write
    for (Stretch s : stretches) {
      keys |= s.keys;
      pressed |= s.pressed;
      if (s.pressed != 0)
        hops = Math.min(hops, s.hops);
      seen.add(s.could);
    }
    sumKeys = keys;
    sumPressed = pressed;
    sumHops = hops;
    coulds = seen.toArray(new BitSet[0]);
    summed = true;
  }

  private long stretchKeys() {
    sum();
    return sumKeys;
  }

  private long stretchPressed() {
    sum();
    return sumPressed;
  }

  private int stretchHops() {
    sum();
    return sumHops;
  }

  // ---------------- the instructions told bit by bit ----------------

  /** INI and its kin: what they read from the port goes straight into memory. */
  private static boolean isBlockRead(Instruction i) {
    return i instanceof Ini || i instanceof Ind || i instanceof Inir || i instanceof Indr;
  }

  /** what was read goes into a register. */
  private void in(Z80OpcodeInfo info) {
    int target = info.writeSlots.length > 0 && info.writeSlots[0] < SLOTS ? info.writeSlots[0] : Channels.R_A;
    long[][] read = keysRead(inPort(), registers[target].read() & 0xff);
    setReg(target, read[0], read[1], null, 0, -1);
    if (target != Channels.R_A || info.writeSlots.length > 1)
      setFlagsFromWhole(read[0], read[1], 0);
  }

  /** the keys enter: one per bit of each half row the port selected, pressed where the bit read 0. By bit, the keys and those pressed. */
  private long[][] keysRead(int port, int value) {
    long[] keys = new long[8], pressed = new long[8];
    serial += 2;
    Laps laps = interrupts.isEmpty() ? ofTheProgram : insideTheInterrupt;
    int reader = reader();
    int f = frame.getAsInt();
    if (f != frameNow) {
      frameNow = f;
      lastFrameFrom = thisFrameFrom;
      thisFrameFrom = serial;
    }
    Reader who = lapOf(interrupts.isEmpty() ? pc : pc | 0x10000, f);
    if ((port & 1) == 0)
      for (int row = 0; row < 8; row++)
        if ((port >> (8 + row) & 1) == 0)
          for (int bit = 0; bit < 5; bit++) {
            int key = row * 5 + bit;
            boolean down = (value >> bit & 1) == 0;
            readAs(key, down);
            readBy(who, key, !interrupts.isEmpty());
            laps.read(key, reader, serial, f);
            keys[bit] |= 1L << key;
            if (down)
              pressed[bit] |= 1L << key;
          }
    if ((port & 1) == 1 && Keys.ofThePlayer(port) && value != 0xff) // the joystick; 0xFF is the bus with no interface on it
      for (int bit = 0; bit < 5; bit++) {
        int key = 40 + bit;
        boolean down = (value >> bit & 1) == 1;
        readAs(key, down);
        readBy(who, key, !interrupts.isEmpty());
        laps.read(key, reader, serial, f);
        keys[bit] |= 1L << key;
        if (down)
          pressed[bit] |= 1L << key;
      }
    closeStretches();
    return new long[][]{keys, pressed};
  }

  private int inPort() {
    for (int[] read : reads)
      if (effects.ofTheInstruction(read))
        return before[Channels.R_A] << 8 | read[1];
    return before[Channels.R_B] << 8 | before[Channels.R_C];
  }

  private void logic(Instruction instruction, Z80OpcodeInfo info) {
    Operand source = besideA(info);
    int a = before[Channels.R_A];
    long[] keys = new long[8], pressed = new long[8];
    for (int b = 0; b < 8; b++) {
      long ak = regKeys[Channels.R_A * 8 + b], ap = regPressed[Channels.R_A * 8 + b];
      int av = a >> b & 1, sv = source.value >> b & 1;
      boolean keepA, keepSource;
      if (instruction instanceof And) {
        keepA = sv == 1 || source.keys[b] != 0;
        keepSource = av == 1 || ak != 0;
      } else if (instruction instanceof Or) {
        keepA = sv == 0 || source.keys[b] != 0;
        keepSource = av == 0 || ak != 0;
      } else {
        keepA = keepSource = true;
      }
      keys[b] = (keepA ? ak : 0) | (keepSource ? source.keys[b] : 0);
      pressed[b] = (keepA ? ap : 0) | (keepSource ? source.pressed[b] : 0);
    }
    int hops = Math.min(regHops[Channels.R_A], source.hops), origin = regOrigin[Channels.R_A], had = regMask[Channels.R_A];
    int mask = source.origin == IMMEDIATE ? masked(instruction, had, source.value)
        : source.origin == origin && !(instruction instanceof Xor) ? had : 0;
    long[][] own = merge(instruction, info, source, keys, pressed);
    setReg(Channels.R_A, own[0], own[1], null, hops, -1);
    setFlagsFromWhole(keys, pressed, hops);
    testing(F, origin, mask);
    if (mask == had)
      testing(Channels.R_A, origin, mask);
  }

  /**
   * XOR r, AND n, XOR r, one after the other, leaves in A its own bits where n has a one and those of
   * r where it has a zero: each bit with the keys of the one it came from, not those of both. Anything
   * run in between, an interrupt too, starts it over. The flags stay with the keys of both.
   */
  private long[][] merge(Instruction instruction, Z80OpcodeInfo info, Operand source, long[] keys, long[] pressed) {
    int of = instruction instanceof Xor ? mergedWith(info) : -1;
    if (of >= 0 && merged == 2 && of == mergeOf) {
      long[][] own = new long[2][8];
      for (int b = 0; b < 8; b++) {
        own[0][b] = (mergeMask >> b & 1) == 1 ? mergeKeys[b] : source.keys[b];
        own[1][b] = (mergeMask >> b & 1) == 1 ? mergePressed[b] : source.pressed[b];
      }
      return own;
    }
    if (of >= 0) {
      merging = 1;
      mergeOf = of;
      mergeKeys = slice(regKeys, Channels.R_A);
      mergePressed = slice(regPressed, Channels.R_A);
    } else if (instruction instanceof And && merged == 1 && source.origin == IMMEDIATE && whole(source.keys, 0) == 0) {
      merging = 2;
      mergeMask = source.value;
    }
    return new long[][]{keys, pressed};
  }

  /** what A is combined with, to tell it from another: the register, or past them the byte of memory; -1 for A itself or a constant. */
  private int mergedWith(Z80OpcodeInfo info) {
    List<int[]> data = dataReads();
    if (!data.isEmpty())
      return SLOTS + data.get(data.size() - 1)[0];
    for (int slot : info.readSlots)
      if (slot < SLOTS && slot != F && slot != Channels.R_A && (info.valReads >> slot & 1) == 1)
        return slot;
    return -1;
  }

  /** the bits of the cell that survive an operation with a constant: AND keeps its ones, OR its zeros. */
  private static int masked(Instruction instruction, int mask, int constant) {
    return instruction instanceof And ? mask & constant : instruction instanceof Or ? mask & ~constant : mask;
  }

  private void testing(int slot, int origin, int mask) {
    regOrigin[slot] = mask == 0 ? -1 : origin;
    regMask[slot] = mask;
  }

  private void bit(BIT bit, Z80OpcodeInfo info) {
    Operand source = operand(info);
    int n = bit.getN();
    long[] keys = flagsNow(), pressed = flagsPressedNow();
    for (int flag : new int[]{6, 2})
      keys[flag] = source.keys[n];
    for (int flag : new int[]{6, 2})
      pressed[flag] = source.pressed[n];
    keys[7] = n == 7 ? source.keys[7] : 0;
    pressed[7] = n == 7 ? source.pressed[7] : 0;
    keys[4] = keys[1] = 0;
    pressed[4] = pressed[1] = 0;
    setReg(F, keys, pressed, null, source.hops, -1);
    testing(F, source.origin, source.origin < 0 ? 0 : source.mask & 1 << n);
  }

  /** SCF and CCF leave S, Z and P/V as they were, with the keys they had: only the carry, H, N and the copies of bits 3 and 5 are new. */
  private void setCarry(boolean complement) {
    expire(F);
    long[] keys = flagsNow(), pressed = flagsPressedNow();
    int origin = regOrigin[F], mask = regMask[F], hops = regHops[F];
    // CCF: the new carry is the old one turned over, and H is the old one. SCF: two constants
    for (long[] flags : new long[][]{keys, pressed}) {
      flags[0] = flags[4] = complement ? flags[0] : 0;
      flags[1] = flags[3] = flags[5] = 0;
    }
    touched = 0b00111011;
    setReg(F, keys, pressed, null, hops, -1);
    touched = 0xff;
    if (whole(regKeys, F) != 0)
      testing(F, origin, mask);
  }

  private void setBit(int n, Z80OpcodeInfo info) {
    Operand source = operand(info);
    source.keys[n] = source.pressed[n] = 0;
    touched = 1 << n;
    try { writeTarget(target(info), source.keys, source.pressed, null, source.hops, -1); } finally { touched = 0xff; }
  }

  private static boolean isRotation(Instruction i) {
    return i instanceof RR || i instanceof RL || i instanceof RRC || i instanceof RLC || i instanceof SRL
        || i instanceof SRA || i instanceof SLA || i instanceof SLL || i instanceof RRA || i instanceof RLA
        || i instanceof RRCA || i instanceof RLCA;
  }

  private void rotation(Instruction i, Z80OpcodeInfo info) {
    boolean onA = i instanceof RRA || i instanceof RLA || i instanceof RRCA || i instanceof RLCA;
    Operand source = onA ? register(Channels.R_A) : operand(info);
    long carryKeys = regKeys[F * 8], carryPressed = regPressed[F * 8];
    boolean right = i instanceof RR || i instanceof RRC || i instanceof SRL || i instanceof SRA || i instanceof RRA
        || i instanceof RRCA;
    long[] keys = new long[8], pressed = new long[8];
    for (int b = 0; b < 8; b++) {
      int from = right ? b + 1 : b - 1;
      if (from >= 0 && from < 8) {
        keys[b] = source.keys[from];
        pressed[b] = source.pressed[from];
      }
    }
    int edge = right ? 7 : 0, out = right ? 0 : 7;
    if (i instanceof RR || i instanceof RL || i instanceof RRA || i instanceof RLA) {
      keys[edge] = carryKeys;
      pressed[edge] = carryPressed;
    } else if (i instanceof RRC || i instanceof RLC || i instanceof RRCA || i instanceof RLCA) {
      keys[edge] = source.keys[out];
      pressed[edge] = source.pressed[out];
    } else if (i instanceof SRA) {
      keys[7] = source.keys[7];
      pressed[7] = source.pressed[7];
    }
    long[] flags = onA ? flagsNow() : wholeFlags(keys);
    long[] flagsPressed = onA ? flagsPressedNow() : wholeFlags(pressed);
    flags[0] = source.keys[out];
    flagsPressed[0] = source.pressed[out];
    flags[4] = flags[1] = 0;
    flagsPressed[4] = flagsPressed[1] = 0;
    writeTarget(onA ? Channels.R_A : target(info), keys, pressed, null, source.hops, -1);
    setReg(F, flags, flagsPressed, null, source.hops, -1);
  }

  private static boolean isArithmetic(Instruction i, Z80OpcodeInfo info) {
    return i instanceof Add || i instanceof Adc || i instanceof Sub || i instanceof Sbc || i instanceof Cp || i instanceof Inc
        || i instanceof Dec || i instanceof Neg || i instanceof DJNZ || isWide(i) && pairOf(info.writeSlots) != null;
  }

  private static boolean isWide(Instruction i) {
    return i instanceof Add16 || i instanceof Adc16 || i instanceof Sbc16 || i instanceof Inc16 || i instanceof Dec16;
  }

  private static final int NO = -1, KEEP = 8, OWN = 16;
  private static final int[] SUM = {7, NO, 7, OWN + 3, 3, OWN + 5, 7, 7}, STEP = {KEEP, NO, 7, OWN + 3, 3, OWN + 5, 7, 7},
      SUM16 = widen(false), CARRY16 = widen(true);

  private static int[] widen(boolean carries) {
    int[] flags = new int[8];
    for (int flag = 0; flag < 8; flag++)
      flags[flag] = SUM[flag] == NO ? NO : !carries && (flag == 2 || flag > 5) ? KEEP : SUM[flag] + 8;
    return flags;
  }

  /** the flags from the bits below them; the carry, where the sum knew its values, from what its last carry depended on. */
  private void flagsFrom(int[] sources, long[] keys, long[] pressed, long[] ownKeys, long[] ownPressed, long[] carry, int hops) {
    long[] flags = flagsNow(), flagsPressed = flagsPressedNow();
    for (int flag = 0; flag < 8; flag++) {
      int from = sources[flag];
      if (from == KEEP)
        hops = Math.min(hops, regHops[F]);
      else if (flag == 0 && carry != null && from != NO) {
        flags[0] = carry[0];
        flagsPressed[0] = carry[1];
      } else {
        flags[flag] = from == NO ? 0 : (from >= OWN ? ownKeys : keys)[from % OWN];
        flagsPressed[flag] = from == NO ? 0 : (from >= OWN ? ownPressed : pressed)[from % OWN];
      }
    }
    setReg(F, flags, flagsPressed, null, hops, -1);
  }

  private Operand wide(int[] pair) {
    Operand lo = register(pair[1]), hi = register(pair[0]);
    Operand lows = lo.stepOnly(), highs = hi.stepOnly();
    return new Operand(concat(lo.keys, hi.keys), concat(lo.pressed, hi.pressed), Math.min(lo.hops, hi.hops), hi.value << 8 | lo.value, -1, 0,
        lo.step == null && hi.step == null ? null : new long[][]{concat(lows.keys, highs.keys), concat(lows.pressed, highs.pressed)});
  }

  private static long[] concat(long[] low, long[] high) {
    return LongStream.concat(Arrays.stream(low), Arrays.stream(high)).toArray();
  }

  private static long[] slice(long[] bits, int index) {
    return Arrays.copyOfRange(bits, index * 8, index * 8 + 8);
  }

  private static long[] without(long[] bits, long stale) {
    for (int b = 0; b < bits.length; b++)
      bits[b] &= ~stale;
    return bits;
  }

  private static long[][] ripple(Operand x, Operand y, long chain, long chainPressed) {
    long[] keys = new long[x.keys.length], pressed = new long[keys.length];
    for (int b = 0; b < keys.length; b++) {
      chain |= x.keys[b] | y.keys[b];
      chainPressed |= x.pressed[b] | y.pressed[b];
      keys[b] = chain;
      pressed[b] = chainPressed;
    }
    return new long[][]{keys, pressed};
  }

  /**
   * The sum with the carries this run had: a bit sends its keys up only if the carry out of it would
   * have been another with that bit flipped, the other two being what they were -a column stepped
   * inside its row does not reach the row. Each bit is flipped alone, a key spread over several bits
   * is taken one bit at a time; but for the same bit of both operands, which flipped together change the
   * carry when they are equal. A value added to itself is its bits one place up, and taken from itself
   * only the carry it took. Also gives what the last carry depended on, which keeps every carry that
   * would have been, for flag C: an ADC that follows still takes the keys of a carry that did not happen.
   * The bits of the sum take instead only the keys of a carry that was: a column one short of full is
   * stepped without reaching the row. A subtraction runs as x + ~y + 1, so its borrow is the carry
   * turned over: with {@code subtracts} the bits take only the keys of a borrow that was, a carry out
   * of nothing -a column stepped down inside its row does not reach the row either.
   */
  private static long[][] ripple(Operand x, Operand y, long chain, long chainPressed, int xv, int yv, int carry, boolean same, boolean subtracts) {
    long[] keys = new long[x.keys.length], pressed = new long[keys.length];
    long real = chain, realPressed = chainPressed;
    for (int b = 0; b < keys.length; b++) {
      int xb = xv >> b & 1, yb = yv >> b & 1, out = xb + yb + carry >> 1;
      long xk = x.keys[b], yk = y.keys[b], xp = x.pressed[b], yp = y.pressed[b];
      keys[b] = same ? chain : xk | yk | real;
      pressed[b] = same ? chainPressed : xp | yp | realPressed;
      // the keys of this bit that would have changed its carry out, the incoming carry's apart
      long flips = (yb != carry ? xk : 0) | (xb != carry ? yk : 0), flipsPressed = (yb != carry ? xp : 0) | (xb != carry ? yp : 0);
      boolean idle = out == (subtracts ? 1 : 0);
      real = idle ? 0 : flips | (xb != yb ? real : xk & yk);
      realPressed = idle ? 0 : flipsPressed | (xb != yb ? realPressed : xp & yp);
      if (same) {
        chain = xb == yb ? xk | yk : chain;
        chainPressed = xb == yb ? xp | yp : chainPressed;
      } else {
        chain = flips | (xb != yb ? chain : xk & yk);
        chainPressed = flipsPressed | (xb != yb ? chainPressed : xp & yp);
      }
      carry = out;
    }
    return new long[][]{keys, pressed, {chain, chainPressed}};
  }

  /** what the instruction left in the pair or the register it wrote or in the byte it stored, or -1 where that cannot be read back. */
  private int written(int[] pair, int slot) {
    int low = pair != null ? now(pair[1]) : !stores.isEmpty() ? stores.get(0)[1] & 0xff : now(slot), high = pair != null ? now(pair[0]) : 0;
    return low < 0 || high < 0 ? -1 : high << 8 | low;
  }

  private int now(int slot) {
    return slot >= 0 && slot < NAMES.length ? registers[slot].read() & 0xff : -1;
  }

  private boolean owns(int[] pair) {
    return pair != null && (regOrigin[pair[0]] >= 0 || regOrigin[pair[1]] >= 0);
  }

  private void arithmetic(Instruction i, Z80OpcodeInfo info) {
    expire(F);
    boolean step = i instanceof Inc || i instanceof Dec || i instanceof Inc16 || i instanceof Dec16 || i instanceof DJNZ, cp = i instanceof Cp;
    boolean carries = i instanceof Adc || i instanceof Sbc || i instanceof Adc16 || i instanceof Sbc16, negates = i instanceof Neg;
    boolean adds = i instanceof Add || i instanceof Adc || i instanceof Add16 || i instanceof Adc16, flagless = i instanceof Inc16 || i instanceof Dec16 || i instanceof DJNZ;
    int[] pair = pairOf(info.writeSlots), addend = pairOf(info.readSlots, pair);
    boolean sixteen = isWide(i);
    Operand x = sixteen ? wide(pair) : i instanceof DJNZ ? register(Channels.R_B) : step ? operand(info) : negates ? nothing(8) : register(Channels.R_A);
    Operand beside = sixteen || step || negates ? null : beside(info);
    Operand y = step ? nothing(x.keys.length) : negates || !sixteen && beside == null ? register(Channels.R_A) : sixteen ? wide(addend == null ? pair : addend) : beside;
    boolean xOwns = sixteen ? owns(pair) : x.origin >= 0, yOwns = sixteen ? owns(addend) : y.origin >= 0;
    Operand base = cp ? null : xOwns && !yOwns ? x : yOwns && !xOwns && adds ? y : null;
    long chain = carries ? regKeys[F * 8] : 0, chainPressed = carries ? regPressed[F * 8] : 0;
    Operand xs = base == null || x != base ? x : x.stepOnly(), ys = base == null || y != base ? y : y.stepOnly();
    // a subtraction is x + ~y + 1, and its carry in the borrow turned over; INC and DEC add and take the one they name
    boolean subtracts = !adds && !(i instanceof Inc || i instanceof Inc16), same = !step && !negates && (sixteen ? addend == null : beside == null);
    int all = (1 << x.keys.length) - 1, xv = x.value, yv = (step ? 1 : y.value) ^ (subtracts ? all : 0);
    int carry = (carries ? before[F] & 1 : 0) ^ (subtracts ? 1 : 0), slot = cp || sixteen ? -1 : step ? target(info) : Channels.R_A;
    // the values are taken as known only if they add up to what was written: if not (ADD HL,SP, a register not read back) every carry is assumed
    boolean known = !cp && (xv + yv + carry & all) == written(sixteen ? pair : null, slot);
    long[][] whole = known && flagless ? null : ripple(x, y, chain, chainPressed), sum = known ? ripple(x, y, chain, chainPressed, xv, yv, carry, same, subtracts) : whole;
    long[][] split = base == null ? null : known ? ripple(xs, ys, chain, chainPressed, xv, yv, carry, same, subtracts) : ripple(xs, ys, chain, chainPressed);
    // two cells added: either may be the one that moves, which only where it is stored will tell
    boolean both = adds && !same && xOwns && yOwns;
    Operand yStep = both ? y.stepOnly() : null;
    long[][] beyondY = !both ? null : known ? ripple(x, yStep, chain, chainPressed, xv, yv, carry, false, false) : ripple(x, yStep, chain, chainPressed);
    long[] keys = sum[0], pressed = sum[1], out = known ? sum[2] : null;
    int hops = Math.min(Math.min(x.hops, y.hops), carries ? regHops[F] : NONE);
    if (sixteen) {
      for (int half = 0; half < 2; half++) {
        int reg = pair[1 - half], origin = regOrigin[reg] >= 0 || !adds ? regOrigin[reg] : originOfTheOther(info, reg);
        other = !both || regOrigin[addend[1 - half]] < 0 ? null : new Other(regOrigin[addend[1 - half]], new long[][]{slice(beyondY[0], half), slice(beyondY[1], half)});
        setReg(reg, slice(keys, half), slice(pressed, half), split == null ? null : new long[][]{slice(split[0], half), slice(split[1], half)}, hops, origin);
      }
      other = null;
      if (!flagless)
        flagsFrom(carries ? CARRY16 : SUM16, whole[0], whole[1], whole[0], whole[1], out, hops);
      return;
    }
    if (both)
      other = new Other(y.origin, new long[][]{beyondY[0], beyondY[1]});
    if (!cp)
      writeTarget(slot, keys, pressed, split, hops, x.origin >= 0 || !adds ? x.origin : originOfTheOther(info, slot));
    other = null;
    if (!flagless)
      flagsFrom(step ? STEP : SUM, whole[0], whole[1], cp ? y.keys : whole[0], cp ? y.pressed : whole[1], out, hops);
  }

  private void exx() {
    exchange(new int[]{Channels.R_B, Channels.R_BX}, new int[]{Channels.R_C, Channels.R_CX}, new int[]{Channels.R_D, Channels.R_DX},
        new int[]{Channels.R_E, Channels.R_EX}, new int[]{Channels.R_H, Channels.R_HX}, new int[]{Channels.R_L, Channels.R_LX});
  }

  /** EX DE,HL and EX AF,AF': each register takes what the other carried. */
  private void ex(Z80OpcodeInfo info) {
    if (Arrays.stream(info.writeSlots).anyMatch(slot -> slot == Channels.R_A))
      exchange(new int[]{Channels.R_A, Channels.R_AX}, new int[]{F, Channels.R_FX});
    else
      exchange(new int[]{Channels.R_D, Channels.R_H}, new int[]{Channels.R_E, Channels.R_L});
  }

  private void exchange(int[]... swaps) {
    for (int[] swap : swaps)
      swap(swap[0], swap[1]);
  }

  private void swap(int a, int b) {
    for (int bit = 0; bit < 8; bit++) {
      long k = regKeys[a * 8 + bit], p = regPressed[a * 8 + bit];
      regKeys[a * 8 + bit] = regKeys[b * 8 + bit];
      regPressed[a * 8 + bit] = regPressed[b * 8 + bit];
      regKeys[b * 8 + bit] = k;
      regPressed[b * 8 + bit] = p;
    }
    Other ot = regOther[a];
    regOther[a] = regOther[b];
    regOther[b] = ot;
    long[][] st = regStep[a];
    regStep[a] = regStep[b];
    regStep[b] = st;
    int h = regHops[a], o = regOrigin[a], m = regMask[a];
    regHops[a] = regHops[b];
    regOrigin[a] = regOrigin[b];
    regMask[a] = regMask[b];
    regHops[b] = h;
    regOrigin[b] = o;
    regMask[b] = m;
  }

  /** a load of one byte: its bits travel as they are. */
  private static boolean byteLoad(Z80OpcodeInfo info) {
    int registers = 0;
    for (int slot : info.writeSlots)
      if (slot < SLOTS)
        registers++;
    return registers <= 1;
  }

  private void load(Z80OpcodeInfo info) {
    Operand source = operand(info);
    int target = target(info);
    other = dataReads().isEmpty() ? otherOfTheValue(info) : null;
    writeTarget(target, source.keys, source.pressed, source.step, source.hops, source.origin);
    if (target >= 0 && target < SLOTS)
      regMask[target] = source.origin < 0 ? 0 : source.mask;
  }

  /** the other cell of the one register a load takes its value from. */
  private Other otherOfTheValue(Z80OpcodeInfo info) {
    for (int slot : info.readSlots)
      if (slot < SLOTS && slot != F && (info.valReads >> slot & 1) == 1)
        return regOther[slot];
    return null;
  }

  /** a load of a pair: each byte travels to its half, and a pair stored back where it came from is one write of 16 bits. */
  private void loadPair(Z80OpcodeInfo info) {
    if (stores.size() == 2) {
      int[] pair = pairOf(valueSlots(info));
      int[] low = stores.get(0)[0] <= stores.get(1)[0] ? stores.get(0) : stores.get(1);
      int[] high = low == stores.get(0) ? stores.get(1) : stores.get(0);
      int lowSlot = pair == null ? -1 : pair[1], highSlot = pair == null ? -1 : pair[0];
      Operand lo = lowSlot < 0 ? nothing(8) : register(lowSlot), hi = highSlot < 0 ? nothing(8) : register(highSlot);
      int lowOrigin = lowSlot < 0 ? -1 : regOrigin[lowSlot], highOrigin = highSlot < 0 ? -1 : regOrigin[highSlot];
      Other lowOther = lowSlot < 0 ? null : regOther[lowSlot], highOther = highSlot < 0 ? null : regOther[highSlot];
      if (lowOther != null && highOther != null && !descends(lowOrigin, low[0]) && descends(lowOther.origin, low[0]) && descends(highOther.origin, high[0])) {
        lowOrigin = lowOther.origin;
        highOrigin = highOther.origin;
      }
      if (!carried(low, high)) {
        other = lowSlot < 0 ? null : regOther[lowSlot];
        setMem(low, lo.keys, lo.pressed, lo.step, lo.hops, lowOrigin);
        other = highSlot < 0 ? null : regOther[highSlot];
        setMem(high, hi.keys, hi.pressed, hi.step, hi.hops, highOrigin);
        return;
      }
      long keys = label(low[0], lo.keys, lo.pressed, lo.hops, lowOrigin) | label(high[0], hi.keys, hi.pressed, hi.hops, highOrigin);
      long pressed = whole(memPressed, low[0]) | whole(memPressed, high[0]);
      boolean self = keeps(low[0], lowOrigin) & keeps(high[0], highOrigin);
      cameBack(low);
      cameBack(high);
      if (label == null && keys != 0 && (high[1] != high[2] || low[1] != low[2]))
        writes.add(new KeyWrite(frame.getAsInt(), pc, low[0], 2, high[2] << 8 | low[2], high[1] << 8 | low[1], self, keys,
            pressed, Math.min(storesAway(low[0]), storesAway(high[0])), decided()));
      return;
    }
    int[] pair = pairOf(info.writeSlots);
    if (pair == null)
      return;
    List<int[]> data = dataReads();
    if (!data.isEmpty()) {
      // a word may be told as one read: the high byte is the next address
      int low = data.stream().mapToInt(read -> read[0]).min().orElseThrow(), high = (low + 1) & 0xffff;
      setReg(pair[1], memKeysOf(low), memPressedOf(low), null, memHops[low], low);
      setReg(pair[0], memKeysOf(high), memPressedOf(high), null, memHops[high], high);
    } else {
      // LD rr,nn: each half takes its byte of the instruction, which code may have rewritten
      List<int[]> own = reads.stream().filter(effects::ofTheInstruction).sorted(java.util.Comparator.comparingInt(read -> read[0])).toList();
      Operand lo = own.size() < 2 ? nothing(8) : immediate(own.get(0)), hi = own.size() < 2 ? nothing(8) : immediate(own.get(1));
      setReg(pair[1], lo.keys, lo.pressed, null, lo.hops, -1);
      setReg(pair[0], hi.keys, hi.pressed, null, hi.hops, -1);
    }
  }

  /** the pair moved by more than its two bytes did each on their own: a byte went into the other. */
  private static boolean carried(int[] low, int[] high) {
    return (short) ((high[2] << 8 | low[2]) - (high[1] << 8 | low[1])) != (short) (((byte) (high[2] - high[1]) << 8) + (byte) (low[2] - low[1]));
  }

  private static int[] valueSlots(Z80OpcodeInfo info) {
    int[] out = new int[info.readSlots.length];
    int n = 0;
    for (int i = 0; i < info.readSlots.length; i++)
      if ((info.valReads >> info.readSlots[i] & 1) == 1)
        out[n++] = info.readSlots[i];
    return Arrays.copyOf(out, n);
  }

  private static Operand nothing(int bits) {
    return new Operand(new long[bits], new long[bits], NONE, 0, -1, 0, null);
  }

  // ---------------- everything else: the union of what it read, to all it wrote ----------------

  private void union(Instruction instruction, Z80OpcodeInfo info) {
    union(instruction, info, null);
  }

  /** @param read the keys, and those pressed, of what it read from a port and stored; null when what it stores comes from what it read of the machine */
  private void union(Instruction instruction, Z80OpcodeInfo info, long[][] read) {
    long keys = 0, pressed = 0;
    int hops = NONE;
    for (int slot : info.readSlots)
      if (slot < SLOTS && !info.bulk) {
        keys |= whole(regKeys, slot);
        pressed |= whole(regPressed, slot);
        hops = Math.min(hops, regHops[slot]);
      }
    for (int[] each : dataReads()) {
      keys |= whole(memKeysOf(each[0]), 0);
      pressed |= whole(memPressedOf(each[0]), 0);
      hops = Math.min(hops, memHops[each[0]]);
    }
    long[] k = new long[8], p = new long[8];
    Arrays.fill(k, keys);
    Arrays.fill(p, pressed);
    for (int slot : info.writeSlots)
      if (slot < SLOTS && !info.bulk)
        setReg(slot, k, p, null, hops, -1);
    if (read != null) {
      setMem(stores.get(0), read[0], read[1], null, 0, -1);
      return;
    }
    int self = -1;
    for (int[] each : dataReads())
      self = each[0];
    for (int[] store : stores)
      setMem(store, k, p, null, hops, info.bulk ? self : store[0] == self || originOfValueFor(info, store[0]) ? store[0] : -1);
  }

  // ---------------- the stack: what was pushed is what is popped ----------------

  private void stack(Instruction instruction, Z80OpcodeInfo info) {
    int spNow = stackPointer.read();
    if (instruction instanceof Push push) {
      int[] pair = pairOf(info.readSlots);
      for (int half = 0; half < 2; half++)
        copyToMemory(pair == null ? -1 : pair[1 - half], (spNow + half) & 0xffff);
    } else if (instruction instanceof Pop) {
      int[] pair = pairOf(info.writeSlots);
      for (int half = 0; half < 2; half++)
        copyFromMemory((sp + half) & 0xffff, pair == null ? -1 : pair[1 - half]);
    } else if (instruction instanceof Ex) {
      int[] pair = pairOf(info.writeSlots);
      for (int half = 0; half < 2; half++)
        swapWithMemory(pair[1 - half], (sp + half) & 0xffff);
    } else if (spNow == (sp - 2 & 0xffff)) {
      copyToMemory(-1, spNow);
      copyToMemory(-1, (spNow + 1) & 0xffff);
    }
  }

  private static int[] pairOf(int[] slots) {
    return pairOf(slots, null);
  }

  private static int[] pairOf(int[] slots, int[] except) {
    for (int[] pair : PAIRS)
      for (int slot : slots)
        if (slot == pair[0] && pair != except)
          return pair;
    for (int slot : slots)
      if (slot == Channels.R_A)
        return new int[]{Channels.R_A, F};
    return null;
  }

  private void copyToMemory(int slot, int address) {
    for (int b = 0; b < 8; b++) {
      memKeys[address * 8 + b] = slot < 0 ? 0 : regKeys[slot * 8 + b];
      memPressed[address * 8 + b] = slot < 0 ? 0 : regPressed[slot * 8 + b];
    }
    if (label != null && slot >= 0)
      reached[address] |= whole(regKeys, slot) & ~KEYS;
    memHops[address] = slot < 0 ? NONE : regHops[slot];
    memOrigin[address] = slot < 0 || descends(regOrigin[slot], address) ? -1 : regOrigin[slot];
    memOther[address] = slot < 0 ? null : regOther[slot];
    memWritten[address] = serial;
  }

  private void swapWithMemory(int slot, int address) {
    long[] keys = memKeysOf(address), pressed = memPressedOf(address);
    int hops = memHops[address], origin = memOrigin[address];
    Other pushed = memOther[address];
    copyToMemory(slot, address);
    other = pushed;
    setReg(slot, keys, pressed, null, hops, origin);
  }

  private void copyFromMemory(int address, int slot) {
    if (slot < 0)
      return;
    other = memOther[address];
    setReg(slot, memKeysOf(address), memPressedOf(address), null, memHops[address], memOrigin[address]);
  }

  // ---------------- operands, targets and the stores ----------------

  private record Operand(long[] keys, long[] pressed, int hops, int value, int origin, int mask, long[][] step) {
    Operand stepOnly() {
      return new Operand(step == null ? new long[keys.length] : step[0], step == null ? new long[keys.length] : step[1], hops, value, origin, mask, step);
    }
  }

  private Operand register(int slot) {
    return new Operand(slice(regKeys, slot), slice(regPressed, slot),
        regHops[slot], slot < NAMES.length ? before[slot] : 0, regOrigin[slot], regMask[slot], regStep[slot]);
  }

  /** what the instruction took its value from: a register, a byte of memory, or its own immediate. */
  private Operand operand(Z80OpcodeInfo info) {
    List<int[]> data = dataReads();
    if (!data.isEmpty())
      return fromMemory(data.get(data.size() - 1), info);
    for (int i = 0; i < info.readSlots.length; i++) {
      int slot = info.readSlots[i];
      if (slot < SLOTS && slot != F && (info.valReads >> info.readSlots[i] & 1) == 1 && !(slot == Channels.R_A && info.readSlots.length > 1
          && hasOtherValue(info, i)))
        return register(slot);
    }
    for (int[] read : reads)
      if (effects.ofTheInstruction(read))
        return immediate(read);
    return nothing(8);
  }

  /** the operand of an operation on the accumulator: memory, another register, the immediate, or A itself (AND A). */
  private Operand besideA(Z80OpcodeInfo info) {
    Operand beside = beside(info);
    return beside == null ? register(Channels.R_A) : beside;
  }

  /** the other operand of an operation on the accumulator, or null where it is A with itself. */
  private Operand beside(Z80OpcodeInfo info) {
    List<int[]> data = dataReads();
    if (!data.isEmpty())
      return fromMemory(data.get(data.size() - 1), info);
    for (int i = 0; i < info.readSlots.length; i++) {
      int slot = info.readSlots[i];
      if (slot < SLOTS && slot != F && slot != Channels.R_A && (info.valReads >> slot & 1) == 1)
        return register(slot);
    }
    for (int[] read : reads)
      if (effects.ofTheInstruction(read))
        return immediate(read);
    return null;
  }

  /**
   * The instruction's own byte: code a store rewrote carries the keys of that store -self-modifying
   * code keeps a key in the operand of a later instruction.
   */
  private Operand immediate(int[] read) {
    if (whole(memKeys, read[0]) == 0 && (label == null || label[read[0]] == 0))
      return new Operand(new long[8], new long[8], NONE, read[1], IMMEDIATE, 0, null);
    long[] keys = memKeysOf(read[0]), pressed = memPressedOf(read[0]);
    boolean keyed = (whole(keys, 0) & KEYS) != 0;
    return new Operand(keys, pressed, keyed ? memHops[read[0]] : NONE, read[1], IMMEDIATE, 0, null);
  }

  /**
   * A byte read from memory: its own keys, and those of the registers that made its address -a table
   * indexed by a key gives a value that depends on the key, whatever the table holds.
   */
  private Operand fromMemory(int[] read, Z80OpcodeInfo info) {
    long[] keys = memKeysOf(read[0]), pressed = memPressedOf(read[0]);
    long indexKeys = 0, indexPressed = 0;
    int hops = memHops[read[0]];
    for (int slot : info.readSlots)
      if (slot < SLOTS && (info.addrReads >> slot & 1) == 1) {
        indexKeys |= whole(regKeys, slot);
        indexPressed |= whole(regPressed, slot);
        if ((whole(regKeys, slot) & KEYS) != 0)
          hops = Math.min(hops, regHops[slot]);
      }
    for (int b = 0; b < 8; b++) {
      keys[b] |= indexKeys;
      pressed[b] |= indexPressed;
    }
    return new Operand(keys, pressed, hops, read[1], read[0], 0xff, null);
  }

  /** whether a value read other than A's is there: for A op r the operand is r, not A. */
  private static boolean hasOtherValue(Z80OpcodeInfo info, int aIndex) {
    for (int i = 0; i < info.readSlots.length; i++)
      if (i != aIndex && info.readSlots[i] < SLOTS && info.readSlots[i] != F && (info.valReads >> info.readSlots[i] & 1) == 1)
        return true;
    return false;
  }

  private int target(Z80OpcodeInfo info) {
    for (int slot : info.writeSlots)
      if (slot < SLOTS && slot != F)
        return slot;
    return -1;
  }

  /** to the register the instruction wrote, or to the byte of memory it stored. */
  private void writeTarget(int slot, long[] keys, long[] pressed, long[][] step, int hops, int origin) {
    if (!stores.isEmpty()) {
      for (int[] store : stores)
        setMem(store, keys, pressed, step, hops, origin);
    } else if (slot >= 0)
      setReg(slot, keys, pressed, step, hops, origin);
  }

  /** a sum does not care which side the cell is on: 2 + X is X + 2. */
  private int originOfTheOther(Z80OpcodeInfo info, int written) {
    for (int[] read : dataReads())
      return read[0];
    int half = -1;
    for (int[] pair : PAIRS)
      half = pair[0] == written ? 0 : pair[1] == written ? 1 : half;
    for (int i = 0; i < info.readSlots.length; i++) {
      int slot = info.readSlots[i];
      if (slot >= SLOTS || slot == written || slot == F || (info.valReads >> slot & 1) == 0 || Arrays.stream(info.writeSlots).anyMatch(w -> w == slot))
        continue;
      if (half < 0)
        return regOrigin[slot];
      for (int[] pair : PAIRS)
        if (pair[half] == slot)
          return regOrigin[slot];
    }
    return -1;
  }

  private boolean originOfValueFor(Z80OpcodeInfo info, int address) {
    for (int i = 0; i < info.readSlots.length; i++) {
      int slot = info.readSlots[i];
      if (slot < SLOTS && (info.valReads >> info.readSlots[i] & 1) == 1 && regOrigin[slot] == address)
        return true;
    }
    return false;
  }

  private List<int[]> dataReads() {
    return effects.dataReads();
  }

  private void setReg(int slot, long[] keys, long[] pressed, long[][] step, int hops, int origin) {
    long sk = stretchKeys(), sp = stretchPressed();
    couldWrite(slot * 8);
    hops = whole(pressed, 0) == 0 ? NONE : hops;
    System.arraycopy(sk == 0 ? keys : stretched(keys, sk), 0, regKeys, slot * 8, 8);
    System.arraycopy(sp == 0 ? pressed : stretched(pressed, sp), 0, regPressed, slot * 8, 8);
    regStep[slot] = step == null ? null : new long[][]{stretched(step[0], sk), stretched(step[1], sp)};
    regHops[slot] = Math.min(hops, stretchHops());
    regOrigin[slot] = origin;
    regMask[slot] = 0;
    regWritten[slot] = serial;
    regOther[slot] = other;
  }

  private long[] stretched(long[] bits, long stretch) {
    long[] out = new long[8];
    for (int b = 0; b < 8; b++)
      out[b] = bits[b] | stretch * (touched >> b & 1);
    return out;
  }

  private void setMem(int[] store, long[] keys, long[] pressed, long[][] step, int hops, int origin) {
    if (other != null && !descends(origin, store[0]) && descends(other.origin, store[0])) {
      origin = other.origin;
      step = other.step;
    }
    boolean self = keeps(store[0], origin);
    memOther[store[0]] = null;
    long all = self && step != null ? label(store[0], withLabels(step[0], keys), step[1], hops, origin) : label(store[0], keys, pressed, hops, origin);
    cameBack(store);
    if (label == null && all != 0 && store[1] != store[2])
      writes.add(new KeyWrite(frame.getAsInt(), pc, store[0], 1, store[2], store[1], self, all,
          whole(memPressed, store[0]), storesAway(store[0]), decided()));
  }

  /** the keys of the step alone, but every label the value has: a step in its place does not take the other cells out of it. */
  private long[] withLabels(long[] step, long[] keys) {
    if (label == null)
      return step;
    long[] all = new long[8];
    for (int b = 0; b < 8; b++)
      all[b] = step[b] | keys[b] & ~KEYS;
    return all;
  }

  /** a labelled cell just stored: a step of its own when what it holds now has its label, a key, and is another value. */
  private void cameBack(int[] store) {
    if (label == null || label[store[0]] == 0 || store[1] == store[2])
      return;
    long carried = whole(memKeys, store[0]);
    if ((carried & label[store[0]]) != 0 && (carried & KEYS) != 0)
      writes.add(new KeyWrite(frame.getAsInt(), pc, store[0], 1, store[2], store[1], true, carried & KEYS,
          whole(memPressed, store[0]), storesAway(store[0]), decided()));
  }

  /**
   * whether the byte stored at {@code address} comes from its own value: a step of its own. A value a copy from another cell
   * just gave it is not its own yet: taken and changed in its place -a working copy of a coordinate shifted to draw another
   * piece of a sprite, as Draconus does with 63BC from ED81- it is still the other's, and keeps that one's keys. It stops being
   * given at the first change made to it in its place: from then on the cell moves by itself (a shot set at the player once,
   * then flying with the key). A constant is no other cell's value: a byte set to one is its own from its first step.
   */
  private boolean keeps(int address, int origin) {
    boolean back = descends(origin, address), self = back && !given[address];
    if (origin != address)
      memOrigin[address] = back ? -1 : origin;
    given[address] = !back && origin >= 0;
    return self;
  }

  private boolean descends(int origin, int address) {
    while (origin >= 0 && origin != address)
      origin = memOrigin[origin];
    return origin == address;
  }

  /** the decisions open now, innermost first. */
  private List<Decided> decided() {
    return stretches.stream().map(Stretch::decided).toList();
  }

  /** how many stores the keys a byte just written carries went through before this one. */
  private int storesAway(int address) {
    return memHops[address] == NONE ? 0 : memHops[address] - 1;
  }

  /** the byte of memory takes the keys, and those of the stretches open; the keys it now carries. */
  private long label(int address, long[] keys, long[] pressed, int hops, int origin) {
    long sk = stretchKeys(), sp = stretchPressed();
    long[] k = sk == 0 ? keys : stretched(keys, sk);
    System.arraycopy(k, 0, memKeys, address * 8, 8);
    if (label != null)
      reached[address] |= whole(k, 0) & ~KEYS;
    System.arraycopy(sp == 0 ? pressed : stretched(pressed, sp), 0, memPressed, address * 8, 8);
    int carried = Math.min(whole(pressed, 0) == 0 ? NONE : hops, stretchHops());
    memHops[address] = carried == NONE ? NONE : carried + 1;
    memWritten[address] = serial;
    return whole(k, 0) & KEYS;
  }

  /** what a byte of memory carries now: the keys read again since it was written are gone. */
  private long[] memKeysOf(int address) {
    long[] keys = without(slice(memKeys, address), stale(address));
    if (label != null && label[address] != 0)
      for (int b = 0; b < 8; b++)
        keys[b] |= label[address];
    return keys;
  }

  private long[] memPressedOf(int address) {
    return without(slice(memPressed, address), stale(address));
  }

  /** a byte written this frame or the last -or lap- keeps the keys still held down; older ones, keys changed, or keys up, are gone. */
  private long stale(int address) {
    long when = memWritten[address], read = readAgainSince(when);
    long down = read & heldDown, may = down == 0 ? 0 : recent(when, down);
    return may != 0 ? read & ~(may & ~changedSince(when)) : read;
  }

  /** every reading renews the key; only a change of how it is found marks it changed. */
  private void readAs(int key, boolean down) {
    byte now = (byte) (down ? 2 : 1);
    keyRead[key] = serial;
    everRead |= 1L << key;
    if (readings == 0 || readAt[readings - 1] != serial) {
      if (readings == readAt.length) {
        readAt = Arrays.copyOf(readAt, readings * 2);
        readKeys = Arrays.copyOf(readKeys, readings * 2);
      }
      readAt[readings++] = serial;
    }
    readKeys[readings - 1] |= 1L << key;
    if (keyWas[key] != now) {
      keyWas[key] = now;
      keyChanged[key] = serial;
    }
    heldDown = down ? heldDown | 1L << key : heldDown & ~(1L << key);
  }

  /** the keys found changed after {@code when}. */
  private long changedSince(long when) {
    long stale = 0;
    for (long keys = everRead; keys != 0; keys &= keys - 1) {
      int key = Long.numberOfTrailingZeros(keys);
      if (keyChanged[key] > when)
        stale |= 1L << key;
    }
    return stale;
  }

  /**
   * The keys whose lap began again after {@code when}: what a register or a decision carried from before is no longer
   * this lap's doing. What the program wrote is its own laps' business, whatever an interrupt reads meanwhile; what
   * was written inside an interrupt -an odd serial- is also that of the laps of what runs there.
   */
  private long readSince(long when, long held) {
    long stale = ofTheProgram.since(when);
    if ((when & 1) != 0)
      stale |= insideTheInterrupt.since(when);
    return stale | noLapSince(when, held & ~stale);
  }

  /**
   * Of those keys, the ones read again after {@code when}, by whoever, whose reader tells no lap: the one that had last read
   * them then has not come back in twice the time it took. Nobody would ever end what it left, so any reading does, as before laps.
   */
  private long noLapSince(long when, long held) {
    if ((held & KEYS) == 0)
      return 0;
    long stale = 0;
    for (long left = readAgainSince(when) & held & KEYS; left != 0; left &= left - 1) {
      int key = Long.numberOfTrailingZeros(left);
      ReadersOfAKey readers = (when & 1) == 0 ? programReads[key] : anyoneReads[key]; // what only an interrupt reads has no lap in the program
      Reader who = readers == null ? null : readers.lastAt(when);
      if (who == null || !who.comesBack(frameNow))
        stale |= 1L << key;
    }
    return stale;
  }

  /** a call made: the ones it finds at or below its own return address have returned, or were thrown away. */
  private void called() {
    while (pending > 0 && callAt[pending - 1] <= (spAfter & 0xffff))
      pending--;
    if (pending == CALLS)
      pending = 0;
    callAt[pending] = spAfter & 0xffff;
    callBack[pending++] = mirror[spAfter & 0xffff] & 0xff | (mirror[spAfter + 1 & 0xffff] & 0xff) << 8;
  }

  /**
   * Who reads: the instruction and the calls that led to it, since a routine that reads called from two places is two
   * readers. Inside an interrupt, the calls made in it: where it landed is not part of who reads.
   */
  private int reader() {
    while (pending > 0 && (callAt[pending - 1] < (sp & 0xffff)
        || (mirror[callAt[pending - 1]] & 0xff | (mirror[callAt[pending - 1] + 1 & 0xffff] & 0xff) << 8) != callBack[pending - 1]))
      pending--;
    int reader = pc, top = interrupts.isEmpty() ? 0x10000 : interrupts.peek()[1];
    for (int i = pending - 1; i >= 0 && callAt[i] < top; i--)
      reader = reader * 31 + callBack[i] + 1;
    return reader;
  }

  /** the keys read again after {@code when}, by whoever: what a byte of memory goes by. */
  private long readAgainSince(long when) {
    long stale = 0;
    // the last readings first: most questions are about a moment a few readings ago
    for (int i = readings - 1, left = 16; i >= 0 && readAt[i] > when; i--) {
      stale |= readKeys[i];
      if (stale == everRead)
        return stale;
      if (--left == 0) {
        stale = 0;
        for (long keys = everRead; keys != 0; keys &= keys - 1) {
          int key = Long.numberOfTrailingZeros(keys);
          if (keyRead[key] > when)
            stale |= 1L << key;
        }
        return stale;
      }
    }
    return stale;
  }

  /** a register's keys as they stand: those read again since it was written are gone. */
  private void expire(int slot) {
    long stale = readSince(regWritten[slot], regStep[slot] != null ? KEYS : whole(regKeys, slot) | whole(regPressed, slot));
    if (stale == 0)
      return;
    for (int b = 0; b < 8; b++) {
      regKeys[slot * 8 + b] &= ~stale;
      regPressed[slot * 8 + b] &= ~stale;
    }
    if (regStep[slot] != null)
      for (long[] bits : regStep[slot])
        without(bits, stale);
    regWritten[slot] = serial;
  }

  private static long whole(long[] bits, int slot) {
    long all = 0;
    for (int b = 0; b < 8; b++)
      all |= bits[slot * 8 + b];
    return all;
  }

  private long[] flagsNow() {
    return slice(regKeys, F);
  }

  private long[] flagsPressedNow() {
    return slice(regPressed, F);
  }

  private static long[] wholeFlags(long[] bits) {
    long all = 0;
    for (long b : bits)
      all |= b;
    long[] flags = new long[8];
    Arrays.fill(flags, all);
    return flags;
  }

  private void setFlagsFromWhole(long[] keys, long[] pressed, int hops) {
    long[] flags = wholeFlags(keys), flagsPressed = wholeFlags(pressed);
    flags[0] = flags[1] = flags[4] = 0;
    flagsPressed[0] = flagsPressed[1] = flagsPressed[4] = 0;
    setReg(F, flags, flagsPressed, null, hops, -1);
  }
}
