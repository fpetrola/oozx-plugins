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
import com.fpetrola.z80.method.DrawnInAMap;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.PlayerAndRoom;
import com.fpetrola.z80.method.techniques.PlayerPosition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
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

  /** The screen's, once it is settled, is better than a Y taken as the last resort; until then that one is shown. */
  @Test
  void aYOfLastResortTakesThePlaceOnlyOfAScreenThatIsNotSettled() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null), passed = keys(OptionalInt.of(X), OptionalInt.of(Y));
    keys.answered(new PlayerByTrial.Answer(OptionalInt.of(X), OptionalInt.of(Y), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 3, "", List.of(X), Set.of(PlayerByTrial.Doubt.LAST_RESORT), PlayerByTrial.Way.USUAL), 3000);
    PlayerAndRoom settled = told(X, true, 0x7184), doubtful = told(X, false, 0x7184);
    assertTrue(LiveMap.leftToTheScreen(keys, settled));
    assertFalse(LiveMap.leftToTheScreen(keys, doubtful));
    assertFalse(LiveMap.leftToTheScreen(keys, null));
    assertFalse(LiveMap.leftToTheScreen(passed, settled), "a Y that passed is taken over any");
    assertEquals("the screen; version 4 found 5E5F and, as a last resort, 5E60", LiveMap.byTheScreen(keys, X, false, true));
  }

  /** The search has the processor to itself most of the time, and a wrong answer for now is not left long. */
  @Test
  void onceShownTheScreenRestsWhileTheSearchGoesOn() {
    assertEquals(500, LiveMap.rest(false, true, 9000), "nothing to see yet");
    assertEquals(500, LiveMap.rest(true, false, 9000), "nobody to leave the processor to");
    assertEquals(6000, LiveMap.rest(true, true, 2000));
    assertEquals(500, LiveMap.rest(true, true, 10));
    assertEquals(15000, LiveMap.rest(true, true, 20000));
  }

  @Test
  void whatIsSettledIsNotLeftForWhatIsNotUntilTheSearchEnds() {
    PlayerAndRoom settled = told(X, true, 0x7184), other = told(X + 1, true, 0x7184), doubtful = told(Y, false), unsure = told(Y, false, 0x7184);
    assertSame(settled, LiveMap.keepingTheSettled(settled, doubtful, false));
    assertSame(settled, LiveMap.keepingTheSettled(settled, null, false));
    assertSame(other, LiveMap.keepingTheSettled(settled, other, false));
    assertSame(unsure, LiveMap.keepingTheSettled(doubtful, unsure, false));
    assertSame(doubtful, LiveMap.keepingTheSettled(null, doubtful, false));
    assertSame(doubtful, LiveMap.keepingTheSettled(settled, doubtful, true), "nothing else is to come");
  }

  private static PlayerAndRoom told(int x, boolean sure, int... room) {
    return new PlayerAndRoom(new PlayerPosition.Kept() {
      public int xCell() {
        return x;
      }

      public int yCell() {
        return x + 1;
      }

      public int[] box(int column, int row) {
        return new int[]{column, 1, row, 8};
      }

      public int[] trail(Timeline timeline, boolean ofTheRow) {
        return new int[0];
      }
    }, room, sure);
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
      assertEquals(Certainty.SEARCHING, Sighting.certainty());
      assertFalse(Sighting.isSteady());

      live.leapByTheScreen();
      int asked = live.timesTheScreenWasAsked();
      live.leapByTheScreen();
      assertEquals(asked, live.timesTheScreenWasAsked(), "nothing more was played: it would say the same");
      live.keys.answered(answer(OptionalInt.of(X), NONE), 3000);
      live.leapAgain();
      assertEquals(found.playerX() + "/" + found.playerY(), live.found().playerX() + "/" + live.found().playerY(), "an X without its Y takes nothing's place");
      assertEquals("the screen; version 4 found an X alone, 5E5F", live.found().foundBy());

      live.keys.answered(new PlayerByTrial.Answer(OptionalInt.of(Y), OptionalInt.of(Y), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", List.of(Y),
          Set.of(PlayerByTrial.Doubt.OWN_MAP), PlayerByTrial.Way.USUAL), 3000);
      live.leapAgain();
      assertEquals(found.playerX() + "/" + found.playerY(), live.found().playerX() + "/" + live.found().playerY(), "a place in a map of the game's own that does not agree with the drawing");
      assertEquals("the screen, doubtful: the cells of version 4 cannot be read", live.found().foundBy());
      assertTrue(live.found().search().startsWith("5E60 is a place in a map of the game's own"), live.found().search());

      List<DrawnInAMap.Seen> seen = Collections.nCopies(3, new DrawnInAMap.Seen(0, 0, 16));
      live.keys.answered(new PlayerByTrial.Answer(OptionalInt.of(Y), OptionalInt.of(Y), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", List.of(Y),
          Set.of(PlayerByTrial.Doubt.OWN_MAP), PlayerByTrial.Way.USUAL, new DrawnInAMap(Y, false, 32, 24, seen, seen)), 3000);
      live.leapByTrial();
      assertEquals("5E60/5E60", live.found().playerX() + "/" + live.found().playerY());
      assertEquals("version 4, to check, one place in a map of its own", live.found().foundBy());
      assertEquals(Certainty.TO_CHECK, Sighting.certainty());
      assertTrue(Sighting.heat().isEmpty(), "what was seen by the other cells is forgotten");

      live.keys.answered(answer(OptionalInt.of(Integer.parseInt(found.playerX(), 16)), OptionalInt.of(Integer.parseInt(found.playerY(), 16))), 3000);
      live.leapByTrial();
      assertEquals("version 4, sure", live.found().foundBy());
      assertEquals(Certainty.SURE, Sighting.certainty());
      assertTrue(Sighting.isSteady());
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
