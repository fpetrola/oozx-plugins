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
    assertTrue(answer(COPY_X, COPY_Y, true, true).replaces(null, NONE, NONE));
  }

  @Test
  void aCopyDoesNotReplaceTheCellItRepeats() {
    assertFalse(answer(COPY_X, COPY_Y, true, true).replaces(answer(X, Y, true, true), NONE, NONE));
  }

  @Test
  void aCopyReplacesTheCellItRepeatsWhenTheKeysSaySo() {
    assertTrue(answer(COPY_X, COPY_Y, true, true).replaces(answer(X, Y, true, true), COPY_X, COPY_Y));
  }

  @Test
  void theKeysSayingTheColumnDoNotLetTheRowGoToItsCopy() {
    assertFalse(answer(X, COPY_Y, true, true).replaces(answer(X, Y, true, true), X, NONE));
  }

  @Test
  void theCellACopyRepeatsReplacesTheCopy() {
    assertTrue(answer(X, Y, true, true).replaces(answer(COPY_X, COPY_Y, true, true), NONE, NONE));
  }

  @Test
  void aCopyKnownOnlyByTheAnswerBeforeIsStillACopy() {
    PlayerAndRoom now = new PlayerAndRoom(kept(COPY_X, COPY_Y), new int[]{0x6CD8}, true);
    assertFalse(now.replaces(answer(X, Y, true, true), NONE, NONE));
  }

  @Test
  void anAnswerOnceSureIsReplacedByAnotherThing() {
    // a cursor of the menu may be the first answer proven: what comes after is not held back by it
    assertTrue(answer(OTHER_X, OTHER_Y, false, false).replaces(answer(X, Y, true, true), NONE, NONE));
  }

  @Test
  void anotherPairReplaces() {
    assertTrue(answer(OTHER_X, OTHER_Y, true, true).replaces(answer(X, Y, true, true), NONE, NONE));
  }

  @Test
  void noPlayerReplacesNothingFound() {
    assertFalse(new PlayerAndRoom(null, new int[0], false).replaces(answer(X, Y, false, false), NONE, NONE));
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
