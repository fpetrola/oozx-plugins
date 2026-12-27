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

import com.fpetrola.z80.base.InstructionVisitor;
import com.fpetrola.z80.cpu.IO;
import com.fpetrola.z80.cpu.OopCore;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.instructions.impl.*;
import com.fpetrola.z80.instructions.types.*;
import com.fpetrola.z80.memory.Memory;
import com.fpetrola.z80.opcodes.decoder.FetchNextOpcodeInstruction;
import com.fpetrola.z80.opcodes.decoder.table.NullOpcodeReference;
import com.fpetrola.z80.opcodes.decoder.table.TableBasedOpCodeDecoder;
import com.fpetrola.z80.opcodes.references.*;
import com.fpetrola.z80.registers.Register;

import java.nio.file.Path;
import java.util.*;
import java.util.function.BiConsumer;

/**
 * Writes the instructions of {@link PlanesCore}: it walks the model's opcode tables, as a follower of
 * {@link Spec256Core} builds them, and puts each instruction over longs. Which pointers go by {@link Alignment} is read
 * off those tables too.
 */
final class PlanesGenerator implements InstructionVisitor<Object> {
  static final Path SOURCE = Path.of("src/main/java/com/fpetrola/oozx/speccy/devices/spec256/GeneratedPlanesCore.java");

  /** An operand of an instruction: what reads it, byte by byte, and what writes it. A byte has no high half. */
  private record Operand(String low, String high, BiConsumer<String, String> put) {
    boolean wide() {
      return high != null;
    }
  }

  /** The instructions written, by their statements, so that the opcodes that do the same share one. */
  private final Map<String, String> methods = new LinkedHashMap<>();
  private final List<String> tables = new ArrayList<>();
  private final List<String> statements = new ArrayList<>();
  private final List<Integer> reads = new ArrayList<>();
  private Operand operand;
  private String result, mask;
  private boolean written;
  private int names, length;

  String generate() {
    Memory memory = new Memory() {
      public int read(int address, int fetching) {
        reads.add(address);
        return 0;
      }

      public int peek(int address) {
        return 0;
      }

      public void write(int address, int value) {
      }

      public void reset() {
      }
    };
    IO io = new IO() {
      public int in(int port) {
        return 0xff;
      }

      public void out(int port, int value) {
      }
    };
    State state = new State(io, new OopCore().bank(null, io), memory);
    LevelledInstructions instructions = new LevelledInstructions(state, new Rules(), state, new Alignment());
    table("", new TableBasedOpCodeDecoder(state, OpcodeConditions.createOpcodeConditions(state.getFlag(), state.getRegister(com.fpetrola.z80.registers.RegisterName.B)),
        instructions.getFetchNextOpcodeInstructionFactory(), instructions, instructions.memoryForOpcodes(state)).getOpcodeLookupTable());

    StringBuilder out = new StringBuilder("""
        package com.fpetrola.oozx.speccy.devices.spec256;

        import com.fpetrola.z80.cpu.State;

        import static com.fpetrola.oozx.speccy.devices.spec256.Lanes.*;

        /** Written by PlanesGenerator from the model's opcode tables. Do not edit: PlanesGeneratorTest writes it again. */
        class GeneratedPlanesCore extends PlanesCore {
          GeneratedPlanesCore(State machine, Planes planes, Alignment alignment) {
            super(machine, planes, alignment);
          }

          void run(int pc) {
            table(pc, peek(pc));
          }
        """);
    tables.forEach(out::append);
    methods.forEach((body, name) -> out.append("\n  private void ").append(name).append("(int pc) {\n").append(body).append("  }\n"));
    return out.append("}\n").toString();
  }

