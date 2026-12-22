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

import com.fpetrola.oozx.speccy.devices.spec256.tags.Spec256ColouredBoxes;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Zone;
import com.fpetrola.z80.method.colour.PlayerCells;
import com.fpetrola.z80.method.colour.ZoneTag;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Real recordings, a short stretch and only the eight zones of 1 KB around the player's sprite (one run of Spec256, as the
 * prototype found them): the original cells of the player win over their copies. Three Weeks in Paradise: 6CB6/6CB7 over 6CBF;
 * Draconus: ED80/ED81 over 63BD/63BC. Needs the recordings in {@code ~/detodo/spectrum/rzx-top}; elsewhere it is skipped.
 */
@Tag("games")
@Timeout(value = 5, unit = TimeUnit.MINUTES)
class TheColoursTellThePlayersCellsTest {
  private static final File TOP = new File(System.getenv("HOME"), "detodo/spectrum/rzx-top");

  @TempDir
  Path kept;

  private PlayerCells.Answer<ZoneTag> answerOf(File recording, Zone around, int from, int to) {
    return answerOf(recording, new Spec256ColouredBoxes(around.slices(1024), 1), "8 zones", from, to);
  }

  private PlayerCells.Answer<ZoneTag> answerOf(File recording, Spec256ColouredBoxes answerer, String zones, int from, int to) {
    assumeTrue(recording.isFile(), "needs " + recording);
    long started = System.nanoTime();
    ByColour colours = new ByColour(() -> List.of(answerer), new ReplayedRecording(), new ColourCache(kept));
    PlayerCells.Answer<ZoneTag> answer = colours.find(recording, recording.getName(), from, to, Set.of()).orElseThrow();
    System.out.printf("%s, %s, frames %d-%d: %.1f s; %s%n", recording.getName(), zones, from, to, (System.nanoTime() - started) / 1e9, answer);
    return answer;
  }

  @Test
  void threeWeeksInParadise() {
    PlayerCells.Answer<ZoneTag> answer = answerOf(new File(TOP, "5239/threeweeks.rzx"), new Zone(0x9F00, 0xBF00), 1500, 2500);
    assertEquals(0x6CB6, answer.x(), answer.toString());
    assertTrue(answer.xTies().contains(0x6CBF), "the copy 6CBF was a tie: " + answer);
    assertEquals(0x6CB7, answer.y(), answer.toString());
  }

  /**
   * X: ED80 and 63BD fit the box about as well and ED80 changes first. Y: ED81 and 63BC tie; 63BC bobs with the drawn box, ED81
   * stays, and a bob within the fit's tolerance is no step to follow, so ED81 is the one that never stops following.
   */
  @Test
  void draconus() {
    PlayerCells.Answer<ZoneTag> answer = answerOf(new File(TOP, "1484/draconus.rzx"), new Zone(0x7B00, 0x9B00), 1500, 2500);
    assertEquals(0xED80, answer.x(), answer.toString());
    assertTrue(answer.xTies().contains(0x63BD), "63BD was a tie: " + answer);
    assertEquals(0xED81, answer.y(), answer.toString());
  }

  /**
   * As the live map asks it: the whole RAM in 48 zones of 1 KB, six runs on one thread. Draconus's sprite is split between two
   * zones then (8000-8400 wins) and the box is off more often: 63BD fits 0.72 of the frames and ED80 0.69, still a tie, and ED80
   * changes first.
   */
  @Test
  void draconusOverTheWholeRam() {
    PlayerCells.Answer<ZoneTag> answer = answerOf(new File(TOP, "1484/draconus.rzx"), new Spec256ColouredBoxes(), "48 zones", 1500, 2500);
    assertEquals(0xED80, answer.x(), answer.toString());
    assertTrue(answer.xTies().contains(0x63BD), "63BD was a tie: " + answer);
    assertTrue(answer.yTies().contains(0xED81), "ED81 reached the tie break: " + answer);
  }
}
