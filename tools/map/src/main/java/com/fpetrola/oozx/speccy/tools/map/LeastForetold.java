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
import com.fpetrola.z80.method.techniques.HumanPlace;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** The cells to try first when the keys are not followed: those that move the most humanly ({@link HumanMoves#places}). */
final class LeastForetold {
  /** how many different moves, and how many of the cells that move the same. */
  private static final int MOVES = 8, OF_EACH = 2;

  private LeastForetold() {
  }

  /** Copies of one another have one rank. A byte of a record that goes from row to row is in no cell to be tried, and is left to the keys. */
  static int[] cells(Timeline played) {
    if (played == null)
      return new int[0];
    TreeMap<Integer, List<HumanPlace>> moves = HumanMoves.places(played).stream().filter(place -> place.rank() <= MOVES)
        .collect(Collectors.groupingBy(HumanPlace::rank, TreeMap::new, Collectors.toList()));
    return moves.values().stream().flatMap(same -> same.stream().map(HumanPlace::where).filter(HumanPlace.Cell.class::isInstance).limit(OF_EACH))
        .mapToInt(where -> ((HumanPlace.Cell) where).address()).distinct().toArray();
  }
}
