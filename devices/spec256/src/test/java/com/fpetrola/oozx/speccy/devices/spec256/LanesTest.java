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

import com.fpetrola.z80.instructions.impl.*;
import com.fpetrola.z80.instructions.types.Instruction;
import com.fpetrola.z80.memory.Memory;
import com.fpetrola.z80.opcodes.references.MemoryPlusRegister8BitReference;
import com.fpetrola.z80.registers.Plain16BitRegister;
import com.fpetrola.z80.registers.Plain8BitRegister;
import com.fpetrola.z80.registers.Register;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.Stream;

import static com.fpetrola.oozx.speccy.devices.spec256.Lanes.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Every operation of {@link Lanes}, written as a generated core would call it, against the instruction of the model
 * that a follower runs today. Each plane walks the same inputs from a different place, so that every plane sees all
 * of them beside neighbours that see others.
 */
class LanesTest {
  /** The registers a model instruction is built on. */
  private static final class Model {
    final Register a = new Plain8BitRegister("a"), b = new Plain8BitRegister("b"), f = new Plain8BitRegister("f");
    final Register wide = new Plain16BitRegister("wide"), other = new Plain16BitRegister("other");
    int displacement, memory, reached;
    final Memory bytes = new Memory() {
      public int read(int address, int fetching) {
        reached = address;
        return address == 0 ? displacement : memory;
      }

      public void write(int address, int value) {
        memory = value & 0xff;
      }

      public int peek(int address) {
        return read(address, 0);
      }

      public void poke(int address, int value) {
        write(address, value);
      }

      public void reset() {
      }
    };
  }

  /** What a plane is given, and what comes out: a value of 8 or 16 bits and the carry. */
  private record In(int a, int b, int carry) {
  }

  private record Out(int value, int carry) {
  }

  private record Outs(long low, long high, long carry) {
  }

  private interface InLanes {
    Outs run(long aLow, long aHigh, long bLow, long bHigh, long carry);
  }

  private record Operation(String name, int inputs, IntFunction<In> input, Function<In, Out> model, InLanes lanes) {
    @Override
    public String toString() {
      return name;
    }
  }

  private static Out after(Model m, Instruction instruction, Register result) {
    instruction.execute();
    return new Out(result.read(), m.f.read() & 1);
  }

  private static Operation bytes(String name, BiFunction<Model, In, Out> model, InLanes lanes) {
    Model m = new Model();
    return new Operation(name, 1 << 17, i -> new In(i & 0xff, i >> 8 & 0xff, i >> 16), in -> {
      m.a.write(in.a);
      m.b.write(in.b);
      m.f.write(in.carry);
      return model.apply(m, in);
    }, lanes);
  }

  private static Operation onA(String name, Function<Model, Instruction> model, InLanes lanes) {
    return bytes(name, (m, in) -> after(m, model.apply(m), m.a), lanes);
  }

  private static final int SOMEWHERE = 0x8000;
  private static final int[] EDGES = {0, 1, 0x0f, 0x10, 0x7f, 0x80, 0xfe, 0xff};
  private static final int PAIRS = EDGES.length * EDGES.length;

  /** Every pair of edge bytes against every other, with and without carry, and then samples from a fixed seed. */
  private static Operation words(String name, BiFunction<Model, In, Out> model, InLanes lanes) {
    int edges = PAIRS * PAIRS * 2, samples = 200_000;
    int[] random = new Random(256).ints(samples, 0, 1 << 30).toArray();
    int[] random2 = new Random(8).ints(samples, 0, 1 << 30).toArray();
    Model m = new Model();
    return new Operation(name, edges + samples, i -> {
      if (i >= edges) return new In(random[i - edges] & 0xffff, random2[i - edges] & 0xffff, random[i - edges] >> 16 & 1);
      return new In(edge(i % PAIRS), edge(i / PAIRS % PAIRS), i / PAIRS / PAIRS);
    }, in -> {
      m.wide.write(in.a);
      m.other.write(in.b);
      m.f.write(in.carry);
      return model.apply(m, in);
    }, lanes);
  }

  private static int edge(int pair) {
    return EDGES[pair / EDGES.length] << 8 | EDGES[pair % EDGES.length];
  }

