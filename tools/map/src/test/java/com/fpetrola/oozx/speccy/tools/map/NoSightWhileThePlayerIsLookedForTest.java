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

import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.z80.analysis.PlayerByTrial;
import com.fpetrola.z80.method.DrawnAt;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.List;
import java.util.OptionalInt;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Until the search by trial answers, or ends without an answer, nothing the screen says of the player is shown: in Bongo it
 * takes the cells the player and the enemies are drawn by, and the sight leaps from one to another.
 */
class NoSightWhileThePlayerIsLookedForTest {
  private static final int X = 0x5E5F, Y = 0x5E60, DRAWN = 0x68F8;

  @AfterEach
  void forget() {
    Sighting.lost();
  }

  private static KeysFollowed keys(OptionalInt x, OptionalInt y) {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    DrawnAt drawn = new DrawnAt(1, 0, 0);
    keys.answered(new PlayerByTrial.Answer(x, y, drawn, drawn, 1, "", x.isEmpty() ? List.of() : List.of(x.getAsInt())), 3000);
    return keys;
  }

  private static final OptionalInt NONE = OptionalInt.empty();

  /** Before the frames it takes, while it is done, and between one search and the next, until as much as there is to look at was. */
  @Test
  void theSearchEndsWhenTheMostWasLookedAt() {
    assertFalse(KeysFollowed.finished(0, false));
    assertFalse(KeysFollowed.finished(3000, true));
    assertFalse(KeysFollowed.finished(3000, false));
    assertFalse(KeysFollowed.finished(KeysFollowed.MOST, true), "the last one is still being done");
    assertTrue(KeysFollowed.finished(KeysFollowed.MOST, false));
  }

  @Test
  void theScreensPlayerWaitsForTheSearch() {
    KeysFollowed before = new KeysFollowed(null, true, () -> null), nothing = keys(NONE, NONE);
    assertTrue(LiveMap.waits(before, false, DRAWN));
    assertTrue(LiveMap.waits(nothing, false, DRAWN), "it is to be looked for again");
    assertFalse(LiveMap.waits(nothing, true, DRAWN));
  }

  /** It takes half a minute and grows with what was played: the answer would wait for it. */
  @Test
  void theScreenIsNotAskedUntilItCounts() {
    KeysFollowed before = new KeysFollowed(null, true, () -> null);
    assertFalse(LiveMap.asksTheScreen(before, false));
    assertTrue(LiveMap.asksTheScreen(before, true), "the search ended with no player");
    assertFalse(LiveMap.asksTheScreen(keys(OptionalInt.of(X), OptionalInt.of(Y)), false));
    assertTrue(LiveMap.asksTheScreen(keys(OptionalInt.of(X), NONE), false), "the Y may be the screen's");
    assertTrue(LiveMap.asksTheScreen(new KeysFollowed(null), false), "the old way, always");
  }

  /** At full speed much more was played by the time it begins, and the answer would take as much longer. */
  @Test
  void theFirstSearchLooksAtFewFramesHoweverManyWerePlayed() {
    assertEquals(KeysFollowed.FIRST, KeysFollowed.toLookAt(true, 14000, 0));
    assertEquals(3000, KeysFollowed.toLookAt(true, 3000, 0));
    assertEquals(14000, KeysFollowed.toLookAt(true, 14000, 3000));
    assertEquals(KeysFollowed.MOST, KeysFollowed.toLookAt(true, 40000, 3000));
    assertEquals(40000, KeysFollowed.toLookAt(false, 40000, 0), "the old way, all of it");
  }

  @Test
  void theOldWayWaitsForNothing() {
    assertFalse(LiveMap.waits(new KeysFollowed(null), false, DRAWN));
  }

  /** Bolalela's: an X without a Y is shown when the screen has that X, and otherwise when the search ends. */
  @Test
  void theXAloneIsNotWaitedForEver() {
    KeysFollowed alone = keys(OptionalInt.of(X), NONE);
    assertFalse(LiveMap.waits(alone, false, X), "the screen says the Y of that X");
    assertTrue(LiveMap.waits(alone, false, DRAWN), "the screen says another");
    assertFalse(LiveMap.waits(alone, true, DRAWN));
  }

  @Test
  void theScreensPlayerIsToldDoubtful() {
    assertEquals("the screen, doubtful: version 4 found no player", LiveMap.byTheScreen(keys(NONE, NONE)));
    assertEquals("the screen, doubtful: version 4 says the X is 5E5F and not the Y", LiveMap.byTheScreen(keys(OptionalInt.of(X), NONE)));
    assertEquals("the screen, doubtful: the cells of version 4 cannot be read", LiveMap.byTheScreen(keys(OptionalInt.of(X), OptionalInt.of(Y))));
    assertEquals("the screen", LiveMap.byTheScreen(new KeysFollowed(null)));
  }

  @Test
  void betweenOneSearchAndTheNextItSaysWhen() {
    assertEquals("; looked for again at 6000 frames", KeysFollowed.next(3000));
    assertEquals("; looked for again at 15000 frames", KeysFollowed.next(12000));
    assertEquals("", KeysFollowed.next(KeysFollowed.MOST));
    assertEquals("", KeysFollowed.next(0));
  }

  @Test
  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  void nothingIsSeenNorMappedMeanwhile() {
    RzxSession session = Mapping.open(DizzyIsMappedTest.RECORDING);
    LiveMap live = new LiveMap(session.getSpeccy(), new LiveMap.Twins() {
    });
    try {
      for (int frame = 0; frame < 4000 && session.playFrame(); frame++) {
      }
      live.leapAgain();
      for (int frame = 0; frame < 50 && session.playFrame(); frame++) {
      }
      assertTrue(live.looking());
      assertEquals(0, live.timesTheScreenWasAsked());
      assertNull(Sighting.map());
      assertNull(live.leaps());
      assertTrue(Sighting.all().isEmpty());
      MapFound found = live.found();
      assertEquals("looking for the player", found.foundBy());
      assertEquals("", found.playerX());
      assertEquals(0, found.rooms());
      assertFalse(found.playerKnown());
      assertTrue(live.leapsTold().startsWith("looking for the player"), live.leapsTold());
    } finally {
      live.stop();
      session.release();
    }
  }
}