  private void table(String prefix, Instruction[] table) {
    Map<String, List<Integer>> calls = new LinkedHashMap<>();
    for (int opcode = 0; opcode < table.length; opcode++) {
      String call;
      if (table[opcode] instanceof FetchNextOpcodeInstruction next) {
        String inner = prefix + "%02X".formatted(opcode);
        reads.clear();
        ((com.fpetrola.z80.opcodes.decoder.DefaultFetchNextOpcodeInstruction) next).findNextOpcode();
        int at = reads.get(reads.size() - 1);
        table(inner, next.getTable());
        call = "table" + inner + "(pc, peek(pc + " + at + "))";
      } else call = method(table[opcode]);
      calls.computeIfAbsent(call, k -> new ArrayList<>()).add(opcode);
    }
    StringBuilder out = new StringBuilder("\n  private void table" + prefix + "(int pc, int opcode) {\n    switch (opcode) {\n");
    calls.forEach((call, opcodes) -> out.append("      case ").append(String.join(", ", opcodes.stream().map("0x%02X"::formatted).toList()))
        .append(" -> ").append(call).append(call.equals("{}") ? "\n" : ";\n"));
    tables.add(out.append("    }\n  }\n").toString());
  }

  private String method(Instruction instruction) {
    statements.clear();
    names = 0;
    written = false;
    length = instruction.getLength();
    instruction.accept(this);
    if (!written) throw new IllegalStateException("nothing says what " + instruction.getClass().getSimpleName() + " does over planes");
    if (statements.stream().allMatch(s -> s.startsWith("long ") || s.startsWith("int "))) return "{}";
    StringBuilder body = new StringBuilder();
    statements.forEach(statement -> body.append("    ").append(statement).append('\n'));
    return methods.computeIfAbsent(body.toString(), k -> "instruction" + methods.size()) + "(pc)";
  }

  private boolean nothing() {
    return written = true;
  }

  private void emit(String statement) {
    written = true;
    statements.add(statement);
  }

  private String let(String value) {
    String name = "v" + names++;
    emit("long " + name + " = " + value + ";");
    return name;
  }

  private Operand operand(ImmutableOpcodeReference reference) {
    operand = null;
    reference.accept(this);
    return Objects.requireNonNull(operand, () -> "no operand for " + reference.getClass().getSimpleName());
  }

  /** The bytes of an operand held in locals, read before anything else is addressed. */
  private Operand held(ImmutableOpcodeReference reference) {
    Operand from = operand(reference);
    String low = let(from.low);
    return new Operand(low, from.wide() ? let(from.high) : null, from.put);
  }

  private void put(Operand target, String low, String high) {
    target.put.accept(low, high);
    written = true;
  }

  private String address(ImmutableOpcodeReference reference) {
    String name = "at" + names++;
    if (reference instanceof Register register && register.getName().equals("SP")) emit("int " + name + " = sp();");
    else {
      Operand pointer = operand(reference);
      String machines = reference instanceof Alignment.Addressing ? ((Register) reference).getName().toLowerCase() : null;
      emit("int " + name + " = " + (machines == null ? "at(" : "walking(") + pointer.high + ", " + pointer.low
          + (machines == null ? "" : ", " + machines + "()") + ");");
    }
    return name;
  }

  private Operand memory(String address) {
    return new Operand("load(" + address + ", 0)", null, (low, high) -> emit("store(" + address + ", 0, " + low + ", -1L);"));
  }

  private Operand field(String field) {
    return new Operand(field, null, (low, high) -> emit(field + " = " + low + ";"));
  }

  private Operand pair(String high, String low) {
    return new Operand(low, high, (newLow, newHigh) -> {
      emit(high + " = " + newHigh + ";");
      emit(low + " = " + newLow + ";");
    });
  }

  @Override
  public boolean visitRegister(Register register) {
    operand = switch (register.getName()) {
      case "A", "B", "C", "D", "E", "H", "L", "IXH", "IXL", "IYH", "IYL" -> field(register.getName().toLowerCase());
      case "F" -> new Operand("flags()", null, (low, high) -> emit("carry = " + low + " & EVERY_PLANE;"));
      case "I" -> new Operand("interrupt()", null, (low, high) -> nothing());
      case "R" -> new Operand("refreshed()", null, (low, high) -> nothing());
      case "BC" -> pair("b", "c");
      case "DE" -> pair("d", "e");
      case "HL" -> pair("h", "l");
      case "IX" -> pair("ixh", "ixl");
      case "IY" -> pair("iyh", "iyl");
      case "BCx" -> pair("bx", "cx");
      case "DEx" -> pair("dx", "ex");
      case "HLx" -> pair("hx", "lx");
      case "SP" -> new Operand("inEveryPlane(sp())", "inEveryPlane(sp() >> 8)", (low, high) -> nothing());
      case "AF" -> new Operand("flags()", "a", (low, high) -> {
        emit("a = " + high + ";");
        emit("carry = " + low + " & EVERY_PLANE;");
      });
      case "AFx" -> pair("ax", "carryx");
      default -> throw new IllegalStateException("no register " + register.getName() + " over planes");
    };
    return true;
  }

