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

package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.z80.method.colour.HeldKeys;

import java.io.File;
import java.util.function.IntConsumer;

/** A recording played on a quiet session of its own: the RAM past the screen at the end of each frame of the stretch, and every key read. */
final class ReplayedRecording implements ByColour.Replays {
  /** The cells that may be the player's: the RAM past the screen. */
  private static final int LOWEST = 0x5B00;

  /** A quiet session on the recording, without the game's own files: no colours, so on the machine's own processor. */
  static RzxSession sessionOn(File recording) {
    return RzxSession.openWithoutItsFiles(recording).quiet();
  }

  @Override
  public ByColour.Played of(File recording, int from, int to) {
    return of(recording, from, to, frames -> { });
  }

  /** Tells the frames played every hundred, and at the end. */
  @Override
  public ByColour.Played of(File recording, int from, int to, IntConsumer played) {
    RzxSession session = sessionOn(recording);
    try {
      Speccy speccy = session.getSpeccy();
      HeldKeys keys = new HeldKeys();
      int[] now = {0};
      session.hearingPortReads((port, value) -> keys.read(now[0], port, value));
      byte[][] memory = new byte[to - from][];
      byte[] last = new byte[0x10000 - LOWEST];
      for (int frame = 0; frame < to && session.playFrame(); frame++) {
        now[0] = frame + 1;
        if (now[0] % 100 == 0) played.accept(now[0]);
        if (frame < from) continue;
        byte[] ram = new byte[last.length];
        for (int cell = 0; cell < ram.length; cell++) ram[cell] = (byte) speccy.memory.peek(LOWEST + cell);
        memory[frame - from] = last = ram;
      }
      played.accept(now[0]);
      for (int frame = 0; frame < memory.length; frame++) if (memory[frame] == null) memory[frame] = last;
      int[] cells = new int[last.length];
      for (int cell = 0; cell < cells.length; cell++) cells[cell] = LOWEST + cell;
      return new ByColour.Played() {
        @Override
        public int valueAt(int cell, int frame) {
          return memory[frame - from][cell - LOWEST] & 0xff;
        }

        @Override
        public HeldKeys keys() {
          return keys;
        }

        @Override
        public int[] cells() {
          return cells;
        }
      };
    } finally {
      session.release();
    }
  }
}
