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

package model.tests.devices;

import com.fpetrola.oozx.speccy.devices.spec256.Alignment;
import com.fpetrola.oozx.speccy.devices.spec256.ComparedCore;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Rules;
import com.fpetrola.z80.cpu.IO;
import com.fpetrola.z80.cpu.OOZ80;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.memory.Memory;
import com.fpetrola.z80.registers.DefaultRegisterBankFactory;
import com.fpetrola.z80.registers.RegisterName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Every opcode, prefixes included, run by the eight as one processor and by the eight ordinary ones over the same
 * machine, with registers of its own in each plane and pointers of every kind the addressing rule tells apart.
 */
class PlanesCoreTest {
  private static final int CODE = 0x8000;
  /** Pages the machine has a table on that moves bits, so a plane goes where its own pointer says. */
  private static final int[] TABLES = {0x00, 0x3f, 0x40, 0xbe, 0xff};
  private static final int[] EDGES = {0xfffe, 0xffff, 0x0000, 0x0001, 0x3ffe, 0x3fff, 0x4000, 0x4001};
  private static final int[][] PREFIXES = {{}, {0xcb}, {0xed}, {0xdd}, {0xfd}, {0xdd, 0xcb}, {0xfd, 0xcb}};
  private static final RegisterName[] SESSION = {RegisterName.AF, RegisterName.BC, RegisterName.DE, RegisterName.HL,
      RegisterName.IX, RegisterName.IY, RegisterName.SP, RegisterName.AFx, RegisterName.BCx, RegisterName.DEx,
      RegisterName.HLx, RegisterName.MEMPTR};

  /** Where the machine's pointers are and where each plane's. */
  private enum Pointers {SAME, ON_A_PICTURE, ON_A_TABLE, TOGETHER_ELSEWHERE, AT_THE_EDGES, ALL_AT_AN_EDGE, OVER_THE_CODE,
    ONE_PLANE, HIGH_ONLY, LOW_ONLY, NEAR_EDGE}

  private final Random random = new Random(20261227);
  private final byte[] ram = new byte[0x10000];
  private final byte[] session = new byte[8 * SESSION.length * 2];
  private Planes planes;
  private String letters;
  private State state;
  private ComparedCore core;
  private OOZ80 cpu;

  private void machine(String letters, boolean romColoured) {
    this.letters = letters;
    random.nextBytes(ram);
    byte[] file = new byte[Planes.LENGTH];
    random.nextBytes(file);
    planes = Planes.of(file);
    if (romColoured) {
      byte[] rom = new byte[Planes.ROM_LENGTH];
      random.nextBytes(rom);
      planes.takeTheRom(rom);
    }
    Alignment alignment = new Alignment();
    alignment.says(letters);
    core = new ComparedCore(planes, alignment, new Rules());
    Memory memory = new Memory() {
      public int read(int address, int fetching) {
        return ram[address] & 0xff;
      }

      public int peek(int address) {
        return ram[address] & 0xff;
      }

      public void write(int address, int value) {
        ram[address] = (byte) value;
      }

      public void reset() {
      }
    };
    state = new State(new IO() {
      public int in(int port) {
        return random.nextInt(256);
      }

      public void out(int port, int value) {
      }
    }, new DefaultRegisterBankFactory().createBank(), core.wrapping(memory));
    cpu = core.cpu(state, null);
    cpu.reset();
  }

  private void tables() {
    for (int page : TABLES)
      for (int at = 0; at < 0x100; at++) {
        int value = Integer.reverse(at) >>> 24;
        if ((ram[page << 8 | at] & 0xff) != value) state.getMemory().write(page << 8 | at, value);
      }
  }

  private int onATable() {
    return TABLES[random.nextInt(TABLES.length)] << 8 | random.nextInt(0x100);
  }

  private int edge() {
    return EDGES[random.nextInt(EDGES.length)];
  }

  private int near() {
    return CODE + random.nextInt(5);
  }

