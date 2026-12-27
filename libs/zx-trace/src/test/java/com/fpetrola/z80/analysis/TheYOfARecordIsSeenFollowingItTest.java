/*
 *
 *  * Copyright (c) 2023-2026 Fernando Damian Petrola
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *
 *  *      http://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */
package com.fpetrola.z80.analysis;

import com.fpetrola.z80.analysis.CellTrials.Role;
import com.fpetrola.z80.analysis.CellTrials.Tried;
import com.fpetrola.z80.analysis.PlayerByTrial.Answer;
import com.fpetrola.z80.analysis.PlayerByTrial.Doubt;
import com.fpetrola.z80.analysis.PlayerByTrial.Way;
import com.fpetrola.z80.method.DrawnAt;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/** An X that is a byte of a record gets its Y from the same record, by what changing those bytes did wherever it was. */
class TheYOfARecordIsSeenFollowingItTest {
  private static final RecordCells RECORDS = new RecordCells();
  private static final RecordCells.Labelled PLAYER = new RecordCells.Labelled(0x9000, 15, 6, 5, 0);
  private static final int X = RECORDS.cellOf(PLAYER, 9), Y = RECORDS.cellOf(PLAYER, 8), COPY = RECORDS.cellOf(PLAYER, 3);
  private static final DrawnAt DOWN = new DrawnAt(1, 0, 16);

  @Test
  void theOneThatPassesIsIt() {
    Answer found = PlayerByTrial.withTheYOf(alone(Doubt.PARTLY_THE_PLAYER), pass(x(1), new Tried(Y, Role.Y, 8, 1, .98, 54, .67, 11, 24), copy()), OptionalInt.of(COPY));
    assertEquals(OptionalInt.of(Y), found.y());
    assertEquals(Set.of(Doubt.PARTLY_THE_PLAYER), found.doubts(), "of the X nothing else is known");
    assertEquals(DOWN, found.down());
  }

  @Test
  void whenNonePassesTheLikelyOneIsInDoubt() {
    Answer found = PlayerByTrial.withTheYOf(alone(), pass(x(1), copy()), OptionalInt.of(COPY));
    assertEquals(OptionalInt.of(COPY), found.y());
    assertEquals(Set.of(Doubt.OF_ITS_RECORD), found.doubts());
  }

  @Test
  void whatWasSeenToBeNoYIsNot() {
    for (Role role : List.of(Role.NOTHING, Role.X)) {
      Answer alone = alone();
      assertSame(alone, PlayerByTrial.withTheYOf(alone, pass(x(1), new Tried(COPY, role, 8, 0, -1, 0, 0, 3, 24)), OptionalInt.of(COPY)));
    }
  }

  @Test
  void aRecordThatIsNotThePlayerGivesNone() {
    Answer alone = alone();
    assertSame(alone, PlayerByTrial.withTheYOf(alone, pass(x(.1), new Tried(Y, Role.Y, 8, 1, .98, 54, .67, 11, 24)), OptionalInt.of(Y)));
  }

  @Test
  void aYThereWasIsOnlyChangedForOneThatPasses() {
    Answer weak = new Answer(OptionalInt.of(X), OptionalInt.of(Y), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", List.of(X), Set.of(Doubt.PUT_BACK), Way.USUAL);
    assertSame(weak, PlayerByTrial.withTheYOf(weak, pass(x(1), copy()), OptionalInt.of(COPY)));
    assertEquals(Set.of(), PlayerByTrial.withTheYOf(weak, pass(x(1), new Tried(Y, Role.Y, 8, 1, .98, 54, .67, 11, 24)), OptionalInt.empty()).doubts());
  }

  @Test
  void aRecordIsThePlayerOnlyWhenItsXPasses() {
    assertEquals(Set.of(), PlayerByTrial.ofTheRecord(X, pass(copy(), x(1))));
    assertNull(PlayerByTrial.ofTheRecord(X, pass(copy(), x(.6))), "he is it part of the time: it is what a row of the table is");
    assertNull(PlayerByTrial.ofTheRecord(X, pass(new Tried(X, Role.COPY, 8, 0, -1, 0, 0, 19, 24))));
    assertNull(PlayerByTrial.ofTheRecord(X, pass(new Tried(X, Role.X, 8, 1, 1, 16, .67, 19, 24))), "too little seen");
    assertNull(PlayerByTrial.ofTheRecord(X, pass(copy())), "not tried");
  }

  /** The same is asked of it as of any X. */
  @Test
  void aRecordThatHardlyObeysTheKeysIsDoubted() {
    assertEquals(Set.of(Doubt.HARDLY_OBEYS), PlayerByTrial.ofTheRecord(X, pass(new Tried(X, Role.X, 8, 1, 1, 30, .67, 5, 24))));
  }

  private static Tried x(double player) {
    return new Tried(X, Role.X, 8, 1, player, 30, .67, 19, 24);
  }

  private static Tried copy() {
    return new Tried(COPY, Role.COPY, 8, 0, -1, 0, 0, 11, 24);
  }

  private static CellTrials.Pass pass(Tried... cells) {
    return new CellTrials.Pass(List.of(cells), List.of(), Map.of(Y, DOWN), Map.of());
  }

  private static Answer alone(Doubt... doubts) {
    return new Answer(OptionalInt.of(X), OptionalInt.empty(), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", List.of(X), Set.of(doubts), Way.USUAL);
  }
}
