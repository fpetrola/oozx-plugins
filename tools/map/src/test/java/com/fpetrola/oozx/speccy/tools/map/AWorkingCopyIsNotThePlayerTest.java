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

import com.fpetrola.z80.analysis.HeldAtEachFrame.Apart;
import com.fpetrola.z80.analysis.PlayerByTrial.Answer;
import com.fpetrola.z80.analysis.PlayerByTrial.Doubt;
import com.fpetrola.z80.analysis.PlayerByTrial.Way;
import com.fpetrola.z80.method.DrawnAt;
import com.fpetrola.z80.method.Timeline;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A cell each thing of the game goes through in a frame -Infernal Combustion's- holds the player when the controls are read and another's when the map looks: the player's own is the one that holds the same then and is left alone. */
class AWorkingCopyIsNotThePlayerTest {
  private static final int X = 0x5B8B, Y = 0x5B8C, OWN_X = 0x6999, OWN_Y = 0x699A, LATE_X = 0x7001;
  /** differs from the frames looked at in 6 of 10, and changes four times as much. */
  private static final Apart COPY = new Apart(14500, 9000, 10600, 2600), LATE = new Apart(14500, 8000, 2601, 2600);
  private final KeysFollowed keys = new KeysFollowed(null, true, AWorkingCopyIsNotThePlayerTest::played);
  private int asked;

  @Test
  void theOnesThatHoldTheSameWhenTheControlsAreReadAreFound() {
    assertArrayEquals(new int[]{OWN_X, LATE_X}, WorkingCopy.alike(played(), X), "the first changes may be others: the start of the game");
    assertArrayEquals(new int[]{OWN_Y}, WorkingCopy.alike(played(), Y));
    assertArrayEquals(new int[0], WorkingCopy.alike(played(), 0x7100), "it changed too few times to tell");
  }

  @Test
  void aCopyIsOftenAnotherAndChangesTwiceAsMuch() {
    assertTrue(WorkingCopy.isOne(COPY));
    assertFalse(WorkingCopy.isOne(LATE), "one that only goes a little after");
    assertFalse(WorkingCopy.isOne(new Apart(14500, 700, 10600, 2600)), "seldom another");
    assertTrue(WorkingCopy.isOne(new Apart(14500, 9000, 5200, 2600)));
    assertFalse(WorkingCopy.isOne(new Apart(0, 0, 0, 0)));
  }

  @Test
  void thePlayersOwnIsToldAndIsSureOnceSeen() {
    look(COPY, Set.of());
    say(X, Y, Set.of(), X);
    assertEquals(new KeysFollowed.Player(OWN_X, OptionalInt.of(OWN_Y)), keys.player());
    assertEquals("sure", keys.sureness());
  }

  @Test
  void notSeenItIsToldAndToCheck() {
    look(COPY, null);
    say(X, Y, Set.of(), X);
    assertEquals(OWN_X, keys.player().x());
    assertEquals("to check, only a copy of them was seen to move the player", keys.sureness());
    assertEquals(Certainty.TO_CHECK, keys.certainty());
  }

  @Test
  void whatWasInDoubtStillIsAndSoIsWhatItsOwnTrialLeft() {
    look(COPY, Set.of(Doubt.HARDLY_OBEYS));
    say(X, Y, Set.of(Doubt.IN_A_LIST), X, 0x69A5);
    assertEquals("to check, 2 cells passed: 6999 69A5, the X hardly obeys the keys, one of a list of things alike", keys.sureness());
  }

  @Test
  void itIsRememberedAndAskedAgainOnlyWhileNotSeen() {
    look(COPY, null);
    look(COPY, Set.of());
    look(COPY, null);
    assertEquals(2, asked);
    say(X, Y, Set.of(), X);
    assertEquals("sure", keys.sureness());
  }

  @Test
  void oneThatOnlyGoesAfterChangesNothing() {
    look(LATE, Set.of());
    say(X, Y, Set.of(), X);
    assertEquals(X, keys.player().x());
    assertEquals(0, asked);
  }

  /** Its frames are not played again when no other cell goes as it does: most games. */
  @Test
  void withNoneAlikeNothingIsLookedAt() {
    keys.lookForWorkingCopies(answer(0x7200, 0x7201, Set.of(), 0x7200), pairs -> {
      throw new AssertionError("asked");
    }, (x, y) -> Set.of());
  }

  private void look(Apart apart, Set<Doubt> seen) {
    keys.lookForWorkingCopies(answer(X, Y, Set.of(), X), pairs -> pairs.stream().map(pair -> pair[1] == LATE_X ? LATE : apart).toList(), (x, y) -> {
      asked++;
      assertEquals(new KeysFollowed.Player(OWN_X, OptionalInt.of(OWN_Y)), new KeysFollowed.Player(x, y));
      return seen;
    });
  }

  private void say(int x, int y, Set<Doubt> doubts, Integer... passed) {
    keys.answered(answer(x, y, doubts, passed), 3000);
  }

  private static Answer answer(int x, int y, Set<Doubt> doubts, Integer... passed) {
    return new Answer(OptionalInt.of(x), OptionalInt.of(y), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", List.of(passed), doubts, Way.USUAL);
  }

  private static Timeline played() {
    int[] memory = new int[0x10000];
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 400; tick++) {
      int x = tick * 7 % 251, y = tick / 2 * 5 % 191;
      memory[X] = tick == 3 ? 200 : x;
      memory[OWN_X] = memory[LATE_X] = x;
      memory[Y] = memory[OWN_Y] = y;
      memory[0x7200] = tick * 11 % 241;
      memory[0x7100] = memory[0x7101] = tick / 20;
      builder.sample(0, tick, address -> memory[address]);
    }
    return builder.build();
  }
}
