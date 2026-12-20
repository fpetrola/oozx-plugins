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
import com.fpetrola.z80.method.Trace.Landed;
import com.fpetrola.z80.method.Trace.ScreenReach;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntSupplier;
import java.util.stream.IntStream;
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
 * interrupt reaches the program through what the routine leaves in memory. What a store carries
 * expires once the keys it carries are read again: a key held down is read anew every frame, and
 * what an old reading left in memory is not this frame's doing. A byte of memory written this frame
 * or the last is the exception: a key still held keeps owning it until the key is let go or
 * pressed anew, so a step saved between two readings, or a jump the key started, keep the key. A
 * frame here starts at its first keyboard reading: what is written before it counts as the last
 * frame's, and frames without readings do not count.
 *
 * <p>What it leaves is every write the keys reached that took a cell from its own value to another
 * ({@link KeyWrite}): what a key can be said to move. Deciding which ones it does move is a
 * technique's business, not this one's.
 */
public final class KeyFlow implements ExecutionListener {
  public static final int PLACES = 64 - Keys.COUNT;
  private static final long KEYS = (1L << Keys.COUNT) - 1;
  private static final int SLOTS = Channels.REG_SLOTS, F = Channels.R_F, NONE = Integer.MAX_VALUE, IMMEDIATE = -2;
  private static final RegisterName[] NAMES = {RegisterName.A, RegisterName.F, RegisterName.B, RegisterName.C,
      RegisterName.D, RegisterName.E, RegisterName.H, RegisterName.L, RegisterName.IXH, RegisterName.IXL,
      RegisterName.IYH, RegisterName.IYL};
  /** each 8-bit pair as {high, low}. */
  private static final int[][] PAIRS = {{Channels.R_B, Channels.R_C}, {Channels.R_D, Channels.R_E},
      {Channels.R_H, Channels.R_L}, {Channels.R_IXH, Channels.R_IXL}, {Channels.R_IYH, Channels.R_IYL}};

  /** a stretch of code a decision on keys governs, and what that decision has been seen to write in registers on its ways. */
  private record Stretch(int decision, int join, int sp, long keys, long pressed, int hops, long opened, Decided decided, BitSet could) {
  }

