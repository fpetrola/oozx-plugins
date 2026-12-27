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

import java.awt.geom.PathIterator;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The faint paths of a room, made as the player goes, and the curve they are smoothed with. */
class ThePathsInARoomTest {
  @AfterEach
  void forget() {
    Sighting.lost();
    Sighting.pictured(256, 192);
  }

  @Test
  void smoothKeepsTheEndsAndCutsTheCorners() {
    List<double[]> curve = PlayerSight.smooth(List.of(new double[]{0, 0}, new double[]{40, 0}, new double[]{40, 40}));
    assertArrayEquals(new double[]{0, 0}, curve.get(0), 1e-9);
    assertArrayEquals(new double[]{40, 40}, curve.get(curve.size() - 1), 1e-9);
    for (double[] at : curve)
      assertFalse(at[0] == 40 && at[1] == 0, "the corner is cut");
  }

  @Test
  void smoothJoinsStepsCloserThanFourPixels() {
    List<double[]> places = new ArrayList<>();
    for (int x = 0; x <= 10; x++)
      places.add(new double[]{x, 0});
    // kept: 0, 4, 8 and the last, 10; then three rounds of corners: 2 + 2 * 3 = 8, 2 + 2 * 7 = 16, 2 + 2 * 15 = 32
    assertEquals(32, PlayerSight.smooth(places).size());
  }

  @Test
  void smoothCarriesWhatElseThePlacesHold() {
    List<double[]> curve = PlayerSight.smooth(List.of(new double[]{0, 0, 1}, new double[]{40, 0, 0.5}, new double[]{40, 40, 0}));
    assertEquals(3, curve.get(1).length);
  }

  private static int segments(java.awt.Shape line) {
    int count = 0;
    for (PathIterator it = line.getPathIterator(null); !it.isDone(); it.next())
      count++;
    return count;
  }

  @Test
  void whatIsBehindIsKeptAndOnlyLetGoWhenThereAreTooManyPlaces() {
    RoomPaths paths = new RoomPaths(4000, 40);
    for (int at = 0; at < RoomPaths.PIECE * 3; at++)
      paths.went(at % 200, at / 200 * 5, false);
    java.awt.geom.Path2D.Double kept = paths.kept();
    paths.went(1, 1, false);
    assertSame(kept, paths.kept(), "one more place does not make the line again");
    for (int at = 0; at < 10000; at++)
      paths.went(at * 5 % 250, at / 50 % 190, false);
    assertTrue(paths.places() <= 4000 + 2 * RoomPaths.PIECE, "no more than the places remembered: " + paths.places());
  }

  @Test
  void aLeapBreaksTheLine() {
    RoomPaths paths = new RoomPaths(4000, 40);
    for (int x = 0; x < 40; x += 5)
      paths.went(x, 10, false);
    for (int x = 200; x < 240; x += 5)
      paths.went(x, 10, false);
    int moves = 0;
    java.awt.geom.Path2D.Double kept = paths.kept();
    for (PathIterator it = kept.getPathIterator(null); !it.isDone(); it.next())
      if (it.currentSegment(new double[6]) == PathIterator.SEG_MOVETO)
        moves++;
    assertEquals(1, moves, "the first piece kept on its own");
    assertNotNull(paths.walking());
    assertTrue(segments(kept) > 1);
  }

  /** How long the sight takes a frame, in milliseconds, with four thousand places in the room and these knobs off. */
  static double millisAFrame(String... off) {
    Sighting.lost();
    Sighting.pictured(320, 236);
    Sighting.known(Certainty.SURE, true);
    PlayerSight sight = new PlayerSight();
    for (com.fpetrola.oozx.speccy.screen.Knob knob : sight.knobs())
      if (java.util.Arrays.asList(off).contains(knob.key()))
        knob.set(false);
    ScreenContext context = new ScreenContext();
    BufferedImage window = new BufferedImage(960, 708, BufferedImage.TYPE_INT_RGB);
    java.util.Random random = new java.util.Random(1);
    double x = 128, y = 96;
    int frame = 0;
    long took = 0;
    int measured = 200;
    for (; frame < 4500 + measured; frame++) {
      x = Math.max(8, Math.min(240, x + random.nextInt(7) - 3));
      y = Math.max(8, Math.min(170, y + random.nextInt(7) - 3));
      Sighting.at(frame, (int) x, (int) y, 8, 16, 3);
      long from = System.nanoTime();
      sight.apply(window, context);
      if (frame >= 4500)
        took += System.nanoTime() - from;
    }
    return took / 1e6 / measured;
  }

  @Test
  @org.junit.jupiter.api.Timeout(300)
  void drawingThePathsOfFourThousandPlacesTakesUnderFiveMillisecondsAFrame() {
    if (Boolean.getBoolean("sight.parts"))
      for (String off : new String[]{"player.trail", "player.sight", "player.card", "player.rulers", "player.heading", "player.explored", "player.unknown"})
        System.out.printf("without %s: %.2f ms%n", off, millisAFrame(off));
    double all = millisAFrame(), without = millisAFrame("player.paths");
    System.out.printf("the sight with 4000 places in the room: %.2f ms a frame, %.2f of them the paths%n", all, all - without);
    assertTrue(all - without < 5, "the paths took " + (all - without) + " ms a frame");
  }
}
