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
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Rules;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Core;
import com.fpetrola.z80.cpu.IO;
import com.fpetrola.z80.cpu.OOZ80;
import com.fpetrola.z80.cpu.OopCore;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.memory.Memory;
import com.fpetrola.z80.registers.DefaultRegisterBankFactory;
import com.fpetrola.z80.registers.RegisterName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Nine processors through the same instructions: the one a game was written for, and eight over
 * the colours of its pixels. No game here - a few bytes of the machine's own code, and colours
 * put where the facts need them.
 */
class NineInStepTest {
  static final int CODE = 0x8000, FROM = 0x9000, TO = 0xa000, TABLE = 0xbe00;

  private final byte[] ram = new byte[0x10000];
  private final Map<Integer, int[]> painted = new LinkedHashMap<>();
  final Alignment alignment = new Alignment();
  final Rules rules = new Rules();
  private int portsRead, portsWritten, lastPortWritten = -1;
  int portSays = 0x5a;
  private Spec256Core running;
  Planes planes;
  State state;
  private Memory memory;

  void code(int at, int... bytes) {
    for (int i = 0; i < bytes.length; i++) ram[at + i] = (byte) bytes[i];
  }

  /** The eight colours of one address, leftmost pixel first, over whatever the byte there says. */
  void colours(int address, int... fromTheLeft) {
    painted.put(address, fromTheLeft);
  }

  /** A game's file: every byte as the machine has it, and colours where a picture was painted. */
  private byte[] file() {
    byte[] file = new byte[Planes.LENGTH];
    for (int address = Planes.RAM; address < 0x10000; address++) {
      for (int pixel = 0; pixel < 8; pixel++) {
        file[(address - Planes.RAM) * 8 + (7 - pixel)] = (byte) ((ram[address] & (0x80 >> pixel)) != 0 ? 0xff : 0);
      }
    }
    painted.forEach((address, colours) -> {
      for (int pixel = 0; pixel < 8; pixel++) {
        file[(address - Planes.RAM) * 8 + (7 - pixel)] = (byte) colours[pixel];
      }
    });
    return file;
  }

  OOZ80 nine() {
    planes = Planes.of(file());
    memory = new Memory() {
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
    Spec256Core core = running = core();
    state = new State(new IO() {
      public int in(int port) {
        portsRead++;
        return portSays;
      }

      public void out(int port, int value) {
        portsWritten++;
        lastPortWritten = value;
      }
    }, new DefaultRegisterBankFactory().createBank(), core.wrapping(memory));
    OOZ80 cpu = core.cpu(state, null);
    cpu.reset();
    state.setHalted(false);
    state.getRegister(RegisterName.PC).write(CODE);
    return cpu;
  }

  void run(OOZ80 cpu, int instructions) {
    for (int i = 0; i < instructions; i++) cpu.execute();
    assertEquals(State.RunState.STATE_RUNNING, state.getRunState(), "nothing threw on the way");
  }

  Spec256Core core() {
    return new Spec256Core(planes, alignment, rules, OopCore::new);
  }

  private int colourOf(int address, int pixel) {
    return planes.colourOf(address, pixel);
  }

  @Test
  void aColourIsCarriedFromOneAddressToAnotherByTheMachinesOwnInstructions() {
    code(CODE, 0x7e, 0x12);                          // LD A,(HL) ; LD (DE),A
    colours(FROM, 200, 1, 0, 0, 0, 0, 0, 255);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    state.getRegister(RegisterName.DE).write(TO);

    run(cpu, 2);

    assertEquals(200, colourOf(TO, 0), "eight processors moved one bit each, and the colour arrived whole");
    assertEquals(255, colourOf(TO, 7));
    assertEquals(ram[FROM], ram[TO], "and the machine itself moved the byte it always moved");
  }

  @Test
  void aBlockCopyCarriesAWholeSpriteWithItsColours() {
    code(CODE, 0xed, 0xb0);                          // LDIR
    for (int i = 0; i < 4; i++) colours(FROM + i, 10 + i, 20 + i, 0, 0, 0, 0, 0, 0);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    state.getRegister(RegisterName.DE).write(TO);
    state.getRegister(RegisterName.BC).write(4);

    run(cpu, 8);

    for (int i = 0; i < 4; i++) {
      assertEquals(10 + i, colourOf(TO + i, 0), "the leftmost pixel of byte " + i);
      assertEquals(20 + i, colourOf(TO + i, 1));
    }
    assertEquals(0, state.getRegister(RegisterName.BC).read(), "the machine counted the bytes, once");
  }

  @Test
  void aMaskLetsThroughTheColoursItLeaves() {
    code(CODE, 0x7e, 0x2c, 0xa6, 0x12);              // LD A,(HL) ; INC L ; AND (HL) ; LD (DE),A
    colours(FROM, 200, 201, 202, 203, 204, 205, 206, 207);
    code(FROM + 1, 0b10100000);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    state.getRegister(RegisterName.DE).write(TO);

    run(cpu, 4);

    assertEquals(200, colourOf(TO, 0), "where the mask leaves a bit, the colour goes through");
    assertEquals(202, colourOf(TO, 2));
    assertEquals(0, colourOf(TO, 1), "and where it does not, nothing does");
    assertEquals(0, colourOf(TO, 7));
  }

  /**
   * A number written into an instruction is a colour a game can paint, and a follower reads it
   * from its own plane so that it writes that colour.
   */
  @Test
  void aNumberWrittenIntoAnInstructionIsThisPlanesOwn() {
    code(CODE, 0x3e, 0x00, 0x12);                    // LD A,n ; LD (DE),A
    colours(CODE + 1, 90, 90, 90, 90, 90, 90, 90, 90);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.DE).write(TO);
    run(cpu, 2);

    assertEquals(90, colourOf(TO, 0), "the game painted the number, so that is what arrives");
  }

