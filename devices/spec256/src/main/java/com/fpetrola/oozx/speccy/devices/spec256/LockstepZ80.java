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

import com.fpetrola.z80.cpu.OOZ80;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.registers.RegisterName;

import java.util.function.Supplier;

/**
 * Nine processors where a machine has one: the machine's own, and eight that follow it a step
 * ahead through the same instructions over their own memories.
 * <p>
 * A follower is given the machine's program counter before every instruction, so it always
 * decodes what the machine is about to run and can never wander off; what it keeps is what it
 * moved, and on eight planes that is the colour of a pixel. It counts nobody's time, answers no
 * port, and is invisible to everything that asks this processor about itself: the state handed
 * out here is the machine's.
 * <p>
 * The eight go first and the machine last.
 */
public final class LockstepZ80 extends OOZ80 {
  public interface Followers {
    void reset();

    /** Each of the eight a copy of the machine's processor, with its lines down. */
    void startFrom(State machine);

    void execute();

    void interruption();

    void nmi();

    int register(int plane, RegisterName name);

    void tell(int plane, RegisterName name, int value);
  }

  /** What a follower has of its own, in this order and two bytes each in what {@link #registers} says. */
  static final RegisterName[] ITS_OWN = {RegisterName.AF, RegisterName.BC, RegisterName.DE, RegisterName.HL,
      RegisterName.IX, RegisterName.IY, RegisterName.SP, RegisterName.AFx, RegisterName.BCx, RegisterName.DEx,
      RegisterName.HLx, RegisterName.MEMPTR};
  private static final int KEPT = Planes.PLANES * ITS_OWN.length * 2;

  /** Which followers run what the rules ask for now: the same ones until the rules ask for others. */
  private final Supplier<Followers> choice;
  private Followers followers;
  /** What the followers start from over the copy of the machine, asked each time they start. */
  private final Supplier<byte[]> startingFrom;
  /** What the eight read their memories through is brought up to the machine's paging, once before each instruction. */
  private final Runnable paging;
  private boolean following;
  private final OOZ80 machines;

  public LockstepZ80(OOZ80 one, Supplier<Followers> choice, Supplier<byte[]> startingFrom, Runnable paging) {
    super(one);
    machines = one;
    this.paging = paging;
    this.choice = choice;
    this.startingFrom = startingFrom;
    followers = choice.get();
  }

  /**
   * An interrupt is taken here, by the nine, before any of them runs an instruction: the eight's
   * own lines are kept down (cleared as they start), so their execute never answers one by itself
   * and would otherwise run the interrupted instruction once more. Taken here, the machine's NMI
   * latch is spent; an INT line still up is masked by then, as the answer reset IFF1.
   */
  @Override
  public void execute() {
    Followers chosen = choice.get();
    if (chosen != followers) handOverTo(chosen);
    if (!following) startFollowing();
    paging.run();
    if (state.takeNMI()) {
      nmi();
      return;
    }
    if (state.isIntLine() && state.acceptsInterrupt()) interruption();
    RegisterName reading = readingAPortInto();
    boolean throughC = readingThroughC();
    followers.execute();
    machines.execute();
    if (reading != null) toldToAll(reading);
    if (throughC) flagsToldToAll();
  }

  /**
   * The register an IN about to run puts what a port said into, or none: IN A,(n) and IN r,(C).
   * A follower answers no port, so what the machine read is handed to the eight once it has read
   * it, as every processor of ZX-Poly gets the byte the machine's port gave.
   */
  private RegisterName readingAPortInto() {
    int pc = state.getPc().read();
    int opcode = state.getMemory().peek(pc) & 0xff;
    if (opcode == 0xdb) return RegisterName.A;
    if (opcode != 0xed) return null;
    int next = state.getMemory().peek((pc + 1) & 0xffff) & 0xff;
    if ((next & 0xc7) != 0x40 || next == 0x70) return null;
    return INTO[(next >> 3) & 7];
  }

  private static final RegisterName[] INTO = {RegisterName.B, RegisterName.C, RegisterName.D, RegisterName.E,
      RegisterName.H, RegisterName.L, null, RegisterName.A};

  /** Whether an IN r,(C) is about to run, IN F,(C) included: they all set the flags from what they read. */
  private boolean readingThroughC() {
    int pc = state.getPc().read();
    return (state.getMemory().peek(pc) & 0xff) == 0xed && (state.getMemory().peek((pc + 1) & 0xffff) & 0xc7) == 0x40;
  }

  /**
   * IN r,(C) sets the flags from what it read, which the eight did not read: they are handed the
   * machine's, all but the carry, which the instruction leaves as each of them had it.
   */
  private void flagsToldToAll() {
    int flags = state.getRegister(RegisterName.F).read();
    for (int plane = 0; plane < Planes.PLANES; plane++)
      followers.tell(plane, RegisterName.F, flags & ~1 | followers.register(plane, RegisterName.F) & 1);
  }

  private void toldToAll(RegisterName register) {
    int value = state.getRegister(register).read();
    for (int plane = 0; plane < Planes.PLANES; plane++) followers.tell(plane, register, value);
  }

  @Override
  public void interruption() {
    followers.interruption();
    machines.interruption();
  }

  @Override
  public void nmi() {
    followers.nmi();
    machines.nmi();
  }

  @Override
  public void reset() {
    machines.reset();
    followers.reset();
    following = false;
  }

  /** The followers start again before the next instruction. */
  public void startAgain() {
    following = false;
  }

  /** What the eight have in their registers, as they start from it; nothing before they start, when they are the machine's. */
  public byte[] registers() {
    if (!following) return null;
    byte[] all = new byte[KEPT];
    int at = 0;
    for (int plane = 0; plane < Planes.PLANES; plane++) {
      for (RegisterName name : ITS_OWN) {
        int value = followers.register(plane, name);
        all[at++] = (byte) value;
        all[at++] = (byte) (value >> 8);
      }
    }
    return all;
  }

  /**
   * Followers start out as copies of the processor they follow, and do it here rather than when
   * they were built: a machine moved onto this processor is given the registers it had afterwards.
   * What a snapshot said each had of its own goes over the copy.
   */
  private void startFollowing() {
    following = true;
    startWith(startingFrom.get());
  }

  private void handOverTo(Followers chosen) {
    byte[] had = registers();
    followers = chosen;
    if (had != null) startWith(had);
  }

  private void startWith(byte[] said) {
    followers.startFrom(state);
    if (said == null || said.length != KEPT) return;
    int at = 0;
    for (int plane = 0; plane < Planes.PLANES; plane++) {
      for (RegisterName name : ITS_OWN) {
        followers.tell(plane, name, said[at] & 0xff | (said[at + 1] & 0xff) << 8);
        at += 2;
      }
    }
  }
}