  @Override
  public void visitIndirectMemory8BitReference(IndirectMemory8BitReference reference) {
    operand = memory(address(reference.getTarget()));
  }

  /** The stack is written high byte first, as the model does; any other word low byte first. */
  @Override
  public void visitIndirectMemory16BitReference(IndirectMemory16BitReference reference) {
    String address = address(reference.getTarget());
    boolean stack = reference.getTarget() instanceof Register register && register.getName().equals("SP");
    operand = new Operand("load(" + address + ", 0)", "load(" + address + ", 1)", (low, high) -> {
      for (int offset : stack ? new int[]{1, 0} : new int[]{0, 1})
        emit("store(" + address + ", " + offset + ", " + (offset == 0 ? low : high) + ", -1L);");
    });
  }

  @Override
  public void visitMemoryPlusRegister8BitReference(MemoryPlusRegister8BitReference reference) {
    String base = address(reference.getTarget()), name = "at" + names++;
    emit("int " + name + " = displaced(" + base + ", read(pc + " + reference.getValueDelta() + "));");
    operand = memory(name);
  }

  @Override
  public boolean visitMemory8BitReference(Memory8BitReference reference) {
    operand = new Operand("read(pc + " + reference.getDelta() + ")", null, null);
    return true;
  }

  @Override
  public boolean visitMemory16BitReference(Memory16BitReference reference) {
    operand = new Operand("read(pc + " + reference.getDelta() + ")", "read(pc + " + (reference.getDelta() + 1) + ")", null);
    return true;
  }

  @Override
  public void visitConstantOpcodeReference(ConstantOpcodeReference reference) {
    operand = new Operand("inEveryPlane(" + reference.read() + ")", null, null);
  }

  @Override
  public void visitNullOpcodeReference(NullOpcodeReference reference) {
    operand = new Operand(null, null, (low, high) -> nothing());
  }

  @Override
  public void visitingLd(Ld ld) {
    Operand source = held((ImmutableOpcodeReference) ld.getSource());
    put(operand(ld.getTarget()), source.low, source.high);
  }

  @Override
  public boolean visitLdAR(LdAR ld) {
    put(operand(ld.getTarget()), "refreshed()", null);
    return true;
  }

  private String source(TargetSourceInstruction<?> instruction) {
    return held(instruction.getSource()).low;
  }

  private void arithmetic(TargetSourceInstruction<?> instruction, String operation, String flag, String in, boolean kept) {
    String v = source(instruction);
    Operand target = operand(instruction.getTarget());
    String sum = let(operation + "(" + target.low + ", " + v + ", " + in + ")");
    emit("carry = " + flag + "(" + target.low + ", " + v + ", " + sum + ");");
    if (kept) put(target, sum, null);
  }

  @Override
  public boolean visitingAdd(Add add) {
    arithmetic(add, "add", "carries", "0", true);
    return true;
  }

  @Override
  public void visitingAdc(Adc adc) {
    arithmetic(adc, "add", "carries", "carry", true);
  }

  @Override
  public void visitingSub(Sub sub) {
    arithmetic(sub, "sub", "borrows", "0", true);
  }

  @Override
  public void visitingSbc(Sbc sbc) {
    arithmetic(sbc, "sub", "borrows", "carry", true);
  }

  @Override
  public void visitingCp(Cp cp) {
    arithmetic(cp, "sub", "borrows", "0", false);
  }

  private void logical(TargetSourceInstruction<?> instruction, String operator) {
    String v = source(instruction);
    Operand target = operand(instruction.getTarget());
    put(target, target.low + " " + operator + " " + v, null);
    emit("carry = 0;");
  }

