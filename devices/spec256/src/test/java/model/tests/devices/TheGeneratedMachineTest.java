package model.tests.devices;

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.spec256.Alignment;
import com.fpetrola.oozx.speccy.devices.spec256.ComparedCore.Traced;
import com.fpetrola.oozx.speccy.devices.spec256.ComparedCore;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Rules;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Core;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Peripheral;
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import com.fpetrola.z80.cpu.Core;
import com.fpetrola.z80.cpu.OopCore;
import com.google.inject.Module;
import com.google.inject.Provider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * The same game with the same keys on two machines, one with its own processor in OOP and one with it on the generated
 * core: the same after every instruction, registers, time and the eight's registers, and after every frame the memory,
 * the planes and the picture.
 */
@ExtendWith(AHomeOfItsOwn.class)
class TheGeneratedMachineTest {
  private record Side(AGameAsItLooks game, Traced core, Planes planes) {
  }

  private static Side side(String snapshot, boolean generated) {
    Planes planes = new Planes();
    Alignment alignment = new Alignment();
    Rules rules = new Rules();
    Traced[] core = new Traced[1];
    Module module = binder -> {
      Provider<Core> preferred = generated ? binder.getProvider(Core.class) : OopCore::new;
      core[0] = new Traced(planes, alignment, rules, preferred);
      binder.bind(Planes.class).toInstance(planes);
      binder.bind(Alignment.class).toInstance(alignment);
      binder.bind(Rules.class).toInstance(rules);
      binder.bind(Spec256Core.class).toInstance(core[0]);
    };
    AGameAsItLooks game = AGameAsItLooks.played(snapshot, "", module);
    core[0].timedBy(() -> game.speccy.zxClock.getTStates());
    assertEquals("Spec256", game.processor());
    String bank = game.cpu().getState().getPc().getClass().getName();
    assertEquals(generated, bank.contains("UnrolledRegisterBank"), "the machine's registers are those of " + bank);
    return new Side(game, core[0], planes);
  }

  @TempDir
  Path where;

  /** Both sides run the script, a frame at a time, and are compared after each. */
  private static final class Both {
    private final Side oop, generated;
    private int frames, instructions;
    /** Where each instruction that ran was, -1 for an interrupt taken. */
    private final Set<Long> ran = new HashSet<>();

    private Both(String snapshot) {
      assumeTrue(new File(AGameAsItLooks.GAMES, snapshot).isFile() || new File(snapshot).isFile(), "needs " + snapshot);
      oop = side(snapshot, false);
      generated = side(snapshot, true);
      oop.core.traced();
      generated.core.traced();
    }

    private void take(String script) {
      for (String step : script.split(",")) {
        boolean key = step.startsWith("+") || step.startsWith("-");
        for (int i = 0; i < (key ? 1 : Integer.parseInt(step)); i++) {
          oop.game.take(key ? step : "1");
          generated.game.take(key ? step : "1");
          if (key) continue;
          List<long[]> traced = generated.core.traced();
          traced.forEach(one -> ran.add(one[0]));
          instructions += same(oop.core.traced(), traced, ++frames);
          sameMemories(oop, generated, frames);
        }
      }
      assertTrue(instructions > 0, "nothing was compared");
    }

    private void onBoth(Consumer<Speccy> what) {
      what.accept(oop.game.speccy);
      what.accept(generated.game.speccy);
    }
  }

  static Stream<String> games() {
    return Stream.concat(Stream.of("Jetpac/JETPAC.SNA"), NineComparedTest.games().map(NineComparedTest.Game::snapshot));
  }

  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  @ParameterizedTest(name = "{0}")
  @MethodSource("games")
  void bothMachinesDoTheSame(String snapshot) {
    Both both = new Both(snapshot);

    both.take(NineComparedTest.KEYS + ",100");

    System.out.println(snapshot + " " + both.frames + " frames, " + both.instructions + " instructions the same");
  }

  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  @Test
  void theRulesChangedInTheMiddleOfAGame() {
    Both both = new Both("Atic Atac/AticAtac.sna");
    both.take(NineComparedTest.KEYS);

    for (String letters : new String[]{"1DEPSs", "1PSs"}) {
      both.onBoth(speccy -> session(speccy).registersTaken(letters));
      both.take("30,+Q,15,-Q,15");
    }

    assertEquals(List.of("together", "apart", "together"), both.oop.core.chosen());
    assertEquals(List.of("together", "apart", "together"), both.generated.core.chosen());
  }

