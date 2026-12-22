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

package com.fpetrola.z80.method.techniques;

import com.fpetrola.z80.method.techniques.PixelLines.PixelFit;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The value bridge measured in pixels: a box exact to the pixel against what a cell holds, by {@link PixelLines}. */
class PixelLineTest {
  /** values climbing by 2, the box by 3 a step: 5D01 in Switchblade, 1.5 px a unit. */
  @Test
  void aCellOfHalfAgainItsUnitIsFollowedByThreeHalves() {
    int n = 80;
    int[] values = new int[n], left = new int[n];
    for (int k = 0; k < n; k++) {
      values[k] = 10 + 2 * k;
      left[k] = 3 * values[k] / 2 + 4;
    }
    PixelFit fit = new PixelLines(0).fit(values, left);
    assertEquals("x = 3 * v / 2 + 4", fit.said());
    assertEquals(n, fit.hits());
  }

  /** 5D2A: the box 3 px a unit, b the same in every stretch. */
  @Test
  void aCellOfThreePixelsAUnitIsFollowedByThree() {
    int n = 60;
    int[] values = new int[n], left = new int[n];
    for (int k = 0; k < n; k++) {
      values[k] = k + 20;
      left[k] = 3 * values[k] + 8;
    }
    PixelFit fit = new PixelLines(0).fit(values, left);
    assertEquals("x = 3 * v + 8", fit.said());
    assertEquals(n, fit.hits());
  }

  /** the empty edges of a sprite and its frames move the box up to 2 px either way: with a tolerance of 2 it is followed, without it is not. */
  @Test
  void aBoxThatShakesTwoPixelsIsFollowedOnlyWithTolerance() {
    Random random = new Random(7);
    int n = 100;
    int[] values = new int[n], left = new int[n];
    for (int k = 0; k < n; k++) {
      values[k] = 30 + (k * 7) % 150;
      left[k] = values[k] + 16 + random.nextInt(5) - 2;
    }
    PixelFit loose = new PixelLines(2).fit(values, left);
    assertEquals("x = v + 16", loose.said());
    assertEquals(n, loose.hits());
    assertTrue(new PixelLines(0).fit(values, left).share() < 0.5, "without tolerance no line follows it");
  }

  /** a byte past 255 is drawn back at the left: a value of 250 read as v + 10 lands at 4, not 260. */
  @Test
  void aValueGoesRoundAsAByte() {
    int[] values = {200, 230, 250, 252, 5, 20, 100}, left = new int[values.length];
    for (int k = 0; k < values.length; k++)
      left[k] = (values[k] + 10) & 0xff;
    PixelFit fit = new PixelLines(0).fit(values, left);
    assertEquals("x = v + 10", fit.said());
    assertEquals(values.length, fit.hits());
  }

  /** a game that scrolls keeps the slope but moves b at every screen: per screen it is followed, globally it is not. */
  @Test
  void bByScreenFollowsAScrollingGame() {
    int n = 90;
    int[] values = new int[n], left = new int[n], screens = new int[n];
    for (int k = 0; k < n; k++) {
      screens[k] = k / 30;
      values[k] = 40 + k % 30 * 3;
      left[k] = 3 * values[k] / 2 + screens[k] * 50 - 20;
    }
    assertTrue(new PixelLines(0).fit(values, left).share() < 0.5);
    PixelFit fit = new PixelLines(0).fitByScreen(values, left, screens);
    assertEquals(n, fit.hits());
    assertEquals("x = 3 * v / 2 + b by screen", fit.said());
  }

  /** b by screen is not taken when one b already follows: it would only loosen the line. */
  @Test
  void bByScreenIsNotTakenWhenOneBFollows() {
    int n = 60;
    int[] values = new int[n], left = new int[n], screens = new int[n];
    for (int k = 0; k < n; k++) {
      screens[k] = k / 20;
      values[k] = 10 + k;
      left[k] = values[k] + 3;
    }
    assertEquals("x = v + 3", new PixelLines(0).fitByScreen(values, left, screens).said());
  }

  /** screens of one or two changes each fit any b of their own: where one b follows most changes, a b by screen is not taken. */
  @Test
  void bByScreenIsNotTakenFromScreensTooSmallToTell() {
    Random random = new Random(3);
    int n = 60;
    int[] values = new int[n], left = new int[n], screens = new int[n];
    for (int k = 0; k < n; k++) {
      screens[k] = k / 2 * 2 + (k % 5 == 0 ? 1 : 0);
      values[k] = 20 + (k * 11) % 200;
      left[k] = values[k] + 5 + (k % 5 == 0 ? random.nextInt(40) + 3 : 0);
    }
    assertEquals("x = v + 5", new PixelLines(0).fitByScreen(values, left, screens).said());
  }

  /**
   * a cell of columns says which column of eight pixels the box is in, not where in it: the fine place is in another cell. Saboteur
   * 2's 96D3 against its box, which moves 16 px every second column (and 254, 255 go round to the left edge).
   */
  @Test
  void aCellOfColumnsHoldsTheBoxAnywhereInItsColumn() {
    int[] values = new int[32], left = new int[32];
    for (int k = 0; k < values.length; k++) {
      values[k] = (k + 254) & 0xff;
      left[k] = 8 * ((values[k] + 2) & ~1) & 0xff;
    }
    PixelFit within = PixelLines.withinTheStep(2).fit(values, left);
    assertEquals(values.length, within.hits(), within.said());
    assertTrue(within.said().startsWith("x = 8 * v"), within.said());
    assertTrue(new PixelLines(2).fit(values, left).share() < 0.7, "to the pixel, only half the columns are followed");
  }

  /**
   * Jet Set Willy's 85D3: the low byte of an address in a buffer of the screen, the column in its low five bits and part of the
   * row above them. Within the step, the column packed that way is a line too: 8 * (v & 31), the box anywhere in that column.
   */
  @Test
  void aColumnPackedInTheLowBitsOfAnAddressIsFollowed() {
    int n = 100;
    int[] values = new int[n], left = new int[n];
    for (int k = 0; k < n; k++) {
      int x = 230 - 2 * k, column = x / 8;
      values[k] = (k < 50 ? 0x60 : 0x80) | column;
      left[k] = x + 8;
    }
    PixelFit fit = PixelLines.withinTheStep(2).fit(values, left);
    assertEquals(n, fit.hits(), fit.said());
    assertTrue(fit.said().startsWith("x = 8 * (v & 31)"), fit.said());
    PixelFit rows = PixelLines.rowsWithinTheStep(2).fit(values, left);
    assertTrue(!rows.said().contains("& 31"), "the low bits of an address are a column, never a row: " + rows.said());
  }
}
