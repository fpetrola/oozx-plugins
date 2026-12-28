package com.fpetrola.oozx.speccy.devices.spec256;

import com.fpetrola.oozx.speccy.devices.spec256.LockstepZ80.Followers;
import com.fpetrola.z80.cpu.Core;
import com.fpetrola.z80.cpu.OOZ80;
import com.fpetrola.z80.cpu.OopCore;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.memory.Memory;
import com.fpetrola.z80.registers.RegisterName;
import com.fpetrola.z80.tstates.PhaseProcessor;
import com.google.inject.Provider;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.LongSupplier;
import java.util.function.UnaryOperator;

import static com.fpetrola.z80.registers.RegisterName.*;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * The Spec256 processor with eight ordinary followers more, on planes of their own, which never stop being those: what
 * the followers the rules choose do is held to what these do after every instruction.
 */
public class ComparedCore extends Spec256Core {
  public record Write(int plane, int address, int value) {
    @Override
    public String toString() {
      return "%02x at %04x".formatted(value, address);
    }
  }

  /** Followers that keep what they wrote into their planes, or that pass on what others do. */
  public static class Recorded implements Followers {
    private final Followers followers;
    private final List<Write> written;
    private final Planes planes;

    Recorded(Followers followers, List<Write> written, Planes planes) {
      this.followers = followers;
      this.written = written;
      this.planes = planes;
    }

    public Recorded(Recorded of) {
      this(of, of.written, of.planes);
    }

    public void reset() {
      followers.reset();
    }

    public void startFrom(State machine) {
      followers.startFrom(machine);
    }

    public void execute() {
      followers.execute();
    }

    public void interruption() {
      followers.interruption();
    }

    public void nmi() {
      followers.nmi();
    }

    public boolean takePortRead() {
      return followers.takePortRead();
    }

    public int register(int plane, RegisterName name) {
      return followers.register(plane, name);
    }

    public void tell(int plane, RegisterName name, int value) {
      followers.tell(plane, name, value);
    }

    /** What was written into the planes since last asked. */
    public List<Write> written() {
      List<Write> since = List.copyOf(written);
      written.clear();
      return since;
    }

    public Planes planes() {
      return planes;
    }
  }

  private static final RegisterName[] OBSERVED = {A, F, BC, DE, HL, IX, IY, Ax, Fx, BCx, DEx, HLx};
  /** Where an IN r,(C) puts what it read, by the three bits of its opcode; IN F,(C) puts it nowhere. */
  private static final RegisterName[] INTO = {B, C, D, E, H, L, null, A};

  private final Planes planes;
  private final Alignment alignment;
  private final UnaryOperator<Recorded> tampered;
  private final List<String> chosen = new ArrayList<>();
  /** Whether each plane of the ordinary eight went where the others did. */
  private final int[] trail = new int[Planes.PLANES];
  private Recorded running;
  private Arbiter arbiter;
  private boolean builtAgain;
  private int planesEvery;
  /** What the followers were last told to start from, and whether the ordinary eight have started since they were. */
  private byte[] session;
  private boolean following;

  public ComparedCore(Planes planes, Alignment alignment, Rules rules) {
    this(planes, alignment, rules, followers -> followers);
  }

  public ComparedCore(Planes planes, Alignment alignment, Rules rules, UnaryOperator<Recorded> tampered) {
    super(planes, alignment, rules, OopCore::new);
    this.planes = planes;
    this.alignment = alignment;
    this.tampered = tampered;
  }

  /** A set of followers to time against the eight as one: eight ordinary processors whatever the rules say. */
  public static Spec256Core eightApart(Planes planes, Alignment alignment, Rules rules) {
    return new Spec256Core(planes, alignment, rules, OopCore::new) {
      @Override
      Followers together(State machine) {
        return apart(machine);
      }
    };
  }

  /**
   * The Spec256 processor telling, after every instruction, interrupt and NMI of the machine's, where the machine and its
   * followers are: to hold one machine's run to another's.
   */
  public static class Traced extends Spec256Core {
    private final List<long[]> trace = new ArrayList<>();
    private final List<String> chosen = new ArrayList<>();
    private LongSupplier time;

    public Traced(Planes planes, Alignment alignment, Rules rules, Provider<Core> preferred) {
      super(planes, alignment, rules, preferred);
    }

    public void timedBy(LongSupplier clock) {
      time = clock;
    }