  @Override
  public void visitingAnd(And and) {
    logical(and, "&");
  }

  @Override
  public void visitingOr(Or or) {
    logical(or, "|");
  }

  @Override
  public void visitingXor(Xor xor) {
    logical(xor, "^");
  }

  private void wide(TargetSourceInstruction<?> instruction, String operation, String flag, String in) {
    Operand v = held(instruction.getSource()), target = held(instruction.getTarget());
    String low = let(operation + "(" + target.low + ", " + v.low + ", " + in + ")");
    String middle = let(flag + "(" + target.low + ", " + v.low + ", " + low + ")");
    String high = let(operation + "(" + target.high + ", " + v.high + ", " + middle + ")");
    emit("carry = " + flag + "(" + target.high + ", " + v.high + ", " + high + ");");
    put(target, low, high);
  }

  @Override
  public boolean visitingAdd16(Add16 add) {
    wide(add, "add", "carries", "0");
    return true;
  }

  @Override
  public boolean visitingAdc16(Adc16 adc) {
    wide(adc, "add", "carries", "carry");
    return true;
  }

  @Override
  public boolean visitingSbc16(Sbc16 sbc) {
    wide(sbc, "sub", "borrows", "carry");
    return true;
  }

  private void step(ImmutableOpcodeReference reference, String operation, String flag) {
    Operand target = held(reference);
    String low = let(operation + "(" + target.low + ", 0, EVERY_PLANE)");
    put(target, low, operation + "(" + target.high + ", 0, " + flag + "(" + target.low + ", 0, " + low + "))");
  }

  private void increment(ImmutableOpcodeReference pair) {
    step(pair, "add", "carries");
  }

  private void decrement(ImmutableOpcodeReference pair) {
    step(pair, "sub", "borrows");
  }

  @Override
  public void visitingInc16(Inc16 inc) {
    increment(inc.getTarget());
  }

  @Override
  public void visitingDec16(Dec16 dec) {
    decrement(dec.getTarget());
  }

  /**
   * An instruction over one byte, {@code $} being the byte: what it becomes, and what the carry does where it does
   * anything. The carry is set after, since what it becomes may use the one there was.
   */
  private boolean over(DefaultTargetInstruction instruction, String becomes, String carries) {
    Operand target = operand(instruction.getTarget());
    String v = let(target.low);
    String flag = carries == null ? null : let(carries.replace("$", v));
    result = let(becomes.replace("$", v));
    put(target, result, null);
    if (flag != null) emit("carry = " + flag + ";");
    return true;
  }

  @Override
  public boolean visitingInc(Inc inc) {
    return over(inc, "add($, 0, EVERY_PLANE)", null);
  }

  @Override
  public boolean visitingDec(Dec dec) {
    return over(dec, "sub($, 0, EVERY_PLANE)", null);
  }

  @Override
  public boolean visitingRlc(RLC rlc) {
    return over(rlc, "shiftedLeft($, top($))", "top($)");
  }

  @Override
  public boolean visitingRlca(RLCA rlca) {
    return over(rlca, "shiftedLeft($, top($))", "top($)");
  }

  @Override
  public boolean visitingRrc(RRC rrc) {
    return over(rrc, "shiftedRight($, bottom($))", "bottom($)");
  }

  @Override
  public boolean visitingRrca(RRCA rrca) {
    return over(rrca, "shiftedRight($, bottom($))", "bottom($)");
  }

  @Override
  public boolean visitingRl(RL rl) {
    return over(rl, "shiftedLeft($, carry)", "top($)");
  }

  @Override
  public boolean visitingRla(RLA rla) {
    return over(rla, "shiftedLeft($, carry)", "top($)");
  }

  @Override
  public boolean visitingRr(RR rr) {
    return over(rr, "shiftedRight($, carry)", "bottom($)");
  }

  @Override
  public boolean visitingRra(RRA rra) {
    return over(rra, "shiftedRight($, carry)", "bottom($)");
  }

  @Override
  public boolean visitingSla(SLA sla) {
    return over(sla, "shiftedLeft($, 0)", "top($)");
  }

