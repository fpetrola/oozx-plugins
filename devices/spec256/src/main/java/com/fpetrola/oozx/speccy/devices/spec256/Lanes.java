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
 * The words the generator may put in place of the eight copies of a computation, byte <i>k</i> of a long being that of
 * plane <i>k</i>: it takes one only where it gives the same as the model on every input. A carry, or a borrow, is the
 * low bit of each byte.
 */
final class Lanes {
  static final long EVERY_PLANE = 0x0101010101010101L;
  private static final long TOP = EVERY_PLANE * 0x80, BUT_TOP = ~TOP, LOW_NIBBLE = EVERY_PLANE * 0x0f,
      HIGH_NIBBLE = ~LOW_NIBBLE, ABOVE_99 = EVERY_PLANE * 0x99;

  static long inEveryPlane(int value) {
    return (value & 0xff) * EVERY_PLANE;
  }

  /** The top bit of each byte is added apart, so that nothing crosses into the next one. */
  static long add(long a, long b, long carry) {
    return (a & BUT_TOP) + (b & BUT_TOP) + carry ^ (a ^ b) & TOP;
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

  static long shiftedRight(long a, long in) {
    return a >>> 1 & BUT_TOP | in << 7;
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
