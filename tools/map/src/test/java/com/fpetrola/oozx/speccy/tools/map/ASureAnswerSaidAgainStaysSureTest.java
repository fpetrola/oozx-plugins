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

import com.fpetrola.z80.analysis.PlayerByTrial.Answer;
import com.fpetrola.z80.analysis.PlayerByTrial.Doubt;
import com.fpetrola.z80.analysis.PlayerByTrial.Way;
import com.fpetrola.z80.method.DrawnAt;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/** A longer search finds more cells that pass, a copy or something of the player's: that is no doubt of the ones chosen, when those before were sure and it chose them again. */
class ASureAnswerSaidAgainStaysSureTest {
  private static final int X = 0xC013, Y = 0xC012, OTHER = 0xC067;
  private final KeysFollowed keys = new KeysFollowed(null, true, () -> null);

  @Test
  void othersThatPassedAreToldAndDoNotMakeItLessSure() {
    sureFirst();
    say(X, Y, 7923, Way.USUAL, X, OTHER);
    assertEquals(Certainty.SURE, keys.certainty());
    assertEquals("sure, 2 cells passed: C013 C067", keys.sureness());
    say(X, Y, 15000, Way.USUAL, X, OTHER, 0xC03D);
    assertEquals("sure, 3 cells passed: C013 C067 C03D", keys.sureness(), "and so on");
  }

  @Test
  void oneThatWasNotSureIsNotMadeSureByBeingSaidAgain() {
    say(X, Y, 3000, Way.USUAL, X, OTHER);
    say(X, Y, 7923, Way.USUAL, X, OTHER);
    assertEquals("to check, 2 cells passed: C013 C067", keys.sureness());
    assertEquals(Certainty.TO_CHECK, keys.certainty());
  }

  @Test
  void anyDoubtMakesItLessSure() {
    for (Doubt doubt : EnumSet.allOf(Doubt.class)) {
      KeysFollowed other = new KeysFollowed(null, true, () -> null);
      other.answered(answer(X, OptionalInt.of(Y), Way.USUAL, Set.of(), X), 3000);
      other.answered(answer(X, OptionalInt.of(Y), Way.USUAL, Set.of(doubt), X, OTHER), 7923);
      assertEquals(Certainty.TO_CHECK, other.certainty(), doubt.name());
      other.answered(answer(X, OptionalInt.of(Y), Way.USUAL, Set.of(), X, OTHER), 15000);
      assertEquals(Certainty.TO_CHECK, other.certainty(), doubt + ", and it is not forgotten");
    }
  }

  @Test
  void neitherAnotherCellNorAnotherWayNorAYNotSaidAgain() {
    sureFirst();
    say(X, Y + 5, 7923, Way.USUAL, X, OTHER);
    assertNotEquals(Certainty.SURE, keys.certainty());
    KeysFollowed another = first(), way = first(), alone = first();
    another.answered(answer(OTHER, OptionalInt.of(OTHER - 1), Way.USUAL, Set.of(), X, OTHER), 7923);
    way.answered(answer(X, OptionalInt.of(Y), Way.BY_LAPS, Set.of(), X, OTHER), 7923);
    alone.answered(answer(X, OptionalInt.empty(), Way.USUAL, Set.of(), X, OTHER), 7923);
    for (KeysFollowed each : List.of(another, way, alone)) assertEquals(Certainty.TO_CHECK, each.certainty(), each.sureness());
  }

  /** The X alone is not the two coordinates said again. */
  @Test
  void anXWithNoYIsNotKeptSure() {
    keys.answered(answer(X, OptionalInt.empty(), Way.USUAL, Set.of(), X), 3000);
    keys.answered(answer(X, OptionalInt.empty(), Way.USUAL, Set.of(), X, OTHER), 7923);
    assertEquals("to check, 2 cells passed: C013 C067", keys.sureness());
  }

  @Test
  void withNoMemoryToLookFurtherItIsNoFailureEither() {
    sureFirst();
    say(X, Y, 7923, Way.USUAL, X, OTHER);
    keys.outOfMemory(7923, 15000);
    assertEquals("C013 and C012 in 7923 frames; not looked at past 7923 frames", keys.told());
  }

  private void sureFirst() {
    say(X, Y, 3000, Way.USUAL, X);
    assertEquals("sure", keys.sureness());
  }

  private static KeysFollowed first() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(answer(X, OptionalInt.of(Y), Way.USUAL, Set.of(), X), 3000);
    return keys;
  }

  private void say(int x, int y, int frames, Way way, Integer... passed) {
    keys.answered(answer(x, OptionalInt.of(y), way, Set.of(), passed), frames);
  }

  private static Answer answer(int x, OptionalInt y, Way way, Set<Doubt> doubts, Integer... passed) {
    return new Answer(OptionalInt.of(x), y, DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", List.of(passed), doubts, way);
  }
}