  /** LDIR, LDDR and CPIR, prefixes on prefixes, HALT woken by an interrupt, and an NMI. */
  @Test
  void theOddOnesDoTheSame() {
    Both both = new Both("Jetpac/JETPAC.SNA");
    int[] program = {0xf3, 0x31, 0x00, 0xc0, 0xed, 0x56, 0xfd, 0x21, 0x3a, 0x5c, 0xfb,
        0x21, 0x00, 0x90, 0x11, 0x00, 0x58, 0x01, 0x00, 0x03, 0xed, 0xb0,
        0xdd, 0xdd, 0x21, 0x34, 0x12, 0xfd, 0xdd, 0x21, 0x78, 0x56,
        0x01, 0x40, 0x00, 0xdd, 0xed, 0xb0, 0xfd, 0xed, 0xb8, 0x01, 0x00, 0x01, 0x3e, 0x55, 0xed, 0xb1,
        0xe3, 0xe5, 0xe1, 0xe3, 0xdd, 0xe5, 0xdd, 0xe1, 0x76, 0xed, 0x67, 0xed, 0x6f, 0xdd, 0xfd, 0x76,
        0xc3, 0x0b, 0x80};
    both.onBoth(speccy -> {
      for (int i = 0; i < program.length; i++) speccy.memory.poke(0x8000 + i, (byte) program[i]);
      speccy.memory.poke(0x5cb0, (byte) 1);
      speccy.cpu.getOoz80().getState().getPc().write(0x8000);
    });

    both.take("6");
    both.onBoth(speccy -> speccy.cpu.getOoz80().getState().setActiveNMI(true));
    both.take("6");

    assertTrue(both.ran.containsAll(List.of(-1L, 0x66L, 0x8014L, 0x8023L, 0x8026L, 0x802eL, 0x8038L, 0x8039L, 0x8040L)),
        "an interrupt, the NMI, the block copies and what follows the HALT ran: " + both.ran.size());
  }

  /** What a machine on the generated core saved says what the OOP one would, and opened on both goes on the same. */
  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  @Test
  void aSavedSessionOpensOnBoth() throws IOException {
    Both both = new Both("Underwurlde/UNDERW.SNA");
    both.take(NineComparedTest.KEYS);
    Map<String, byte[]> files = session(both.generated.game.speccy).files(), expected = session(both.oop.game.speccy).files();
    assertEquals(expected.keySet(), files.keySet());
    for (String name : files.keySet()) assertArrayEquals(expected.get(name), files.get(name), name);
    Path snapshot = where.resolve("again.sna");
    Snapshots.of(both.generated.game.speccy).save(snapshot.toString());
    for (var file : files.entrySet()) Files.write(where.resolve("again." + file.getKey()), file.getValue());

    new Both(snapshot.toString()).take("20,+Q,15,-Q,30");
  }

  private static Spec256Peripheral session(Speccy speccy) {
    return (Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class);
  }

  private static int same(List<long[]> expected, List<long[]> got, int frame) {
    for (int i = 0; i < Math.min(expected.size(), got.size()); i++) {
      long[] one = expected.get(i), two = got.get(i);
      int at = Arrays.mismatch(one, two);
      if (at >= 0)
        fail("frame %d, instruction %d of it at %04x, %s: expected %x, got %x; OOP %s, generated %s".formatted(
            frame, i, one[0], what(at), at < one.length ? one[at] : -1, at < two.length ? two[at] : -1,
            said(expected.get(Math.max(0, i - 1))), said(got.get(Math.max(0, i - 1)))));
    }
    assertEquals(expected.size(), got.size(), "instructions in frame " + frame);
    return expected.size();
  }

  private static String what(int at) {
    int registers = ComparedCore.TRACED.length;
    if (at == 0) return "what ran";
    if (at == 1) return "the time";
    if (at < 2 + registers) return ComparedCore.TRACED[at - 2].name();
    if (at == 2 + registers) return "the flip-flops";
    return "the eight's registers, long " + (at - 3 - registers);
  }

  private static String said(long[] before) {
    return "before was " + Arrays.toString(Arrays.copyOf(before, 3 + ComparedCore.TRACED.length));
  }

  private static void sameMemories(Side oop, Side generated, int frame) {
    for (int address = 0; address < 0x10000; address++) {
      int one = oop.game.speccy.memory.peek(address), two = generated.game.speccy.memory.peek(address);
      if (one != two) fail("frame %d, memory at %04x: expected %x, got %x".formatted(frame, address, one, two));
    }
    for (int bank = 0; bank < Planes.BANKS; bank++) {
      assertArrayEquals(oop.game.speccy.banks.ram(bank).bytes, generated.game.speccy.banks.ram(bank).bytes,
          "frame " + frame + ", RAM " + bank);
      assertArrayEquals(oop.planes.bankFile(bank), generated.planes.bankFile(bank), "frame " + frame + ", planes of " + bank);
    }
    assertArrayEquals(oop.game.speccy.picture.pixels, generated.game.speccy.picture.pixels, "frame " + frame + ", the picture");
  }
}
