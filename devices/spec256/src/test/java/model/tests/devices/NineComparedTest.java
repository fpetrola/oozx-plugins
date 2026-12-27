package model.tests.devices;

import com.fpetrola.oozx.speccy.devices.spec256.Alignment;
import com.fpetrola.oozx.speccy.devices.spec256.ComparedCore;
import com.fpetrola.oozx.speccy.devices.spec256.ComparedCore.Counts;
import com.fpetrola.oozx.speccy.devices.spec256.ComparedCore.Followers;
import com.fpetrola.oozx.speccy.devices.spec256.ComparedCore.Write;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Rules;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Core;
import com.fpetrola.z80.cpu.OOZ80;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.registers.RegisterName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Every fact of {@link NineInStepTest} again with a second set of eight followers compared instruction by
 * instruction, errors put into the second set on purpose, and whole games against the eight as one processor.
 */
@ExtendWith(AHomeOfItsOwn.class)
class NineComparedTest extends NineInStepTest {
  private static final int FROM = 0x9000, TO = 0xa000;
  private UnaryOperator<Followers> second = followers -> followers;
  private final List<ComparedCore> cores = new ArrayList<>();
  private ComparedCore core;

  @Override
  Spec256Core core() {
    core = new ComparedCore(planes, alignment, rules, second);
    cores.add(core);
    return core;
  }

  @AfterEach
  void thePlanesAreTheSameToo() {
    cores.forEach(ComparedCore::assertSamePlanes);
    cores.clear();
  }

  record Game(String name, String snapshot, String script, Counts atLeast) {
    @Override
    public String toString() {
      return name;
    }
  }

  /** Keys that get each of these past its menu and moving. */
  private static final String KEYS = "30,+SPACE,5,-SPACE,10,+ENTER,5,-ENTER,10,+ZERO,5,-ZERO,10,+ONE,5,-ONE,10,+S,5,-S,20,"
      + "+P,15,-P,+Q,15,-Q,+SPACE,15,-SPACE,+O,15,-O,+A,15,-A,10";

  static Stream<Game> games() {
    return Stream.of(
        new Game("underwurlde", "Underwurlde/UNDERW.SNA", KEYS, new Counts(1_000_000, 100, 1_000, 10_000, 50, 0)),
        new Game("atic-atac", "Atic Atac/AticAtac.sna", KEYS, new Counts(1_000_000, 25, 2_500, 150, 30_000, 0)),
        new Game("scooby-doo", "Scooby Doo/ScoobyDoo256.SNA", KEYS, new Counts(1_000_000, 100, 9_000, 750, 50, 0)),
        new Game("bubbler", "Bubbler/bubbler256.sna", KEYS, new Counts(1_000_000, 80, 1, 0, 50, 0)),
        new Game("sink-feel", "Sink Feel/SinkFeel.SNA", KEYS, new Counts(1_000_000, 100, 5, 20, 500, 0)),
        new Game("three-weeks-128k", "TreeWeeks128k/ThreeWeeks128k.SNA", KEYS, new Counts(1_000_000, 0, 0, 0, 15_000, 1)));
  }

  @Timeout(value = 5, unit = TimeUnit.MINUTES)
  @ParameterizedTest(name = "{0}")
  @MethodSource("games")
  void aWholeGameRunsInStep(Game game) {
    Compared played = played(game.snapshot(), game.script());
    played.core().assertCompared(played.game().cpu());

    Counts seen = played.core().counts();
    System.out.println(game.name() + " " + seen);
    assertEquals("Spec256", played.game().processor(), "played in its colours");
    assertTrue(seen.covers(game.atLeast()), "covers " + seen + ", and was to cover " + game.atLeast());
  }

  @Test
  void aMachineMovedOffTheComparedProcessorIsNotPassedOver() {
    Compared played = played("Jetpac/JETPAC.SNA", "5,plain,5");

    AssertionError said = assertThrows(AssertionError.class, () -> played.core().assertCompared(played.game().cpu()));
    assertTrue(said.getMessage().startsWith("the machine is no longer on the processor being compared"), said.getMessage());
  }

  private record Compared(ComparedCore core, AGameAsItLooks game) {
  }

