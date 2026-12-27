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
package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.z80.analysis.HeldAtEachFrame.Apart;
import com.fpetrola.z80.method.Timeline;

import java.util.stream.IntStream;

/**
 * A cell the game copies each of its things to, to move it, and back: when it reads the controls the player is in it, and when a
 * frame begins it may be any other. The player's own cell goes just as it does by the reads of the controls, and is left alone.
 */
final class WorkingCopy {
  /** the changes there must be to tell; the first ones that may be others, and in how many a cell may have more. */
  private static final int ENOUGH = 30, OF_THE_START = 10, MORE = 5;
  /** how often it holds something else as a frame begins, and how many times more it changes: one that only goes a little after changes as much. */
  private static final double APART = .05, TIMES = 2;

  private WorkingCopy() {
  }

  /** The cells that hold what this one does each time the controls are read, but for the start of the game. */
  static int[] alike(Timeline game, int cell) {
    int[] its = game.changesOf(cell);
    return its.length < ENOUGH ? new int[0] : IntStream.range(Timeline.FROM, 0x10000).filter(other -> other != cell && endAlike(its, game.changesOf(other))).toArray();
  }

  private static boolean endAlike(int[] its, int[] others) {
    int same = its.length - OF_THE_START;
    if (Math.abs(its.length - others.length) > MORE) return false;
    for (int back = 1; back <= same; back++)
      if (its[its.length - back] != others[others.length - back]) return false;
    return true;
  }

  /** Whether the first of two alike is a working copy of the other. */
  static boolean isOne(Apart apart) {
    return apart.differed() > APART * apart.frames() && apart.changes() >= TIMES * apart.changesOfTheOther();
  }
}