  private void registers(Pointers kind) {
    for (RegisterName name : SESSION) state.getRegister(name).write(random.nextInt(0x10000));
    state.getRegister(RegisterName.I).write(random.nextInt(256));
    state.getRegister(RegisterName.R).write(random.nextInt(256));
    state.getRegister(RegisterName.PC).write(CODE);
    if (kind == Pointers.ALL_AT_AN_EDGE) state.getRegister(RegisterName.SP).write(edge());
    if (kind == Pointers.OVER_THE_CODE) state.getRegister(RegisterName.SP).write(near());

    for (int register = 0; register < SESSION.length; register++)
      for (int plane = 0; plane < 8; plane++) put(plane, register, random.nextInt(0x10000));
    for (int register = 1; register <= 5; register++) {
      RegisterName name = SESSION[register];
      int machines = switch (kind) {
        case SAME, ON_A_PICTURE -> random.nextInt(0x10000);
        case ALL_AT_AN_EDGE -> edge();
        case OVER_THE_CODE -> random.nextBoolean() ? near() : onATable();
        default -> onATable();
      };
      state.getRegister(name).write(machines);
      int together = random.nextInt(0x10000), alone = random.nextInt(8);
      for (int plane = 0; plane < 8; plane++)
        put(plane, register, switch (kind) {
          case ONE_PLANE -> plane != alone ? machines
              : random.nextBoolean() ? machines ^ 1 << random.nextInt(16) : random.nextInt(0x10000);
          case HIGH_ONLY -> random.nextInt(256) << 8 | together & 0xff;
          case LOW_ONLY -> together & 0xff00 | random.nextInt(256);
          case NEAR_EDGE -> 0xfffc + random.nextInt(8) & 0xffff;
          case SAME, ALL_AT_AN_EDGE -> machines;
          case TOGETHER_ELSEWHERE -> together;
          case AT_THE_EDGES -> edge();
          case OVER_THE_CODE -> near();
          default -> random.nextInt(0x10000);
        });
    }
    core.followersStartFrom(session);
  }

  private int pointer(int plane, int register) {
    int at = (plane * SESSION.length + register) * 2;
    return session[at] & 0xff | (session[at + 1] & 0xff) << 8;
  }

  private void put(int plane, int register, int value) {
    int at = (plane * SESSION.length + register) * 2;
    session[at] = (byte) value;
    session[at + 1] = (byte) (value >> 8);
  }

  private void code(int[] prefix, int opcode) {
    int at = CODE;
    for (int b : prefix) ram[at++] = (byte) b;
    if (prefix.length == 2) ram[at++] = (byte) random.nextInt(256);
    ram[at++] = (byte) opcode;
    for (int i = 0; i < 3; i++) ram[at++] = (byte) random.nextInt(256);
  }

  /**
   * The bytes after the opcode: as each plane had them, the same in all, all but one the same, or an {@code (nn)} at the
   * edge of memory, the same in all or each plane's.
   */
  private void operands() {
    switch (random.nextInt(4)) {
      case 1 -> {
        for (int address = CODE + 1; address < CODE + 5; address++) paintAll(address, random.nextInt(256));
      }
      case 2 -> {
        for (int address = CODE + 1; address < CODE + 5; address++) paintAll(address, ram[address] & 0xff);
        int address = CODE + 1 + random.nextInt(4);
        core.paint(random.nextInt(8), address, (ram[address] ^ 1 << random.nextInt(8)) & 0xff);
      }
      case 3 -> {
        int address = CODE + 1 + random.nextInt(3), together = 0xfffe + random.nextInt(4);
        boolean each = random.nextBoolean();
        for (int plane = 0; plane < 8; plane++) {
          int nn = (each ? 0xfffe + random.nextInt(4) : together) & 0xffff;
          core.paint(plane, address, nn & 0xff);
          core.paint(plane, address + 1, nn >> 8);
        }
      }
    }
  }

