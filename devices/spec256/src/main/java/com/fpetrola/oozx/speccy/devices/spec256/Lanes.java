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

/**
 * The arithmetic of a Z80 on eight values at once, byte <i>k</i> of a long being that of plane <i>k</i>. A carry, or a
 * borrow, is the low bit of each byte, where the flag register has it. Only the carry is kept for each plane: the other
 * flags of a follower are the machine's.
 */
final class Lanes {
  static final long EVERY_PLANE = 0x0101010101010101L;
  private static final long TOP = EVERY_PLANE * 0x80, BUT_TOP = ~TOP, LOW_NIBBLE = EVERY_PLANE * 0x0f,
      HIGH_NIBBLE = ~LOW_NIBBLE, ABOVE_99 = EVERY_PLANE * 0x99;
  private static final int N = 0x02, H = 0x10;

  static long inEveryPlane(int value) {
    return (value & 0xff) * EVERY_PLANE;
  }

  /** Each bit of a plane as the whole of its byte: 0 or 0xFF. */
  static long whole(long bits) {
    return bits * 0xff;
  }

  /** The top bit of each byte is added apart, so that nothing crosses into the next one. */
  static long add(long a, long b, long carry) {
    return (a & BUT_TOP) + (b & BUT_TOP) + carry ^ (a ^ b) & TOP;
  }

  static long carries(long a, long b, long sum) {
    return top(a & b | (a | b) & ~sum);
  }

  /** The top bit of each byte is lent beforehand, so that nothing is borrowed from the next one. */
  static long sub(long a, long b, long borrow) {
    return (a | TOP) - (b & BUT_TOP) - borrow ^ (a ^ ~b) & TOP;
  }

  static long borrows(long a, long b, long difference) {
    return top(~a & b | (~a | b) & difference);
  }

  static long top(long a) {
    return a >>> 7 & EVERY_PLANE;
  }

  static long bottom(long a) {
    return a & EVERY_PLANE;
  }

  static long shiftedLeft(long a, long in) {
    return a << 1 & ~EVERY_PLANE | in;
  }

  static long shiftedRight(long a, long in) {
    return a >>> 1 & BUT_TOP | in << 7;
  }

  /** N and H are the machine's, the carry is each plane's. */
  static long daa(long a, long carry, int machineF) {
    long halves = (machineF & H) != 0 ? EVERY_PLANE : ((a & LOW_NIBBLE) + EVERY_PLANE * 6 >>> 4) & EVERY_PLANE;
    long adjustment = halves * 0x06 | daaCarries(a, carry) * 0x60;
    return (machineF & N) != 0 ? sub(a, adjustment, 0) : add(a, adjustment, 0);
  }

  static long daaCarries(long a, long carry) {
    return carry | borrows(ABOVE_99, a, sub(ABOVE_99, a, 0));
  }

  static long rldA(long a, long m) {
    return a & HIGH_NIBBLE | m >>> 4 & LOW_NIBBLE;
  }

  static long rldByte(long a, long m) {
    return m << 4 & HIGH_NIBBLE | a & LOW_NIBBLE;
  }

  static long rrdA(long a, long m) {
    return a & HIGH_NIBBLE | m & LOW_NIBBLE;
  }

  static long rrdByte(long a, long m) {
    return a << 4 & HIGH_NIBBLE | m >>> 4 & LOW_NIBBLE;
  }
}