    /** What happened since last asked. */
    public List<long[]> traced() {
      List<long[]> since = List.copyOf(trace);
      trace.clear();
      return since;
    }

    /** Which followers were built, in order, as {@link ComparedCore#chosen} says it. */
    public List<String> chosen() {
      return chosen;
    }

    @Override
    Followers together(State machine) {
      chosen.add("together");
      return super.together(machine);
    }

    @Override
    Followers apart(State machine) {
      chosen.add("apart");
      return super.apart(machine);
    }

    @Override
    public OOZ80 cpu(State state, PhaseProcessor contention) {
      OOZ80 lockstep = super.cpu(state, contention);
      return new OOZ80(state, lockstep.getInstructionFetcher(), lockstep.getInstructionExecutor()) {
        @Override
        public void execute() {
          int pc = state.getPc().read();
          lockstep.execute();
          traced(pc);
        }

        @Override
        public void interruption() {
          lockstep.interruption();
          traced(-1);
        }

        @Override
        public void nmi() {
          lockstep.nmi();
          traced(-2);
        }

        @Override
        public void reset() {
          lockstep.reset();
        }

        private void traced(int from) {
          if (time == null) return;
          byte[] followers = followers();
          long[] now = new long[TRACED.length + 3 + (followers == null ? 0 : followers.length / Long.BYTES)];
          int at = 0;
          now[at++] = from;
          now[at++] = time.getAsLong();
          for (RegisterName name : TRACED) now[at++] = state.getRegister(name).read();
          now[at++] = (state.isIff1() ? 1 : 0) | (state.isIff2() ? 2 : 0) | (state.isHalted() ? 4 : 0)
              | (state.isPendingEI() ? 8 : 0) | state.getInterruptionMode().ordinal() << 4;
          if (followers != null) ByteBuffer.wrap(followers).asLongBuffer().get(now, at, followers.length / Long.BYTES);
          trace.add(now);
        }
      };
    }
  }

  /** What a trace says of the machine, after what ran and the time: in this order. */
  public static final RegisterName[] TRACED = {PC, AF, BC, DE, HL, IX, IY, SP, AFx, BCx, DEx, HLx, MEMPTR, I, R};

  @Override
  public void followersStartFrom(byte[] registers) {
    session = registers;
    following = false;
    super.followersStartFrom(registers);
  }

  @Override
  public OOZ80 cpu(State state, PhaseProcessor contention) {
    builtAgain |= arbiter != null && arbiter.instructions > 0;
    Planes own = new Planes();
    List<Write> written = new ArrayList<>();
    Followers eight = super.apart(state, plane -> recorded(plane, own.plane(plane, state.getMemory()), written));
    following = false;
    arbiter = new Arbiter((LockstepZ80) super.cpu(state, contention), new Recorded(eight, written, own));
    return arbiter;
  }

  @Override
  Followers together(State machine) {
    List<Write> written = new ArrayList<>();
    PlanesCore core = new GeneratedPlanesCore(machine, planes, alignment) {
      @Override
      void stored(int address, long value, long mask) {
        for (int plane = 0; plane < Planes.PLANES; plane++)
          if ((mask >>> 8 * plane & 0xff) != 0) written.add(new Write(plane, address, (int) (value >>> 8 * plane) & 0xff));
      }
    };
    return chosen("together", core, written);
  }

  @Override
  Followers apart(State machine) {
    List<Write> written = new ArrayList<>();
    return chosen("apart", super.apart(machine, plane -> recorded(plane, planes.plane(plane, machine.getMemory()), written)), written);
  }

  private Followers chosen(String which, Followers followers, List<Write> written) {
    chosen.add(which);
    running = tampered.apply(new Recorded(followers, written, planes) {
      @Override
      public void execute() {
        arbiter.executing();
        super.execute();
      }

      @Override
      public void interruption() {
        arbiter.interrupting();
        super.interruption();
      }

      @Override
      public void nmi() {
        arbiter.answeringNMI();
        super.nmi();
      }
    });
    return running;
  }

  private Memory recorded(int plane, Memory memory, List<Write> written) {
    return new Memory() {
      public int read(int address, int fetching) {
        if (fetching == 0) trail[plane] = 31 * trail[plane] + address + 1;
        return memory.read(address, fetching);
      }

      public void write(int address, int value) {
        trail[plane] = 31 * trail[plane] + address + 1;
        memory.write(address, value);
        if (address >= Planes.RAM) written.add(new Write(plane, address, value & 0xff));
      }

      public int peek(int address) {
        return memory.peek(address);
      }

      public void reset() {
      }
    };
  }

