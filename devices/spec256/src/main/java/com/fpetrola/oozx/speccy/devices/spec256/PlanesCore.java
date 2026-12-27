/*
 * Copyright (c) 2023-2026 Fernando Damian Petrola
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.fpetrola.oozx.speccy.devices.spec256;

import com.fpetrola.oozx.speccy.devices.spec256.LockstepZ80.Followers;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.memory.Memory;
import com.fpetrola.z80.registers.Register;
import com.fpetrola.z80.registers.RegisterName;
import com.fpetrola.z80.registers.RegisterPair;

import static com.fpetrola.oozx.speccy.devices.spec256.Lanes.*;

/**
 * The eight followers as one processor: each register a long, byte <i>k</i> being that of plane <i>k</i>. It runs ahead of
 * the machine, one instruction at a time, from the machine's program counter, stack pointer and flags but the carry, and
 * keeps of its own only what moves colours. The instructions themselves are written by the generator.
 */
abstract class PlanesCore implements Followers {
  long a, b, c, d, e, h, l, ixh, ixl, iyh, iyl;
  long ax, bx, cx, dx, ex, hx, lx;
  /** The carry of F and of F', the one flag each plane has of its own, as the low bit of each byte. */
  long carry, carryx;

  private final State machine;
  private final Planes planes;
  private final Alignment alignment;
  private final Memory memory;
  private final Register pc, sp, f, bc, de, hl, ix, iy, i, r;
  /** The addresses of the planes where they differ, a byte of each half for each. */
  private long apartHigh, apartLow;

  PlanesCore(State machine, Planes planes, Alignment alignment) {
    this.machine = machine;
    this.planes = planes;
    this.alignment = alignment;
    memory = machine.getMemory();
    pc = machine.getPc();
    sp = machine.getRegisterSP();
    f = machine.getRegister(RegisterName.F);
    bc = machine.getRegister(RegisterName.BC);
    de = machine.getRegister(RegisterName.DE);
    hl = machine.getRegister(RegisterName.HL);
    ix = machine.getRegister(RegisterName.IX);
    iy = machine.getRegister(RegisterName.IY);
    i = machine.getRegister(RegisterName.I);
    r = machine.getRegister(RegisterName.R);
  }

  abstract void run(int pc);

  /** Nothing to do: whatever a follower keeps it is given again as it starts. */
  public final void reset() {
  }

  public final void startFrom(State machine) {
    for (RegisterName name : LockstepZ80.ITS_OWN)
      for (int plane = 0; plane < Planes.PLANES; plane++) tell(plane, name, machine.getRegister(name).read());
  }

  public final void execute() {
    run(pc.read());
  }

  /** An interrupt or an NMI about to be answered by the machine, out of its HALT if it is there: the return address is pushed. */
  public final void interruption() {
    int back = pc.read() + (machine.isHalted() ? 1 : 0);
    push(inEveryPlane(back >> 8), inEveryPlane(back), -1L);
  }

  public final void nmi() {
    interruption();
  }

  /** What was written over an address, in the planes the mask names. Nobody but a test asks. */
  void stored(int address, long value, long mask) {
  }

  final int peek(int address) {
    return memory.peek(address & 0xffff) & 0xff;
  }

  final int bc() {
    return bc.read();
  }

  final int de() {
    return de.read();
  }

  final int hl() {
    return hl.read();
  }

  final int ix() {
    return ix.read();
  }

  final int iy() {
    return iy.read();
  }

  final int sp() {
    return sp.read();
  }

  final boolean machineFlag(int flag) {
    return (f.read() & flag) != 0;
  }

  final int machineF() {
    return f.read();
  }

  /** F as each plane has it: the machine's but the carry. */
  final long flags() {
    return inEveryPlane(f.read() & ~1) | carry;
  }

  final long interrupt() {
    return inEveryPlane(i.read());
  }

  /** R as LD A,R finds it: the machine's before, counted on by the two opcode bytes. */
  final long refreshed() {
    int before = r.read();
    return inEveryPlane(before & 0x80 | before + 2 & 0x7f);
  }

  /** The one address all eight go to, or -1 where each has its own. */
  final int at(long high, long low) {
    if (high == inEveryPlane((int) high) && low == inEveryPlane((int) low)) return (int) (high & 0xff) << 8 | (int) low & 0xff;
    apartHigh = high;
    apartLow = low;
    return -1;
  }

  /** Where a pointer taken from a register goes, which {@link Alignment} says: the machine's address or each plane's. */
  final int walking(long high, long low, int machines) {
    if (high == inEveryPlane(machines >> 8) && low == inEveryPlane(machines)) return machines;
    return alignment.takesTheMachines(machines) ? machines : at(high, low);
  }