  private final State state;
  /** the registers of {@link #NAMES} and SP, looked up once: EXX and EX AF,AF' swap their values, not them. */
  private final Register[] registers;
  private final Register stackPointer;
  private final CodeMap map;
  private final IntSupplier frame;
  private final List<KeyWrite> writes = new ArrayList<>();
  private boolean keeping = true;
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
  /** the sum a place chose to do, not done yet: where it is, the bits of HL it changes and the places. */
  private int chosenAt = -1, chosenBits;
  private long chosenPlaces;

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
  private final int[] cells;
  /** the place each candidate cell is, and the bits of the cell the keys moved: the ones that carry the place. */
  private final long[] place;
  private final int[] placeBits;
  /** what each instruction last read in each page of memory, and the bits it has seen vary there. */
  private final int[][] lastRead = new int[0x10000][], varied = new int[0x10000][];
  private final long[][] memReach = new long[0x10000][];
  /**
   * The places of where a byte was put, travelling with it: a map whose square was chosen by the position,
   * scanned later by a loop that draws each square where its turn falls, takes the position to the screen only
   * through where the square was. First the column and the rows of the byte itself, which say nothing while it is
   * only copied -the axes of a buffer are its own, not the screen's-; then those of the squares whose byte was used
   * to find this one, which is the shape drawn for that square.
   * Last, the same two steps for the places that fell on the column and the rows at once, which say no axis.
   */
  private final long[][] regArea = new long[SLOTS][], memArea = new long[0x10000][];
  private long[] carried;
  /**
   * A map laid out as the screen but with 2, 4 or 8 bytes to a square -a list to draw, not a byte- has its column in
   * other bits of the address. Which of them is told by the loop that draws it: so many bytes of the map for each
   * square of the screen. Until it is told, an area keeps after its six the places that would be a column and those that
   * would be a row for each of the three sizes, of the byte itself and of what was found by it, and where in the map each was.
   */
  private static final int SIZES = 3, OF_IT = 6, FOUND_BY = OF_IT + 2 * SIZES, OF_IT_AT = FOUND_BY + 2 * SIZES, FOUND_BY_AT = OF_IT_AT + 1, AREA = FOUND_BY_AT + 1;
  private final long[][] memSplit = new long[0x10000][];
  /** for each instruction that draws, the last byte of a map it drew for, the square it drew, and the bytes to a square they keep telling. */
  private final int[] drewFor = new int[0x10000], drewAt = new int[0x10000], bytesToASquare = new int[0x10000];
  /** how far the last byte each instruction copied landed from where it came. */
  private final int[] copyGap = new int[0x10000];
  private final Map<ScreenReach, Long> reaches = new LinkedHashMap<>();
  /** of the pass of the copy being made, for each place brought as squares to the bitmap: the box it fell on; and what was noted last per place. */
  private final int[] landColumn = new int[PLACES], landLine = new int[PLACES], landRight = new int[PLACES], landBottom = new int[PLACES],
      landValue = new int[PLACES];
  private final long[] lastLanded = new long[PLACES];
  private long landing;
  private final List<Landed> landed = new ArrayList<>();
  /**
   * When each byte took what reached it and when it was last copied to the screen, counted in stores: a byte of a buffer
   * copied again with nothing new since it was last copied is what is left of an earlier drawing, not where the cell is now.
   */
  private final long[] reachedAt = new long[0x10000], copiedAt = new long[0x10000];
  private long storeCount;
  /** for each byte of the bitmap, the pass of the copy that last landed on it; the pass being made, and the frame its first copy was made in. */
  private final int[] passOf = new int[0x1800];
  private int pass = 1, passFrame;
  private boolean passStarted;

  /** the flow of the keys alone: no cell is followed to the screen. */
  public KeyFlow(State state, CodeMap map, IntSupplier frame) {
    this(state, map, frame, new int[0], new int[0]);
  }

  /** {@code moved} has, for each of the {@code cells}, the bits of it the keys moved: {@link KeyTrace#movedBits}. */
  public KeyFlow(State state, CodeMap map, IntSupplier frame, int[] cells, int[] moved) {
    if (cells.length > PLACES)
      throw new IllegalArgumentException(cells.length + " cells for " + PLACES + " places");
    if (moved.length != cells.length)
      throw new IllegalArgumentException(moved.length + " masks for " + cells.length + " cells");
    this.cells = cells;
    place = cells.length == 0 ? null : new long[0x10000];
    placeBits = cells.length == 0 ? null : new int[0x10000];
    for (int i = 0; i < cells.length; i++)
      if (moved[i] != 0) {
        place[cells[i]] |= 1L << Keys.COUNT + i;
        placeBits[cells[i]] |= moved[i];
      }
    this.state = state;
    registers = Arrays.stream(NAMES).map(state::getRegister).toArray(Register[]::new);
    stackPointer = state.getRegister(RegisterName.SP);
    this.map = map;
    this.frame = frame;
    Arrays.fill(regHops, NONE);
    Arrays.fill(memHops, NONE);
    Arrays.fill(regOrigin, -1);
    Arrays.fill(memOrigin, -1);
    Arrays.fill(copyGap, -1);
    Arrays.fill(lastLanded, -1L);
    this.effects = new InstructionEffects(state);
    this.reads = effects.reads;
    this.stores = effects.stores;
    this.mirror = effects.mirror;
  }

  /** every write the keys reached that took a cell from its own value to another, in the order they happened. */
  public List<KeyWrite> writes() {
    return writes;
  }

  /** for the replays that only want the reach of the screen: the writes are not kept. */
  public void forgetWrites() {
    keeping = false;
  }

