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
 * What a track of boxes is of: a {@link Zone} as it is, or a zone {@link Complemented}. Two tags of the same zone are
 * two candidates, never one: they are often two different pictures.
 */
public sealed interface Tag permits Zone, Complemented {
  /** The zone of memory marked. */
  Zone zone();

  /** Whether it is the zone as a CPL or an XOR FF leaves it. */
  default boolean complemented() {
    return false;
  }
}
