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
package com.fpetrola.z80.method.techniques;

import com.fpetrola.z80.method.Trace.Played;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A frame in which the game did not read the keys says nothing of them: not that they were released. */
class KeysAreToldOnlyWhenReadTest {
  private static final long LEFT = 1, RIGHT = 2;

  /**
   * A game that reads the keys once in a loop of 5 frames: the player walks every frame the way the last read said,
   * a counter beats once a loop. Frame by frame, the keys are "none" in 4 of each 5 frames, and the counter, beating
   * right after each read, tells more of that than the player does.
   */
  private static List<Played> aLoopOfFive() {
    Random random = new Random(3);
    List<Played> played = new ArrayList<>();
    int player = 100, counter = 0;
    long keys = 0, told = 0;
    boolean read = false;
    for (int frame = 0; frame < 3000; frame++) {
      played.add(new Played(told, new int[]{player & 0xff, counter & 0xff}, read));
      read = frame % 5 == 0;
      if (read)
        keys = new long[]{0, LEFT, RIGHT}[random.nextInt(3)];
      told = read ? keys : 0;
      player += keys == LEFT ? -1 : keys == RIGHT ? 1 : 0;
      counter += frame % 5 == 1 ? 1 : 0;
    }
    return played;
  }

  @Test
  void aFrameInWhichTheKeysWereNotReadSaysNothingOfThem() {
    List<Played> played = aLoopOfFive();
    List<Played> unread = played.stream().map(p -> new Played(p.keys(), p.held())).toList();
    assertTrue(PlayerByKeys.toldOfTheKeys(unread, 1) > PlayerByKeys.toldOfTheKeys(unread, 0), "frame by frame, the counter tells more");
    assertTrue(PlayerByKeys.toldOfTheKeys(played, 0) > PlayerByKeys.toldOfTheKeys(played, 1), "read by read, the player tells more");
  }

  /** read in every frame, the frames are those of before: the same number, to the last bit. */
  @Test
  void aGameThatReadsTheKeysEveryFrameIsToldAsBefore() {
    Random random = new Random(7);
    List<Played> played = new ArrayList<>();
    int x = 100;
    long keys = 0;
    for (int at = 0; at < 2000; at++) {
      if (at % 12 == 0)
        keys = new long[]{0, LEFT, RIGHT, 4}[random.nextInt(4)];
      x += keys == LEFT ? -1 : keys == RIGHT ? 1 : 0;
      played.add(new Played(keys, new int[]{x & 0xff, at / 7 & 0xff}, true));
    }
    assertEquals(BEFORE_X, PlayerByKeys.toldOfTheKeys(played, 0));
    assertEquals(BEFORE_BEAT, PlayerByKeys.toldOfTheKeys(played, 1));
  }

  /** read in every frame but the first, which a replay cannot tell: the first frame drops and the number moves. */
  @Test
  void aTraceWhoseFirstFrameIsUnreadIsNotAsBefore() {
    // fixes why KeyTrace.Frames marks the first frame read: left out, a game read every frame would not be told as before
    Random random = new Random(7);
    List<Played> played = new ArrayList<>();
    int x = 100;
    long keys = 0;
    for (int at = 0; at < 2000; at++) {
      if (at % 12 == 0)
        keys = new long[]{0, LEFT, RIGHT, 4}[random.nextInt(4)];
      x += keys == LEFT ? -1 : keys == RIGHT ? 1 : 0;
      played.add(new Played(keys, new int[]{x & 0xff}, at > 0));
    }
    assertTrue(PlayerByKeys.toldOfTheKeys(played, 0) != BEFORE_X);
  }

  /** what the two-datum Played gave before this change, fixed then. */
  private static final double BEFORE_X = 1.5485722354868683, BEFORE_BEAT = -7.301992252968005E-4;

