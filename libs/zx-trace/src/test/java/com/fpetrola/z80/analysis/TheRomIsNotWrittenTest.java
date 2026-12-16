/*
 *
 *  * Copyright (c) 2023-2026 Fernando Damian Petrola
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *
 *  *      http://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */
package com.fpetrola.z80.analysis;

import com.fpetrola.z80.instructions.types.Instruction;
import com.fpetrola.z80.spy.ExecutionListener;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** A game that writes over the ROM changes nothing, as on the machine: Booty copies 100 bytes to FFFB, and 95 of them go round to 0000. */
class TheRomIsNotWrittenTest {
  static final Path BOOTY = Path.of("/home/fernando/detodo/spectrum/rzx-top/633/booty2goldkeys.rzx");

  @Test
  void aBlockCopiedPastTheTopOfMemoryLeavesTheRomAsItWas() throws Exception {
    assumeTrue(Files.isRegularFile(BOOTY), "the recording is not here");
    String before = System.setProperty("max.frames", "260");
    try {
      Z80Replay replay = new Z80Replay(BOOTY.toString());
      byte[] rom = Arrays.copyOf(replay.memoryImage(), 0x4000);
      replay.play(new ExecutionListener() {
        @Override
        public void beforeExecution(Instruction instruction) {
        }
      });
      assertEquals(-1, Arrays.mismatch(rom, Arrays.copyOf(replay.memoryImage(), 0x4000)));
    } finally {
      if (before == null)
        System.clearProperty("max.frames");
      else
        System.setProperty("max.frames", before);
    }
  }
}