  private void paintAll(int address, int value) {
    for (int plane = 0; plane < 8; plane++) core.paint(plane, address, value);
  }

  /**
   * The one thing left out of the comparison: indexed data read from the instruction's own opcode bytes, which
   * {@link #anIndexedReadOfTheInstructionsOwnBytesIsTheOneDifference} states. A plane that would, gets another
   * displacement.
   */
  private void keepIndexedReadsOffTheOpcode(int[] prefix, int opcode) {
    if (prefix.length == 0 || prefix[0] != 0xdd && prefix[0] != 0xfd) return;
    boolean bits = prefix.length == 2;
    boolean reads = bits || opcode == 0x34 || opcode == 0x35
        || opcode >= 0x40 && opcode < 0xc0 && (opcode & 7) == 6 && opcode != 0x76;
    if (!reads) return;
    int register = prefix[0] == 0xdd ? 4 : 5;
    int machines = state.getRegister(SESSION[register]).read();
    boolean onATable = Arrays.stream(TABLES).anyMatch(page -> page == machines >> 8);
    for (int plane = 0; plane < 8; plane++) {
      int base = onATable && !letters.startsWith("T") ? pointer(plane, register) : machines;
      int by = planes.plane(plane, state.getMemory()).peek(CODE + 2), moved = by;
      while (ownOpcode(base + (byte) moved & 0xffff, bits)) moved++;
      if (moved != by) core.paint(plane, CODE + 2, moved & 0xff);
    }
  }

  private static boolean ownOpcode(int address, boolean bits) {
    return address == CODE + 1 || bits && address == CODE + 3;
  }

  private void interrupts() {
    state.setHalted(false);
    state.setPendingEI(false);
    state.setRunState(State.RunState.STATE_RUNNING);
    state.setActiveNMI(false);
    state.setINTLine(false);
    state.setIff1(random.nextBoolean());
    state.setIff2(random.nextBoolean());
    state.setIntMode(State.InterruptionMode.values()[random.nextInt(3)]);
  }

  private void ran() {
    cpu.execute();
    assertNotEquals(State.RunState.STATE_STOPPED_BREAK, state.getRunState(), () -> "nothing threw on the way, at %02x %02x %02x %02x"
        .formatted(ram[CODE], ram[CODE + 1], ram[CODE + 2], ram[CODE + 3]));
  }

  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  @ParameterizedTest(name = "{0} rom coloured {1} seed {2}")
  @CsvSource({"1PSs, false, 1", "1PSs, false, 2", "1PSs, false, 3", "1PSs, false, 4",
      "1PSs, true, 5", "1PSs, true, 6", "T1PSs, false, 7", "T1PSs, false, 8"})
  void everyOpcodeDoesToTheEightWhatEightOrdinaryProcessorsDo(String letters, boolean romColoured, long seed) {
    random.setSeed(seed);
    machine(letters, romColoured);
    core.checkingPlanesEvery(1000);
    int cases = 0;
    for (int[] prefix : PREFIXES)
      for (int opcode = 0; opcode < 0x100; opcode++) {
        if (prefix.length == 0 && (opcode == 0xcb || opcode == 0xed || opcode == 0xdd || opcode == 0xfd)) continue;
        if (opcode == 0xcb && prefix.length == 1 && prefix[0] != 0xcb && prefix[0] != 0xed) continue; // DDCB and FDCB
        for (Pointers kind : Pointers.values()) {
          tables();
          interrupts();
          registers(kind);
          code(prefix, opcode);
          if (cases > 0) operands();
          keepIndexedReadsOffTheOpcode(prefix, opcode);
          ran();
          cases++;
        }
      }
    core.assertSamePlanes();
    assertEquals(cases, core.counts().instructions());
  }