  /** An address with the displacement of an indexed instruction, which each plane reads for itself. */
  final int displaced(int address, long by) {
    if (address >= 0 && by == inEveryPlane((int) by)) return address + (byte) by & 0xffff;
    long high = address >= 0 ? inEveryPlane(address >> 8) : apartHigh, low = address >= 0 ? inEveryPlane(address) : apartLow;
    long moved = add(low, by, 0);
    return at(add(high, whole(top(by)), carries(low, by, moved)), moved);
  }

  final long read(int address) {
    return planes.read(address & 0xffff, memory);
  }

  final long load(int address, int offset) {
    if (address >= 0) return read(address + offset);
    long value = 0;
    for (int shift = 0; shift < 64; shift += 8) value |= read(addressOf(shift) + offset) & 0xffL << shift;
    return value;
  }

  final void store(int address, int offset, long value, long mask) {
    if (address >= 0) write(address + offset & 0xffff, value, mask);
    else for (int shift = 0; shift < 64; shift += 8) write(addressOf(shift) + offset & 0xffff, value, mask & 0xffL << shift);
  }

  private int addressOf(int shift) {
    return (int) (apartHigh >>> shift & 0xff) << 8 | (int) (apartLow >>> shift) & 0xff;
  }

  private void write(int address, long value, long mask) {
    if (planes.write(address, value, mask)) stored(address, value, mask);
  }

  final void push(long high, long low, long mask) {
    int top = sp.read() - 2 & 0xffff;
    store(top, 1, high, mask);
    store(top, 0, low, mask);
  }

  /** A plane's register: its own bytes, a pair from its two halves, and whatever it has none of from the machine. */
  public final int register(int plane, RegisterName name) {
    return switch (name) {
      case A -> byteOf(a, plane);
      case F -> byteOf(flags(), plane);
      case B -> byteOf(b, plane);
      case C -> byteOf(c, plane);
      case D -> byteOf(d, plane);
      case E -> byteOf(e, plane);
      case H -> byteOf(h, plane);
      case L -> byteOf(l, plane);
      case IXH -> byteOf(ixh, plane);
      case IXL -> byteOf(ixl, plane);
      case IYH -> byteOf(iyh, plane);
      case IYL -> byteOf(iyl, plane);
      case Ax -> byteOf(ax, plane);
      case Fx -> byteOf(inEveryPlane(machine.getRegister(name).read() & ~1) | carryx, plane);
      case Bx -> byteOf(bx, plane);
      case Cx -> byteOf(cx, plane);
      case Dx -> byteOf(dx, plane);
      case Ex -> byteOf(ex, plane);
      case Hx -> byteOf(hx, plane);
      case Lx -> byteOf(lx, plane);
      default -> machine.getRegister(name) instanceof RegisterPair pair
          ? register(plane, nameOf(pair.getHigh())) << 8 | register(plane, nameOf(pair.getLow()))
          : machine.getRegister(name).read();
    };
  }

  /** What one plane is given: what the machine read from a port, or where it starts from. What is the machine's stays so. */
  public final void tell(int plane, RegisterName name, int value) {
    switch (name) {
      case A -> a = with(a, plane, value);
      case F -> carry = with(carry, plane, value & 1);
      case B -> b = with(b, plane, value);
      case C -> c = with(c, plane, value);
      case D -> d = with(d, plane, value);
      case E -> e = with(e, plane, value);
      case H -> h = with(h, plane, value);
      case L -> l = with(l, plane, value);
      case IXH -> ixh = with(ixh, plane, value);
      case IXL -> ixl = with(ixl, plane, value);
      case IYH -> iyh = with(iyh, plane, value);
      case IYL -> iyl = with(iyl, plane, value);
      case Ax -> ax = with(ax, plane, value);
      case Fx -> carryx = with(carryx, plane, value & 1);
      case Bx -> bx = with(bx, plane, value);
      case Cx -> cx = with(cx, plane, value);
      case Dx -> dx = with(dx, plane, value);
      case Ex -> ex = with(ex, plane, value);
      case Hx -> hx = with(hx, plane, value);
      case Lx -> lx = with(lx, plane, value);
      default -> {
        if (machine.getRegister(name) instanceof RegisterPair pair) {
          tell(plane, nameOf(pair.getHigh()), value >> 8);
          tell(plane, nameOf(pair.getLow()), value & 0xff);
        }
      }
    }
  }

  private static RegisterName nameOf(Register register) {
    return RegisterName.valueOf(register.getName().replace('\'', 'x'));
  }

  private static int byteOf(long word, int plane) {
    return (int) (word >>> 8 * plane) & 0xff;
  }

  private static long with(long word, int plane, int value) {
    int shift = 8 * plane;
    return word & ~(0xffL << shift) | (value & 0xffL) << shift;
  }
}