  private Compared played(String snapshot, String script) {
    assumeTrue(new File(AGameAsItLooks.GAMES, snapshot).isFile(), "needs " + snapshot);
    Planes todays = new Planes();
    Alignment alignment = new Alignment();
    Rules rules = new Rules();
    ComparedCore machine = new ComparedCore(todays, alignment, rules, followers -> ComparedCore.together(followers, alignment));
    machine.checkingPlanesEvery(200_000);
    return new Compared(machine, AGameAsItLooks.played(snapshot, script, binder -> {
      binder.bind(Planes.class).toInstance(todays);
      binder.bind(Alignment.class).toInstance(alignment);
      binder.bind(Rules.class).toInstance(rules);
      binder.bind(Spec256Core.class).toInstance(machine);
    }));
  }

  @Test
  void aWrongRegisterInOnePlaneIsToldAtItsInstruction() {
    atInstruction(3, (followers, pc) -> followers.tell(3, RegisterName.A, followers.register(3, RegisterName.A) ^ 1));

    assertSaid("instruction 3 at 8002 (2c 00 00 00), plane 3, A: expected 80, got 81");
  }

  @Test
  void aWrongCarryInOnePlaneIsToldAtItsInstruction() {
    atInstruction(3, (followers, pc) -> followers.tell(5, RegisterName.F, followers.register(5, RegisterName.F) ^ 1));

    assertSaid("instruction 3 at 8002 (2c 00 00 00), plane 5, F: expected 1, got 0");
  }

  @Test
  void aWrongWriteInOnePlaneIsToldAtItsInstruction() {
    second = followers -> new Tampered(followers) {
      @Override
      public List<Write> written() {
        List<Write> written = new ArrayList<>(super.written());
        written.replaceAll(w -> w.plane() == 6 ? new Write(6, w.address(), w.value() ^ 0x80) : w);
        return written;
      }
    };

    assertSaid("instruction 2 at 8001 (12 2c 00 00), plane 6, write: expected 80 at a000, got 00 at a000");
  }

  @ParameterizedTest
  @CsvSource({"40, C, 'BC: expected 5afe, got 5aff'", "58, D, 'DE: expected 125a, got 135a'", "50, F, 'F: expected 1, got 0'"})
  void whatIsReadFromAPortDoesNotCoverAMistakeElsewhere(String in, RegisterName wrong, String said) {
    atInstruction(2, (followers, state) -> followers.tell(3, wrong, followers.register(3, wrong) ^ 1));

    assertSaid("instruction 2 at 8002 (ed " + in + " 00 00), plane 3, " + said, readingThroughC(Integer.parseInt(in, 16)));
  }

  /** A second set need not do anything with what a deaf port says: what the machine read goes over it. */
  @Test
  void whatIsReadFromAPortGoesOverWhateverTheSecondSetHadThere() {
    atInstruction(2, (followers, state) -> followers.tell(3, RegisterName.B, 0x12));
    portSays = 0xff;

    run(readingThroughC(0x40).get(), 2);
  }

  @Test
  void aDifferenceAfterAnInterruptSaysSo() {
    second = followers -> new Tampered(followers) {
      @Override
      public void interruption() {
        super.interruption();
        tell(0, RegisterName.A, register(0, RegisterName.A) ^ 1);
      }
    };
    OOZ80 cpu = interruptedOverAnInstructionThatWrites();
    state.setIff1(true);

    assertSaid("instruction 2 at 0038 (f5 00 00 00), after the interrupt taken at 8001, plane 0, A: expected 12, got 13", () -> cpu);
  }

  @Test
  void aDifferenceInANonMaskableInterruptSaysSo() {
    second = followers -> new Tampered(followers) {
      @Override
      public void nmi() {
        super.nmi();
        tell(0, RegisterName.A, register(0, RegisterName.A) ^ 1);
      }
    };
    OOZ80 cpu = interruptedOverAnInstructionThatWrites();
    state.setINTLine(false);
    state.setActiveNMI(true);

    assertSaid("the NMI taken at 8001, plane 0, A: expected 12, got 13", () -> cpu);
  }