  @Override
  public boolean visitingSll(SLL sll) {
    return over(sll, "shiftedLeft($, EVERY_PLANE)", "top($)");
  }

  @Override
  public boolean visitingSra(SRA sra) {
    return over(sra, "shiftedRight($, top($))", "bottom($)");
  }

  @Override
  public boolean visitingSrl(SRL srl) {
    return over(srl, "shiftedRight($, 0)", "bottom($)");
  }

  @Override
  public boolean visitingDaa(DAA daa) {
    return over(daa, "daa($, carry, machineF())", "daaCarries($, carry)");
  }

  @Override
  public void visitingNeg(Neg neg) {
    over(neg, "sub(0, $, 0)", "borrows(0, $, sub(0, $, 0))");
  }

  @Override
  public boolean visitingCpl(CPL cpl) {
    return over(cpl, "~$", null);
  }

  @Override
  public boolean visitingSet(SET set) {
    return over(set, "$ | inEveryPlane(" + (1 << set.getN()) + ")", null);
  }

  @Override
  public boolean visitingRes(RES res) {
    return over(res, "$ & inEveryPlane(" + (~(1 << res.getN()) & 0xff) + ")", null);
  }

  @Override
  public void visitingScf(SCF scf) {
    emit("carry = EVERY_PLANE;");
  }

  @Override
  public void visitingCcf(CCF ccf) {
    emit("carry ^= EVERY_PLANE;");
  }

  /** DDCB and FDCB with a register: what is written over memory is copied to it. */
  @Override
  public boolean visitLdOperation(LdOperation ld) {
    ld.getInstruction().accept(this);
    put(operand(ld.getTarget()), result, null);
    return true;
  }

  @Override
  public boolean visitRLD(RLD rld) {
    return digits(rld.getHl(), "rld");
  }

  @Override
  public boolean visitRRD(RRD rrd) {
    return digits(rrd.getHl(), "rrd");
  }

  private boolean digits(Register hl, String which) {
    Operand memory = memory(address(hl));
    String v = let(memory.low);
    put(memory, which + "Byte(a, " + v + ")", null);
    emit("a = " + which + "A(a, " + v + ");");
    return true;
  }

  @Override
  public void visitEx(Ex ex) {
    Operand one = held(ex.getTarget()), other = held(ex.getSource());
    put(operand(ex.getTarget()), other.low, other.high);
    put(operand(ex.getSource()), one.low, one.high);
  }

  @Override
  public void visitExx(Exx exx) {
    for (Register[] pair : new Register[][]{{exx.getBc(), exx.get_bc()}, {exx.getDe(), exx.get_de()}, {exx.getHl(), exx.get_hl()}}) {
      Operand one = held(pair[0]), other = held(pair[1]);
      put(one, other.low, other.high);
      put(other, one.low, one.high);
    }
  }

  @Override
  public void visitPush(Push push) {
    Operand v = held(push.getTarget());
    emit("push(" + v.high + ", " + v.low + ", -1L);");
  }

  @Override
  public void visitingPop(Pop pop) {
    String low = let("load(sp(), 0)"), high = let("load(sp(), 1)");
    put(operand(pop.getTarget()), low, high);
  }

  private void pushReturn(int after, String mask) {
    emit("push(inEveryPlane(pc + " + after + " >> 8), inEveryPlane(pc + " + after + "), " + mask + ");");
  }

  @Override
  public boolean visitingCall(Call call) {
    call.getCondition().accept(this);
    pushReturn(length, mask);
    return true;
  }

  @Override
  public void visitingRst(RST rst) {
    pushReturn(1, "-1L");
  }

  @Override
  public void visitingConditionAlwaysTrue(ConditionAlwaysTrue condition) {
    mask = "-1L";
  }

  /** The carry is each plane's, so some push and some do not; every other flag is the machine's, and so all or none. */
  @Override
  public void visitingConditionFlag(ConditionFlag condition) {
    if (condition.getFlag() == 1) mask = (condition.isNegate() ? "~" : "") + "whole(carry)";
    else mask = "machineFlag(" + condition.getFlag() + ") ? " + (condition.isNegate() ? "0L : -1L" : "-1L : 0L");
  }