  /** IX and a displacement: every low byte of IX against every displacement, over the edges of the high one. */
  private static Operation indexed() {
    Model m = new Model();
    MemoryPlusRegister8BitReference reference = new MemoryPlusRegister8BitReference(m.wide, m.bytes, new Plain16BitRegister("pc"), 0);
    return new Operation("IX+d", EDGES.length << 16,
        i -> new In(EDGES[i >> 16] << 8 | i & 0xff, i >> 8 & 0xff, 0), in -> {
      m.wide.write(in.a);
      m.displacement = in.b;
      reference.read();
      return new Out(m.reached, 0);
    }, (xl, xh, d, none, c) -> {
      long low = add(xl, d, 0);
      return new Outs(low, add(xh, whole(top(d)), carries(xl, d, low)), c);
    });
  }

  private static Operation daaWith(int machineF) {
    Model m = new Model();
    return new Operation("DAA with the machine's F " + machineF, 512, i -> new In(i & 0xff, 0, i >> 8), in -> {
      m.a.write(in.a);
      m.f.write(machineF & ~1 | in.carry);
      return after(m, new DAA(m.a, m.f), m.a);
    }, (a, x, y, z, c) -> new Outs(daa(a, c, machineF), 0, daaCarries(a, c)));
  }

  private static InLanes added(boolean withCarry) {
    return (a, x, b, y, c) -> {
      long r = add(a, b, withCarry ? c : 0);
      return new Outs(r, 0, carries(a, b, r));
    };
  }

  private static InLanes subtracted(boolean withCarry) {
    return (a, x, b, y, c) -> {
      long r = sub(a, b, withCarry ? c : 0);
      return new Outs(r, 0, borrows(a, b, r));
    };
  }

  private static InLanes wideAdded(boolean withCarry) {
    return (al, ah, bl, bh, c) -> {
      long low = add(al, bl, withCarry ? c : 0);
      long high = add(ah, bh, carries(al, bl, low));
      return new Outs(low, high, carries(ah, bh, high));
    };
  }

  private static InLanes left(BiFunction<Long, Long, Long> in) {
    return (a, x, b, y, c) -> new Outs(shiftedLeft(a, in.apply(a, c)), 0, top(a));
  }

  private static InLanes right(BiFunction<Long, Long, Long> in) {
    return (a, x, b, y, c) -> new Outs(shiftedRight(a, in.apply(a, c)), 0, bottom(a));
  }

