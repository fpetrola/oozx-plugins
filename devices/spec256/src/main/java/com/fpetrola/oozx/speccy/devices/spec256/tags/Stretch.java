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
 * Frames of a recording from {@code from} up to, not including, {@code to}, whose boxes are wanted. The recording is
 * played from its start all the same - the tags only mean something from where they were laid - but only these are
 * read, which is what costs: a stretch of 1500-3500 frames rather than the whole recording.
 */
public record Stretch(int from, int to) {
  public Stretch {
    if (from < 0 || to <= from) throw new IllegalArgumentException("no frames from " + from + " to " + to);
  }

  public boolean holds(int frame) {
    return frame >= from && frame < to;
  }
}
