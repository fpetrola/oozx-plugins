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
import com.fpetrola.z80.method.techniques.PlayerPosition;
import com.fpetrola.z80.method.techniques.RedrawnArea;
import com.fpetrola.z80.method.techniques.WaysOut;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

/**
 * Saboteur: the player is big and never gets near the top nor the bottom of where the game is played, and under it a
 * panel changes all the time, and one of its cells changes with every room walked out of. What is drawn again when a room is left is where the game is played; the panel is not.
 */
class RedrawnAreaTest {
  private static final int X = 0x9000, Y = 0x9001;

  private final int[] memory = new int[0x10000];
  private final Timeline.Builder game = new Timeline.Builder("by hand", address -> memory[address]);
  private int tick;
  private boolean scoreWhenLeaving;
  private int tall = 16;

  @Test
  void whereTheGameIsPlayedIsWhatARoomLeftDrawsAgain() {
    assertArrayEquals(new int[]{1, 30, 8, 135}, playThreeRooms());
  }

  /** Bruce Lee: the score is right over where the game is played, and it went up once just as a room was left. */
  @Test
  void aPanelThatChangedOnceWithARoomLeftIsNotWhereTheGameIsPlayed() {
    scoreWhenLeaving = true;
    assertArrayEquals(new int[]{1, 30, 8, 135}, playThreeRooms());
  }

  /** Antiriad: what is drawn of the player is as tall as half the screen when it is measured, and would take in the panel under where the game is played. */
  @Test
  void aTallPlayerDoesNotTakeInThePanel() {
    tall = 100;
    assertArrayEquals(new int[]{1, 30, 8, 135}, playThreeRooms());
  }

  private int[] playThreeRooms() {
    room(1);
    walk(80, 160);
    room(2);
    at(80);
    walk(80, 160);
    room(3);
    at(80);
    walk(80, 120);
    Timeline timeline = game.build();
    WaysOut out = new WaysOut(timeline, new PlayerPosition.Kept() {
      public int xCell() {
        return X;
      }

      public int yCell() {
        return Y;
      }

      public int[] box(int x, int y) {
        return new int[]{x / 8, 2, y, tall};
      }

      public int[] trail(Timeline of, boolean ofTheRow) {
        return of.trail(ofTheRow ? Y : X);
      }
    });
    return RedrawnArea.of(timeline, out);
  }

  private void walk(int from, int to) {
    for (int x = from; x != to; x += Integer.signum(to - from) * 4)
      at(x);
    at(to);
  }

  /** the room: columns 1 to 30, pixel lines 8 to 135 */
  private void room(int number) {
    for (int line = 8; line <= 135; line++)
      for (int column = 1; column <= 30; column++)
        memory[0x4000 | (line & 0xC0) << 5 | (line & 7) << 8 | (line & 0x38) << 2 | column] = (line * 31 + column) * number & 0xFF | 1;
    // the rooms seen, in the panel: it changes with a room walked out of, but apart from where the game is played
    memory[0x5A9C] = number;
    // the score, on the line right over where the game is played
    if (scoreWhenLeaving && number == 3)
      memory[0x4000 | 12] = 0x55;
  }

  private void at(int x) {
    memory[X] = x;
    memory[Y] = 80;
    // the score in the panel, which changes every tick
    memory[0x5000 | 5] = tick & 0xFF;
    memory[0x5A85] = tick * 3 & 0x7F;
    game.sample(0, tick++, address -> memory[address]);
  }
}
