/*
 *
 *  * Copyright (c) 2023-2026 Fernando Damian Petrola
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *
 *  *      http://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */
package com.fpetrola.z80.analysis;

import java.util.Arrays;

/**
 * The shift that best takes one screen to another, looking only at what changed: what was lit has to be in the first one
 * (dx, dy) away, and what went out has to be in the second. {@code score} is the part of what changed it explains, and
 * {@code chance} the median score of the other shifts, what luck gives in that part of the screen.
 * A screen is 192 rows of 4 longs, the highest bit the pixel at the left.
 */
record ScreenShift(int dx, int dy, double score, double chance, int gone, int lit) {
  static final int WORDS = 192 * 4;
  private static final int FAR = 64, NEAR = 12, ENOUGH = 8;
  private static final double SCORE = .45, OVER_CHANCE = .25;

  /** Low, as besides the shift is asked to be the one that goes with what was added. */
  boolean good() {
    return lit >= ENOUGH && score >= SCORE && score - chance >= OVER_CHANCE;
  }

  /** null when the screens are the same. */
  static ScreenShift between(long[] a, long[] b) {
    long[] on = new long[WORDS], off = new long[WORDS];
    int lit = 0, gone = 0, top = 192, bottom = -1;
    for (int i = 0; i < WORDS; i++) {
      on[i] = b[i] & ~a[i];
      off[i] = a[i] & ~b[i];
      lit += Long.bitCount(on[i]);
      gone += Long.bitCount(off[i]);
      if ((on[i] | off[i]) != 0) {
        top = Math.min(top, i >> 2);
        bottom = i >> 2;
      }
    }
    if (lit + gone == 0)
      return null;
    if (lit < ENOUGH)
      return new ScreenShift(0, 0, 0, 0, gone, lit);
    int bx = 0, by = 0, cx = 0, cy = 0, n = 0;
    double best = -1, slanted = -1, all = lit + gone;
    double[] scores = new double[4 * FAR];
    // from near to far: of two that score the same, the short one
    for (int d = 1; d <= FAR; d++)
      for (int way = 0; way < 4; way++) {
        int dx = way == 0 ? d : way == 1 ? -d : 0, dy = way == 2 ? d : way == 3 ? -d : 0;
        double score = explained(a, b, on, off, top, bottom, dx, dy) / all;
        scores[n++] = score;
        if (score > best) {
          best = score;
          bx = dx;
          by = dy;
        }
      }
    if (best < .97)
      for (int dy = -NEAR; dy <= NEAR; dy++)
        for (int dx = -NEAR; dx <= NEAR; dx++)
          if (dx != 0 && dy != 0) {
            double score = explained(a, b, on, off, top, bottom, dx, dy) / all;
            if (score > slanted) {
              slanted = score;
              cx = dx;
              cy = dy;
            }
          }
    Arrays.sort(scores);
    double chance = scores[scores.length / 2];
    return slanted > best + .08 ? new ScreenShift(cx, cy, slanted, chance, gone, lit) : new ScreenShift(bx, by, best, chance, gone, lit);
  }

  private static int explained(long[] a, long[] b, long[] on, long[] off, int top, int bottom, int dx, int dy) {
    int n = 0;
    for (int y = top; y <= bottom; y++) {
      int row = y * 4, from = (y - dy) * 4, to = (y + dy) * 4;
      if (y - dy >= 0 && y - dy < 192)
        for (int k = 0; k < 4; k++)
          if (on[row + k] != 0)
            n += Long.bitCount(on[row + k] & shifted(a, from, k, dx));
      if (y + dy >= 0 && y + dy < 192)
        for (int k = 0; k < 4; k++)
          if (off[row + k] != 0)
            n += Long.bitCount(off[row + k] & shifted(b, to, k, -dx));
    }
    return n;
  }

  /** Of what changed from a screen to the other, the pixels this shift explains. */
  long[] explained(long[] a, long[] b) {
    long[] pixels = new long[WORDS];
    for (int y = 0; y < 192; y++)
      for (int k = 0; k < 4; k++) {
        int i = y * 4 + k;
        if (y - dy >= 0 && y - dy < 192)
          pixels[i] |= b[i] & ~a[i] & shifted(a, (y - dy) * 4, k, dx);
        if (y + dy >= 0 && y + dy < 192)
          pixels[i] |= a[i] & ~b[i] & shifted(b, (y + dy) * 4, k, -dx);
      }
    return pixels;
  }

  /** the word k of the row that starts at {@code row}, moved dx pixels to the right. */
  private static long shifted(long[] screen, int row, int k, int dx) {
    int words = dx >> 6, bits = dx & 63, i = k - words;
    long word = i >= 0 && i < 4 ? screen[row + i] >>> bits : 0;
    if (bits > 0 && i - 1 >= 0 && i - 1 < 4)
      word |= screen[row + i - 1] << 64 - bits;
    return word;
  }

  /**
   * What part of what went out of a, against b, falls 8 pixels or less from what goes out of a when the keys are let go: whether
   * what moved is what the keys move. -1 when the keys changed nothing, or nothing went out.
   */
  static double ofTheKeys(long[] a, long[] b, long[] keysLetGo) {
    int[] theirs = new int[26], gone = new int[24];
    int any = 0, n = 0, near = 0;
    for (int y = 0; y < 192; y++)
      for (int column = 0; column < 32; column++) {
        int shift = 56 - (column & 7) * 8, i = y * 4 + (column >> 3);
        if (((a[i] & ~keysLetGo[i]) >>> shift & 0xff) != 0) {
          theirs[(y >> 3) + 1] |= 1 << column;
          any++;
        }
        if (((a[i] & ~b[i]) >>> shift & 0xff) != 0)
          gone[y >> 3] |= 1 << column;
      }
    if (any == 0)
      return -1;
    for (int row = 0; row < 24; row++) {
      int around = theirs[row] | theirs[row + 1] | theirs[row + 2];
      around |= around << 1 | around >>> 1;
      n += Integer.bitCount(gone[row]);
      near += Integer.bitCount(gone[row] & around);
    }
    return n == 0 ? -1 : (double) near / n;
  }
}
