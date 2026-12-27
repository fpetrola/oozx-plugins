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

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.lang.management.MemoryUsage;
import java.util.OptionalLong;

/** Whether the memory is so full that what is left is the emulator's. */
final class MemoryLeft {
  /** The share of the memory in use past which it is full. */
  private static final double FULL = 7 / 8.0;

  private MemoryLeft() {
  }

  static boolean isFull() {
    Runtime memory = Runtime.getRuntime();
    long used = memory.totalMemory() - memory.freeMemory(), most = memory.maxMemory();
    // it is asked at every frame followed: the collector, only when it matters
    return isFull(used, OptionalLong.empty(), most) && isFull(used, afterACollection(), most);
  }

  /**
   * @param used             the garbage not collected yet included
   * @param afterACollection what was left in use by the last one; when the collector does not say, all that is used counts
   */
  static boolean isFull(long used, OptionalLong afterACollection, long most) {
    return Math.min(used, afterACollection.orElse(used)) > FULL * most;
  }

  /**
   * What the last collection of each part of the memory left in use. That of the old objects may be long ago: what filled it since
   * is not counted, but before there is no more memory it is collected again, and then it is.
   * Empty when nothing was collected yet, or it is not told.
   */
  private static OptionalLong afterACollection() {
    if (ManagementFactory.getGarbageCollectorMXBeans().stream().noneMatch(collector -> collector.getCollectionCount() > 0))
      return OptionalLong.empty();
    long left = 0;
    for (MemoryPoolMXBean part : ManagementFactory.getMemoryPoolMXBeans())
      if (part.getType() == MemoryType.HEAP) {
        MemoryUsage itsLeft = part.getCollectionUsage();
        if (itsLeft == null)
          return OptionalLong.empty();
        left += itsLeft.getUsed();
      }
    return OptionalLong.of(left);
  }
}
