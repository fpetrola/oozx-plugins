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

import com.fpetrola.oozx.generated.GeneratedCores;
import com.fpetrola.oozx.speccy.devices.spec256.LaneUnroller.Part;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.generate.SourceIndex;
import com.fpetrola.z80.generate.Specializer;
import com.fpetrola.z80.instructions.types.Instruction;
import com.fpetrola.z80.memory.Memory;
import com.fpetrola.z80.opcodes.decoder.DefaultFetchNextOpcodeInstruction;
import com.fpetrola.z80.opcodes.decoder.table.TableBasedOpCodeDecoder;
import com.fpetrola.z80.opcodes.references.OpcodeConditions;
import com.fpetrola.z80.registers.Register;
import com.fpetrola.z80.registers.RegisterName;
import com.fpetrola.z80.registers.UnrolledRegisterBank;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.IntPredicate;
import java.util.stream.Collectors;

/**
 * Writes the instructions of {@link PlanesCore}: it walks the model's opcode tables as a follower of
 * {@link Spec256Core} builds them, flattens what each instruction of the follower does and has
 * {@link LaneUnroller} write it for the eight. Nothing about any instruction is said here: only what is Spec256's,
 * which is what of the follower the planes keep and what they take from the machine.
 */
final class PlanesGenerator {
  static final Path SOURCE = Path.of("src/main/java/com/fpetrola/oozx/speccy/devices/spec256/GeneratedPlanesCore.java");
  private static final Path MODULE = Path.of("src/main/java");

  /** The bytes of the planes, by the register of the model's bank they are of. A plane has of F only its carry. */
  private static final Map<String, List<Part>> KEPT = new TreeMap<>(Map.ofEntries(one("A"), one("B"), one("C"), one("D"), one("E"), one("H"), one("L"),
      Map.entry("F", List.of(new Part("carry", 0, 1))), pair("IX", "ixh", "ixl"), pair("IY", "iyh", "iyl"),
      pair("_BC", "bx", "cx"), pair("_DE", "dx", "ex"), pair("_HL", "hx", "lx"),
      Map.entry("_AF", List.of(new Part("ax", 8, 0xff), new Part("carryx", 0, 1)))));

  /** How the generated code names the machine's registers: what the planes have none of starts as the machine has it. */
  private static final Map<String, String> MACHINE = Map.of("F", "machineF()", "_AF", "machineFx()", "PC", "pc", "SP", "sp()",
      "I", "i()", "R", "(r() & 0x80 | r() + 2 & 0x7F)", "MEMPTR", "0");

  private static String followed(RegisterName name) {
    return name == RegisterName.F ? "machineF()" : name.name().toLowerCase() + "()";
  }

  private static final String PORT = "io.in";

  /**
   * The follower's port answers 0xFF, and what the machine read is told afterwards. Its flip-flops only reach flags,
   * of which the planes keep the carry.
   */
  private static final Map<String, String> ANSWERS = Map.of(PORT, "0xFF", "state.isIff2", "0",
      // The specializer writes a call to a method of the enclosing instance as a static one of the inner class.
      "Addressing.takesTheMachines", "alignment.takesTheMachines");

  /** What a follower does to its own port and processor is nobody's: the machine does its own. */
  private static final Set<String> UNHEARD = Set.of("io", "state");

  private static Map.Entry<String, List<Part>> one(String name) {
    return Map.entry(name, List.of(new Part(name.toLowerCase(), 0, 0xff)));
  }

  private static Map.Entry<String, List<Part>> pair(String name, String high, String low) {
    return Map.entry(name, List.of(new Part(high, 8, 0xff), new Part(low, 0, 0xff)));
  }

  private final SourceIndex index;
  private final State own, followed;
  private final Alignment alignment = new Alignment();
  private final List<Integer> reads = new ArrayList<>();
  /** The instructions written, by their statements, so that the opcodes that do the same share one. */
  private final Map<String, String> methods = new LinkedHashMap<>();
  private final List<String> tables = new ArrayList<>();
  private final Map<String, LaneUnroller.Node> searched = new HashMap<>();
  private IntPredicate wanted = opcode -> true;

