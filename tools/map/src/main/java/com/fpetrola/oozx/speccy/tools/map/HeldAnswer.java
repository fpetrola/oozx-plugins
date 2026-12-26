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

import com.fpetrola.z80.method.techniques.PlayerAndRoom;

/**
 * The answer the map by leaps is made from, leap after leap: each new one is taken but where it only takes a cell of
 * the player for its copy and the keys do not say so ({@link PlayerAndRoom#after}). It is what makes the map depend on
 * when it was made besides on what was played: what the screen said on an earlier leap is kept. Not safe to share
 * between threads: it is used only inside {@link LiveMap#leapByTheScreen}, which is synchronized.
 */
final class HeldAnswer {
  private PlayerAndRoom held;

  /** What to make the map from, given what was found now and what the keys say, if anything; null while nothing was ever found. */
  PlayerAndRoom choose(PlayerAndRoom found, KeysFollowed.Player byKeys) {
    PlayerAndRoom chosen = found.after(held, byKeys == null ? -1 : byKeys.x(), byKeys == null ? -1 : byKeys.y().orElse(-1));
    return chosen.kept() == null ? null : chosen;
  }

  /** Holds what a map was made from, for the next leap. */
  void made(PlayerAndRoom chosen) {
    held = chosen;
  }
}
