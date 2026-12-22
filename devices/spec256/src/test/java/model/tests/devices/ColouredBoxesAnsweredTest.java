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
package model.tests.devices;

import com.fpetrola.oozx.speccy.devices.spec256.tags.Spec256ColouredBoxes;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Zone;
import com.fpetrola.z80.method.colour.BoxesByTag;
import com.fpetrola.z80.method.colour.ColouredBoxes;
import com.fpetrola.z80.method.colour.Track;
import com.fpetrola.z80.method.colour.ZoneTag;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;
import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Spec256 answers the role of the boxes by colour, for whoever finds it among the plugins - the live map, which does not know
 * Spec256 - given only the recording's file: the zones of the RAM, each as itself and complemented.
 */
class ColouredBoxesAnsweredTest {
  private static final File THREE_WEEKS = new File(System.getenv("HOME"), "detodo/spectrum/rzx-top/5239/threeweeks.rzx");

  @Test
  void spec256IsFoundAnsweringTheRole() {
    List<ColouredBoxes> found = ServiceLoader.load(ColouredBoxes.class).stream().map(ServiceLoader.Provider::get).toList();
    assertTrue(found.stream().anyMatch(Spec256ColouredBoxes.class::isInstance), "found: " + found);
  }

  @Test
  @Tag("games")
  void theBoxesOfARecordingFileAreSaidByTheirZone() {
    assumeTrue(THREE_WEEKS.isFile(), "needs " + THREE_WEEKS);
    long started = System.nanoTime();
    BoxesByTag<ZoneTag> boxes = new Spec256ColouredBoxes(new Zone(0x9F00, 0xBF00).slices(1024), 1).of(THREE_WEEKS, 1500, 2500);
    System.out.printf("Three Weeks by file, 8 zones, 2500 frames (1000 read): %.1f s%n", (System.nanoTime() - started) / 1e9);
    Track player = boxes.trackOf(new ZoneTag(0xB700, 0xBB00, ZoneTag.AT_THE_START, true));
    StringBuilder tags = new StringBuilder();
    boxes.eachTrack((tag, track) -> tags.append(tag).append(' ').append(track.frames()).append("; "));
    assertNotNull(player, "the player's sprite, complemented: " + tags);
    assertTrue(player.frames() > 500, "on the screen most of the stretch: " + player.frames());
  }
}
