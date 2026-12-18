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
package com.fpetrola.z80.scenario;

import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.PlayerAndRoom;
import com.fpetrola.z80.method.techniques.PlayerPosition;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The answer a map by leaps is made from is replaced only by a better one: Three Weeks in Paradise's screen
 * takes now Wally's place, now the drawing routine's copy of it, which holds another man's place too.
 */
class APlayerIsNotSwappedForACopyTest {
  private static final int X = 0x6CB6, Y = 0x6CB7, COPY_X = 0x6CBF, COPY_Y = 0x6CC0, OTHER_X = 0x9000, OTHER_Y = 0x9001;
  private static final Map<Integer, Integer> COPIES = Map.of(COPY_X, X, COPY_Y, Y);

  private static final int NONE = -1;

  @Test
  void theFirstAnswerIsTaken() {
    assertEquals("6CBF/6CC0", cells(answer(COPY_X, COPY_Y, true, true).after(null, NONE, NONE)));
  }

  @Test
  void aCopyDoesNotReplaceTheCellItRepeats() {
    assertEquals("6CB6/6CB7", cells(answer(COPY_X, COPY_Y, true, true).after(answer(X, Y, true, true), NONE, NONE)));
  }

  @Test
  void aCopyReplacesTheCellItRepeatsWhenTheKeysSaySo() {
    assertEquals("6CBF/6CC0", cells(answer(COPY_X, COPY_Y, true, true).after(answer(X, Y, true, true), COPY_X, COPY_Y)));
  }

  @Test
  void theKeysSayingTheColumnDoNotLetTheRowGoToItsCopy() {
    assertEquals("6CB6/6CB7", cells(answer(X, COPY_Y, true, true).after(answer(X, Y, true, true), X, NONE)));
  }

  @Test
  void ofAnAnswerThatTakesOneCellForItsCopyAndChangesTheOtherTheOtherIsTaken() {
    PlayerAndRoom now = answer(COPY_X, OTHER_Y, true, true), chosen = now.after(answer(X, Y, true, true), NONE, NONE);
    assertEquals("6CB6/9001", cells(chosen));
    assertArrayEquals(new int[]{7, 1, 30, 1}, chosen.kept().box(7, 30), "the column read as the one before reads it, the row as the new one");
    assertArrayEquals(new int[]{0x11, 1, 0x22, 1}, chosen.kept().boxIn(cell -> cell == X ? 0x11 : cell == OTHER_Y ? 0x22 : 0));
  }

  @Test
  void theCellACopyRepeatsReplacesTheCopy() {
    assertEquals("6CB6/6CB7", cells(answer(X, Y, true, true).after(answer(COPY_X, COPY_Y, true, true), NONE, NONE)));
  }

  @Test
  void aCopyKnownOnlyByTheAnswerBeforeIsStillACopy() {
    PlayerAndRoom now = new PlayerAndRoom(kept(COPY_X, COPY_Y), new int[]{0x6CD8}, true);
    assertEquals("6CB6/6CB7", cells(now.after(answer(X, Y, true, true), NONE, NONE)));
  }

  @Test
  void anAnswerOnceSureIsReplacedByAnotherThing() {
    // a cursor of the menu may be the first answer proven: what comes after is not held back by it
    assertEquals("9000/9001", cells(answer(OTHER_X, OTHER_Y, false, false).after(answer(X, Y, true, true), NONE, NONE)));
  }

  @Test
  void noPlayerKeepsTheOneFound() {
    assertEquals("6CB6/6CB7", cells(new PlayerAndRoom(null, new int[0], false).after(answer(X, Y, false, false), NONE, NONE)));
  }

  @Test
  void aCellHeldLeapAfterLeapAgainstItsCopyDoesNotPileUp() {
    PlayerAndRoom held = answer(X, Y, true, true);
    for (int leap = 0; leap < 100_000; leap++)
      held = answer(COPY_X, leap % 2 == 0 ? OTHER_Y : Y + 0x100, true, true).after(held, NONE, NONE);
    assertEquals(X, held.kept().xCell(), "a pile of answers one inside another would overflow the stack here");
    int[] reads = {0};
    held.kept().boxIn(cell -> {
      reads[0]++;
      return 0;
    });
    assertEquals(4, reads[0], "the sight reads the two cells of the column's answer and the two of the row's, at every frame");
  }

  @Test
  void bothCellsHeldTakeTheRoomAndTheCopiesOfTheNewAnswer() {
    PlayerAndRoom now = new PlayerAndRoom(kept(COPY_X, COPY_Y), new int[]{0x7000}, false, COPIES), chosen = now.after(answer(X, Y, true, true), NONE, NONE);
    assertEquals("6CB6/6CB7", cells(chosen));
    assertArrayEquals(new int[]{0x7000}, chosen.room());
    assertFalse(chosen.sure());
  }

  @Test
  void anAnswerMadeWithItsCopiesKeepsThem() {
    assertTrue(new PlayerAndRoom(kept(X, Y), new int[0], false, COPIES).copies().containsKey(COPY_X));
  }

  private static String cells(PlayerAndRoom answer) {
    return String.format("%04X/%04X", answer.kept().xCell(), answer.kept().yCell());
  }

  private static PlayerAndRoom answer(int x, int y, boolean sure, boolean room) {
    return new PlayerAndRoom(kept(x, y), room ? new int[]{0x6CD8} : new int[0], sure, COPIES);
  }

  private static PlayerPosition.Kept kept(int x, int y) {
    return new PlayerPosition.Kept() {
      public int xCell() {
        return x;
      }

      public int yCell() {
        return y;
      }

      public int[] box(int column, int row) {
        return new int[]{column, 1, row, 1};
      }

      public int[] trail(Timeline timeline, boolean ofTheRow) {
        return new int[0];
      }
    };
  }
}