  @Test
  void onlyTheMachineTalksToAPort() {
    code(CODE, 0xdb, 0xfe, 0xd3, 0xfe);              // IN A,(0xfe) ; OUT (0xfe),A
    OOZ80 cpu = nine();

    run(cpu, 2);

    assertEquals(1, portsRead, "eight followers read nothing: what a port says is never a colour");
    assertEquals(1, portsWritten, "and none of them writes one, where the port could be the border");
    assertEquals(0x5a, lastPortWritten);
  }

  @Test
  void whatTheMachineReadsFromAPortIsWhatEveryFollowerReads() {
    code(CODE, 0xdb, 0xfe, 0x12);                    // IN A,(0xfe) ; LD (DE),A
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.DE).write(TO);

    run(cpu, 2);

    eachPlaneHas(TO, 0x5a, "each follower got the byte the machine read");
    assertEquals(1, portsRead, "and only the machine talked to the port");
  }

  @Test
  void whatTheMachineReadsThroughCIsWhatEveryFollowerReads() {
    code(CODE, 0x0e, 0xfe, 0xed, 0x58, 0x7b, 0x21, TO & 0xff, TO >> 8, 0x77); // LD C,0xfe ; IN E,(C) ; LD A,E ; LD HL,TO ; LD (HL),A
    OOZ80 cpu = nine();

    run(cpu, 5);

    eachPlaneHas(TO, 0x5a, "each follower got the byte the machine read, in the register it named");
    assertEquals(1, portsRead);
  }

  @Test
  void afterReadingThroughCTheFollowersBranchAsTheMachineDid() {
    code(CODE, 0x0e, 0xfe, 0xed, 0x58, 0x28, 0x02, 0x00, 0x00, 0xcc, 0x00, 0x90); // LD C,0xfe ; IN E,(C) ; JR Z,+2 ; NOP ; NOP ; CALL Z,0x9000
    colours(0xbffe, 255, 255, 255, 255, 255, 255, 255, 255);
    colours(0xbfff, 255, 255, 255, 255, 255, 255, 255, 255);
    portSays = 0x00;
    alignment.says("PSs");                           // a game that does not hand its flags over
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.SP).write(0xc000);

    run(cpu, 4);

    assertEquals(0x9000, state.getRegister(RegisterName.PC).read(), "the port said nothing, so the machine took both branches");
    for (int p = 0; p < 8; p++)
      assertEquals(CODE + 11, wordInEachPlane(p, 0xbffe), "and each follower called too, with the machine's flags, in plane " + p);
  }

  @Test
  void anInterruptIsTakenByAllNine() {
    code(CODE, 0x00);
    colours(0xbffe, 1, 1, 1, 1, 1, 1, 1, 1);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.SP).write(0xc000);
    state.setIntMode(State.InterruptionMode.IM1);
    state.setIff1(true);
    run(cpu, 1);

    cpu.interruption();

    assertEquals(0x38, state.getRegister(RegisterName.PC).read(), "the machine went to answer it");
    assertEquals(0, colourOf(0xbffe, 0), "and so did the eight, over the colours their stacks were written on");
    Memory plane = planes.plane(0, memory);
    assertEquals(CODE + 1, (plane.peek(0xbffe) & 0xff) | (plane.peek(0xbfff) << 8),
        "each of them pushed the machine's own return address, in its own plane");
  }

  /**
   * INC (HL) where the machine is interrupted, PUSH AF where it goes to answer, and the line put
   * up after a first NOP, once the eight follow. Their own lines stay down: the nine answer
   * from the machine's.
   */
  OOZ80 interruptedOverAnInstructionThatWrites(int... atTheStart) {
    code(CODE, 0x00);                                // NOP
    code(CODE + 1, atTheStart);
    code(CODE + 1 + atTheStart.length, 0x34, 0x34);  // INC (HL) ; INC (HL)
    code(0x38, 0xf5);                                // PUSH AF
    colours(FROM, 255, 255, 255, 255, 255, 255, 255, 255);  // every plane holds FF where the machine holds 0
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    state.getRegister(RegisterName.SP).write(0xc000);
    state.getRegister(RegisterName.AF).write(0x1234);
    state.setIntMode(State.InterruptionMode.IM1);
    run(cpu, 1);
    state.setINTLine(true);
    return cpu;
  }

  void eachPlaneHas(int address, int value, String why) {
    for (int p = 0; p < 8; p++) assertEquals(value, planes.plane(p, memory).peek(address) & 0xff, why + " (plane " + p + ")");
  }

  private int wordInEachPlane(int p, int address) {
    Memory plane = planes.plane(p, memory);
    return (plane.peek(address) & 0xff) | (plane.peek(address + 1) & 0xff) << 8;
  }

  @Test
  void aLineHeldUpIsAnsweredByAllNineBeforeAnyOfThemRunsAnotherInstruction() {
    OOZ80 cpu = interruptedOverAnInstructionThatWrites();
    state.setIff1(true);
    run(cpu, 1);

    assertEquals(0x39, state.getRegister(RegisterName.PC).read(), "the machine answered and ran PUSH AF");
    assertEquals(0, ram[FROM], "the machine never ran the instruction it was interrupted at");
    eachPlaneHas(FROM, 0xff, "nor did any follower");
    for (int p = 0; p < 8; p++) {
      assertEquals(CODE + 1, wordInEachPlane(p, 0xbffe), "the return address, in plane " + p);
      assertEquals(0x1234, wordInEachPlane(p, 0xbffc), "and AF, pushed by the handler in plane " + p);
    }
  }

  @Test
  void theInstructionAfterAnEIIsRunByAllNineBeforeTheyAnswer() {
    OOZ80 cpu = interruptedOverAnInstructionThatWrites(0xfb);  // EI

    run(cpu, 2);
    assertEquals(1, ram[FROM], "the one instruction an EI protects ran");
    eachPlaneHas(FROM, 0, "in every plane, over its own FF");

    run(cpu, 1);
    assertEquals(0x39, state.getRegister(RegisterName.PC).read(), "and then the nine answered together");
    assertEquals(1, ram[FROM]);
    eachPlaneHas(FROM, 0, "without a stray instruction in any plane");
    for (int p = 0; p < 8; p++) assertEquals(CODE + 3, wordInEachPlane(p, 0xbffe), "the return address, in plane " + p);
  }

  @Test
  void aNonMaskableInterruptIsAnsweredByAllNine() {
    OOZ80 cpu = interruptedOverAnInstructionThatWrites();
    state.setINTLine(false);
    state.setActiveNMI(true);

    run(cpu, 1);

    assertEquals(0x66, state.getRegister(RegisterName.PC).read(), "the machine went to 0066");
    eachPlaneHas(FROM, 0xff, "and no follower ran the instruction it left");
    for (int p = 0; p < 8; p++) assertEquals(CODE + 1, wordInEachPlane(p, 0xbffe), "the return address, in plane " + p);
  }

  @Test
  void anNMILatchedAsTheFollowersStartIsAnsweredOnceByAllNine() {
    code(CODE, 0x00);                                // NOP
    code(0x66, 0xf5);                                // PUSH AF
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.SP).write(0xc000);
    state.getRegister(RegisterName.AF).write(0x1234);
    state.setActiveNMI(true);

    run(cpu, 2);

    assertEquals(0x67, state.getRegister(RegisterName.PC).read(), "the machine went to 0066 and ran PUSH AF");
    for (int p = 0; p < 8; p++) {
      assertEquals(CODE, wordInEachPlane(p, 0xbffe), "the return address, in plane " + p);
      assertEquals(0x1234, wordInEachPlane(p, 0xbffc), "and AF from the handler, not a second 0066, in plane " + p);
    }
  }

  @Test
  void aLineUpUnderDIAsTheFollowersStartIsNotAnsweredAfterItWentDown() {
    code(CODE, 0x00, 0xfb, 0x00, 0x00);              // NOP ; EI ; NOP ; NOP
    code(0x38, 0xf5);                                // PUSH AF
    colours(0xbffe, 255, 255, 255, 255, 255, 255, 255, 255);
    colours(0xbfff, 255, 255, 255, 255, 255, 255, 255, 255);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.SP).write(0xc000);
    state.setIntMode(State.InterruptionMode.IM1);
    state.setIff1(false);
    state.setINTLine(true);
    run(cpu, 1);
    state.setINTLine(false);

    run(cpu, 3);

    assertEquals(CODE + 4, state.getRegister(RegisterName.PC).read(), "the machine was never interrupted");
    eachPlaneHas(0xbffe, 0xff, "nor was any follower");
    eachPlaneHas(0xbfff, 0xff, "nor was any follower");
  }

  @Test
  void aHaltedMachineIsWokenWithAllNine() {
    code(CODE, 0x76);                                // HALT
    code(0x38, 0xf5);                                // PUSH AF
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.SP).write(0xc000);
    state.getRegister(RegisterName.AF).write(0x1234);
    state.setIntMode(State.InterruptionMode.IM1);
    state.setIff1(true);
    cpu.execute();
    cpu.execute();
    assertTrue(state.isHalted(), "the machine is halted, and stays so");

    state.setINTLine(true);
    run(cpu, 1);

    assertFalse(state.isHalted(), "the interrupt woke it");
    assertEquals(0x39, state.getRegister(RegisterName.PC).read(), "and it ran PUSH AF");
    for (int p = 0; p < 8; p++) {
      assertEquals(CODE + 1, wordInEachPlane(p, 0xbffe), "the return address past HALT, in plane " + p);
      assertEquals(0x1234, wordInEachPlane(p, 0xbffc), "and AF, pushed by the handler in plane " + p);
    }
  }

  /**
   * Two pixels of one byte, so that the planes hold bytes that differ as numbers and not only as
   * bits: with the rule off the two drawings merge, with it on the higher byte wins outright.
   */
  @Test
  void whereAGameSaysSoTheLogicalInstructionsTakeTheHigherByteInsteadOfBothOfThem() {
    code(CODE, 0x7e, 0x2c, 0xb6, 0x12);              // LD A,(HL) ; INC L ; OR (HL) ; LD (DE),A
    colours(FROM, 1, 0, 0, 0, 0, 0, 0, 0);
    colours(FROM + 1, 0, 1, 0, 0, 0, 0, 0, 0);
    rules.levelledOr = true;
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    state.getRegister(RegisterName.DE).write(TO);

    run(cpu, 4);

    assertEquals(1, colourOf(TO, 0), "the higher byte is the one with the leftmost pixel, and it is what arrives");
    assertEquals(0, colourOf(TO, 1), "the other drawing is covered rather than merged into it");
  }

  @Test
  void otherwiseTheyAreTheOnesTheMachineHasAndBothDrawingsShow() {
    code(CODE, 0x7e, 0x2c, 0xb6, 0x12);              // LD A,(HL) ; INC L ; OR (HL) ; LD (DE),A
    colours(FROM, 1, 0, 0, 0, 0, 0, 0, 0);
    colours(FROM + 1, 0, 1, 0, 0, 0, 0, 0, 0);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    state.getRegister(RegisterName.DE).write(TO);

    run(cpu, 4);

    assertEquals(1, colourOf(TO, 0), "bit for bit, which is what a machine does");
    assertEquals(1, colourOf(TO, 1));
  }

  @Test
  void aFollowerRunsTheMachinesCodeEvenWhereItsOwnPlaneIsAPicture() {
    code(CODE, 0x7e);                                // LD A,(HL)
    colours(CODE, 0, 0, 0, 0, 0, 0, 0, 0);           // the plane holds no instruction at all there
    colours(FROM, 77, 0, 0, 0, 0, 0, 0, 0);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    state.getRegister(RegisterName.DE).write(TO);

    run(cpu, 1);
    code(CODE + 1, 0x12);                            // LD (DE),A
    run(cpu, 1);

    assertEquals(77, colourOf(TO, 0), "they decoded what the machine decoded, not what their planes said");
  }

  /** The rule is one rule: where a follower goes it goes to write as well as to read. */
  @Test
  void aWriteLandsWhereTheMachineWroteAndNotWhereAColourSentIt() {
    run(aPointerCarryingAColour(), 6);
    assertEquals(0xff, ram[TO + 0x40] & 0xff, "the machine wrote where its own pointer said");
    assertEquals(7, colourOf(TO + 0x40, 0), "and every follower's write landed there, whatever its pointer said");
    assertEquals(0, colourOf(TO, 0), "nothing was left where the machine never wrote");

    fromScratch();
    leftToThemselves();
    OOZ80 cpu = aPointerCarryingAColour();
    run(cpu, 6);
    assertEquals(0, colourOf(TO + 0x40, 0), "left to themselves, the followers whose pointer carried nothing");
    assertEquals(7, colourOf(TO, 0), "wrote the colour where the machine never went");
  }

  /** LD A,(HL) ; LD E,A ; LD D,TO>>8 ; INC HL ; LD A,(HL) ; LD (DE),A, with a colour in the pointer. */
  private OOZ80 aPointerCarryingAColour() {
    code(CODE, 0x7e, 0x5f, 0x16, TO >> 8, 0x23, 0x7e, 0x12);
    code(FROM, 0x40, 0xff);
    colours(FROM, 0, 200, 0, 0, 0, 0, 0, 0);          // only the planes of colour 200 carry the 0x40
    colours(FROM + 1, 7, 7, 7, 7, 7, 7, 7, 7);        // what is written: colour 7, in planes that carry no 0x40
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    return cpu;
  }

  /** With nobody correcting where a follower goes: the rule about addresses turned off. */
  private void leftToThemselves() {
    rules.readingWhereTheMachineReads = false;
  }

  /** A second machine in the same fact starts on memory nobody has run on yet. */
  private void fromScratch() {
    java.util.Arrays.fill(ram, (byte) 0);
    painted.clear();
  }

  @Test
  void aPointerCarryingAColourReadsWhereTheMachineReadsUnlessTheTableMovesBits() {
    mirroring(TABLE);
    run(aColourUsedAsAnIndex(), 5);
    assertEquals(0x80, ram[TO] & 0xff, "the machine reversed the bits of the byte it read");
    assertEquals(5, colourOf(TO, 0), "and every follower reversed its own, so the colour came back whole");

    fromScratch();
    mirroring(TABLE);
    code(TABLE + 3, 0x00);                            // 0xc0 is what reversing 3 gives: now the page mixes bits
    run(aColourUsedAsAnIndex(), 5);
    assertEquals(255, colourOf(TO, 0), "and in a table that mixes them they all read the machine's entry");
  }

  /** LD A,(HL) ; LD H,&be ; LD L,A ; LD A,(HL) ; LD (DE),A: a colour looking something up. */
  private OOZ80 aColourUsedAsAnIndex() {
    code(CODE, 0x7e, 0x26, TABLE >> 8, 0x6f, 0x7e, 0x12);
    code(FROM, 0x01);
    colours(FROM, 0, 0, 0, 0, 0, 0, 0, 5);            // the index: only the planes of colour 5 carry the 1
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    state.getRegister(RegisterName.DE).write(TO);
    return cpu;
  }

  @Test
  void aColourThatWalksIntoAnyPointerReadsWhereTheMachineReads() {
    run(aColourWalkedIntoDE(), 7);
    assertEquals(0xff, ram[TO] & 0xff, "the machine read the byte its own DE pointed at");
    assertEquals(7, colourOf(TO, 0), "and so did every follower, though the colour had walked into their E");

    fromScratch();
    OOZ80 cpu = aColourWalkedIntoDE();
    leftToThemselves();
    run(cpu, 7);
    assertEquals(5, colourOf(TO, 0), "left to themselves, what came out is the colour of the pointer and not of the byte");
  }

  /** LD A,(HL) ; LD E,A ; LD D,FROM>>8 ; LD H,TO>>8 ; LD L,TO ; LD A,(DE) ; LD (HL),A: the colour walks into DE. */
  private OOZ80 aColourWalkedIntoDE() {
    code(CODE, 0x7e, 0x5f, 0x16, FROM >> 8, 0x26, TO >> 8, 0x2e, TO & 0xff, 0x1a, 0x77);
    code(FROM, 0x01, 0xff);
    colours(FROM, 0, 0, 0, 0, 0, 0, 0, 5);            // the index: only the planes of colour 5 carry the 1
    colours(FROM + 1, 7, 7, 7, 7, 7, 7, 7, 7);        // and one past it is the colour to be moved
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    return cpu;
  }

  /** A page that reverses the eight bits of whatever looks it up, which is what a game mirrors with. */
  private void mirroring(int page) {
    for (int index = 0; index < 0x100; index++) {
      int reversed = 0;
      for (int bit = 0; bit < 8; bit++) if ((index & (1 << bit)) != 0) reversed |= 1 << (7 - bit);
      code(page + index, reversed);
    }
  }

  /**
   * The machine pages another bank in, and the next instruction the eight run reads their planes
   * of that bank: nobody tells them, they ask before each.
   */
  @Test
  void aBankPagedInByTheMachineIsWhatTheFollowersReadNext() {
    code(CODE, 0x3a, 0x00, 0xc0, 0x32, 0x00, 0x90);   // LD A,(C000) ; LD (9000),A
    colours(0xc000, 7, 7, 7, 7, 7, 7, 7, 7);          // bank 0's colours
    OOZ80 cpu = nine();
    int[] paged = {0};
    planes.pagedBy(() -> paged[0]);
    byte[] six = new byte[Planes.BANK_LENGTH];
    java.util.Arrays.fill(six, (byte) 66);
    planes.takeTheBank(6, six);

    paged[0] = 6;                                    // as an OUT to 7FFD would have left it
    run(cpu, 2);

    assertEquals(66, colourOf(0x9000, 0), "they read bank 6, not the bank 0 they had before");
  }

  /** LD A,(HL) ; ADD A,A ; EX AF,AF' ; LD A,(HL) ; ADD A,A | RRA ; LD (DE),A ; INC E | EX AF,AF' ; RRA ; LD (DE),A */
  @Test
  void coloursAndCarriesGoWithTheRulesFromOneKindOfFollowersToTheOtherAndBack() {
    code(CODE, 0x7e, 0x87, 0x08, 0x7e, 0x87, 0x1f, 0x12, 0x1c, 0x08, 0x1f, 0x12);
    colours(FROM, 200, 1, 0, 130, 0, 0, 7, 255);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    state.getRegister(RegisterName.DE).write(TO);
    run(cpu, 5);

    alignment.says("1PSsd");                           // D' is taken too, which only eight of their own do
    run(cpu, 3);
    theColoursAreAt(TO, 200, 1, 0, 130, 0, 0, 7, 255);

    alignment.says("1PSs");
    run(cpu, 3);
    theColoursAreAt(TO + 1, 200, 1, 0, 130, 0, 0, 7, 255);
  }

  /** LD A,(HL) ; ADD A,A | RRA ; LD (DE),A, kept after the first two and opened on a processor built again. */
  @ParameterizedTest(name = "kept with {0}, opened with {1}")
  @CsvSource({"1PSs, 1PSsd", "1PSsd, 1PSs"})
  void aSessionKeptByOneKindOfFollowersOpensInTheOther(String keeping, String opening) {
    code(CODE, 0x7e, 0x87, 0x1f, 0x12);
    colours(FROM, 200, 1, 0, 130, 0, 0, 7, 255);
    alignment.says(keeping);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    run(cpu, 2);
    byte[] kept = running.followers();
    int carried = state.getRegister(RegisterName.AF).read();

    alignment.says(opening);
    OOZ80 again = nine();
    state.getRegister(RegisterName.PC).write(CODE + 2);
    state.getRegister(RegisterName.DE).write(TO);
    state.getRegister(RegisterName.AF).write(carried);
    running.followersStartFrom(kept);
    run(again, 2);

    theColoursAreAt(TO, 200, 1, 0, 130, 0, 0, 7, 255);
  }

  @ParameterizedTest
  @CsvSource({"1PSs", "1PSsd"})
  void followersStartFromTheRegistersASessionKept(String letters) {
    code(CODE, 0x12, 0x13, 0x12);                    // LD (DE),A ; INC DE ; LD (DE),A
    alignment.says(letters);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.DE).write(TO);

    running.followersStartFrom(session(90, TO));
    run(cpu, 1);
    eachPlaneHas(TO, 90, "each follower had what the session kept");

    running.followersStartFrom(session(33, TO + 1));
    run(cpu, 2);
    eachPlaneHas(TO + 1, 33, "and again, with the game running");
  }

  /**
   * LD (nn),IX ; LD (nn),IY ; EXX ; LD (nn),BC ; LD (nn),DE ; LD (nn),HL ; EX AF,AF' ; LD (nn),A ; RLA ; LD (nn),A:
   * what the machine had in IX, IY and the alternate registers, stored by every plane.
   */
  @Test
  void theFollowersStartWithTheIndexAndAlternateRegistersOfTheMachine() {
    code(CODE, 0xdd, 0x22, 0x00, 0xa0, 0xfd, 0x22, 0x02, 0xa0, 0xd9, 0xed, 0x43, 0x04, 0xa0, 0xed, 0x53, 0x06, 0xa0,
        0x22, 0x08, 0xa0, 0x08, 0x32, 0x0a, 0xa0, 0x17, 0x32, 0x0b, 0xa0);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.IX).write(0x1122);
    state.getRegister(RegisterName.IY).write(0x3344);
    state.getRegister(RegisterName.BCx).write(0x5566);
    state.getRegister(RegisterName.DEx).write(0x7788);
    state.getRegister(RegisterName.HLx).write(0x99aa);
    state.getRegister(RegisterName.AFx).write(0xbb01);

    run(cpu, 10);

    int[] stored = {0x22, 0x11, 0x44, 0x33, 0x66, 0x55, 0x88, 0x77, 0xaa, 0x99, 0xbb, 0x77};
    for (int at = 0; at < stored.length; at++) eachPlaneHas(TO + at, stored[at], "byte " + at);
  }

  /** LD (DE),A, with a session given and the rules changed before the followers have started. */
  @ParameterizedTest(name = "built for {0}, run by {1}")
  @CsvSource({"1PSs, 1PSsd", "1PSsd, 1PSs"})
  void aSessionGivenBeforeTheRulesChangedIsStillWhatTheFollowersStartFrom(String built, String run) {
    code(CODE, 0x12);
    alignment.says(built);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.DE).write(TO);
    running.followersStartFrom(session(90, TO));

    alignment.says(run);
    run(cpu, 1);

    eachPlaneHas(TO, 90, "each follower had what the session kept");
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

  /** LD A,(HL) ; LD (DE),A, with the colour in A lost to a reset or to being told to start again. */
  @Test
  void afterAResetAndWhenToldToStartAgainTheFollowersAreCopiesOfTheMachine() {
    code(CODE, 0x7e, 0x12);
    colours(FROM, 200, 200, 200, 200, 200, 200, 200, 200);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    run(cpu, 1);

    cpu.reset();
    state.getRegister(RegisterName.PC).write(CODE + 1);
    state.getRegister(RegisterName.A).write(5);
    state.getRegister(RegisterName.DE).write(TO);
    run(cpu, 1);
    eachPlaneHas(TO, 5, "after a reset each follower has what the machine has");

    state.getRegister(RegisterName.PC).write(CODE);
    run(cpu, 1);
    state.getRegister(RegisterName.A).write(9);
    running.followersStartFrom(null);
    run(cpu, 1);
    eachPlaneHas(TO, 9, "and when told to start again");
  }

  /** LD A,(HL) ; ADD A,A ; IN r,(C) ; RRA ; LD (DE),A: each plane's carry comes back out as it was. */
  @ParameterizedTest(name = "ed {0}")
  @CsvSource({"40", "70"})
  void whatIsReadThroughCSetsTheFlagsOfAllButTheCarry(String in) {
    code(CODE, 0x7e, 0x87, 0xed, Integer.parseInt(in, 16), 0x1f, 0x12);
    colours(FROM, 200, 1, 0, 130, 0, 0, 7, 255);
    OOZ80 cpu = nine();
    state.getRegister(RegisterName.HL).write(FROM);
    state.getRegister(RegisterName.DE).write(TO);
    state.getRegister(RegisterName.BC).write(0x00fe);

    run(cpu, 5);

    theColoursAreAt(TO, 200, 1, 0, 130, 0, 0, 7, 255);
  }

  /**
   * LD A,(DE) ; LD L,A ; LD A,(HL) | LD A,(HL) ; LD (TO),A: a table that moves bits is at the top, where each follower
   * looks up its own, until another bank is paged there, which is no table and is read where the machine reads it.
   */
  @Test
  void whetherTheTopIsATableIsSaidByTheBankPagedThereNow() {
    code(CODE, 0x1a, 0x6f, 0x7e, 0x7e, 0x32, TO & 0xff, TO >> 8);
    mirroring(0xc000);
    code(FROM, 1);
    colours(FROM, 0, 0, 0, 0, 0, 0, 0, 5);           // L is 1 in the planes of colour 5 and 0 in the others
    OOZ80 cpu = nine();
    byte[] six = new byte[Planes.BANK_LENGTH];
    Arrays.fill(six, 0, 8, (byte) 10);
    Arrays.fill(six, 8, 16, (byte) 20);
    planes.takeTheBank(6, six);
    int[] paged = {0};
    planes.pagedBy(() -> paged[0]);
    state.getRegister(RegisterName.HL).write(0xc000);
    state.getRegister(RegisterName.DE).write(FROM);
    run(cpu, 3);

    Arrays.fill(ram, 0xc000, 0xc100, (byte) 0x33);
    paged[0] = 6;
    run(cpu, 2);

    theColoursAreAt(TO, 20, 20, 20, 20, 20, 20, 20, 20);
  }

  private void theColoursAreAt(int address, int... fromTheLeft) {
    for (int pixel = 0; pixel < 8; pixel++) assertEquals(fromTheLeft[pixel], colourOf(address, pixel), "pixel " + pixel);
  }
}
