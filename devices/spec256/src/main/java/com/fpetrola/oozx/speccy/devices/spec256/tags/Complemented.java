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
package com.fpetrola.oozx.speccy.devices.spec256.tags;

/**
 * A zone as a CPL or an XOR FF leaves it: on the screen, every bit of the run set but the zone's own. In Three Weeks
 * the player is the zone of its sprite complemented, while the same zone as it is draws other things elsewhere.
 */
public record Complemented(Zone zone) implements Tag {
  @Override
  public boolean complemented() {
    return true;
  }

  @Override
  public String toString() {
    return "~" + zone;
  }
}
