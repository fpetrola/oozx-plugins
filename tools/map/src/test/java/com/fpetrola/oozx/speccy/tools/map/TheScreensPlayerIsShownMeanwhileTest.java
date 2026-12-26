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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Until the search by trial answers, what the screen says of the player is shown as soon as it is known and told to be for now;
 * the answer takes its place without waiting for the screen, and with no answer to read the screen's stays, in doubt.
 */
class TheScreensPlayerIsShownMeanwhileTest {
  private static final int X = 0x5E5F, Y = 0x5E60;

  @AfterEach
  void forget() {
    Sighting.lost();
  }

  private static KeysFollowed keys(OptionalInt x, OptionalInt y) {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(answer(x, y), 3000);
    return keys;
  }

  private static PlayerByTrial.Answer answer(OptionalInt x, OptionalInt y) {
    return new PlayerByTrial.Answer(x, y, DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", x.isEmpty() ? List.of() : List.of(x.getAsInt()));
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
  void howTheScreensPlayerIsTold() {
    KeysFollowed nothing = keys(NONE, NONE), alone = keys(OptionalInt.of(X), NONE), both = keys(OptionalInt.of(X), OptionalInt.of(Y));
    assertEquals("the screen, for now", LiveMap.byTheScreen(new KeysFollowed(null, true, () -> null), X, false, true));
    assertEquals("the screen, for now", LiveMap.byTheScreen(nothing, X, false, true), "it is to be looked for again");
    assertEquals("the screen, for now", LiveMap.byTheScreen(both, X, false, true), "the answer is not read yet");
    assertEquals("the screen, doubtful: version 4 found no player", LiveMap.byTheScreen(nothing, X, true, true));
    assertEquals("the screen; version 4 found an X alone, 5E5F", LiveMap.byTheScreen(alone, X + 7, false, true), "Saboteur: no doubt of the screen's");
    assertEquals("version 4 the X, sure; the screen the Y", LiveMap.byTheScreen(alone, X, false, true));
    assertEquals("the screen, doubtful: the cells of version 4 cannot be read", LiveMap.byTheScreen(both, X, false, false));
    assertEquals("the screen", LiveMap.byTheScreen(new KeysFollowed(null), X, false, true));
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
  void theScreensIsSeenUntilTheAnswerTakesItsPlace() {
    RzxSession session = Mapping.open(DizzyIsMappedTest.RECORDING);
    LiveMap live = new LiveMap(session.getSpeccy(), new LiveMap.Twins() {
    });
    try {
      play(session, 2900);
      live.leapByTheScreen();
      play(session, 50);
      MapFound found = live.found();
      assertEquals("the screen, for now", found.foundBy());
      assertNotNull(Sighting.map());
      assertFalse(Sighting.all().isEmpty());
      assertTrue(Sighting.isForNow());

      live.keys.answered(answer(OptionalInt.of(X), NONE), 3000);
      live.leapAgain();
      assertEquals(found.playerX() + "/" + found.playerY(), live.found().playerX() + "/" + live.found().playerY(), "an X without its Y takes nothing's place");
      assertEquals("the screen; version 4 found an X alone, 5E5F", live.found().foundBy());

      live.keys.answered(answer(OptionalInt.of(Integer.parseInt(found.playerX(), 16)), OptionalInt.of(Integer.parseInt(found.playerY(), 16))), 3000);
      live.leapByTrial();
      assertEquals("version 4, sure", live.found().foundBy());
      assertFalse(Sighting.isForNow());
      LeapMap byTrial = live.leaps();
      live.leapByTheScreen();
      assertSame(byTrial, live.leaps(), "the screen is not asked any more");
      assertEquals("version 4, sure", live.found().foundBy());
    } finally {
      live.stop();
      session.release();
    }
  }

  private static void play(RzxSession session, int frames) {
    for (int frame = 0; frame < frames && session.playFrame(); frame++) {
    }
  }
}
