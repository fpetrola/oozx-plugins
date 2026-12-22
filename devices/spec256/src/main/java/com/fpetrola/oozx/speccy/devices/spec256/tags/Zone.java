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

import java.util.ArrayList;
import java.util.List;

/**
 * Addresses from {@code from} up to, not including, {@code to}, as a processor sees them: what one tag marks. The
 * tags are laid on the RAM, so a zone is somewhere in 4000-FFFF.
 * <p>
 * Tags are laid once, where the recording starts, and from there they travel with the bytes. A zone in C000-FFFF is of
 * one bank: the one paged there as the recording starts ({@link #AT_THE_START}, and on a 48K the only one), or, on a
 * 128K, the bank said with {@link #inBank} - which need not be paged at all then. Banks 5 and 2 are always at
 * 4000 and 8000, so they are never said.
 */
public record Zone(int from, int to, int bank) implements Tag {
  /** The bank paged at C000 when the recording starts. */
  public static final int AT_THE_START = -1;

  public Zone {
    if (from < 0x4000 || to > 0x10000 || to <= from) {
      throw new IllegalArgumentException("a zone is some of the RAM, 4000-FFFF: " + Integer.toHexString(from) + "-" + Integer.toHexString(to));
    }
    if (bank != AT_THE_START && (from < 0xC000 || bank < 0 || bank > 7 || bank == 5 || bank == 2)) {
      throw new IllegalArgumentException("a bank is said only for C000-FFFF, and is one of 0, 1, 3, 4, 6, 7: " + bank);
    }
  }

  public Zone(int from, int to) {
    this(from, to, AT_THE_START);
  }

  /** The same addresses in another bank of a 128K, at C000-FFFF. */
  public Zone inBank(int bank) {
    return new Zone(from, to, bank);
  }

  @Override
  public Zone zone() {
    return this;
  }

  public int length() {
    return to - from;
  }

  /** Whether an address of the given bank - the one at C000, for C000-FFFF - is in this zone. */
  boolean holds(int address, int bankThere, int top) {
    if (address < from || address >= to) return false;
    return address < 0xC000 || bankThere == (bank == AT_THE_START ? top : bank);
  }

  /** This zone cut in zones of {@code size} bytes, the last one shorter where it does not divide. */
  public List<Zone> slices(int size) {
    List<Zone> slices = new ArrayList<>();
    for (int at = from; at < to; at += size) slices.add(new Zone(at, Math.min(to, at + size), bank));
    return slices;
  }

  /** This zone cut in {@code parts} zones as equal as they go, never less than a byte: what one narrowing step tries. */
  public List<Zone> parts(int parts) {
    return slices(Math.max(1, (length() + parts - 1) / parts));
  }

  @Override
  public String toString() {
    return String.format("%04X-%04X", from, to) + (bank == AT_THE_START ? "" : "@" + bank);
  }
}
