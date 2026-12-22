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

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Complemented;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Recording;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Spec256Tags;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Stretch;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Tagged;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Zone;
import com.fpetrola.z80.method.colour.Box;
import com.fpetrola.z80.method.colour.Track;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.IntSummaryStatistics;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * A real recording, Three Weeks in Paradise: the zone of the player's sprite (B700-BAFF, as the prototype found it in
 * one run of 1 KB zones) reaches - complemented, as the game draws it - the screen as a box of the player's size, and that box moves. Needs the recording in
 * {@code ~/detodo/spectrum/rzx-top}; elsewhere it is skipped.
 */
@Tag("games")
class TagsOfARecordingTest {
  private static final File THREE_WEEKS = new File(System.getenv("HOME"), "detodo/spectrum/rzx-top/5239/threeweeks.rzx");
  private static final Zone PLAYER = new Zone(0xB700, 0xBB00);

  @TempDir
  Path work;

  /** A session on the recording, as the producer asks for one. */
  private static class Session implements Recording {
    private final RzxSession session;

    Session(File recording) {
      session = RzxSession.open(recording).quiet();
    }

    @Override
    public Speccy machine() {
      return session.getSpeccy();
    }

    @Override
    public void colouredBy(Path colours) {
      session.besideOf(colours.toString());
    }

    @Override
    public boolean playFrame() {
      return session.playFrame();
    }
  }

  private static final File RENEGADE = new File(System.getenv("HOME"), "detodo/spectrum/rzx-top/4082/renegade.rzx");

  private static List<Box> boxesOf(Track track) {
    List<Box> boxes = new ArrayList<>();
    if (track != null) track.eachBox((frame, box) -> boxes.add(box));
    return boxes;
  }

  private static String said(Tagged tagged) {
    StringBuilder said = new StringBuilder();
    tagged.boxes().eachTrack((tag, track) -> track.eachBox((frame, box) -> said.append(tag).append(' ').append(frame).append(' ').append(box).append('\n')));
    return said.append(tagged.unread()).toString();
  }

  @Test
  void thePlayersSpriteIsABoxThatMovesAcrossTheScreen() {
    assumeTrue(THREE_WEEKS.isFile(), "needs " + THREE_WEEKS);
    List<Zone> zones = new Zone(0x9F00, 0xBF00).slices(1024);
    long started = System.nanoTime();
    Tagged tagged;
    try (Spec256Tags tags = new Spec256Tags(() -> new Session(THREE_WEEKS), work, 1)) {
      tagged = tags.boxesOf(zones, new Stretch(1500, 2500));
    }
    System.out.printf("Three Weeks, 8 zones, 2500 frames (1000 read): %.1f s, unread pixels in %d frames%n",
        (System.nanoTime() - started) / 1e9, tagged.unread().size());

    List<Box> player = boxesOf(tagged.of(new Complemented(PLAYER)));
    assertTrue(player.size() > 500, "the player is on the screen most of the stretch: " + player.size() + " frames");
    long sized = player.stream().filter(box -> width(box) >= 16 && width(box) <= 40 && height(box) >= 24 && height(box) <= 40).count();
    assertTrue(sized > player.size() * 0.6, "mostly the player's size, 24 by 32: " + sized + " of " + player.size());
    IntSummaryStatistics lefts = player.stream().mapToInt(Box::left).summaryStatistics();
    assertTrue(lefts.getMax() - lefts.getMin() >= 64, "and it walks across the screen: from x " + lefts.getMin() + " to " + lefts.getMax());
  }

  private static int width(Box box) {
    return box.right() - box.left() + 1;
  }

  private static int height(Box box) {
    return box.bottom() - box.top() + 1;
  }

  @Test
  void runsOnRecordingsOfTheirOwnInParallelAnswerAsOneAfterAnother() {
    assumeTrue(THREE_WEEKS.isFile(), "needs " + THREE_WEEKS);
    List<Zone> zones = new Zone(0xA700, 0xE700).slices(1024);
    Tagged one, other;
    try (Spec256Tags alone = new Spec256Tags(() -> new Session(THREE_WEEKS), work.resolve("alone"), 1);
         Spec256Tags together = new Spec256Tags(() -> new Session(THREE_WEEKS), work.resolve("together"), 2)) {
      one = alone.boxesOf(zones, new Stretch(2000, 2200));
      long started = System.nanoTime();
      other = together.boxesOf(zones, new Stretch(2000, 2200));
      System.out.printf("Three Weeks, 16 zones in 2 runs on 2 threads, 2200 frames: %.1f s%n", (System.nanoTime() - started) / 1e9);
    }

    assertNotNull(other.of(new Complemented(PLAYER)), "the player is there");
    assertEquals(said(one), said(other), "two machines at a time share nothing");
  }

  /**
   * A 128K recording, every bank tagged at C000 as well: Renegade. It plays on its paging, the bank shown is read - 5
   * here all along; no recording at hand shows bank 7 - and the zone of the sprites at 9400 (found by a run of 1 KB
   * zones over 4000-BFFF) is on the screen, as it is and complemented.
   */
  @Test
  void a128KRecordingIsTaggedInEveryBank() {
    assumeTrue(RENEGADE.isFile(), "needs " + RENEGADE);
    Zone player = new Zone(0x9400, 0x9800);
    List<Zone> zones = new ArrayList<>(List.of(player));
    for (int bank : new int[]{0, 1, 3, 4, 6, 7}) zones.add(new Zone(0xC000, 0x10000).inBank(bank));
    long started = System.nanoTime();
    Tagged tagged;
    int[] shown = new int[8];
    try (Spec256Tags tags = new Spec256Tags(() -> new Session(RENEGADE) {
      @Override
      public boolean playFrame() {
        boolean played = super.playFrame();
        shown[machine().banks.shown().pageNum]++;
        return played;
      }
    }, work, 1)) {
      tagged = tags.boxesOf(zones, new Stretch(2000, 2500));
    }
    System.out.printf("Renegade 128K, 7 zones, 2500 frames: %.1f s; frames shown from bank 5: %d, bank 7: %d%n",
        (System.nanoTime() - started) / 1e9, shown[5], shown[7]);

    assertEquals(2500, java.util.Arrays.stream(shown).sum(), "one run, played to the end of the stretch");
    assertEquals(2500, shown[5] + shown[7], "every frame shown from bank 5 or 7");
    assertTrue(boxesOf(tagged.of(player)).size() > 400, "the sprites are there");
    assertTrue(boxesOf(tagged.of(new Complemented(player))).size() > 400, "complemented too");
    assertNotNull(tagged.of(new Zone(0xC000, 0x10000).inBank(3)), "and bank 3, paged at C000, is tagged");
  }
}
