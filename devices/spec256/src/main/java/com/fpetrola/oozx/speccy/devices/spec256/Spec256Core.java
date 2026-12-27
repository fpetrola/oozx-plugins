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
import com.fpetrola.z80.cpu.Core;
import com.fpetrola.z80.cpu.IO;
import com.fpetrola.z80.cpu.OOZ80;
import com.fpetrola.z80.cpu.OopCore;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.memory.Memory;
import com.fpetrola.z80.registers.RegisterBank;
import com.fpetrola.z80.registers.RegisterName;
import com.fpetrola.z80.tstates.PhaseProcessor;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.util.function.Consumer;
import java.util.function.IntFunction;

/**
 * One more implementation of the processor, which is the ordinary one for the machine and eight following it on the
 * eight planes of colour a Spec256 game brings: as one processor where the rules allow it, or as eight ordinary ones.
 * <p>
 * Everything about how a processor is wired stays where it was, in the ordinary core; what is
 * added here is only that there are eight more and what they take from it.
 */
@Singleton
public class Spec256Core implements Core {
  /** What this implementation of the processor is called, where a machine is moved onto it. */
  public static final String NAME = "Spec256";

  /** A follower has no ports: what a port answers is never a colour, and what it would say is not its to say. */
  private static final IO DEAF = new IO() {
    public int in(int port) {
      return 0xff;
    }

    public void out(int port, int value) {
    }
  };

  private final OopCore ordinary = new OopCore();
  private final Planes planes;
  private final Alignment alignment;
  private final Rules rules;
  private Permutations permutations;
  private LockstepZ80 nine;
  private Followers running;
  private boolean together;
  /** What the followers start from the next time they do, where a snapshot said: once, and then copies again. */
  private byte[] startingFrom;

  @Inject
  public Spec256Core(Planes planes, Alignment alignment, Rules rules) {
    this.planes = planes;
    this.alignment = alignment;
    this.rules = rules;
  }

  public String name() {
    return NAME;
  }

  public RegisterBank bank(Memory memory, IO io) {
    return ordinary.bank(memory, io);
  }

  public boolean countsItsOwnContention() {
    return ordinary.countsItsOwnContention();
  }

  /** The machine's memory, with what it writes told to whoever has an answer cached about that page. */
  public Memory wrapping(Memory memory) {
    return new Memory() {
      public int read(int address, int fetching) {
        return memory.read(address, fetching);
      }

      public void write(int address, int value) {
        memory.write(address, value);
        permutations.written(address);
      }

      public int peek(int address) {
        return memory.peek(address);
      }

      public void poke(int address, int value) {
        memory.poke(address, value);
      }

      public void reset() {
        memory.reset();
      }
    };
  }

  OOZ80 follower(State machine, Memory plane) {
    State own = new State(DEAF, ordinary.bank(null, DEAF), plane);
    return ordinary.cpu(own, null, new LevelledInstructions(own, rules, machine, alignment));
  }

  public OOZ80 cpu(State state, PhaseProcessor contention) {
    permutations = new Permutations(state.getMemory());
    alignment.aPictureIsThere(address -> rules.readingWhereTheMachineReads && !permutations.moveTheBitsAt(address));
    running = null;
    nine = new LockstepZ80(ordinary.cpu(state, contention), () -> followersFor(state), this::startingFromOnce, () -> {
      if (planes.followThePaging()) permutations.anotherBankAtTheTop();
    });
    return nine;
  }

  /**
   * Whether the eight as one processor do what these rules ask: it computes the carry and nothing else of the flags, its
   * stack pointer is the machine's, and its logical instructions are on bits.
   */
  private boolean runsTogether() {
    return !rules.levelledOr && !rules.levelledAnd && !rules.levelledXor && alignment.takesOnlyTheStackAndTheFlags();
  }

  private Followers followersFor(State machine) {
    boolean serves = runsTogether();
    if (running == null || together != serves) {
      together = serves;
      running = serves ? together(machine) : apart(machine);
    }
    return running;
  }

  Followers together(State machine) {
    return new GeneratedPlanesCore(machine, planes, alignment);
  }

  Followers apart(State machine) {
    return apart(machine, plane -> planes.plane(plane, machine.getMemory()));
  }

  final Followers apart(State machine, IntFunction<Memory> plane) {
    OOZ80[] eight = new OOZ80[Planes.PLANES];
    for (int i = 0; i < eight.length; i++) eight[i] = follower(machine, plane.apply(i));
    return new Apart(machine, alignment, eight);
  }

  /** The eight as eight ordinary processors, which serve whatever the rules ask. */
  private static final class Apart implements Followers {
    private final OOZ80[] processors;
    private final Alignment.Aligned[] aligned = new Alignment.Aligned[Planes.PLANES];
    private Apart(State machine, Alignment alignment, OOZ80[] processors) {
      this.processors = processors;
      for (int plane = 0; plane < processors.length; plane++) aligned[plane] = alignment.between(machine, processors[plane].getState());
    }

    public void reset() {
      for (OOZ80 processor : processors) processor.reset();
    }

    /** The lines are not copied: only the machine's are ever looked at. */
    public void startFrom(State machine) {
      for (OOZ80 processor : processors) {
        processor.getState().takeFrom(machine);
        processor.getState().setActiveNMI(false);
        processor.getState().setINTLine(false);
      }
    }

    public void execute() {
      takenByAll(OOZ80::execute);
    }

    public void interruption() {
      takenByAll(OOZ80::interruption);
    }

    public void nmi() {
      takenByAll(OOZ80::nmi);
    }

    private void takenByAll(Consumer<OOZ80> what) {
      for (int plane = 0; plane < processors.length; plane++) {
        aligned[plane].now();
        what.accept(processors[plane]);
      }
    }

    public int register(int plane, RegisterName name) {
      return processors[plane].getState().getRegister(name).read();
    }

    public void tell(int plane, RegisterName name, int value) {
      processors[plane].getState().getRegister(name).write(value);
    }
  }

  /** The followers start again before the next instruction: as copies of the machine, with these registers over them if any. */
  public void followersStartFrom(byte[] registers) {
    startingFrom = registers;
    if (nine != null) nine.startAgain();
  }

  /** What the followers have in their registers, as they start from it; nothing where they are copies of the machine. */
  public byte[] followers() {
    return startingFrom != null || nine == null ? startingFrom : nine.registers();
  }

  private byte[] startingFromOnce() {
    byte[] once = startingFrom;
    startingFrom = null;
    return once;
  }
}
