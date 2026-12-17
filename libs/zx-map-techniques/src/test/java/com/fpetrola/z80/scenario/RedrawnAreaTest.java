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
 * panel changes all the time, and one of its cells changes with every room walked out of. What is drawn again when a
 * room is left, and changes while it is played, is where the game is played; the panel is not.
 */
class RedrawnAreaTest {
  private static final int X = 0x9000, Y = 0x9001;
  /** a font of 96 letters, each one's eight rows of pixels different from any other's */
  private static final byte[] FONT = new byte[768];

  static {
    for (int letter = 1; letter < 96; letter++)
      for (int pixels = 0; pixels < 8; pixels++)
        FONT[letter * 8 + pixels] = (byte) (pixels == 0 ? 0 : letter * 7 + pixels * 13 | 0x81);
  }

  private final int[] memory = new int[0x10000];
  private final Timeline.Builder game = new Timeline.Builder("by hand", address -> memory[address]);
  private int tick;
  private boolean scoreWhenLeaving;
  private int tall = 16;
  private boolean named, jumps;

  @Test
  void whereTheGameIsPlayedIsWhatARoomLeftDrawsAgain() {
    assertArrayEquals(new int[]{1, 30, 8, 135}, playFiveRooms());
  }

  /** Bruce Lee: the score is right over where the game is played, and it went up once just as a room was left. */
  @Test
  void aPanelThatChangedOnceWithARoomLeftIsNotWhereTheGameIsPlayed() {
    scoreWhenLeaving = true;
    assertArrayEquals(new int[]{1, 30, 8, 135}, playFiveRooms());
  }

  /** Antiriad: what is drawn of the player is as tall as half the screen when it is measured, and would take in the panel under where the game is played. */
  @Test
  void aTallPlayerDoesNotTakeInThePanel() {
    tall = 100;
    assertArrayEquals(new int[]{1, 30, 8, 135}, playFiveRooms());
  }

  /** Jet Set Willy: the room's name, right under the room, is written with every room in the letters of the ROM. */
  @Test
  void theRoomsNameUnderItIsNotWhereTheGameIsPlayed() {
    named = true;
    assertArrayEquals(new int[]{1, 30, 8, 135}, playFiveRooms());
  }

  /** Zorro: the player jumps over the score, which no room draws again. */
  @Test
  void aJumpOverTheScoreDoesNotTakeItIn() {
    jumps = true;
    assertArrayEquals(new int[]{1, 30, 8, 135}, playFiveRooms());
  }

  private int[] playFiveRooms() {
    room(1);
    walk(80, 160);
    for (int number = 2; number <= 5; number++) {
      room(number);
      at(80);
      walk(80, 160);
    }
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
    return RedrawnArea.of(timeline, out, FONT);
  }

  private void walk(int from, int to) {
    for (int x = from; x != to; x += Integer.signum(to - from))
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
    // the room's name, on the line right under it, in the letters of the font
    if (named)
      for (int column = 4; column < 20; column++)
        for (int pixels = 0; pixels < 8; pixels++)
          memory[0x4000 | (136 & 0xC0) << 5 | pixels << 8 | (136 & 0x38) << 2 | column] = FONT[((number * 11 + column) % 95 + 1) * 8 + pixels] & 0xFF;
    // the score, on the line right over where the game is played
    if (scoreWhenLeaving && number == 3)
      memory[0x4000 | 12] = 0x55;
  }

  private void at(int x) {
    memory[X] = x;
    // a jump now and then, up and down, so high that its top is drawn over the score on the top line
    int up = x % 20 <= 8 ? x % 20 : Math.max(0, 16 - x % 20);
    int y = jumps ? (up == 8 ? 2 : 80 - 10 * up) : 80;
    memory[Y] = y;
    memory[0x4000 | x / 8] = y < 8 ? 0x3C : 0;
    // something moves about the room while it is played, a column at a time, top to bottom
    int column = 1 + tick * 7 % 30;
    for (int line = 8; line <= 135; line += 8)
      memory[0x4000 | (line & 0xC0) << 5 | (line & 0x38) << 2 | column] ^= 0xFF;
    // the score in the panel, which changes every tick
    memory[0x5000 | 5] = tick & 0xFF;
    memory[0x5A85] = tick * 3 & 0x7F;
    game.sample(0, tick++, address -> memory[address]);
  }
}