  /** Which followers were built, in order: each time the rules stop being served by the ones running. */
  public List<String> chosen() {
    return chosen;
  }

  /** How much of what can go wrong a run went through; apart is instructions where the planes went to different addresses. */
  public record Counts(int instructions, int interrupts, int blockCopies, int apart, int portsTold, int pagings) {
    public boolean covers(Counts other) {
      return instructions >= other.instructions && interrupts >= other.interrupts && blockCopies >= other.blockCopies
          && apart >= other.apart && portsTold >= other.portsTold && pagings >= other.pagings;
    }
  }

  public Counts counts() {
    return new Counts(arbiter.instructions, arbiter.interrupts, arbiter.blockCopies, arbiter.apart, arbiter.portsTold,
        arbiter.pagings);
  }

  public void checkingPlanesEvery(int instructions) {
    planesEvery = instructions;
  }

  /** That the machine is still on the processor compared from the start, and its planes are the same. */
  public void assertCompared(OOZ80 machines) {
    assertSame(arbiter, machines, "the machine is no longer on the processor being compared");
    assertSamePlanes();
  }

  public void assertSamePlanes() {
    if (builtAgain) fail("the processor was built again, and what was compared before is lost");
    arbiter.assertSamePlanes();
  }

  /** The same colour put in both sets' planes, from the outside of the instructions. */
  public void paint(int plane, int address, int value) {
    planes.plane(plane, arbiter.getState().getMemory()).write(address, value);
    arbiter.other.planes().plane(plane, arbiter.getState().getMemory()).write(address, value);
  }

  /** A register of one plane of the followers running, and telling it one, from the outside of the instructions. */
  public int register(int plane, RegisterName name) {
    return running.register(plane, name);
  }

  public void tell(int plane, RegisterName name, int value) {
    running.tell(plane, name, value);
  }

  private final class Arbiter extends OOZ80 {
    private final LockstepZ80 lockstep;
    private final Recorded other;
    private final int[] opcode = new int[4];
    private int instructions, interrupts, blockCopies, apart, portsTold, pagings, paged, pc, takenAt, samePlanesAt;
    private boolean copied, ran;
    private String taken;

    private Arbiter(LockstepZ80 lockstep, Recorded other) {
      super(lockstep.getState(), lockstep.getInstructionFetcher(), lockstep.getInstructionExecutor());
      this.lockstep = lockstep;
      this.other = other;
    }

    private void executing() {
      startWithTheOthers();
      ran = true;
      pc = state.getPc().read();
      for (int i = 0; i < opcode.length; i++) opcode[i] = state.getMemory().peek(pc + i & 0xffff) & 0xff;
      other.execute();
    }

    private void interrupting() {
      startWithTheOthers();
      took("interrupt");
      interrupts++;
      other.interruption();
    }

    private void answeringNMI() {
      startWithTheOthers();
      took("NMI");
      other.nmi();
    }

    private void took(String what) {
      taken = what;
      takenAt = state.getPc().read();
    }

    /**
     * Before the first of the followers does anything: the other set's planes and, when they start, the machine's copy
     * with the registers they were told over it, never anything asked of the followers under test.
     */
    private void startWithTheOthers() {
      if (!copied) copyThePlanes();
      other.planes().page(planes.paged());
      if (!following) {
        other.startFrom(state);
        if (session != null) tellTheSession();
        session = null;
        following = true;
      }
    }

    private void tellTheSession() {
      int at = 0;
      for (int plane = 0; plane < Planes.PLANES; plane++)
        for (RegisterName name : LockstepZ80.ITS_OWN) {
          other.tell(plane, name, session[at] & 0xff | (session[at + 1] & 0xff) << 8);
          at += 2;
        }
    }

    private void copyThePlanes() {
      for (int bank = 0; bank < Planes.BANKS; bank++) other.planes().takeTheBank(bank, planes.bankFile(bank));
      if (planes.romColoured()) other.planes().takeTheRom(planes.romFile());
      copied = true;
    }