  public List<ScreenReach> screenReaches() {
    return reaches.entrySet().stream().map(e -> new ScreenReach(e.getKey().pc(), e.getKey().attributes(), e.getKey().horizontal(),
        e.getKey().vertical(), e.getKey().value(), e.getKey().squares(), e.getValue())).toList();
  }

  /** where each cell brought with no axis fell, pass by pass of the copy: {@link Landed}. */
  public List<Landed> landed() {
    closeTheLanding();
    return List.copyOf(landed);
  }

  /** the pass of the copy ends for what landed in it, noted at the frame of its first copy: a cell is noted when its value or its box differ from the last noted. */
  private void closeTheLanding() {
    for (long open = landing; open != 0; open &= open - 1) {
      int i = Long.numberOfTrailingZeros(open) - Keys.COUNT;
      int value = landValue[i];
      long now = (long) value << 32 | landColumn[i] << 24 | landLine[i] << 16 | landRight[i] << 8 | landBottom[i];
      if (now != lastLanded[i]) {
        lastLanded[i] = now;
        landed.add(new Landed(passFrame, cells[i], value, landColumn[i], landLine[i], landRight[i], landBottom[i]));
      }
    }
    landing = 0;
  }

  private static int lineOf(int address) {
    return address >> 8 & 7 | address >> 2 & 0x38 | address >> 5 & 0xc0;
  }

  /**
   * A copy from outside the screen to the bitmap, whatever it brings and whether it keeps the layout or not: the copies
   * make passes, and a pass brings the box of each place together. The game's loop is not tied to the frame, so a pass may
   * start in one frame and end in the next, and the box is closed by the pass, not by the frame: a pass ends when a copy
   * lands on a byte of the bitmap already copied to in it, whatever the order of the copy (down or up the screen, along
   * the addresses, one line). Every copy counts, even the first of an instruction, which brings nothing, so that a pass
   * starts where the copy starts and not half way.
   */
  private void copiedToTheBitmap(int address) {
    int at = address - 0x4000;
    if (passOf[at] == pass) {
      if (landing != 0)
        closeTheLanding();
      pass++;
      passStarted = false;
    }
    if (!passStarted)
      passFrame = frame.getAsInt();
    passStarted = true;
    passOf[at] = pass;
  }

  private void land(long places, int address) {
    int column = address & 31, line = lineOf(address);
    for (long open = places & ~KEYS; open != 0; open &= open - 1) {
      long bit = open & -open;
      int i = Long.numberOfTrailingZeros(bit) - Keys.COUNT;
      if ((landing & bit) == 0) {
        landColumn[i] = landRight[i] = column;
        landLine[i] = landBottom[i] = line;
      } else {
        landColumn[i] = Math.min(landColumn[i], column);
        landLine[i] = Math.min(landLine[i], line);
        landRight[i] = Math.max(landRight[i], column);
        landBottom[i] = Math.max(landBottom[i], line);
      }
      landValue[i] = mirror[cells[i]] & 0xff; // the value of the cell as its bytes are copied, the last copy of the pass winning: the pass may end after it changed
      landing |= bit;
    }
  }

  @Override
  public void beforeExecution(Instruction instruction) {
    pc = state.getPc().read();
    sp = stackPointer.read();
    if (expected >= 0 && pc != expected && pc != (expected & 0xffff)) {
      interrupts.push(new int[]{mirror[sp & 0xffff] | mirror[(sp + 1) & 0xffff] << 8, spAfter});
      suspended.push(stretches);
      stretches = new ArrayDeque<>();
      summed = false;
    }
    if (!interrupts.isEmpty() && pc == interrupts.peek()[0] && sp == interrupts.peek()[1]) {
      interrupts.pop();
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
      long stale = readSince(s.opened) & s.keys;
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
      long stale = readSince(s.opened) & s.keys;
      if (stale != 0 || stale == s.keys || pc == s.decision && sp == s.sp || sp > s.sp || s.join >= 0 && pc == s.join && sp >= s.sp)
        return false;
    }
    return true;
  }

