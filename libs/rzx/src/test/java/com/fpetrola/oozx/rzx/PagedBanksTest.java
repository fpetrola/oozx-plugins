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

package com.fpetrola.oozx.rzx;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The 64K a bare processor sees, paged as a 128K machine pages it on OUT (7FFD). */
class PagedBanksTest {
  private static byte[][] banks(int count, int first) {
    byte[][] banks = new byte[count][0x4000];
    for (int i = 0; i < count; i++)
      java.util.Arrays.fill(banks[i], (byte) (first + i));
    return banks;
  }

  private static int[] visible(PagedBanks paged) {
    int[] memory = new int[0x10000];
    paged.fill(memory);
    return memory;
  }

  @Test
  void anOutToTheLatchPutsAnotherBankAtC000() {
    PagedBanks paged = new PagedBanks(banks(8, 0x10), banks(2, 0xA0), 1);
    int[] memory = visible(paged);
    assertEquals(0x11, memory[0xC000]);
    paged.out(0x7FFD, 3, memory);
    assertEquals(0x13, memory[0xC000]);
    assertEquals(0x15, memory[0x4000]);
    assertEquals(0x12, memory[0x8000]);
  }

  @Test
  void whatWasWrittenInABankIsThereWhenItComesBack() {
    PagedBanks paged = new PagedBanks(banks(8, 0x10), banks(2, 0xA0), 1);
    int[] memory = visible(paged);
    memory[0xC123] = 0x77;
    paged.out(0x7FFD, 3, memory);
    assertEquals(0x13, memory[0xC123]);
    paged.out(0x7FFD, 1, memory);
    assertEquals(0x77, memory[0xC123]);
  }

  @Test
  void theRomBitChoosesTheRomAt0000() {
    PagedBanks paged = new PagedBanks(banks(8, 0x10), banks(2, 0xA0), 0);
    int[] memory = visible(paged);
    assertEquals(0xA0, memory[0x0000]);
    paged.out(0x7FFD, 0x10, memory);
    assertEquals(0xA1, memory[0x0000]);
  }

  @Test
  void aLockedLatchAndAnotherPortPageNothing() {
    PagedBanks paged = new PagedBanks(banks(8, 0x10), banks(2, 0xA0), 0);
    int[] memory = visible(paged);
    paged.out(0x00FE, 3, memory);
    assertEquals(0x10, memory[0xC000]);
    paged.out(0x7FFD, 0x20 | 4, memory);
    paged.out(0x7FFD, 6, memory);
    assertEquals(0x14, memory[0xC000]);
  }
}
