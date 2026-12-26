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
import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.instructions.types.Instruction;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.registers.Register;
import com.fpetrola.z80.registers.RegisterName;
import com.fpetrola.z80.spy.ExecutionListener;

/** The timeline of a recording as the map keeps it while the game is played: a sample each time the game reads the controls. */
final class Played {
  private static final RegisterName[] IN_R = {RegisterName.B, RegisterName.C, RegisterName.D, RegisterName.E, RegisterName.H, RegisterName.L, null, RegisterName.A};

  private Played() {
  }

  /** Up to its end, to {@code most} frames, or to where the replay stops being the recorded one. */
  static Timeline whole(RzxFile recording, int most) {
    Z80Replay replay = new Z80Replay(recording, RecordingStart.of(recording), most);
    int[] memory = replay.state().getMemory().getData(), frame = {0};
    Timeline.Clocks clocks = new Timeline.Clocks(address -> memory[address] & 0xff, true, site -> true);
    Register pc = replay.state().getPc(), a = replay.state().getRegister(RegisterName.A), bc = replay.state().getRegister(RegisterName.BC);
    replay.play(new ExecutionListener() {
      private int at, port;

      @Override
      public void beforeExecution(Instruction instruction) {
        for (; frame[0] < replay.frame(); frame[0]++)
          clocks.frameEnded(frame[0]);
        at = pc.read() & 0xffff;
        port = memory[at] == 0xDB ? a.read() << 8 | memory[at + 1 & 0xffff] : bc.read();
      }

      @Override
      public void afterExecution(Instruction instruction) {
        int second = memory[at + 1 & 0xffff];
        RegisterName into = memory[at] == 0xDB ? RegisterName.A : memory[at] == 0xED && (second & 0xC7) == 0x40 ? IN_R[second >> 3 & 7] : null;
        if (into != null)
          clocks.heard(() -> at, port, replay.state().getRegister(into).read(), frame[0]);
      }
    }, replay::exact);
    Timeline timeline = clocks.build();
    System.out.println("PLAYED " + frame[0] + " frames, " + timeline.ticks() + " ticks, " + timeline.clock());
    return timeline;
  }
}