  /** where the ways of a decision meet, what the way not taken was seen to write in a register kept its value because of the keys. */
  private void wouldHaveWritten(Stretch s) {
    for (int bit = s.could.nextSetBit(0); bit >= 0; bit = s.could.nextSetBit(bit / 8 * 8 + 8)) {
      int slot = bit / 8;
      long stale = readSince(regWritten[slot]);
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
    boolean stacked = info.suppressMem && !info.bulk || instruction instanceof Push || instruction instanceof Pop
        || instruction instanceof Call || instruction instanceof RST;
    other = null;
    boolean calls = instruction instanceof Call || instruction instanceof RST;
    carried = calls || instruction instanceof Exx || instruction instanceof Ex ? null : carriedBy(info, instruction instanceof Pop);
    if (stacked)
      stack(instruction, info);
    else if (instruction instanceof In)
      in(info);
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
    else
      union(instruction, info);
    if (!(instruction instanceof Exx) && !(instruction instanceof Ex && stores.isEmpty() && dataReads().isEmpty()))
      for (int slot : info.writeSlots)
        if (slot < SLOTS && slot != F && !info.bulk && !(stacked && slot == Channels.R_SP))
          regArea[slot] = carried;
    carried = null;
    if (pc == chosenAt)
      chosen();
    if (instruction instanceof ConditionalInstruction<?> conditional && map.decides(pc))
      decide(conditional, info);
  }

  /**
   * The area of what this instruction reads: that of the values as it is, and that of what made the address of
   * a byte read as the squares it was found by. A POP reads where SP points, which a drawing sets on the shape
   * it is about to take.
   */
  private long[] carriedBy(Z80OpcodeInfo info, boolean pops) {
    if (cells.length == 0)
      return null;
    long[] area = null;
    List<int[]> data = dataReads();
    for (int slot : info.readSlots)
      if (slot < SLOTS && slot != F && slot != Channels.R_SP && regArea[slot] != null) {
        if ((info.valReads >> slot & 1) == 1 && !info.bulk)
          area = merge(area, regArea[slot]);
        if ((info.addrReads >> slot & 1) == 1 && !data.isEmpty())
          area = merge(area, found(regArea[slot]));
      }
    for (int[] read : data)
      area = held(area, read[0]);
    if (pops) {
      if (regArea[Channels.R_SP] != null)
        area = merge(area, found(regArea[Channels.R_SP]));
      area = held(held(area, sp & 0xffff), sp + 1 & 0xffff);
    }
    return area;
  }

  /**
   * A byte of the screen brings only where it is: the squares it was drawn for have arrived, and what is drawn over
   * it is not drawn for them. A byte of anywhere else whose column and rows both come from one place is not in a map
   * laid out as the screen is, 32 to a row, and where it was put says neither axis of that place, only that it chose it.
   */
  private long[] held(long[] area, int address) {
    boolean screen = address >= 0x4000 && address < 0x5B00;
    if (memReach[address] != null) {
      long column = memReach[address][0], rows = memReach[address][1], mixed = screen ? 0 : column & rows;
      long[] own = new long[AREA];
      own[0] = column & ~mixed;
      own[1] = rows & ~mixed;
      own[4] = mixed;
      if (!screen && memSplit[address] != null) {
        System.arraycopy(memSplit[address], 0, own, OF_IT, 2 * SIZES);
        own[OF_IT_AT] = address;
      }
      area = merge(area, own);
    }
    return memArea[address] == null || screen ? area : merge(area, memArea[address]);
  }

  /** what is read at an address made with a byte of that area. */
  private static long[] found(long[] area) {
    long[] found = new long[AREA];
    found[2] = area[0] | area[2];
    found[3] = area[1] | area[3];
    found[5] = area[4] | area[5];
    for (int i = 0; i < 2 * SIZES; i++)
      found[FOUND_BY + i] = area[OF_IT + i] | area[FOUND_BY + i];
    found[FOUND_BY_AT] = area[OF_IT_AT] != 0 ? area[OF_IT_AT] : area[FOUND_BY_AT];
    return found;
  }

  private static long[] merge(long[] area, long[] more) {
    if (area == null)
      return more.clone();
    long[] both = new long[more.length];
    for (int i = 0; i < OF_IT_AT; i++)
      both[i] = area[i] | more[i];
    for (int i = OF_IT_AT; i < AREA; i++)
      both[i] = more[i] != 0 ? more[i] : area[i];
    return both;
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
    if (onAFlag && (keys & ~KEYS) != 0)
      sumOrNot(keys & ~KEYS);
    int cell = onAFlag && regMask[F] != 0 ? regOrigin[F] : -1;
    keys &= KEYS;
    if (keys != 0) {
      summed = false;
      stretches.push(new Stretch(pc, map.joinOf(pc), sp, keys, pressed, hops, serial,
          new Decided(pc, expected, cell, cell < 0 ? 0 : regMask[F], cell < 0 ? 0 : mirror[cell] & regMask[F]),
          couldWrite.computeIfAbsent(pc, k -> new BitSet())));
    }
  }

  /**
   * A jump over one ADD HL,rr and nothing else is a sum done or not: what a multiplication written by hand does for each
   * bit of a number. That bit chooses nothing but the bits of HL in which HL and HL + rr differ, and those take its places.
   * The places of a cell go through no other decision: what it chooses to run is not where it draws.
   */
  private void sumOrNot(long places) {
    int sum = pc + length & 0xffff, jump = mirror[pc] & 0xff, opcode = mirror[sum] & 0xff;
    boolean over = length == 2 && (jump & 0xE7) == 0x20 && mirror[pc + 1 & 0xffff] == 1
        || length == 3 && (jump & 0xC7) == 0xC2 && (mirror[pc + 1 & 0xffff] & 0xff | (mirror[pc + 2 & 0xffff] & 0xff) << 8) == (sum + 1 & 0xffff);
    if (!over || opcode != 0x09 && opcode != 0x19 && opcode != 0x29)
      return;
    int hl = now(Channels.R_H) << 8 | now(Channels.R_L);
    int other = opcode == 0x09 ? now(Channels.R_B) << 8 | now(Channels.R_C) : opcode == 0x19 ? now(Channels.R_D) << 8 | now(Channels.R_E) : hl;
    chosenPlaces = places;
    chosenBits = hl ^ hl + other & 0xffff;
    if (expected == sum)
      chosenAt = sum;
    else
      chosen();
  }

  /** the bits of HL a sum done or not changes take the places of what chose it. */
  private void chosen() {
    for (int bits = chosenBits & 0xffff; bits != 0; bits &= bits - 1) {
      int bit = Integer.numberOfTrailingZeros(bits);
      regKeys[(bit < 8 ? Channels.R_L : Channels.R_H) * 8 + bit % 8] |= chosenPlaces;
    }
    chosenAt = -1;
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

  /** the keys enter: one per bit of each half row the port selected, pressed where the bit read 0. */
  private void in(Z80OpcodeInfo info) {
    int port = inPort();
    int target = info.writeSlots.length > 0 && info.writeSlots[0] < SLOTS ? info.writeSlots[0] : Channels.R_A;
    int value = registers[target].read() & 0xff;
    long[] keys = new long[8], pressed = new long[8];
    serial++;
    int f = frame.getAsInt();
    if (f != frameNow) {
      frameNow = f;
      lastFrameFrom = thisFrameFrom;
      thisFrameFrom = serial;
    }
    if ((port & 1) == 0)
      for (int row = 0; row < 8; row++)
        if ((port >> (8 + row) & 1) == 0)
          for (int bit = 0; bit < 5; bit++) {
            int key = row * 5 + bit;
            boolean down = (value >> bit & 1) == 0;
            readAs(key, down);
            keys[bit] |= 1L << key;
            if (down)
              pressed[bit] |= 1L << key;
          }
    if ((port & 1) == 1 && Keys.ofThePlayer(port) && value != 0xff) // the joystick; 0xFF is the bus with no interface on it
      for (int bit = 0; bit < 5; bit++) {
        int key = 40 + bit;
        boolean down = (value >> bit & 1) == 1;
        readAs(key, down);
        keys[bit] |= 1L << key;
        if (down)
          pressed[bit] |= 1L << key;
      }
    closeStretches();
    setReg(target, keys, pressed, null, 0, -1);
    if (target != Channels.R_A || info.writeSlots.length > 1)
      setFlagsFromWhole(keys, pressed, 0);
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
    long[] ar = regArea[a];
    regArea[a] = regArea[b];
    regArea[b] = ar;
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
      if (keeping && keys != 0 && (high[1] != high[2] || low[1] != low[2]))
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
    long keys = 0, pressed = 0;
    int hops = NONE;
    for (int slot : info.readSlots)
      if (slot < SLOTS && !info.bulk) {
        keys |= whole(regKeys, slot);
        pressed |= whole(regPressed, slot);
        hops = Math.min(hops, regHops[slot]);
      }
    for (int[] read : dataReads()) {
      keys |= whole(memKeysOf(read[0]), 0);
      pressed |= whole(memPressedOf(read[0]), 0);
      hops = Math.min(hops, memHops[read[0]]);
    }
    long[] k = new long[8], p = new long[8];
    Arrays.fill(k, keys);
    Arrays.fill(p, pressed);
    for (int slot : info.writeSlots)
      if (slot < SLOTS && !info.bulk)
        setReg(slot, k, p, null, hops, -1);
    int self = -1;
    for (int[] read : dataReads())
      self = read[0];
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
    reach(address, slot < 0 ? 0 : whole(regKeys, slot), slot < 0 ? -1 : regOrigin[slot]);
    for (int b = 0; b < 8; b++) {
      memKeys[address * 8 + b] = slot < 0 ? 0 : regKeys[slot * 8 + b];
      memPressed[address * 8 + b] = slot < 0 ? 0 : regPressed[slot * 8 + b];
    }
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
    if (whole(memKeys, read[0]) == 0 && (place == null || place[read[0]] == 0))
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
    int varies = variation(read);
    for (int b = 0; b < 8; b++) {
      keys[b] |= (varies >> b & 1) == 1 ? indexKeys : indexKeys & KEYS;
      pressed[b] |= indexPressed;
    }
    return new Operand(keys, pressed, hops, read[1], read[0], 0xff, null);
  }

  /**
   * The bits this instruction has seen vary among the bytes it read at different addresses of the
   * page of this one. A table lives in its own pages: a read out of it, a stray index, says nothing
   * about how the table varies.
   */
  private int variation(int[] read) {
    if (cells.length == 0)
      return 0;
    if (lastRead[pc] == null) {
      lastRead[pc] = new int[0x100];
      varied[pc] = new int[0x100];
      Arrays.fill(lastRead[pc], -1);
    }
    int page = read[0] >> 8, last = lastRead[pc][page];
    if (last >= 0 && last >> 8 != read[0])
      varied[pc][page] |= (last ^ read[1]) & 0xff;
    lastRead[pc][page] = read[0] << 8 | read[1] & 0xff;
    return varied[pc][page];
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
    long all = self && step != null ? label(store[0], step[0], step[1], hops, origin) : label(store[0], keys, pressed, hops, origin);
    if (keeping && all != 0 && store[1] != store[2])
      writes.add(new KeyWrite(frame.getAsInt(), pc, store[0], 1, store[2], store[1], self, all,
          whole(memPressed, store[0]), storesAway(store[0]), decided()));
  }

  /**
   * The places that reached the byte stored at {@code address}: those in the registers that made the
   * address, and those the byte it came from had been reached by, when the copy keeps the layout. A
   * copy keeps the layout when its instruction lands this byte as far from its source as it landed
   * the one before -a shadow of the screen, a block copy-; a buffer with another layout carries the
   * axes of its own addresses, which are not the screen's. A byte changed where it is keeps its own.
   * The distance is kept by instruction: a copy unrolled into one instruction for each byte does not
   * repeat it and brings what it had with no axis, as the squares of the byte of the screen; the first
   * byte an instruction copies brings nothing, and a buffer whose rows are narrower than the screen's
   * repeats it along a row and still brings its own axes.
   */
  private void reach(int address, long value, int origin) {
    if (cells.length == 0)
      return;
    Z80OpcodeInfo info = catalog.get(pc).info;
    boolean keepsTheLayout = origin == address;
    long noAxis = 0;
    if (origin >= 0 && origin != address) {
      int gap = address - origin & 0xffff;
      keepsTheLayout = copyGap[pc] == gap;
      if (!keepsTheLayout && copyGap[pc] >= 0 && onTheScreen(address) && !onTheScreen(origin) && memReach[origin] != null)
        noAxis = (memReach[origin][0] | memReach[origin][1]) & ~KEYS;
      if (address < 0x5800 && onTheScreen(address) && !onTheScreen(origin)) {
        copiedToTheBitmap(address);
        if (noAxis != 0 && reachedAt[origin] > copiedAt[origin])
          land(noAxis, address);
        copiedAt[origin] = ++storeCount;
      }
      copyGap[pc] = gap;
    }
    long[] area = !keepsTheLayout || memReach[origin] == null ? new long[2] : memReach[origin].clone();
    // what a byte of a buffer with another layout carried from its drawing, of the places its own address was reached by,
    // is of the layout of the buffer too: it arrives as squares (noAxis), not as the axes of the screen
    long ofTheBuffer = !keepsTheLayout && origin >= 0 && origin != address && onTheScreen(address) && !onTheScreen(origin)
        && memReach[origin] != null ? (memReach[origin][0] | memReach[origin][1]) & ~KEYS : 0;
    for (int[] pair : PAIRS)
      for (int half = 0; half < 2; half++)
        if ((info.addrReads >> pair[1 - half] & 1) == 1 && (!info.bulk || pair == PAIRS[1]))
          for (int b = 0; b < 8; b++)
            if (half * 8 + b < 13)
              area[half * 8 + b < 5 ? 0 : 1] |= regKeys[pair[1 - half] * 8 + b];
    memReach[address] = ((area[0] | area[1]) & ~KEYS) != 0 ? area.clone() : null;
    reachedAt[address] = ++storeCount;
    memArea[address] = carried;
    memSplit[address] = memReach[address] == null || address < 0x5B00 ? null : split(info);
    long squares = noAxis;
    if (carried != null) {
      long column = carried[2] & ~ofTheBuffer, rows = carried[3] & ~ofTheBuffer;
      squares |= carried[5];
      int size = onTheScreen(address) && carried[FOUND_BY_AT] != 0 ? sizeOfTheSquares(address, (int) carried[FOUND_BY_AT]) : -1;
      if (size >= 0) {
        long across = carried[FOUND_BY + 2 * size], down = carried[FOUND_BY + 2 * size + 1], told = across ^ down;
        column = column & ~told | across & told;
        rows = rows & ~told | down & told;
        squares &= ~told | noAxis;
      }
      area[0] |= column;
      area[1] |= rows;
    }
    if (onTheScreen(address) && ((area[0] | area[1] | value | squares) & ~KEYS) != 0)
      reaches.merge(new ScreenReach(pc, address >= 0x5800, cellsOf(area[0]), cellsOf(area[1]), cellsOf(value), cellsOf(squares), 0), 1L, Long::sum);
  }

  private static boolean onTheScreen(int address) {
    return address >= 0x4000 && address < 0x5B00;
  }

  /**
   * For 2, 4 and 8 bytes to a square, the places that are in the column of the address being stored at and those in its row.
   * A place is where its lowest bit falls: the ones above may be only the carry of adding where the map starts.
   */
  private long[] split(Z80OpcodeInfo info) {
    long[] split = new long[2 * SIZES];
    for (int[] pair : PAIRS) {
      if ((info.addrReads >> pair[0] & 1) == 0 && (info.addrReads >> pair[1] & 1) == 0 || info.bulk && pair != PAIRS[1])
        continue;
      long below = 0;
      for (int b = 0; b < 16; b++) {
        long lowest = regKeys[pair[b < 8 ? 1 : 0] * 8 + (b & 7)] & ~KEYS & ~below;
        below |= lowest;
        for (int size = 0; size < SIZES; size++)
          if (b > size)
            split[2 * size + (b < size + 6 ? 0 : 1)] |= lowest;
      }
    }
    return split;
  }

  /**
   * Which of the sizes the map has, 0 for 2 bytes to a square, once this instruction drew for two bytes of it in two squares
   * of the screen; -1 until then, when it is another, and for good once two pairs disagree: that is no map with the screen's shape.
   */
  private int sizeOfTheSquares(int address, int from) {
    int square = 1 + (address >= 0x5800 ? address & 0x3ff : address >> 3 & 0x300 | address & 0xff);
    int steps = square - drewAt[pc], bytes = from - drewFor[pc];
    if (drewAt[pc] != 0 && steps != 0 && bytesToASquare[pc] >= 0) {
      int each = bytes % steps == 0 ? bytes / steps : -1;
      bytesToASquare[pc] = each > 0 && (bytesToASquare[pc] == 0 || bytesToASquare[pc] == each) ? each : -1;
    }
    drewAt[pc] = square;
    drewFor[pc] = from;
    return switch (bytesToASquare[pc]) {
      case 2 -> 0;
      case 4 -> 1;
      case 8 -> 2;
      default -> -1;
    };
  }

  private List<Integer> cellsOf(long places) {
    return IntStream.range(0, cells.length).filter(i -> (places >> Keys.COUNT + i & 1) == 1).mapToObj(i -> cells[i]).toList();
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
    reach(address, whole(keys, 0), origin);
    long sk = stretchKeys(), sp = stretchPressed();
    long[] k = sk == 0 ? keys : stretched(keys, sk);
    System.arraycopy(k, 0, memKeys, address * 8, 8);
    System.arraycopy(sp == 0 ? pressed : stretched(pressed, sp), 0, memPressed, address * 8, 8);
    int carried = Math.min(whole(pressed, 0) == 0 ? NONE : hops, stretchHops());
    memHops[address] = carried == NONE ? NONE : carried + 1;
    memWritten[address] = serial;
    return whole(k, 0) & KEYS;
  }

  /**
   * What a byte of memory carries now: the keys read again since it was written are gone. A place
   * cell carries its place only on the bits the keys moved: a bit they never moved is the same
   * wherever the place is, whoever stored the place on it and whatever else changed it.
   */
  private long[] memKeysOf(int address) {
    long[] keys = without(slice(memKeys, address), stale(address));
    if (place != null && place[address] != 0)
      for (int b = 0, moved = placeBits[address]; b < 8; b++)
        if ((moved >> b & 1) == 1)
          keys[b] |= place[address];
        else
          keys[b] &= ~place[address];
    return keys;
  }

  private long[] memPressedOf(int address) {
    return without(slice(memPressed, address), stale(address));
  }

  /** a byte written this frame or the last keeps the keys still held down; older ones, keys changed, or keys up, are gone. */
  private long stale(int address) {
    long when = memWritten[address], read = readSince(when);
    return when >= lastFrameFrom && (read & heldDown) != 0 ? read & ~(heldDown & ~changedSince(when)) : read;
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

  /** the keys read again after {@code when}: what was carried from before is no longer this reading's doing. */
  private long readSince(long when) {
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
    long stale = readSince(regWritten[slot]);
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
