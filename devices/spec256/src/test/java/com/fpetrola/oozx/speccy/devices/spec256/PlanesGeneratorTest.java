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
import com.fpetrola.z80.cpu.IO;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.instructions.impl.Add;
import com.fpetrola.z80.instructions.impl.Ldi;
import com.fpetrola.z80.memory.Memory;
import com.fpetrola.z80.registers.DefaultRegisterBankFactory;
import com.fpetrola.z80.registers.RegisterName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.ToolProvider;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The committed core is what the model's tables give today. Run with {@code -Dplanes.write=true} to write it again. */
@Timeout(value = 5, unit = TimeUnit.MINUTES)
class PlanesGeneratorTest {
  @Test
  void theCommittedCoreIsWhatTheModelGenerates() throws IOException {
    String header = Files.readString(PlanesGenerator.SOURCE.resolveSibling("Lanes.java")).split("package ")[0];
    String generated = header + new PlanesGenerator().generate();
    if (Boolean.getBoolean("planes.write")) Files.writeString(PlanesGenerator.SOURCE, generated);
    assertTrue(Files.readString(PlanesGenerator.SOURCE).equals(generated),
        "GeneratedPlanesCore.java is stale: run PlanesGeneratorTest with -Dplanes.write=true");
  }

  /** One instruction done by a shortcut of {@link Lanes} and one that only moves bytes, each changed in the model. */
  @Test
  void theCoreFollowsAChangedModel(@TempDir Path dir) throws Exception {
    Path model = dir.resolve("model");
    changed(model, Add.class, "value2 + (value1)", "value2 + (value1) + 1");
    changed(model, Ldi.class, "memory.write(de.read(), read)", "memory.write(de.read(), read ^ 0xFF)");
    Path source = Files.writeString(dir.resolve("ChangedCore.java"),
        new PlanesGenerator(model).generate(0x80, 0xEDA0).replace("GeneratedPlanesCore", "ChangedCore"));
    assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, "-d", dir.toString(), "-proc:none",
        "-cp", System.getProperty("java.class.path"), source.toString()));
    byte[] compiled = Files.readAllBytes(dir.resolve("com/fpetrola/oozx/speccy/devices/spec256/ChangedCore.class"));

    byte[] ram = new byte[0x10000];
    State machine = new State(new IO() {
      public int in(int port) {
        return 0xff;
      }

      public void out(int port, int value) {
      }
    }, new DefaultRegisterBankFactory().createBank(), new Memory() {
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
    });
    Planes planes = Planes.of(new byte[Planes.LENGTH]);
    PlanesCore core = (PlanesCore) MethodHandles.lookup().defineClass(compiled)
        .getDeclaredConstructor(State.class, Planes.class, Alignment.class).newInstance(machine, planes, new Alignment());

    machine.getRegister(RegisterName.PC).write(0x8000);
    ram[0x8000] = (byte) 0x80;
    for (int plane = 0; plane < 8; plane++) {
      core.tell(plane, RegisterName.A, 30 * plane);
      core.tell(plane, RegisterName.B, 100);
    }
    core.execute();
    for (int plane = 0; plane < 8; plane++)
      assertEquals(30 * plane + 101 & 0xff, core.register(plane, RegisterName.A), "plane " + plane);

    ram[0x8000] = (byte) 0xed;
    ram[0x8001] = (byte) 0xa0;
    machine.getRegister(RegisterName.HL).write(0x9000);
    machine.getRegister(RegisterName.DE).write(0xa000);
    for (int plane = 0; plane < 8; plane++) {
      core.tell(plane, RegisterName.HL, 0x9000);
      core.tell(plane, RegisterName.DE, 0xa000);
    }
    planes.write(0x9000, 0x0123456789abcdefL, -1L);
    core.execute();
    assertEquals(~0x0123456789abcdefL, planes.read(0xa000, machine.getMemory()));
  }

  private static void changed(Path model, Class<?> which, String text, String by) throws IOException {
    String name = which.getName().replace('.', '/') + ".java";
    try (var source = GeneratedCores.class.getResourceAsStream("/META-INF/model-sources/" + name)) {
      String original = new String(source.readAllBytes(), StandardCharsets.UTF_8);
      assertTrue(original.contains(text), () -> name + " no longer says " + text);
      Path file = model.resolve(name);
      Files.createDirectories(file.getParent());
      Files.writeString(file, original.replace(text, by));
    }
  }
}
