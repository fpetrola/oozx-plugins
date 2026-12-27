package com.fpetrola.oozx.speccy.devices.spec256;

import com.fpetrola.z80.cpu.OOZ80;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.memory.Memory;
import com.fpetrola.z80.registers.Register;
import com.fpetrola.z80.registers.RegisterName;
import com.fpetrola.z80.tstates.PhaseProcessor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import static com.fpetrola.z80.registers.RegisterName.*;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * The Spec256 processor with a second set of followers over the same machine, held to today's after every
 * instruction. Today's are driven by the production {@link LockstepZ80}; the second set goes just before the first
 * of them, reading the same machine.
 */
public class ComparedCore extends Spec256Core {
  public interface Followers {
    void reset();

    void startFrom(State machine);

    void execute();

    void interruption();

    void nmi();

    int register(int plane, RegisterName name);

    void tell(int plane, RegisterName name, int value);

    /** What was written into the planes since last asked. */
    List<Write> written();

    Planes planes();
  }

  public record Write(int plane, int address, int value) {
    @Override
    public String toString() {
      return "%02x at %04x".formatted(value, address);
    }
  }

  private static final RegisterName[] OBSERVED = {A, F, BC, DE, HL, IX, IY, Ax, Fx, BCx, DEx, HLx};
  /** Where an IN r,(C) puts what it read, by the three bits of its opcode; IN F,(C) puts it nowhere. */
  private static final RegisterName[] INTO = {B, C, D, E, H, L, null, A};

  private final Planes planes;
  private final Alignment alignment;
  private final UnaryOperator<Followers> second;
  private Arbiter arbiter;
  private boolean builtAgain;
  private int planesEvery;

  public ComparedCore(Planes planes, Alignment alignment, Rules rules, UnaryOperator<Followers> second) {
    super(planes, alignment, rules);
    this.planes = planes;
    this.alignment = alignment;
    this.second = second;
  }

  @Override
  public OOZ80 cpu(State state, PhaseProcessor contention) {
    builtAgain = arbiter != null && arbiter.instructions > 0;
    Eight todays = new Eight(state, planes);
    OOZ80[] hooked = new OOZ80[Planes.PLANES];
    for (int plane = 0; plane < hooked.length; plane++) hooked[plane] = hooked(todays, plane);
    arbiter = new Arbiter(following(state, contention, hooked), todays, second.apply(new Eight(state, new Planes())));
    return arbiter;
  }