  /** a read that found no key held is a release: it counts, as the frames that were not read do not. */
  @Test
  void aKeyReadAndFoundReleasedStillCounts() {
    Random random = new Random(11);
    List<Played> everyOther = new ArrayList<>(), onlyRead = new ArrayList<>();
    int x = 100;
    for (int at = 0; at < 2000; at++) {
      boolean read = at % 2 == 0;
      long keys = read ? new long[]{0, 0, LEFT, RIGHT}[random.nextInt(4)] : 0;
      x += keys == LEFT ? -1 : keys == RIGHT ? 1 : 0;
      everyOther.add(new Played(keys, new int[]{x & 0xff}, read));
      if (read)
        onlyRead.add(new Played(keys, new int[]{x & 0xff}));
    }
    assertEquals(PlayerByKeys.toldOfTheKeys(onlyRead, 0), PlayerByKeys.toldOfTheKeys(everyOther, 0));
  }

  @Test
  void aTraceThatSaysNoReadIsToldAsBefore() {
    List<Played> none = aLoopOfFive().stream().map(p -> new Played(p.keys(), p.held(), false)).toList();
    List<Played> before = none.stream().map(p -> new Played(p.keys(), p.held())).toList();
    assertEquals(PlayerByKeys.toldOfTheKeys(before, 0), PlayerByKeys.toldOfTheKeys(none, 0));
  }

  /** keys taken at random every frame and what a cell does with each: the way it goes, frame by frame. */
  private static List<Played> going(int frames, java.util.function.LongToIntFunction step) {
    Random random = new Random(13);
    List<Played> played = new ArrayList<>();
    int cell = 0;
    for (int at = 0; at < frames; at++) {
      long keys = new long[]{0, 0, LEFT, RIGHT}[random.nextInt(4)];
      cell += step.applyAsInt(keys);
      played.add(new Played(keys, new int[]{cell & 0xff}));
    }
    return played;
  }

  /** it moves when a key is held, which tells of the keys; the way it goes, always up, tells nothing of which. */
  @Test
  void aCellThatOnlyGoesUpSaysNothingByItsWay() {
    List<Played> played = going(2000, keys -> keys == 0 ? 0 : 1);
    assertTrue(PlayerByKeys.toldOfTheKeys(played, 0) > 0.9);
    assertEquals(0, PlayerByKeys.toldByTheWay(played, 0), 1e-9);
  }

  /** up with one key and down with the other is a bit in each frame it moves, and it moves in half of them. */
  @Test
  void theWayIsToldInTheFramesTheCellMovesAndCountsForAsManyAsThoseAre() {
    List<Played> played = going(4000, keys -> keys == LEFT ? -1 : keys == RIGHT ? 1 : 0);
    assertEquals(0.5, PlayerByKeys.toldByTheWay(played, 0), 0.02);
  }

  @Test
  void aCellThatHardlyChangedSaysNothingByItsWay() {
    long[] keys = {LEFT, RIGHT, LEFT, RIGHT, LEFT, RIGHT};
    List<Played> played = new ArrayList<>(List.of(new Played(0, new int[]{10})));
    for (int at = 0; at < 4; at++)
      played.add(new Played(keys[at], new int[]{10 + (at + 1) % 2}));
    for (int at = 0; at < 20; at++)
      played.add(new Played(0, new int[]{10}));
    assertEquals(0, PlayerByKeys.toldByTheWay(played, 0), 1e-9);
  }

  /** the frames the game did not read the keys in are left out of the way too: with them or without, the same. */
  @Test
  void theWayIsToldReadByRead() {
    List<Played> played = aLoopOfFive();
    List<Played> onlyRead = played.stream().filter(Played::read).toList();
    assertTrue(PlayerByKeys.toldByTheWay(played, 0) > 0.5);
    assertEquals(PlayerByKeys.toldByTheWay(onlyRead, 0), PlayerByKeys.toldByTheWay(played, 0));
    assertEquals(0, PlayerByKeys.toldByTheWay(played, 1), 1e-9);
  }
}
