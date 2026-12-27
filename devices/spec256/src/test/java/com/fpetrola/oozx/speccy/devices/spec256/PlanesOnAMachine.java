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
import com.fpetrola.z80.cpu.OopCore;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.registers.RegisterName;
import com.fpetrola.z80.tstates.PhaseProcessor;

/**
 * The machine's processor with the eight as one ahead of it, and nothing else: what {@code SpeedProbe} times until
 * {@link LockstepZ80} takes them. It copies what that one tells its followers after an IN.
 */
public final class PlanesOnAMachine extends Spec256Core {
  private static final RegisterName[] INTO = {RegisterName.B, RegisterName.C, RegisterName.D, RegisterName.E,
      RegisterName.H, RegisterName.L, null, RegisterName.A};
  private final Planes planes;
  private final Alignment alignment;

  public PlanesOnAMachine(Planes planes, Alignment alignment, Rules rules) {
    super(planes, alignment, rules);
    this.planes = planes;
    this.alignment = alignment;
  }

  @Override
  public OOZ80 cpu(State state, PhaseProcessor contention) {
    following(state, contention, new OOZ80[0]);
    OOZ80 machine = new OopCore().cpu(state, contention);
    PlanesCore eight = new GeneratedPlanesCore(state, planes, alignment);
    return new OOZ80(machine) {
      private boolean started;

      @Override
      public void execute() {
        if (!started) start();
        planes.followThePaging();
        if (state.takeNMI()) {
          nmi();
          return;
        }
        if (state.isIntLine() && state.acceptsInterrupt()) interruption();
        int pc = state.getPc().read(), opcode = state.getMemory().peek(pc) & 0xff, next = state.getMemory().peek(pc + 1 & 0xffff) & 0xff;
        eight.execute();
        machine.execute();
        if (opcode == 0xdb) told(RegisterName.A);
        else if (opcode == 0xed && (next & 0xc7) == 0x40 && next != 0x70) told(INTO[next >> 3 & 7]);
      }

      private void start() {
        started = true;
        for (RegisterName name : new RegisterName[]{RegisterName.AF, RegisterName.BC, RegisterName.DE, RegisterName.HL,
            RegisterName.IX, RegisterName.IY, RegisterName.AFx, RegisterName.BCx, RegisterName.DEx, RegisterName.HLx})
          for (int plane = 0; plane < Planes.PLANES; plane++) eight.tell(plane, name, state.getRegister(name).read());
      }

      private void told(RegisterName name) {
        for (int plane = 0; plane < Planes.PLANES; plane++) eight.tell(plane, name, state.getRegister(name).read());
      }

      @Override
      public void interruption() {
        eight.interrupted();
        machine.interruption();
      }

      @Override
      public void nmi() {
        eight.interrupted();
        machine.nmi();
      }

      @Override
      public void reset() {
        machine.reset();
        started = false;
      }
    };
  }
}
