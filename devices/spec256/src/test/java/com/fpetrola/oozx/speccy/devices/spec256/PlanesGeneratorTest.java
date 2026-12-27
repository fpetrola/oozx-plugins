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

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** The committed core is what the model's tables give today. Run with {@code -Dplanes.write=true} to write it again. */
class PlanesGeneratorTest {
  @Test
  void theCommittedCoreIsWhatTheModelGenerates() throws IOException {
    String header = Files.readString(PlanesGenerator.SOURCE.resolveSibling("Lanes.java")).split("package ")[0];
    String generated = header + new PlanesGenerator().generate();
    if (Boolean.getBoolean("planes.write")) Files.writeString(PlanesGenerator.SOURCE, generated);
    assertTrue(Files.readString(PlanesGenerator.SOURCE).equals(generated),
        "GeneratedPlanesCore.java is stale: run PlanesGeneratorTest with -Dplanes.write=true");
  }
}
