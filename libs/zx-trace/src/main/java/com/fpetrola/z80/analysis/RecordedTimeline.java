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

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.registers.Register;
import com.fpetrola.z80.registers.RegisterName;

import java.io.File;

/**
 * A recording as a {@link Timeline}: played on the machine, whichever processor it has, twice -once to
 * see which clock {@link Timeline.Clocks} picks, once sampling only by it, which is far cheaper than
 * sampling every place that reads the keyboard-.
 */
public final class RecordedTimeline {
  private RecordedTimeline() {
  }

  public static Timeline of(File recording) {
    int winner = played(recording, false, site -> false).winner();
    return played(recording, winner < 0, site -> site == winner).build();
  }

  private static Timeline.Clocks played(File recording, boolean byFrame, java.util.function.IntPredicate sampled) {
    RzxSession session = RzxSession.open(recording).quiet();
    Speccy speccy = session.getSpeccy();
    Register pc = speccy.cpu.getOoz80().getState().getRegister(RegisterName.PC);
    Timeline.Clocks clocks = new Timeline.Clocks(address -> speccy.memory.peek(address) & 0xff, byFrame, sampled);
    int[] frame = {0};
    session.hearingPortReads((port, value) -> clocks.heard(pc::read, port, value, (int) speccy.machine.current.frameCount()));
    while (session.playFrame())
      clocks.frameEnded(frame[0]++);
    session.release();
    return clocks;
  }

  /**
   * The timeline of a recording, read from where it was kept the last time and made and kept when it
   * was not -or was kept in a format since changed-. Kept under the recording's own digest, so the
   * same file under another name is the same timeline.
   */
  public static Timeline kept(File recording, java.nio.file.Path among) throws java.io.IOException {
    String digest;
    try {
      digest = java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(recording.toPath())));
    } catch (java.security.NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
    java.nio.file.Path file = among.resolve(digest.substring(0, 16) + ".timeline");
    if (java.nio.file.Files.isRegularFile(file))
      try (java.io.InputStream in = new java.io.BufferedInputStream(java.nio.file.Files.newInputStream(file))) {
        return Timeline.read(in);
      } catch (java.io.IOException anotherFormat) {
        java.nio.file.Files.delete(file);
      }
    Timeline timeline = of(recording);
    java.nio.file.Files.createDirectories(among);
    try (java.io.OutputStream out = new java.io.BufferedOutputStream(java.nio.file.Files.newOutputStream(file))) {
      timeline.write(out);
    }
    return timeline;
  }
}
