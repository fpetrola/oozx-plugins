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

import com.fpetrola.oozx.speccy.machine.Paging;

/**
 * The banks of a 128K machine behind the 64K a bare processor sees: an OUT to 7FFD pages them in
 * and out of that 64K the way the machine's own {@link Paging} says, ROM at 0000 and RAM at C000.
 * The 64K stays the processor's one memory, so whatever hears it hears the paged one; a bank that
 * leaves takes what was written to it. Bank 5 and bank 2 are always at 4000 and 8000: one paged at
 * C000 too is copied from there when it comes and back there when it leaves, so writes to its
 * other place meanwhile are lost.
 */
public final class PagedBanks {
  private final byte[][] ram, rom;
  private final Paging paging = new Paging();

  public PagedBanks(byte[][] ram, byte[][] rom, int port7ffd) {
    this(copy(ram), copy(rom), (byte) port7ffd);
  }

  private PagedBanks(byte[][] ram, byte[][] rom, byte latch) {
    this.ram = ram;
    this.rom = rom;
    paging.latch7ffd(latch);
  }

  /** another set of the same banks, at the same latch, to be paged apart from these. */
  public PagedBanks copy() {
    return new PagedBanks(copy(ram), rom, (byte) paging.port7ffd()); // the ROM is never written: one is enough for all
  }

  /** a byte of the screen the latch shows, bank 5's or bank 7's, by its place in the screen. */
  public int screenByte(int offset, int[] memory) {
    if (paging.screen() != 7)
      return memory[0x4000 + offset] & 0xff;
    return paging.page(3) == 7 ? memory[0xC000 + offset] & 0xff : ram[7][offset] & 0xff;
  }

  private static byte[][] copy(byte[][] pages) {
    byte[][] copy = new byte[pages.length][];
    for (int i = 0; i < pages.length; i++)
      copy[i] = pages[i].clone();
    return copy;
  }

  /** puts in {@code memory} the 64K the latch shows. */
  public void fill(int[] memory) {
    load(rom[romNow()], 0x0000, memory);
    for (int slot = 1; slot < 4; slot++)
      load(ram[paging.page(slot)], slot << 14, memory);
  }

  /** an OUT the processor did: one to 7FFD -A15 and A1 low- pages, unless the latch is locked. */
  public void out(int port, int value, int[] memory) {
    if ((port & 0x8002) != 0)
      return;
    int bank = paging.page(3), romWas = romNow();
    if (!paging.write7ffd((byte) value))
      return;
    if (paging.page(3) != bank) {
      save(bank, memory);
      int coming = paging.page(3);
      if (fixedAt(coming) >= 0)
        save(ram[coming], fixedAt(coming), memory);
      load(ram[coming], 0xC000, memory);
    }
    if (romNow() != romWas)
      load(rom[romNow()], 0x0000, memory);
  }

  private void save(int bank, int[] memory) {
    save(ram[bank], 0xC000, memory);
    if (fixedAt(bank) >= 0)
      load(ram[bank], fixedAt(bank), memory);
  }

  private static int fixedAt(int bank) {
    return bank == 5 ? 0x4000 : bank == 2 ? 0x8000 : -1;
  }

  private int romNow() {
    return Math.min(paging.rom(), rom.length - 1);
  }

  private static void load(byte[] page, int at, int[] memory) {
    for (int i = 0; i < 0x4000; i++)
      memory[at + i] = page[i] & 0xff;
  }

  private static void save(byte[] page, int at, int[] memory) {
    for (int i = 0; i < 0x4000; i++)
      page[i] = (byte) memory[at + i];
  }
}
