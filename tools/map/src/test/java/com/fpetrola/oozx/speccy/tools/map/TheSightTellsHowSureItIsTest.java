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

import com.fpetrola.oozx.speccy.screen.ScreenContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/** The sight tells by its colour, its shape and a tag whether the player is still looked for, to check or sure. */
class TheSightTellsHowSureItIsTest {
  private final PlayerSight sight = new PlayerSight();
  private final ScreenContext context = new ScreenContext();
  private int frame;

  @AfterEach
  void forget() {
    Sighting.lost();
    Sighting.pictured(256, 192);
  }

  /** The window after the player walked in the middle of a room a while, on black. */
  private BufferedImage walked() {
    BufferedImage window = null;
    for (int step = 0; step < 40; step++) {
      window = new BufferedImage(1024, 768, BufferedImage.TYPE_INT_RGB);
      Sighting.at(frame++, 100 + step, 90, 8, 16, 7);
      sight.apply(window, context);
    }
    return window;
  }

  /** How many pixels are nearly of this hue -from 0 to 1- and bright. */
  private static long ofTheHue(BufferedImage window, float from, float to) {
    return Arrays.stream(window.getRGB(0, 0, window.getWidth(), window.getHeight(), null, 0, window.getWidth())).filter(rgb -> {
      float[] hsb = Color.RGBtoHSB(rgb >> 16 & 0xff, rgb >> 8 & 0xff, rgb & 0xff, null);
      return hsb[0] >= from && hsb[0] <= to && hsb[1] > 0.4 && hsb[2] > 0.6;
    }).count();
  }

  private static long celeste(BufferedImage window) {
    return ofTheHue(window, 0.50f, 0.56f);
  }

  private static long orange(BufferedImage window) {
    return ofTheHue(window, 0.02f, 0.075f);
  }

  private static long yellow(BufferedImage window) {
    return ofTheHue(window, 0.14f, 0.18f);
  }

  private static long greenOfTheRulers(BufferedImage window) {
    return ofTheHue(window, 0.38f, 0.44f);
  }

  @Test
  void lookingForThePlayerItIsOrangeAndTellsNothingElse() {
    Sighting.known(Certainty.SEARCHING, false);
    BufferedImage window = walked();
    assertTrue(orange(window) > 300, "orange: " + orange(window));
    assertEquals(0, celeste(window));
    assertEquals(0, greenOfTheRulers(window), "no rulers, nor how much of the room was gone over");
  }

  @Test
  void toCheckItIsYellowWithTheRest() {
    Sighting.known(Certainty.TO_CHECK, false);
    BufferedImage window = walked();
    assertTrue(yellow(window) > 300, "yellow: " + yellow(window));
    assertEquals(0, celeste(window));
    assertTrue(greenOfTheRulers(window) > 0);
  }

  @Test
  void sureItIsTheOneOfAlways() {
    Sighting.known(Certainty.SURE, true);
    BufferedImage window = walked();
    assertTrue(celeste(window) > 300);
    assertTrue(greenOfTheRulers(window) > 0);
  }

  @Test
  void theTagsAreShortAndSureHasNone() {
    assertEquals("SEARCHING", PlayerSight.tag(Certainty.SEARCHING));
    assertEquals("TO CHECK", PlayerSight.tag(Certainty.TO_CHECK));
    assertEquals("", PlayerSight.tag(Certainty.SURE));
  }

  @Test
  void gettingSureClosesTheSightInForLessThanHalfASecond() {
    Sighting.known(Certainty.TO_CHECK, false);
    walked();
    assertFalse(sight.closingIn());
    Sighting.known(Certainty.SURE, true);
    int frames = 0;
    do {
      Sighting.at(frame++, 139, 90, 8, 16, 7);
      sight.apply(new BufferedImage(1024, 768, BufferedImage.TYPE_INT_RGB), context);
      frames++;
    } while (sight.closingIn() && frames < 100);
    assertTrue(frames > 5 && frames < 25, "frames closing in: " + frames);
  }

  @Test
  void whatWasGatheredByOtherCellsIsForgotten() {
    Sighting.known(Certainty.SEARCHING, false);
    Sighting.cells(0x5B98, 0x5B99, 0x6000);
    walked();
    assertTrue(sight.framesPlayed() > 30);
    long before = Sighting.generation();
    Sighting.cells(0x5B98, 0x5B99, 0x6000);
    assertEquals(before, Sighting.generation(), "the same cells");
    Sighting.cells(0xE3BA, 0xE3B6, 0x6000);
    assertTrue(Sighting.all().isEmpty());
    assertTrue(Sighting.heat().isEmpty());
    Sighting.at(frame++, 20, 90, 8, 16, 9);
    sight.apply(new BufferedImage(1024, 768, BufferedImage.TYPE_INT_RGB), context);
    assertEquals(1, sight.framesPlayed());
    assertEquals(1, sight.roomsGoneInto());
  }

  @Test
  void aNewGameIsLookedForAgain() {
    Sighting.known(Certainty.SURE, true);
    Sighting.lost();
    assertEquals(Certainty.SEARCHING, Sighting.certainty());
    assertFalse(Sighting.isSteady());
  }

  @Test
  void withNoPlaceSeenNothingIsDrawn() {
    Sighting.known(Certainty.SEARCHING, false);
    BufferedImage window = new BufferedImage(1024, 768, BufferedImage.TYPE_INT_RGB);
    sight.apply(window, context);
    assertTrue(Arrays.stream(window.getRGB(0, 0, 1024, 768, null, 0, 1024)).allMatch(rgb -> rgb == 0xff000000));
  }
}