  @Override
  public boolean visitingDjnz(DJNZ djnz) {
    Operand b = operand(((BNotZeroCondition) djnz.getCondition()).getB());
    put(b, "sub(" + b.low + ", 0, EVERY_PLANE)", null);
    return true;
  }

  /** The port is the machine's: what it read is told afterwards, and a follower's own port answers 0xFF. */
  @Override
  public void visitIn(In in) {
    put(operand(in.getTarget()), "inEveryPlane(0xff)", null);
  }

  private boolean copy(Ldi ldi, BiConsumer<PlanesGenerator, ImmutableOpcodeReference> next) {
    String v = let(memory(address(ldi.getHl())).low);
    put(memory(address(ldi.getDe())), v, null);
    next.accept(this, ldi.getHl());
    next.accept(this, ldi.getDe());
    decrement(ldi.getBc());
    return true;
  }

  @Override
  public boolean visitLdi(Ldi ldi) {
    return copy(ldi, PlanesGenerator::increment);
  }

  @Override
  public boolean visitLdd(Ldd ldd) {
    return copy(ldd, PlanesGenerator::decrement);
  }

  @Override
  public boolean visitCpi(Cpi cpi) {
    decrement(cpi.getBc());
    increment(cpi.getHl());
    return true;
  }

  @Override
  public boolean visitCpd(Cpd cpd) {
    decrement(cpd.getBc());
    decrement(cpd.getHl());
    return true;
  }

  /** The carry of INI and IND comes from C and the 0xFF a follower reads: it is 0 only where C is 0xFF or 1. */
  private boolean in(Ini ini, BiConsumer<PlanesGenerator, ImmutableOpcodeReference> next, String differsFrom) {
    put(memory(address(ini.getHl())), "inEveryPlane(0xff)", null);
    next.accept(this, ini.getHl());
    over(ini.getBc().getHigh());
    String other = let(operand(ini.getBc().getLow()).low + " ^ inEveryPlane(" + differsFrom + ")");
    emit("carry = borrows(0, " + other + ", sub(0, " + other + ", 0));");
    return true;
  }

  private void over(Register counter) {
    Operand b = operand(counter);
    put(b, "sub(" + b.low + ", 0, EVERY_PLANE)", null);
  }

  @Override
  public boolean visitIni(Ini ini) {
    return in(ini, PlanesGenerator::increment, "0xff");
  }

  @Override
  public boolean visitInd(Ind ind) {
    return in(ind, PlanesGenerator::decrement, "1");
  }

  private boolean out(Outi outi, BiConsumer<PlanesGenerator, ImmutableOpcodeReference> next) {
    String v = let(memory(address(outi.getHl())).low);
    over(outi.getBc().getHigh());
    next.accept(this, outi.getHl());
    String l = operand(outi.getHl().getLow()).low;
    emit("carry = carries(" + v + ", " + l + ", add(" + v + ", " + l + ", 0));");
    return true;
  }

  @Override
  public boolean visitOuti(Outi outi) {
    return out(outi, PlanesGenerator::increment);
  }

  @Override
  public boolean visitOutd(Outd outd) {
    return out(outd, PlanesGenerator::decrement);
  }

  /** A repeating instruction is one turn of what it repeats: going round again is the machine's. */
  @Override
  public boolean visitRepeatingInstruction(RepeatingInstruction repeating) {
    repeating.getInstructionToRepeat().accept(this);
    return true;
  }

  @Override
  public boolean visitingBit(BIT bit) {
    return nothing();
  }

  @Override
  public boolean visitingJP(JP jp) {
    return nothing();
  }

  @Override
  public void visitingJR(JR jr) {
    nothing();
  }

  @Override
  public boolean visitingRet(Ret ret) {
    return nothing();
  }

  @Override
  public void visitOut(Out out) {
    nothing();
  }

  @Override
  public void visitNop(Nop nop) {
    nothing();
  }

  @Override
  public void visitDI(DI di) {
    nothing();
  }

  @Override
  public void visitEI(EI ei) {
    nothing();
  }

  @Override
  public void visitingIm(IM im) {
    nothing();
  }

  @Override
  public void visitingHalt(Halt halt) {
    nothing();
  }
}
