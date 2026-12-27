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

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

/** The slide between rooms: when it starts, which way, and that it comes to rest. */
class TheRoomSlidesTest {
  @AfterEach
  void forget() {
    Sighting.lost();
    Sighting.pictured(256, 192);
  }

  @Test
  void theSpringComesToRestInTheFramesAskedForWithNoOvershootAtEveryKnobValue() {
    for (int frames = 6; frames <= 60; frames++) {
      double before = 0;
      for (int gone = 1; gone <= frames; gone++) {
        double eased = RoomSlide.eased(gone, frames);
        assertTrue(eased >= before, "never goes back, " + frames + " frames, at " + gone);
        assertTrue(eased <= 1, "never past the end, " + frames + " frames, at " + gone);
        before = eased;
      }
      assertEquals(1, RoomSlide.eased(frames, frames), "at rest when the frames are up, " + frames);
      assertTrue(RoomSlide.eased(frames - 1, frames) > 0.99, "nearly there a frame before, " + frames);
      assertTrue(RoomSlide.eased(1, frames) < 0.5, "starts slowly, " + frames);
    }
  }

  private static Sighting.Seen seen(int left, int top) {
    return new Sighting.Seen(0, left, top, 8, 16, 1);
  }

  @Test
  void fallingOutOfAZoneOfJetSetWillyGoesDown() {
    int[] play = {0, 0, 256, 128};
    assertEquals(3, RoomSlide.side(seen(120, 110), play));
  }

  @Test
  void fallingOutByTheLeftWallStillGoesDown() {
    int[] play = {0, 0, 256, 128};
    assertEquals(3, RoomSlide.side(seen(4, 112), play));
  }

  @Test
  void walkingOutByASideGoesThatWay() {
    int[] play = {0, 0, 256, 128};
    assertEquals(0, RoomSlide.side(seen(0, 60), play));
    assertEquals(1, RoomSlide.side(seen(248, 60), play));
    assertEquals(2, RoomSlide.side(seen(120, 0), play));
    assertEquals(-1, RoomSlide.side(seen(120, 60), play), "carried from the middle");
  }

  @Test
  void theSidesAreMeasuredInTheZoneNotTheScreen() {
    int[] play = {16, 8, 224, 128};
    assertEquals(3, RoomSlide.side(seen(120, 120), play));
    assertEquals(0, RoomSlide.side(seen(16, 60), play));
  }

  @Test
  void withNoMapFollowingTheGameNothingIsDoneNorKept() {
    RoomSlide slide = new RoomSlide();
    ScreenContext context = new ScreenContext();
    BufferedImage screen = new BufferedImage(256, 192, BufferedImage.TYPE_INT_RGB);
    assertSame(screen, slide.apply(screen, context));
    assertFalse(slide.sliding());
  }

  private final RoomSlide slide = new RoomSlide();
  private final ScreenContext context = new ScreenContext();
  private final BufferedImage screen = new BufferedImage(256, 192, BufferedImage.TYPE_INT_RGB);
  private int frame;

  /** The player by the right side of room 1 a while, and then in room 2 by the left: whether that slides. */
  private boolean slidesOnTheWayOut() {
    byTheRightOfRoomOne();
    return slidesInto(0, 2);
  }

  private void byTheRightOfRoomOne() {
    for (int still = 0; still < 5; still++) {
      Sighting.at(frame++, 240, 60, 8, 16, 1);
      slide.apply(screen, context);
    }
  }

  private boolean slidesInto(int left, int room) {
    Sighting.at(frame++, left, 60, 8, 16, room);
    return slide.apply(screen, context) != screen;
  }

  @Test
  void whileThePlayerIsLookedForNothingSlides() {
    Sighting.known(Certainty.SEARCHING, false);
    assertFalse(slidesOnTheWayOut());
    assertFalse(slide.sliding());
  }

  @Test
  void anAnswerToCheckSlidesOnlyOnceItIsSteady() {
    Sighting.known(Certainty.TO_CHECK, false);
    assertFalse(slidesOnTheWayOut());
    Sighting.known(Certainty.TO_CHECK, true);
    assertTrue(slidesOnTheWayOut());
  }

  @Test
  void aSureAnswerSlides() {
    Sighting.known(Certainty.SURE, true);
    assertTrue(slidesOnTheWayOut());
  }

  @Test
  void gettingSureIsNotAWayOut() {
    Sighting.known(Certainty.SEARCHING, false);
    byTheRightOfRoomOne();
    Sighting.known(Certainty.SURE, true);
    assertFalse(slidesInto(0, 2));
    assertFalse(slide.sliding());
  }

  @Test
  void theCellsBeingOthersIsNotAWayOut() {
    Sighting.known(Certainty.SURE, true);
    Sighting.cells(0x5B98, 0x5B99, 0x6000);
    byTheRightOfRoomOne();
    Sighting.cells(0xE3BA, 0xE3B6, 0x6000);
    assertFalse(slidesInto(0, 2));
    byTheRightOfRoomOne();
    Sighting.cells(0xE3BA, 0xE3B6, 0x7000);
    assertFalse(slidesInto(0, 2), "the room kept elsewhere: its numbers are others");
  }

  @Test
  void aSlideIsCutWhenItIsNoLongerSure() {
    Sighting.known(Certainty.SURE, true);
    assertTrue(slidesOnTheWayOut());
    Sighting.known(Certainty.TO_CHECK, false);
    assertFalse(slidesInto(0, 2), "the screen as it is");
    assertFalse(slide.sliding());
  }

  @Test
  void aSlideStartsWhenTheRoomChangesAndEndsInTheFramesAskedFor() {
    Sighting.known(Certainty.SURE, true);
    RoomSlide slide = new RoomSlide();
    ScreenContext context = new ScreenContext();
    BufferedImage screen = new BufferedImage(256, 192, BufferedImage.TYPE_INT_RGB);
    int frame = 0;
    for (; frame < 5; frame++) {
      Sighting.at(frame, 240, 60, 8, 16, 1);
      slide.apply(screen, context);
    }
    Sighting.at(frame++, 0, 60, 8, 16, 2);
    assertNotSame(screen, slide.apply(screen, context));
    assertTrue(slide.sliding());
    int more = 0;
    while (slide.sliding() && more < 100) {
      Sighting.at(frame++, 0, 60, 8, 16, 2);
      slide.apply(screen, context);
      more++;
    }
    assertFalse(slide.sliding(), "comes to rest");
    assertEquals(23, more, "about the 24 frames asked for");
  }
}
