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

import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.HumanMoves;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The cells to try first when the keys are not followed: those of the moves that are the least to be foretold ({@link HumanMoves#byHowUnpredictable}). */
final class LeastForetold {
  /** how many different moves, and how many of the cells that move the same. */
  private static final int MOVES = 8, OF_EACH = 2;

  private LeastForetold() {
  }

  /** Those as hard to foretell that change as many times are copies of one another, and count as one. */
  static int[] cells(Timeline played) {
    Map<Move, List<Integer>> moves = new LinkedHashMap<>();
    HumanMoves.byHowUnpredictable(played).forEach((cell, unpredictable) ->
        moves.computeIfAbsent(new Move(unpredictable, played.changesOf(cell).length), move -> new ArrayList<>()).add(cell));
    return moves.values().stream().limit(MOVES).flatMap(cells -> cells.stream().limit(OF_EACH)).mapToInt(Integer::intValue).toArray();
  }

  private record Move(double unpredictable, int changes) {
  }
}
