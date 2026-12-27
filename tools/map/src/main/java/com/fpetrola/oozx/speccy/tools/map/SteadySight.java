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

import java.util.List;

/**
 * What was seen of the player for an effect that goes by the rooms they leave and come into: nothing until it is steady
 * that it is the player ({@link Sighting#isSteady}), as somebody else's places leap about and are no rooms. It tells too when
 * what was seen before is of no use to go on from: the player is another, or just known better or worse.
 */
final class SteadySight {
  private long generation = Sighting.generation();
  private Certainty certainty = Sighting.certainty();
  private boolean startsAfresh, isAnother;

  /** What was seen, the oldest first; empty when nothing was, or it is not steady. */
  List<Sighting.Seen> look() {
    // the game first: what is seen after it can only be of it or of a later one, never the other way round
    long game = Sighting.generation();
    List<Sighting.Seen> seen = Sighting.all();
    Certainty known = Sighting.certainty();
    // followed by other cells since this began: the next look starts afresh
    boolean of = Sighting.isSteady() && Sighting.generation() == game;
    isAnother = seen.isEmpty() || game != generation;
    startsAfresh = isAnother || known != certainty || !of;
    generation = game;
    certainty = known;
    return of ? seen : List.of();
  }

  /** Whether, in the last look, what is seen does not go on from what was seen before: no room was left or come into between the two. */
  boolean startsAfresh() {
    return startsAfresh;
  }

  /** Whether, in the last look, the game or the cells it is followed by are others: not even its rooms are the same. */
  boolean isAnother() {
    return isAnother;
  }
}