  @Test
  void aByteOfAPlaneNobodySaidWasWrittenIsFoundAtTheEnd() {
    pokedAtTheThird();
    run(prepared(), 3);

    AssertionError said = assertThrows(AssertionError.class, this::thePlanesAreTheSameToo);
    assertEquals("between instruction 0 and 3, plane 2, bank 2 at 2123: expected 0, got 40", said.getMessage());
    cores.clear();
  }

  @Test
  void onALongRunItIsFoundBetweenTwoInstructions() {
    pokedAtTheThird();
    OOZ80 cpu = prepared();
    core.checkingPlanesEvery(2);

    AssertionError said = assertThrows(AssertionError.class, () -> run(cpu, 5));
    assertEquals("between instruction 2 and 4, plane 2, bank 2 at 2123: expected 0, got 40", said.getMessage());
    cores.clear();
  }

  @Test
  void comparingNothingIsNotPassing() {
    prepared();

    AssertionError said = assertThrows(AssertionError.class, () -> core.assertSamePlanes());
    assertEquals("nothing was compared", said.getMessage());
    cores.clear();
  }

  @Test
  void theSecondSetStartsFromTheRegistersASessionKeptAsTodaysDoes() {
    code(CODE, 0x12, 0x13, 0x12);                    // LD (DE),A ; INC DE ; LD (DE),A
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.DE).write(TO);

    core.followersStartFrom(session(90, TO));
    run(cpu, 1);
    eachPlaneHas(TO, 90, "each follower had what the session kept");

    core.followersStartFrom(session(33, TO + 1));
    run(cpu, 2);
    eachPlaneHas(TO + 1, 33, "and again, with the game running");
  }

  /** As {@code LockstepZ80.registers()} keeps them: twelve pairs a follower, AF the first and DE the third. */
  private byte[] session(int a, int de) {
    byte[] said = new byte[8 * 12 * 2];
    for (int at = 0; at < said.length; at += 24) {
      said[at + 1] = (byte) a;
      said[at + 4] = (byte) de;
      said[at + 5] = (byte) (de >> 8);
    }
    return said;
  }

  /** LD C,0xfe ; IN r,(C), with 0x12 in B and D and the carry set. */
  private Supplier<OOZ80> readingThroughC(int in) {
    return () -> {
      code(CODE, 0x0e, 0xfe, 0xed, in);
      OOZ80 cpu = nine();
      state.getRegister(RegisterName.BC).write(0x1200);
      state.getRegister(RegisterName.DE).write(0x1234);
      state.getRegister(RegisterName.F).write(1);
      return cpu;
    };
  }

  private void pokedAtTheThird() {
    atInstruction(3, (followers, state) -> followers.planes().plane(2, state.getMemory()).write(0xa123, 0x40));
  }

  private void assertSaid(String message) {
    assertSaid(message, this::prepared);
  }

  private void assertSaid(String message, Supplier<OOZ80> prepared) {
    AssertionError said = assertThrows(AssertionError.class, () -> run(prepared.get(), 3));
    assertEquals(message, said.getMessage());
    cores.clear();
  }

  /** LD A,(HL) ; LD (DE),A ; INC L, with colour 200 where it reads and the carry set. */
  private OOZ80 prepared() {
    code(CODE, 0x7e, 0x12, 0x2c);
    colours(FROM, 200, 0, 0, 0, 0, 0, 0, 0);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    state.getRegister(RegisterName.DE).write(TO);
    state.getRegister(RegisterName.F).write(1);
    return cpu;
  }

  private void atInstruction(int which, BiConsumer<Followers, State> wrong) {
    second = followers -> new Tampered(followers) {
      private int instruction;

      @Override
      public void execute() {
        super.execute();
        if (++instruction == which) wrong.accept(followers, state);
      }
    };
  }

  private static class Tampered implements Followers {
    private final Followers followers;

    Tampered(Followers followers) {
      this.followers = followers;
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

    public int register(int plane, RegisterName name) {
      return followers.register(plane, name);
    }

    public void tell(int plane, RegisterName name, int value) {
      followers.tell(plane, name, value);
    }

    public List<Write> written() {
      return followers.written();
    }

    public Planes planes() {
      return followers.planes();
    }
  }
}
