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

package com.fpetrola.oozx.speccy.devices.spec256;

import com.fpetrola.z80.memory.Memory;
import com.google.inject.Singleton;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;

import static com.fpetrola.oozx.speccy.devices.spec256.Lanes.inEveryPlane;


/**
 * The colour of every pixel a game has, held as the eight planes of each address side by side in a
 * long, byte <i>k</i> being plane <i>k</i>.
 * <p>
 * A file has the eight colours of an address side by side, the rightmost pixel first, and this is
 * the only place that order is known. Sliced the other way, bit <i>w</i> of plane <i>v</i> is bit
 * <i>v</i> of the colour of pixel <i>w</i>: a plane is then a memory a processor can run on, and
 * the colour of a pixel is one bit taken out of each of the eight.
 * <p>
 * A byte that is not a picture is written as eight planes all equal to it, so its pixels come out
 * as the last colour where the byte is set and the first where it is not, which is what an
 * uncoloured graphic looks like.
 */
@Singleton
public final class Planes {
  public static final int PLANES = 8;
  /** Where the machine's RAM starts, which is as far as a file's colours reach. */
  public static final int RAM = 0x4000;
  /** A quarter of what a processor sees: the ROM, or one bank of RAM. */
  private static final int QUARTER = 0x4000;
  /** The banks of RAM a 128K has; a 48K is one with bank 0 always at the top. */
  public static final int BANKS = 8;
  /** What a file weighs: the colour of every pixel of the RAM of a 48K machine, banks 5, 2 and the one at the top. */
  public static final int LENGTH = 3 * QUARTER * PLANES;
  /** And what the one for the ROM weighs, where a game colours the letters the machine draws with. */
  public static final int ROM_LENGTH = QUARTER * PLANES;
  /** And what the one of a single bank of RAM weighs, for a 128K game. */
  public static final int BANK_LENGTH = QUARTER * PLANES;
  /** The banks a game's file has, in the order it has them, the last being whichever is at the top. */
  private static final int SECOND = 5, THIRD = 2, OTHER_SCREEN = 7;
  /** Where the screen's bitmap ends in bank 5: the attributes come after. */
  private static final int SCREEN_BITMAP = 0x1800;
  private static final VarHandle EIGHT_BYTES = MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.LITTLE_ENDIAN);

  /** The ROM and the eight banks, the ROM being number {@link #BANKS}. */
  private long[][] banks;
  /** The four quarters as a processor sees them now: what a plane reads through. Never replaced, only refilled. */
  private final long[][] quarters = new long[4][];
  private final boolean[] coloured = new boolean[BANKS];
  private boolean romColoured;
  private int paged;
  private IntSupplier pagedBy = () -> paged;
  private IntConsumer screenChanging = offset -> {
  };

  /**
   * How well a game's file fits a memory, banks 5, 2 and the one at the top one after the other. An address whose
   * eight pixels are all of colour 0 or all of colour 255 is not a picture: it says a byte, a bit for each pixel, which
   * should be the machine's own. Of those
   * that say something other than 0 - a memory with nothing in it says 0 everywhere and fits anything - this is the
   * part that says the byte the memory has. Colours of the very same memory come out above 0.79; another game, or
   * another edition of the same one, below 0.37.
   */
  public static double fitNonZero(byte[] file, byte[] memory) {
    int saying = 0, right = 0;
    int addresses = Math.min(file.length / PLANES, memory.length);
    for (int at = 0; at < addresses; at++) {
      int said = 0;
      boolean plain = true;
      for (int pixel = 0; pixel < PLANES && plain; pixel++) {
        int colour = file[at * PLANES + pixel] & 0xff;
        if (colour == 0xff) said |= 1 << pixel;
        else plain = colour == 0;
      }
      if (!plain || said == 0) continue;
      saying++;
      if ((memory[at] & 0xff) == said) right++;
    }
    return saying == 0 ? 0 : right / (double) saying;
  }

  /** The colours of a whole game, as a file has them. */
  public static Planes of(byte[] file) {
    Planes planes = new Planes();
    planes.take(file);
    return planes;
  }

  /** The colours of a whole game, over whatever was here before, the last third for the bank at the top now. */
  public void take(byte[] file) {
    take(file, paged);
  }

  /** The colours of a whole game, the last third being those of a bank said: the one the game had at the top. */
  public void take(byte[] file, int top) {
    if (file.length != LENGTH) {
      throw new IllegalArgumentException("The colours of a 48K game are " + LENGTH + " bytes, and these are " + file.length);
    }
    blank();
    int[] order = {SECOND, THIRD, top};
    for (int third = 0; third < order.length; third++) {
      if (third == 2 && (top == SECOND || top == THIRD)) break; // already there, as the first or the second
      slice(file, third * BANK_LENGTH, order[third]);
      coloured[order[third]] = true;
    }
  }

  /** The colours of one bank of RAM, which win over whatever a game's file said of it. */
  public void takeTheBank(int bank, byte[] file) {
    if (file.length != BANK_LENGTH) {
      throw new IllegalArgumentException("The colours of a bank are " + BANK_LENGTH + " bytes, and these are " + file.length);
    }
    slice(file, 0, bank);
    coloured[bank] = true;
  }

  /** Whether a file brought the colours of a bank. */
  public boolean coloured(int bank) {
    return coloured[bank];
  }

  /** Every bank no file brought colours for is no picture: eight planes all equal to the machine's bank. */
  public void theRestAsTheMachineHasIt(IntFunction<byte[]> ramOf) {
    for (int bank = 0; bank < BANKS; bank++) {
      if (coloured[bank]) continue;
      byte[] ram = ramOf.apply(bank);
      if (ram == null) continue;
      long[] words = words(bank);
      for (int at = 0; at < QUARTER; at++) words[at] = inEveryPlane(ram[at]);
    }
  }

  /**
   * Colours that were not made at the moment the machine is in - chosen, of another copy - made to agree with what the
   * machine has, in banks 5, 2 and the one at the top: a byte with no picture (eight planes equal) takes the machine's,
   * unless the planes are all zero (what an author hid stays hidden), and a byte of the screen's bitmap takes the
   * machine's unless its picture lights exactly the pixels the machine lights - as the colours of the very same moment
   * do at all but a handful of the 6144 bytes: one that lights other pixels, or more, is the picture of the file's
   * moment, another screen - or where it has no picture at all, zero included.
   */
  public void takeWhatTheMachineShows(IntFunction<byte[]> ramOf, int top) {
    for (int bank : new int[]{SECOND, THIRD, top}) {
      if (bank == top && (top == SECOND || top == THIRD)) continue;
      byte[] ram = ramOf.apply(bank);
      if (ram == null) continue;
      long[] words = words(bank);
      for (int at = 0; at < QUARTER; at++) {
        long word = words[at], machine = inEveryPlane(ram[at]);
        boolean onTheScreen = bank == SECOND && at < SCREEN_BITMAP;
        boolean takes = word == inEveryPlane((int) word) ? word != machine && (word != 0 || onTheScreen)
            : onTheScreen && (ram[at] & 0xff) != litByAnyPlane(word);
        if (takes) words[at] = machine;
      }
    }
  }

  private static int litByAnyPlane(long word) {
    word |= word >>> 32;
    word |= word >>> 16;
    return (int) (word | word >>> 8) & 0xff;
  }

  /** The eight by eight bits of an address turned over: from a byte for each pixel to a byte for each plane, and back. */
  private static long transposed(long bits) {
    long swapped = (bits ^ bits >>> 7) & 0x00aa00aa00aa00aaL;
    bits ^= swapped ^ swapped << 7;
    swapped = (bits ^ bits >>> 14) & 0x0000cccc0000ccccL;
    bits ^= swapped ^ swapped << 14;
    swapped = (bits ^ bits >>> 28) & 0x00000000f0f0f0f0L;
    return bits ^ swapped ^ swapped << 28;
  }

  /** The eight colours of each address of a bank, as a file has them from where it says, cut the other way. */
  private void slice(byte[] file, int from, int bank) {
    long[] words = words(bank);
    for (int offset = 0; offset < QUARTER; offset++) {
      words[offset] = transposed((long) EIGHT_BYTES.get(file, from + offset * PLANES));
    }
  }

  /**
   * The colours of the ROM, for a game that coloured the letters and the sprites the machine
   * draws with. Without one the ROM is no picture, and the machine's own byte is already what
   * eight planes equal to it would say.
   */
  public void takeTheRom(byte[] file) {
    if (file.length != ROM_LENGTH) {
      throw new IllegalArgumentException("The colours of a ROM are " + ROM_LENGTH + " bytes, and these are " + file.length);
    }
    slice(file, 0, BANKS);
    romColoured = true;
  }

  /** The colours of the RAM as they stand now, as a file has them: what {@link #take} takes. */
  public byte[] file() {
    return file(paged);
  }

  /** The same, with the last third being a bank said rather than the one at the top. */
  public byte[] file(int top) {
    byte[] file = new byte[LENGTH];
    int[] order = {SECOND, THIRD, top};
    for (int third = 0; third < order.length; third++) {
      System.arraycopy(bankFile(order[third]), 0, file, third * BANK_LENGTH, BANK_LENGTH);
    }
    return file;
  }

  /** And those of the ROM: what {@link #takeTheRom} takes. */
  public byte[] romFile() {
    return bankFile(BANKS);
  }

  /** And those of one bank of RAM: what {@link #takeTheBank} takes. */
  public byte[] bankFile(int bank) {
    byte[] file = new byte[BANK_LENGTH];
    long[] words = words(bank);
    for (int offset = 0; offset < QUARTER; offset++) {
      EIGHT_BYTES.set(file, offset * PLANES, transposed(words[offset]));
    }
    return file;
  }

  /** Whether the ROM has colours of its own, or is read from the machine as it stands. */
  public boolean romColoured() {
    return romColoured;
  }

  /** No colours at all, which is how much room this takes until a game brings some. */
  public void blank() {
    banks = new long[BANKS + 1][QUARTER];
    Arrays.fill(coloured, false);
    romColoured = false;
    quarters[0] = banks[BANKS];
    quarters[1] = banks[SECOND];
    quarters[2] = banks[THIRD];
    quarters[3] = banks[paged];
  }

  int paged() {
    return paged;
  }

  /** The bank at the top of what a processor sees, from now on; whether that is another one. */
  public void page(int bank) {
    if (bank == paged) return;
    paged = bank;
    quarters[3] = words(bank);
  }

  /** Who is told where a screen is about to change, before it does. */
  public void screenChanging(IntConsumer whoIsTold) {
    screenChanging = whoIsTold;
  }

  /** Who says which bank is at the top: the machine's paging, asked each time {@link #followThePaging} is. */
  public void pagedBy(IntSupplier whoSays) {
    pagedBy = whoSays;
  }

  /** The bank at the top as whoever pages it says, which is asked before every instruction. */
  public void followThePaging() {
    page(pagedBy.getAsInt());
  }

  private long[] quarter(int address) {
    if (banks == null) blank();
    return quarters[address >> 14];
  }

  private long[] words(int bank) {
    if (banks == null) blank();
    return banks[bank];
  }

  /** The bank at an address as a processor sees it now, the ROM being {@link #BANKS}. */
  private int bankAt(int address) {
    return switch (address >> 14) {
      case 0 -> BANKS;
      case 1 -> SECOND;
      case 2 -> THIRD;
      default -> paged;
    };
  }

  /**
   * Whether there is something at an address with no colours of its own: the eight planes all
   * saying the same thing, which is how a byte that is no picture is written, and saying
   * something rather than nothing. Its pixels come out the last colour where the byte is set,
   * and that is the white somebody looking at a white shape wants to ask about. Eight planes of
   * nothing is not a shape without colours, it is no shape.
   */
  public boolean noColoursOfItsOwn(int address) {
    return noColoursOfItsOwnIn(bankAt(address), address & (QUARTER - 1));
  }

  /** The same, asked of a bank and where in it rather than of where a processor sees it. */
  public boolean noColoursOfItsOwnIn(int bank, int offset) {
    long word = words(bank)[offset];
    return word != 0 && word == inEveryPlane((int) word);
  }

  /** The colour of one pixel of the byte at an address, the leftmost being the first. */
  public int colourOf(int address, int pixel) {
    return colourIn(bankAt(address), address & (QUARTER - 1), pixel);
  }

  /** The same, of a bank and where in it: the screen is the bank shown, wherever it is paged. */
  public int colourIn(int bank, int offset, int pixel) {
    return colourOf(coloursIn(bank, offset), pixel);
  }

  /** The eight at once, which is one turning over for the whole byte. */
  long coloursIn(int bank, int offset) {
    return transposed(words(bank)[offset]);
  }

  static int colourOf(long eight, int pixel) {
    return (int) (eight >>> 8 * (7 - pixel)) & 0xff;
  }

  /**
   * One of the eight as a memory a processor runs on: what is read to decide what to run comes
   * from the machine, so the processor on this plane can never decode an instruction other than
   * the one the machine is running, and everything else is this plane's own colours - a number
   * written into an instruction included, because that is a colour a game can paint. Below the
   * RAM there are none unless the game brought them, and the machine's byte is already what eight
   * equal planes would say. Above it, each quarter is the bank there now.
   */
  public Memory plane(int which, Memory machine) {
    int shift = 8 * which;
    return new Memory() {
      public int read(int address, int fetching) {
        return fetching != 0 || (address < RAM && !romColoured) ? machine.peek(address) : peek(address);
      }

      public void write(int address, int value) {
        Planes.this.write(address, (long) value << shift, 0xffL << shift);
      }

      public int peek(int address) {
        return (int) (Planes.this.read(address, machine) >>> shift) & 0xff;
      }

      public void poke(int address, int value) {
        write(address, value);
      }

      public void reset() {
      }
    };
  }

  /** The eight at an address as a processor sees it now. Below the RAM, without colours, the machine's byte in all. */
  long read(int address, Memory machine) {
    return address < RAM && !romColoured ? inEveryPlane(machine.peek(address)) : quarter(address)[address & (QUARTER - 1)];
  }

  /** Writes there the planes a mask names, a byte of it for each; whether it did, since no program writes in ROM. */
  boolean write(int address, long value, long mask) {
    if (address < RAM || mask == 0) return false;
    long[] words = quarter(address);
    int at = address & (QUARTER - 1);
    long now = words[at] & ~mask | value & mask;
    if (at < SCREEN_BITMAP && now != words[at] && (words == banks[SECOND] || words == banks[OTHER_SCREEN])) screenChanging.accept(at);
    words[at] = now;
    return true;
  }
}
