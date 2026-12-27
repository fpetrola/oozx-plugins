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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Following the keys is given up when what is left after the garbage was collected fills the memory, not when the garbage does:
 * Draconus was given up at 1290 MB of 1400 with 253 in use.
 */
class OnlyWhatIsStillInUseFillsTheMemoryTest {
  @Test
  void whatIsLeftAfterACollectionIsWhatCounts() {
    assertFalse(MemoryLeft.isFull(1290, OptionalLong.of(253), 1400));
    assertTrue(MemoryLeft.isFull(1290, OptionalLong.of(1230), 1400));
    assertFalse(MemoryLeft.isFull(600, OptionalLong.of(1230), 1400), "that was before some of it was let go");
    assertTrue(MemoryLeft.isFull(1290, OptionalLong.empty(), 1400), "the collector does not say: as it was");
    assertFalse(MemoryLeft.isFull(1200, OptionalLong.empty(), 1400));
  }

  @Test
  @Timeout(value = 2, unit = TimeUnit.MINUTES)
  void withEitherCollectorGarbageDoesNotFillItAndWhatIsKeptDoesBeforeThereIsNoMore() throws Exception {
    for (String collector : new String[]{"-XX:+UseSerialGC", "-XX:+UseG1GC"}) {
      assertEquals("garbage: not full", filled(collector, "garbage"), collector);
      String kept = filled(collector, "kept");
      assertTrue(kept.startsWith("kept: full"), collector + " " + kept);
    }
  }

  /** One that never collects has nothing to say of what is left: all that is used counts, as it was. */
  @Test
  @Timeout(value = 1, unit = TimeUnit.MINUTES)
  void withNoCollectionAllThatIsUsedCounts() throws Exception {
    String garbage = filled("-XX:+UseEpsilonGC", "garbage");
    assertTrue(garbage.startsWith("garbage: full"), garbage);
  }

  private static String filled(String collector, String what) throws Exception {
    Process java = new ProcessBuilder(ProcessHandle.current().info().command().orElseThrow(), "-Xmx128m", "-XX:+UnlockExperimentalVMOptions", collector, "-cp", System.getProperty("java.class.path"), Filling.class.getName(), what)
        .redirectErrorStream(true).start();
    String said = new String(java.getInputStream().readAllBytes()).strip();
    java.waitFor();
    return said;
  }

  /** A program that fills its memory a little at a time, asking each time whether it is full. */
  public static final class Filling {
    public static void main(String[] what) {
      boolean keeps = what[0].equals("kept");
      List<byte[]> held = new ArrayList<>();
      for (int k = 0; k < 200_000; k++) {
        // what is let go is held for a while, for it to get old
        if (!keeps && held.size() > 300) held.clear();
        held.add(new byte[100_000]);
        if (MemoryLeft.isFull()) {
          System.out.println(what[0] + ": full with " + held.size() * 100_000L / 1_000_000 + " MB");
          return;
        }
      }
      System.out.println(what[0] + ": not full");
    }
  }
}
