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

import com.fpetrola.z80.analysis.PlayerByTrial;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.DrawnAt;
import com.fpetrola.z80.method.techniques.PlayerPosition;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** When the cells are tried, and what is told of the answer: how sure it is, the X alone, and that it is not known. */
class TheAnswerByTrialIsToldTest {
  private static KeysFollowed answered(OptionalInt x, OptionalInt y, String note, List<Integer> passed) {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(new PlayerByTrial.Answer(x, y, by(8), by(8), 1, note, passed), 3000);
    return keys;
  }

  @Test
  void oneThatPassedAloneIsSure() {
    KeysFollowed keys = answered(OptionalInt.of(0x5B98), OptionalInt.of(0x5B99), "", List.of(0x5B98));
    assertEquals(new KeysFollowed.Player(0x5B98, 0x5B99), keys.player());
    assertEquals("sure", keys.sureness());
    assertEquals("5B98 and 5B99 in 3000 frames", keys.told());
  }

  @Test
  void severalThatPassedAreToCheck() {
    KeysFollowed keys = answered(OptionalInt.of(0x5B98), OptionalInt.empty(), "sin Y", List.of(0x5B98, 0x6000));
    assertEquals(new KeysFollowed.Player(0x5B98), keys.player());
    assertEquals("to check, 2 cells passed: 5B98 6000", keys.sureness());
    assertEquals("5B98, the Y not known in 3000 frames: sin Y", keys.told());
  }