  /**
   * The ordinary followers read their data through the cache of fetched bytes, where the opcode is the machine's; the
   * one processor reads the plane. Every plane holds 0x11 where each instruction reads.
   */
  @ParameterizedTest(name = "{0}")
  @CsvSource({
      "dd 7e, 0x8001, 'plane 0, A: expected 7e, got 11'",
      "fd 7e, 0x8001, 'plane 0, A: expected 7e, got 11'",
      "dd cb 00 06, 0x8001, 'plane 0, F: expected 1, got 0'",
      "dd cb 00 06, 0x8003, 'plane 0, write: expected 0c at 8003, got 22 at 8003'"})
  void anIndexedReadOfTheInstructionsOwnBytesIsTheOneDifference(String code, int read, String said) {
    machine("1PSs", false);
    int[] bytes = Arrays.stream(code.split(" ")).mapToInt(b -> Integer.parseInt(b, 16)).toArray();
    for (int i = 0; i < bytes.length; i++) ram[CODE + i] = (byte) bytes[i];
    int by = read - CODE;
    state.getRegister(RegisterName.PC).write(CODE);
    state.getRegister(RegisterName.IX).write(CODE);
    state.getRegister(RegisterName.IY).write(CODE);
    paintAll(read, 0x11);
    paintAll(CODE + 2, by);

    AssertionError difference = assertThrows(AssertionError.class, this::ran);

    assertTrue(difference.getMessage().endsWith(said), difference.getMessage());
  }

  /** DAA has no word of {@code Lanes}: every A and carry in every plane, under every N and H of the machine's. */
  @Test
  void daaDoesToEveryValueUnderEveryFlagWhatEightOrdinaryProcessorsDo() {
    machine("1PSs", false);
    ram[CODE] = 0x27;
    for (int flags : new int[]{0x00, 0x02, 0x10, 0x12})
      for (int input = 0; input < 0x200; input++) {
        for (int plane = 0; plane < 8; plane++) {
          int its = input + plane * 0x40 & 0x1ff;
          put(plane, 0, (its & 0xff) << 8 | its >> 8);
        }
        state.getRegister(RegisterName.F).write(flags);
        state.getRegister(RegisterName.PC).write(CODE);
        core.followersStartFrom(session);
        ran();
      }
    assertEquals(4 * 0x200, core.counts().instructions());
  }

  /** The stack pointer and MEMPTR are no plane's own, though a session asks each follower for them. */
  @Test
  void whatIsTheMachinesIsReadFromItAndNotTold() {
    machine("1PSs", false);
    state.getRegister(RegisterName.SP).write(0x1234);
    state.getRegister(RegisterName.MEMPTR).write(0x5678);
    ran();
    int sp = state.getRegister(RegisterName.SP).read(), memptr = state.getRegister(RegisterName.MEMPTR).read();

    for (RegisterName name : new RegisterName[]{RegisterName.SP, RegisterName.MEMPTR}) core.tell(3, name, 0xffff);

    assertEquals(sp, core.register(3, RegisterName.SP));
    assertEquals(memptr, core.register(3, RegisterName.MEMPTR));
  }

  @Timeout(value = 5, unit = TimeUnit.MINUTES)
  @ParameterizedTest(name = "{0}")
  @CsvSource({"INT", "NMI"})
  void anInterruptIsPushedInEveryPlaneAsEightOrdinaryProcessorsPushIt(String line) {
    machine("1PSs", false);
    core.checkingPlanesEvery(500);
    for (int i = 0; i < 2000; i++) {
      tables();
      interrupts();
      Pointers kind = Pointers.values()[i % Pointers.values().length];
      registers(kind);
      code(PREFIXES[0], random.nextBoolean() ? 0x76 : 0x00);
      ram[0x38] = ram[0x66] = 0;
      state.setHalted(random.nextBoolean());
      if (line.equals("INT")) {
        state.setIff1(true);
        state.setINTLine(true);
      } else state.setActiveNMI(true);
      ran();
    }
    core.assertSamePlanes();
  }
}