  private OOZ80 hooked(Eight todays, int plane) {
    return new OOZ80(todays.processors[plane]) {
      @Override
      public void execute() {
        if (plane == 0) arbiter.executing();
        super.execute();
      }

      @Override
      public void interruption() {
        if (plane == 0) arbiter.interrupting();
        super.interruption();
      }

      @Override
      public void nmi() {
        if (plane == 0) arbiter.answeringNMI();
        super.nmi();
      }
    };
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

  /** The second set as one processor for the eight, on the planes the given one was to run on. */
  public static Followers together(Followers eight, Alignment alignment) {
    Eight ordinary = (Eight) eight;
    return new Together(ordinary.machine, ordinary.planes, alignment);
  }

  /** The same colour put in both sets' planes, from the outside of the instructions. */
  public void paint(int plane, int address, int value) {
    planes.plane(plane, arbiter.getState().getMemory()).write(address, value);
    arbiter.other.planes().plane(plane, arbiter.getState().getMemory()).write(address, value);
  }

  /** A register of one plane of the second set, and telling it one, from the outside of the instructions. */
  public int secondRegister(int plane, RegisterName name) {
    return arbiter.other.register(plane, name);
  }

  public void tellSecond(int plane, RegisterName name, int value) {
    arbiter.other.tell(plane, name, value);
  }

  private static final class Together implements Followers {
    private static final RegisterName[] ALL = {AF, BC, DE, HL, IX, IY, AFx, BCx, DEx, HLx};
    private final Planes planes;
    private final List<Write> written = new ArrayList<>();
    private final PlanesCore core;

    private Together(State machine, Planes planes, Alignment alignment) {
      this.planes = planes;
      core = new GeneratedPlanesCore(machine, planes, alignment) {
        @Override
        void stored(int address, long value, long mask) {
          for (int plane = 0; plane < Planes.PLANES; plane++)
            if ((mask >>> 8 * plane & 0xff) != 0) written.add(new Write(plane, address, (int) (value >>> 8 * plane) & 0xff));
        }
      };
    }

    public void reset() {
    }

    public void startFrom(State machine) {
      for (RegisterName name : ALL)
        for (int plane = 0; plane < Planes.PLANES; plane++) core.tell(plane, name, machine.getRegister(name).read());
    }

    public void execute() {
      core.execute();
    }

    public void interruption() {
      core.interrupted();
    }

    public void nmi() {
      core.interrupted();
    }

    public int register(int plane, RegisterName name) {
      return core.register(plane, name);
    }

    public void tell(int plane, RegisterName name, int value) {
      core.tell(plane, name, value);
    }

    public List<Write> written() {
      List<Write> since = List.copyOf(written);
      written.clear();
      return since;
    }

    public Planes planes() {
      return planes;
    }
  }

  /** Eight ordinary processors on the planes, as {@link Spec256Core} builds them. */
  private final class Eight implements Followers {
    private final State machine;
    private final Planes planes;
    private final OOZ80[] processors = new OOZ80[Planes.PLANES];
    private final Alignment.Aligned[] aligned = new Alignment.Aligned[Planes.PLANES];
    private final List<Write> written = new ArrayList<>();
    private final Register[][] registers = new Register[Planes.PLANES][RegisterName.values().length];
    private final int[] trail = new int[Planes.PLANES];

    private Eight(State machine, Planes planes) {
      this.machine = machine;
      this.planes = planes;
      for (int plane = 0; plane < Planes.PLANES; plane++) {
        processors[plane] = follower(machine, recorded(plane, planes.plane(plane, machine.getMemory())));
        aligned[plane] = alignment.between(machine, processors[plane].getState());
      }
    }

    private Memory recorded(int plane, Memory memory) {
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

    /** Whether, since last asked, some plane went to memory where another did not. */
    private boolean wentApart() {
      boolean apart = false;
      for (int one : trail) apart |= one != trail[0];
      Arrays.fill(trail, 0);
      return apart;
    }

    public void reset() {
      for (OOZ80 processor : processors) processor.reset();
    }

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
      return found(plane, name).read();
    }

    public void tell(int plane, RegisterName name, int value) {
      found(plane, name).write(value);
    }

    /** Looked up once: asking the bank by name two hundred times an instruction is most of what comparing costs. */
    private Register found(int plane, RegisterName name) {
      Register register = registers[plane][name.ordinal()];
      return register != null ? register : (registers[plane][name.ordinal()] = processors[plane].getState().getRegister(name));
    }

    public List<Write> written() {
      List<Write> since = List.copyOf(written);
      written.clear();
      return since;
    }

    public Planes planes() {
      return planes;
    }
  }

  private final class Arbiter extends OOZ80 {
    private final LockstepZ80 lockstep;
    private final Eight todays;
    private final Followers other;
    private final int[] opcode = new int[4];
    private int instructions, interrupts, blockCopies, apart, portsTold, pagings, paged, pc, takenAt, samePlanesAt;
    private boolean following, copied, ran;
    private String taken;

    private Arbiter(LockstepZ80 lockstep, Eight todays, Followers other) {
      super(lockstep.getState(), lockstep.getInstructionFetcher(), lockstep.getInstructionExecutor());
      this.lockstep = lockstep;
      this.todays = todays;
      this.other = other;
    }

    private void executing() {
      startWithTodays();
      ran = true;
      pc = state.getPc().read();
      for (int i = 0; i < opcode.length; i++) opcode[i] = state.getMemory().peek(pc + i & 0xffff) & 0xff;
      other.execute();
    }

    private void interrupting() {
      startWithTodays();
      took("interrupt");
      interrupts++;
      other.interruption();
    }

    private void answeringNMI() {
      startWithTodays();
      took("NMI");
      other.nmi();
    }

    private void took(String what) {
      taken = what;
      takenAt = state.getPc().read();
    }

    /** Before the first of today's does anything: the second set's planes and, when today's start, what they start from. */
    private void startWithTodays() {
      if (!copied) copyThePlanes();
      other.planes().page(planes.paged());
      if (!following && lockstep.registers() != null) {
        other.startFrom(state);
        for (int plane = 0; plane < Planes.PLANES; plane++)
          for (RegisterName name : OBSERVED) other.tell(plane, name, todays.register(plane, name));
        following = true;
      }
    }

    private void copyThePlanes() {
      for (int bank = 0; bank < Planes.BANKS; bank++) other.planes().takeTheBank(bank, planes.bankFile(bank));
      if (planes.romColoured()) other.planes().takeTheRom(planes.romFile());
      copied = true;
    }

    @Override
    public void execute() {
      following &= lockstep.registers() != null;
      ran = false;
      taken = null;
      lockstep.execute();
      instructions++;
      if (ran) {
        if (opcode[0] == 0xed && (opcode[1] & 0xf7) == 0xb0) blockCopies++;
        if (tellTheOther()) portsTold++;
      }
      if (todays.wentApart()) apart++;
      if (planes.paged() != paged) pagings++;
      paged = planes.paged();
      check();
      if (planesEvery > 0 && instructions % planesEvery == 0) assertSamePlanes();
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

    /** What {@link LockstepZ80} tells today's after an IN, told to the second set; whether that changed anything. */
    private boolean tellTheOther() {
      boolean in = opcode[0] == 0xdb, throughC = opcode[0] == 0xed && (opcode[1] & 0xc7) == 0x40;
      RegisterName into = in ? A : throughC ? INTO[opcode[1] >> 3 & 7] : null;
      boolean changed = false;
      for (int plane = 0; plane < Planes.PLANES; plane++) {
        if (into != null) changed |= tell(plane, into, todays.register(plane, into));
        if (throughC) tell(plane, F, todays.register(plane, F) & ~1 | other.register(plane, F) & 1);
      }
      return changed;
    }

    private boolean tell(int plane, RegisterName name, int value) {
      if (other.register(plane, name) == value) return false;
      other.tell(plane, name, value);
      return true;
    }

    private void check() {
      List<Write> expected = todays.written(), got = other.written();
      boolean wrote = !expected.isEmpty() || !got.isEmpty();
      for (int plane = 0; plane < Planes.PLANES; plane++) {
        for (RegisterName name : OBSERVED) {
          int mask = name == F || name == Fx ? 1 : 0xffff;
          int one = todays.register(plane, name) & mask, two = other.register(plane, name) & mask;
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
        byte[] expected = planes.bankFile(bank), got = other.planes().bankFile(bank);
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