  @Test
  void aYFarFromTheXIsToCheckThoughOnePassedAlone() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(new PlayerByTrial.Answer(OptionalInt.of(0xA13D), OptionalInt.of(0xA195), by(1), by(-1), 1, "Y lejos de la X (88 bytes)", List.of(0xA13D), Set.of(PlayerByTrial.Doubt.FAR_Y), PlayerByTrial.Way.USUAL), 3000);
    assertEquals(new KeysFollowed.Player(0xA13D, 0xA195), keys.player());
    assertEquals("to check, the Y is far from the X", keys.sureness());
    assertEquals("A13D and A195 in 3000 frames: Y lejos de la X (88 bytes)", keys.told());
  }

  @Test
  void oneOfTheSecondSearchIsToCheckAndSaysSo() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(new PlayerByTrial.Answer(OptionalInt.of(0xEA5A), OptionalInt.of(0xEA5B), by(1), by(1), 1, "", List.of(0xEA5A), Set.of(), PlayerByTrial.Way.BY_LAPS), 6000);
    assertEquals(new KeysFollowed.Player(0xEA5A, 0xEA5B), keys.player());
    assertEquals("to check, by the second search: the keys counted in laps of the game", keys.sureness());
  }

  @Test
  void theSecondSearchDoesNotTakeThePlaceOfAnotherXOfTheUsualOne() {
    KeysFollowed keys = answered(OptionalInt.of(0x5B98), OptionalInt.of(0x5B99), "", List.of(0x5B98));
    keys.answered(new PlayerByTrial.Answer(OptionalInt.of(0xEA5A), OptionalInt.of(0xEA5B), by(1), by(1), 1, "", List.of(0xEA5A), Set.of(), PlayerByTrial.Way.BY_LAPS), 6000);
    assertEquals(new KeysFollowed.Player(0x5B98, 0x5B99), keys.player());
    assertEquals("sure", keys.sureness());
  }

  /** Mummy Mummy's: how the cells move chooses an X without a Y over the one the trial alone had said. */
  @Test
  void anotherXChosenByHowItMovesIsTakenThoughWithoutAY() {
    KeysFollowed keys = answered(OptionalInt.of(0x63A0), OptionalInt.of(0x63A0), "", List.of(0x629F, 0x63A0));
    keys.answered(new PlayerByTrial.Answer(OptionalInt.of(0x629F), OptionalInt.empty(), by(1), by(0), 1, "sin Y", List.of(0x629F, 0x63A0), Set.of(PlayerByTrial.Doubt.BY_ITS_MOVES), PlayerByTrial.Way.USUAL), 15000);
    assertEquals(new KeysFollowed.Player(0x629F), keys.player());
    assertEquals("to check, 2 cells passed: 629F 63A0, chosen by how it moves", keys.sureness());
  }

  @Test
  void oneOfAListIsToCheck() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(new PlayerByTrial.Answer(OptionalInt.of(0x8F46), OptionalInt.of(0x8F54), by(1), by(1), 4, "", List.of(0x8F46), Set.of(PlayerByTrial.Doubt.IN_A_LIST), PlayerByTrial.Way.USUAL), 15000);
    assertEquals("to check, one of a list of things alike", keys.sureness());
  }

  /** Iron Soldier's: the same X, and another Y in almost each search, the wrong one too with nothing else in doubt. */
  @Test
  void anotherYOfTheSameXIsToCheckUntilTwoSearchesAgree() {
    KeysFollowed keys = answered(OptionalInt.of(0xE3BA), OptionalInt.of(0xE3B6), "", List.of(0xE3BA));
    assertEquals("sure", keys.sureness());
    keys.answered(said(OptionalInt.of(0xE3BA), OptionalInt.of(0xE3B2), 1, 1, false), 7599);
    assertEquals(new KeysFollowed.Player(0xE3BA, 0xE3B2), keys.player(), "the newest is still the one taken");
    assertEquals("to check, another search said another Y: E3B6", keys.sureness());
    keys.answered(said(OptionalInt.of(0xE3BA), OptionalInt.of(0xE3B6), 1, 1, false), 15000);
    assertEquals(new KeysFollowed.Player(0xE3BA, 0xE3B6), keys.player());
    assertEquals("sure", keys.sureness(), "two searches said it");
  }

  @Test
  void choosingAgainFromTheSameSearchIsNotAnotherThatAgrees() {
    KeysFollowed keys = answered(OptionalInt.of(0xE3BA), OptionalInt.of(0xE3B6), "", List.of(0xE3BA));
    keys.answered(said(OptionalInt.of(0xE3BA), OptionalInt.of(0xE3B2), 1, 1, false), 15000);
    keys.answered(said(OptionalInt.of(0xE3BA), OptionalInt.of(0xE3B2), 1, 1, false), 15000);
    assertEquals("to check, another search said another Y: E3B6", keys.sureness());
  }

  @Test
  void howSureItIsGoesWithWhatIsToldOfIt() {
    assertEquals(Certainty.SEARCHING, new KeysFollowed(null, true, () -> null).certainty());
    KeysFollowed keys = answered(OptionalInt.of(0xE3BA), OptionalInt.of(0xE3B6), "", List.of(0xE3BA));
    assertEquals(Certainty.SURE, keys.certainty());
    assertTrue(keys.isSteady());
    keys.answered(said(OptionalInt.of(0xE3BA), OptionalInt.of(0xE3B2), 1, 1, false), 7599);
    assertEquals(Certainty.TO_CHECK, keys.certainty());
    assertFalse(keys.isSteady());
    assertEquals(Certainty.TO_CHECK, answered(OptionalInt.of(0xE3BA), OptionalInt.of(0xE3B6), "", List.of(0xE3BA, 0xE3BC)).certainty(), "two passed");
  }

  @Test
  void anAnswerToCheckIsSteadyOnceTwoSearchesSaidItUnlessThePlayerMayBeAnother() {
    for (PlayerByTrial.Doubt doubt : PlayerByTrial.Doubt.values()) {
      KeysFollowed keys = new KeysFollowed(null, true, () -> null);
      keys.answered(doubted(0xAA04, doubt), 3000);
      assertEquals(Certainty.TO_CHECK, keys.certainty(), doubt + ": " + keys.sureness());
      assertFalse(keys.isSteady(), doubt + ", said once");
      keys.answered(doubted(0xAA04, doubt), 15000);
      boolean may = Set.of(PlayerByTrial.Doubt.FAR_Y, PlayerByTrial.Doubt.BY_ITS_MOVES, PlayerByTrial.Doubt.OWN_MAP).contains(doubt);
      assertEquals(may, keys.isSteady(), doubt + ", said twice");
    }
  }

  @Test
  void theYOfAnotherXSaysNothingAgainstIt() {
    KeysFollowed keys = answered(OptionalInt.of(0x5B98), OptionalInt.of(0x5B99), "", List.of(0x5B98));
    keys.answered(said(OptionalInt.of(0xE3BA), OptionalInt.of(0xE3B6), 1, 1, false), 15000);
    assertEquals("sure", keys.sureness());
  }

  private static final OptionalInt NONE = OptionalInt.empty();

  private static PlayerByTrial.Answer said(OptionalInt x, OptionalInt y, double xStep, double yStep, boolean farY) {
    return new PlayerByTrial.Answer(x, y, by(xStep), by(yStep), 1, y.isEmpty() ? "sin Y" : "", List.of(x.orElse(0)), farY ? Set.of(PlayerByTrial.Doubt.FAR_Y) : Set.of(), PlayerByTrial.Way.USUAL);
  }

  private static KeysFollowed answeredBoth(boolean farY) {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(said(OptionalInt.of(0xA13D), OptionalInt.of(0xA195), 1, -1, farY), 3000);
    return keys;
  }

  @Test
  void theSameXWithoutAYKeepsTheOneBefore() {
    KeysFollowed keys = answeredBoth(false);
    keys.answered(said(OptionalInt.of(0xA13D), NONE, 1, 0, false), 6000);
    assertEquals(new KeysFollowed.Player(0xA13D, 0xA195), keys.player());
    assertArrayEquals(new double[]{1, -1}, keys.steps());
    assertEquals("to check, the Y is from an earlier search", keys.sureness());
    assertEquals("A13D, the Y not known in 6000 frames: sin Y; kept the Y of before, A195", keys.told());
    keys.answered(said(OptionalInt.of(0xA13D), NONE, 1, 0, false), 12000);
    assertEquals(new KeysFollowed.Player(0xA13D, 0xA195), keys.player());
    keys.answered(said(OptionalInt.of(0xA13D), OptionalInt.of(0xA195), 1, -1, false), 15000);
    assertEquals("sure", keys.sureness());
  }

  @Test
  void aFarYKeptIsStillFar() {
    KeysFollowed keys = answeredBoth(true);
    keys.answered(said(OptionalInt.of(0xA13D), NONE, 1, 0, false), 6000);
    assertEquals("to check, the Y is far from the X, the Y is from an earlier search", keys.sureness());
  }

  @Test
  void anotherXCountsOnlyWithItsY() {
    KeysFollowed keys = answeredBoth(false);
    keys.answered(said(OptionalInt.of(0x9000), NONE, 8, 0, false), 6000);
    assertEquals(new KeysFollowed.Player(0xA13D, 0xA195), keys.player());
    assertArrayEquals(new double[]{1, -1}, keys.steps());
    assertEquals("9000, the Y not known in 6000 frames: sin Y; kept the answer of before, A13D A195", keys.told());
    keys.answered(said(OptionalInt.of(0x9000), OptionalInt.of(0x9001), 8, 8, false), 12000);
    assertEquals(new KeysFollowed.Player(0x9000, 0x9001), keys.player());
    assertEquals("sure", keys.sureness());
  }

  @Test
  void notKnownKeepsTheOneBeforeAndSaysSo() {
    KeysFollowed keys = answeredBoth(false);
    keys.answered(said(NONE, NONE, 0, 0, false), 6000);
    assertEquals(new KeysFollowed.Player(0xA13D, 0xA195), keys.player());
    assertEquals("sure", keys.sureness());
    assertEquals("not known in 6000 frames: sin Y; kept the answer of before, A13D A195", keys.told());
  }

  @Test
  void theYThatComesLaterIsTaken() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(said(OptionalInt.of(0xA13D), NONE, 1, 0, false), 3000);
    assertEquals(new KeysFollowed.Player(0xA13D), keys.player());
    keys.answered(said(OptionalInt.of(0xA13D), OptionalInt.of(0xA195), 1, -1, false), 6000);
    assertEquals(new KeysFollowed.Player(0xA13D, 0xA195), keys.player());
  }

  @Test
  void notKnownLeavesNoPlayerAndSaysSo() {
    KeysFollowed keys = answered(OptionalInt.empty(), OptionalInt.empty(), "sin datos", List.of());
    assertNull(keys.player());
    assertEquals("", keys.sureness());
    assertEquals("not known in 3000 frames: sin datos", keys.told());
  }

  @Test
  void theyAreTriedThoughTheScreenSettledIt() {
    assertTrue(LiveMap.asksTheKeys(true, false, new KeysFollowed(null, true, () -> null)));
  }

  @Test
  void firstAt3000FramesThenTwiceAsMuchUpTo15000() {
    assertFalse(KeysFollowed.worthIt(true, 2999, 0));
    assertTrue(KeysFollowed.worthIt(true, 3000, 0));
    assertFalse(KeysFollowed.worthIt(true, 5999, 3000));
    assertTrue(KeysFollowed.worthIt(true, 6000, 3000));
    assertTrue(KeysFollowed.worthIt(true, 15000, 12000));
    assertFalse(KeysFollowed.worthIt(true, 60000, 15000));
  }

  private static PlayerPosition.Kept reads(int columnsEvery, int rowsEach) {
    return new PlayerPosition.Kept() {
      public int xCell() {
        return 0x5B98;
      }

      public int yCell() {
        return 0x5B99;
      }

      public int[] box(int x, int y) {
        return new int[]{x / columnsEvery, 2, y * rowsEach, 16};
      }

      public int[] trail(Timeline timeline, boolean ofTheRow) {
        return new int[0];
      }
    };
  }

  @Test
  void aPlaceReadAtAnotherScaleThanItMovesIsTold() {
    assertEquals("", LiveMap.misread(reads(1, 8), new double[]{8, 8}));
    assertEquals("", LiveMap.misread(reads(8, 1), new double[]{1, 0}));
    assertTrue(LiveMap.misread(reads(4, 8), new double[]{8, 8}).startsWith("5B98 is right but the map reads it at 2.0 pixels a step and it moves 8.0"));
    assertTrue(LiveMap.misread(reads(1, 1), new double[]{8, 8}).startsWith("5B99 is right"));
  }

  @Test
  void theOldWayIsAskedForByItsProperty() {
    assertTrue(KeysFollowed.asked(null, () -> null).byTrial());
    System.setProperty(KeysFollowed.OLD, "old");
    try {
      assertFalse(KeysFollowed.asked(null, () -> null).byTrial());
    } finally {
      System.clearProperty(KeysFollowed.OLD);
    }
  }

  /** Seen to move by that step, but not where. */
  private static DrawnAt by(double step) {
    return new DrawnAt(step, 0, 0);
  }

  private static PlayerByTrial.Answer lastResort(int x, int y) {
    return new PlayerByTrial.Answer(OptionalInt.of(x), OptionalInt.of(y), by(1), by(2), 3, "Y de ultimo recurso", List.of(x), Set.of(PlayerByTrial.Doubt.LAST_RESORT), PlayerByTrial.Way.USUAL);
  }

  @Test
  void aYOfLastResortIsToCheckAndTakesNoBetterOnesPlace() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(lastResort(0xA13D, 0xA140), 3000);
    assertEquals(new KeysFollowed.Player(0xA13D, 0xA140), keys.player());
    assertEquals("to check, the Y is a last resort", keys.sureness());
    assertTrue(keys.lastResort());
    keys.answered(said(OptionalInt.of(0xA13D), NONE, 1, 0, false), 6000);
    assertEquals("to check, the Y is a last resort, the Y is from an earlier search", keys.sureness());
    keys.answered(lastResort(0x9000, 0x9001), 6000);
    assertEquals(new KeysFollowed.Player(0xA13D, 0xA140), keys.player(), "another X needs a Y that passed");
    keys.answered(said(OptionalInt.of(0xA13D), OptionalInt.of(0xA195), 1, -1, false), 12000);
    assertEquals("sure", keys.sureness());
    keys.answered(lastResort(0xA13D, 0xA140), 15000);
    assertEquals(new KeysFollowed.Player(0xA13D, 0xA195), keys.player());
    assertEquals("to check, the Y is from an earlier search", keys.sureness());
    assertFalse(keys.lastResort());
  }

  private static PlayerByTrial.Answer doubted(int y, PlayerByTrial.Doubt doubt) {
    return new PlayerByTrial.Answer(OptionalInt.of(0xAA03), OptionalInt.of(y), by(4), by(1), 1, "", List.of(0xAA03), Set.of(doubt), PlayerByTrial.Way.USUAL);
  }

  /** Bumpy: a longer search says another Y of the same X. */
  @Test
  void aYInDoubtIsLeftForTheNextAndOneThatPassedIsNotLeftForOneInDoubt() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(doubted(0xA9FF, PlayerByTrial.Doubt.PUT_BACK), 3000);
    assertEquals("to check, the game puts the Y back", keys.sureness());
    keys.answered(doubted(0xAA04, PlayerByTrial.Doubt.LAST_RESORT), 6000);
    assertEquals(new KeysFollowed.Player(0xAA03, 0xAA04), keys.player());
    keys.answered(said(OptionalInt.of(0xAA03), OptionalInt.of(0xAA05), 4, 1, false), 12000);
    assertEquals("sure", keys.sureness());
    keys.answered(doubted(0xA9FF, PlayerByTrial.Doubt.PUT_BACK), 15000);
    assertEquals(new KeysFollowed.Player(0xAA03, 0xAA05), keys.player());
    assertEquals("to check, the Y is from an earlier search", keys.sureness());
  }

  @Test
  void aYPutBackThatIsKeptIsStillInDoubt() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(doubted(0xA9FF, PlayerByTrial.Doubt.PUT_BACK), 3000);
    keys.answered(said(OptionalInt.of(0xAA03), NONE, 4, 0, false), 6000);
    assertEquals("to check, the game puts the Y back, the Y is from an earlier search", keys.sureness());
  }

  /** With a sure answer the longer search is only to make surer of it: that there was no memory for it is no failure. */
  @Test
  void aSureAnswerIsNotToldAsAFailureWhenThereIsNoMemoryToLookFurther() {
    KeysFollowed keys = answeredBoth(false);
    keys.outOfMemory(3000, 15000);
    assertEquals("A13D and A195 in 3000 frames; not looked at past 3000 frames", keys.told());
    assertEquals("sure", keys.sureness());
    KeysFollowed doubtful = answeredBoth(true), nothing = new KeysFollowed(null, true, () -> null);
    doubtful.outOfMemory(3000, 15000);
    assertEquals("not enough memory to follow the keys through 15000 frames", doubtful.told());
    nothing.outOfMemory(0, 3000);
    assertEquals("not enough memory to follow the keys through 3000 frames", nothing.told());
  }

  @Test
  void aYThatNoKeyMovesIsToCheckAndSaysSo() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(new PlayerByTrial.Answer(OptionalInt.of(0xA205), OptionalInt.of(0xA1FF), by(1), by(1), 1, "", List.of(0xA205), Set.of(PlayerByTrial.Doubt.BY_NO_KEY), PlayerByTrial.Way.USUAL), 3000);
    assertEquals("to check, no key was seen to move the Y", keys.sureness());
  }

  private static PlayerByTrial.Answer partly(int x, boolean partly, PlayerByTrial.Way way) {
    return new PlayerByTrial.Answer(OptionalInt.of(x), OptionalInt.of(x - 1), by(1), by(1), 1, "", partly ? List.of() : List.of(x),
        partly ? Set.of(PlayerByTrial.Doubt.PARTLY_THE_PLAYER) : Set.of(), way);
  }

  @Test
  void oneThatIsThePlayerPartOfTheTimeIsToCheckAndTakesThePlaceOfNoneThatPassed() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(partly(0x8F50, true, PlayerByTrial.Way.USUAL), 3000);
    assertEquals("to check, the X is the player only part of the time", keys.sureness());
    keys.answered(partly(0xA176, false, PlayerByTrial.Way.BY_LABEL), 6000);
    assertEquals(0xA176, keys.player().x(), "one that passed does, whatever the search");
    keys.answered(partly(0x8F50, true, PlayerByTrial.Way.USUAL), 15000);
    assertEquals(0xA176, keys.player().x());
  }

  @Test
  void oneThatHardlyObeysTheKeysIsToCheckAndSaysSo() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(new PlayerByTrial.Answer(OptionalInt.of(0xBEA7), OptionalInt.of(0xBEA8), by(1), by(1), 1, "", List.of(0xBEA7), Set.of(PlayerByTrial.Doubt.HARDLY_OBEYS), PlayerByTrial.Way.USUAL), 15000);
    assertEquals("to check, the X hardly obeys the keys", keys.sureness());
  }
}