    @Override
    public void execute() {
      ran = false;
      taken = null;
      lockstep.execute();
      instructions++;
      if (ran) {
        if (opcode[0] == 0xed && (opcode[1] & 0xf7) == 0xb0) blockCopies++;
        if (tellTheOther()) portsTold++;
      }
      if (wentApart()) apart++;
      if (planes.paged() != paged) pagings++;
      paged = planes.paged();
      check();
      if (planesEvery > 0 && instructions % planesEvery == 0) assertSamePlanes();
    }

    /** Whether, since last asked, some plane went to memory where another did not. */
    private boolean wentApart() {
      boolean apart = false;
      for (int one : trail) apart |= one != trail[0];
      Arrays.fill(trail, 0);
      return apart;
    }

    @Override
    public void interruption() {
      ran = false;
      taken = null;
      lockstep.interruption();
      check();
    }

    @Override
    public void nmi() {
      ran = false;
      taken = null;
      lockstep.nmi();
      check();
    }

    @Override
    public void reset() {
      lockstep.reset();
      other.reset();
      following = false;
    }

    /** What the machine read from a port, told to the other set as to the followers; whether that changed anything. */
    private boolean tellTheOther() {
      boolean in = opcode[0] == 0xdb, throughC = opcode[0] == 0xed && (opcode[1] & 0xc7) == 0x40;
      RegisterName into = in ? A : throughC ? INTO[opcode[1] >> 3 & 7] : null;
      boolean changed = false;
      for (int plane = 0; plane < Planes.PLANES; plane++) {
        if (into != null) changed |= tell(plane, into, state.getRegister(into).read());
        if (throughC) tell(plane, F, state.getRegister(F).read() & ~1 | other.register(plane, F) & 1);
      }
      return changed;
    }

    private boolean tell(int plane, RegisterName name, int value) {
      if (other.register(plane, name) == value) return false;
      other.tell(plane, name, value);
      return true;
    }

    private void check() {
      List<Write> expected = other.written(), got = running.written();
      boolean wrote = !expected.isEmpty() || !got.isEmpty();
      for (int plane = 0; plane < Planes.PLANES; plane++) {
        for (RegisterName name : OBSERVED) {
          int mask = name == F || name == Fx ? 1 : 0xffff;
          int one = other.register(plane, name) & mask, two = running.register(plane, name) & mask;
          if (one != two) differ(plane, "%s: expected %x, got %x".formatted(name, one, two));
        }
        if (wrote) checkWrites(plane, in(expected, plane), in(got, plane));
      }
    }

    private void checkWrites(int plane, List<Write> expected, List<Write> got) {
      for (int i = 0; i < Math.max(expected.size(), got.size()); i++) {
        Object one = i < expected.size() ? expected.get(i) : "nothing", two = i < got.size() ? got.get(i) : "nothing";
        if (!one.equals(two)) differ(plane, "write: expected %s, got %s".formatted(one, two));
      }
    }

    private List<Write> in(List<Write> writes, int plane) {
      return writes.stream().filter(write -> write.plane() == plane).toList();
    }

    private void differ(int plane, String what) {
      fail("%s, plane %d, %s".formatted(where(), plane, what));
    }

    private String where() {
      String answering = taken == null ? null : "the %s taken at %04x".formatted(taken, takenAt);
      if (!ran) return answering;
      String instruction = "instruction %d at %04x (%02x %02x %02x %02x)"
          .formatted(instructions, pc, opcode[0], opcode[1], opcode[2], opcode[3]);
      return answering == null ? instruction : instruction + ", after " + answering;
    }

    /** The whole of every bank and the ROM, for whatever got into a plane without being said. */
    private void assertSamePlanes() {
      if (!copied || instructions == 0) fail("nothing was compared");
      for (int bank = 0; bank <= Planes.BANKS; bank++) {
        byte[] expected = other.planes().bankFile(bank), got = planes.bankFile(bank);
        int at = Arrays.mismatch(expected, got);
        if (at < 0) continue;
        int plane = Integer.numberOfTrailingZeros(expected[at] ^ got[at]), offset = at / Planes.PLANES;
        fail("between instruction %d and %d, plane %d, bank %d at %04x: expected %x, got %x".formatted(
            samePlanesAt, instructions, plane, bank, offset, byteOf(expected, offset, plane), byteOf(got, offset, plane)));
      }
      samePlanesAt = instructions;
    }

    private int byteOf(byte[] file, int offset, int plane) {
      int value = 0;
      for (int bit = 0; bit < Planes.PLANES; bit++) value |= (file[offset * Planes.PLANES + bit] >> plane & 1) << bit;
      return value;
    }
  }
}