  /** Over the model's sources as they are packaged, any of those given taking their place. */
  PlanesGenerator(Path... changed) {
    try {
      Path jar = Path.of(GeneratedCores.class.getProtectionDomain().getCodeSource().getLocation().toURI());
      FileSystem packaged = Files.isDirectory(jar) ? null : FileSystems.newFileSystem(jar);
      List<Path> roots = new ArrayList<>(List.of((packaged == null ? jar : packaged.getPath("/")).resolve("META-INF/model-sources"), MODULE));
      roots.addAll(List.of(changed));
      index = new SourceIndex(roots.toArray(Path[]::new));
    } catch (IOException | URISyntaxException e) {
      throw new IllegalStateException(e);
    }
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
    own = new State(Spec256Core.DEAF, new UnrolledRegisterBank(), memory);
    followed = new State(Spec256Core.DEAF, new UnrolledRegisterBank(), memory);
  }

  /** The whole file, or with only the opcodes asked for doing anything. */
  String generate(int... only) {
    if (only.length > 0) wanted = opcode -> Arrays.stream(only).anyMatch(o -> o == opcode);
    LevelledInstructions instructions = new LevelledInstructions(own, new Rules(), followed, alignment);
    table("", new TableBasedOpCodeDecoder(own, OpcodeConditions.createOpcodeConditions(own.getFlag(), own.getRegister(RegisterName.B)),
        instructions.getFetchNextOpcodeInstructionFactory(), instructions, instructions.memoryForOpcodes(own)).getOpcodeLookupTable(), 0);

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

  private void table(String prefix, Instruction[] table, int before) {
    Map<String, List<Integer>> calls = new LinkedHashMap<>();
    for (int opcode = 0; opcode < table.length; opcode++) {
      String call;
      if (table[opcode] instanceof DefaultFetchNextOpcodeInstruction next) {
        String inner = prefix + "%02X".formatted(opcode);
        reads.clear();
        next.findNextOpcode();
        int at = reads.get(reads.size() - 1);
        table(inner, next.getTable(), before << 8 | opcode);
        call = "table" + inner + "(pc, peek(pc + " + at + "))";
      } else call = wanted.test(before << 8 | opcode) ? method(table[opcode]) : "{}";
      calls.computeIfAbsent(call, k -> new ArrayList<>()).add(opcode);
    }
    StringBuilder out = new StringBuilder("\n  private void table" + prefix + "(int pc, int opcode) {\n    switch (opcode) {\n");
    calls.forEach((call, opcodes) -> out.append("      case ").append(opcodes.stream().map("0x%02X"::formatted).collect(Collectors.joining(", ")))
        .append(" -> ").append(call).append(call.equals("{}") ? "\n" : ";\n"));
    tables.add(out.append("    }\n  }\n").toString());
  }

  private String method(Instruction instruction) {
    Specializer specializer = new Specializer(index);
    specializer.shared.put(alignment, "alignment");
    Map<String, String> answers = new HashMap<>(ANSWERS);
    for (RegisterName name : RegisterName.values()) {
      Register register = followed.getRegister(name);
      if (register == null) continue;
      specializer.shared.put(register, "m_" + name);
      answers.put("m_" + name + ".read", followed(name));
    }
    specializer.opaque.add("read");
    var statements = specializer.statementsOf(specializer.of(instruction), "execute");
    Map<String, int[]> arrays = new HashMap<>();
    specializer.staticSupport.forEach(type -> {
      for (var field : type.getDeclaredFields())
        if (field.getType() == int[].class) arrays.put(field.getName(), (int[]) Specializer.get(field, null));
    });
    Map<String, String> machine = new HashMap<>(MACHINE);
    specializer.slots.values().forEach(slot -> {
      if (!(slot.initial() instanceof Number initial)) throw new UnsupportedOperationException("no number to start from in " + slot);
      machine.put(slot.name(), initial.toString());
    });
    String body = new LaneUnroller(new LaneUnroller.Processor(KEPT, machine, answers, UNHEARD, arrays, Lanes.class), searched).unroll(statements);
    if (statements.toString().contains(PORT + "(")) body = "    portRead = true;\n" + body;
    return body.isEmpty() ? "{}" : methods.computeIfAbsent(body, k -> "instruction" + methods.size()) + "(pc)";
  }
}