  static Stream<Operation> operations() {
    return Stream.concat(Stream.of(
        onA("ADD", m -> new Add(m.a, m.b, m.f), added(false)),
        onA("ADC", m -> new Adc(m.a, m.b, m.f), added(true)),
        onA("SUB", m -> new Sub(m.a, m.b, m.f), subtracted(false)),
        onA("SBC", m -> new Sbc(m.a, m.b, m.f), subtracted(true)),
        onA("CP", m -> new Cp(m.a, m.b, m.f), (a, x, b, y, c) -> new Outs(a, 0, borrows(a, b, sub(a, b, 0)))),
        onA("NEG", m -> new Neg(m.a, m.f), (a, x, b, y, c) -> {
          long r = sub(0, a, 0);
          return new Outs(r, 0, borrows(0, a, r));
        }),
        onA("INC", m -> new Inc(m.a, m.f), (a, x, b, y, c) -> new Outs(add(a, EVERY_PLANE, 0), 0, c)),
        onA("DEC", m -> new Dec(m.a, m.f), (a, x, b, y, c) -> new Outs(sub(a, EVERY_PLANE, 0), 0, c)),
        onA("RLC", m -> new RLC(m.a, m.f), left((a, c) -> top(a))),
        onA("RL", m -> new RL(m.a, m.f), left((a, c) -> c)),
        onA("SLA", m -> new SLA(m.a, m.f), left((a, c) -> 0L)),
        onA("SLL", m -> new SLL(m.a, m.f), left((a, c) -> EVERY_PLANE)),
        onA("RRC", m -> new RRC(m.a, m.f), right((a, c) -> bottom(a))),
        onA("RR", m -> new RR(m.a, m.f), right((a, c) -> c)),
        onA("SRA", m -> new SRA(m.a, m.f), right((a, c) -> top(a))),
        onA("SRL", m -> new SRL(m.a, m.f), right((a, c) -> 0L)),
        onA("RLCA", m -> new RLCA(m.a, m.f), left((a, c) -> top(a))),
        onA("RLA", m -> new RLA(m.a, m.f), left((a, c) -> c)),
        onA("RRCA", m -> new RRCA(m.a, m.f), right((a, c) -> bottom(a))),
        onA("RRA", m -> new RRA(m.a, m.f), right((a, c) -> c)),
        bytes("RLD", (m, in) -> nibbles(m, in, new RLD(m.a, m.wide, m.f, m.other, m.bytes)), (a, x, b, y, c) ->
            new Outs(rldA(a, b), rldByte(a, b), c)),
        bytes("RRD", (m, in) -> nibbles(m, in, new RRD(m.a, m.wide, m.other, m.f, m.bytes)), (a, x, b, y, c) ->
            new Outs(rrdA(a, b), rrdByte(a, b), c)),
        words("ADD HL", (m, in) -> after(m, new Add16(m.wide, m.other, m.f), m.wide), wideAdded(false)),
        words("ADC HL", (m, in) -> after(m, new Adc16(m.wide, m.other, m.f), m.wide), wideAdded(true)),
        words("SBC HL", (m, in) -> after(m, new Sbc16(m.wide, m.other, m.f), m.wide), (al, ah, bl, bh, c) -> {
          long low = sub(al, bl, c);
          long high = sub(ah, bh, borrows(al, bl, low));
          return new Outs(low, high, borrows(ah, bh, high));
        }),
        words("INC HL", (m, in) -> after(m, new Inc16(m.wide), m.wide), (al, ah, bl, bh, c) -> {
          long low = add(al, EVERY_PLANE, 0);
          return new Outs(low, add(ah, 0, carries(al, EVERY_PLANE, low)), c);
        }),
        words("DEC HL", (m, in) -> after(m, new Dec16(m.wide), m.wide), (al, ah, bl, bh, c) -> {
          long low = sub(al, EVERY_PLANE, 0);
          return new Outs(low, sub(ah, 0, borrows(al, EVERY_PLANE, low)), c);
        }),
        indexed()),
        Stream.iterate(0, f -> f < 256, f -> f + 1).map(LanesTest::daaWith));
  }

  /** RLD and RRD leave two bytes: A in the low half of the value, the byte of memory in the high one. */
  private static Out nibbles(Model m, In in, Instruction instruction) {
    m.wide.write(SOMEWHERE);
    m.memory = in.b;
    instruction.execute();
    return new Out(m.a.read() | m.memory << 8, m.f.read() & 1);
  }

  @ParameterizedTest
  @MethodSource("operations")
  void doesInEveryPlaneWhatTheModelDoes(Operation operation) {
    int size = operation.inputs;
    Out[] expected = new Out[size];
    In[] inputs = new In[size];
    for (int i = 0; i < size; i++) {
      inputs[i] = operation.input.apply(i);
      expected[i] = operation.model.apply(inputs[i]);
    }
    for (int i = 0; i < size; i++) {
      long aLow = 0, aHigh = 0, bLow = 0, bHigh = 0, carry = 0;
      for (int plane = 0; plane < 8; plane++) {
        In in = inputs[from(i, plane, size)];
        aLow |= (in.a & 0xffL) << plane * 8;
        aHigh |= (in.a >> 8 & 0xffL) << plane * 8;
        bLow |= (in.b & 0xffL) << plane * 8;
        bHigh |= (in.b >> 8 & 0xffL) << plane * 8;
        carry |= (long) in.carry << plane * 8;
      }
      Outs out = operation.lanes.run(aLow, aHigh, bLow, bHigh, carry);
      assertEquals(0, out.carry & ~EVERY_PLANE, "a carry is one bit in each plane");
      for (int plane = 0; plane < 8; plane++) {
        int shift = plane * 8;
        Out got = new Out((int) (out.low >>> shift & 0xff | (out.high >>> shift & 0xff) << 8),
            (int) (out.carry >>> shift & 1));
        int at = from(i, plane, size);
        if (!got.equals(expected[at])) {
          assertEquals(expected[at], got, "plane " + plane + " given " + inputs[at]);
        }
      }
    }
  }

  private static int from(int i, int plane, int size) {
    return (i + plane * (size / 8 + 37)) % size;
  }
}
