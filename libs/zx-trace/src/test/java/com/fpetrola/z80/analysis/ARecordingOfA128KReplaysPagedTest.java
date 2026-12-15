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

import com.fpetrola.oozx.rzx.RecordingStart;
import com.fpetrola.z80.ide.rzx.RzxParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** A recording of a 128K starts with its banks, so that its replay pages as the machine did. */
class ARecordingOfA128KReplaysPagedTest {
  static final Path UWOL = Path.of("/home/fernando/detodo/spectrum/rzx-top/24081/uwol.rzx");

  @Test
  void theStartOfA128KRecordingKeepsItsBanks() {
    assumeTrue(Files.isRegularFile(UWOL), "the recording is not here");
    assertNotNull(RecordingStart.of(new RzxParser().parseFile(UWOL.toString())).banks());
  }
}
