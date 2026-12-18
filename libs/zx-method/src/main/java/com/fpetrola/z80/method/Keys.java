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
package com.fpetrola.z80.method;

/**
 * THE KEYS A GAME IS TOLD ARE HELD, as bits: 0 to 39 the keyboard, five a half row in the order the
 * port's high byte selects them, and 40 to 44 the Kempston joystick. What one port read says and how
 * each key is called live here and nowhere else.
 */
public final class Keys {
  public static final int KEMPSTON = 40, COUNT = 45;
  private static final String[] NAMES = {"CAPS", "Z", "X", "C", "V", "A", "S", "D", "F", "G", "Q", "W", "E", "R", "T",
      "1", "2", "3", "4", "5", "0", "9", "8", "7", "6", "P", "O", "I", "U", "Y", "ENTER", "L", "K", "J", "H",
      "SPACE", "SYM", "M", "N", "B", "KEMPSTON RIGHT", "KEMPSTON LEFT", "KEMPSTON DOWN", "KEMPSTON UP", "KEMPSTON FIRE"};

  private Keys() {
  }

  /** A read of the player's controls: the keyboard or the Kempston joystick. */
  public static boolean ofThePlayer(int port) {
    return ofTheKeyboard(port) || ofTheKempston(port);
  }

  private static boolean ofTheKeyboard(int port) {
    return (port & 1) == 0;
  }

  /** the interface looks only at A5, so any odd port with it low reads the joystick: 1F, and DF in Phantomas */
  private static boolean ofTheKempston(int port) {
    return (port & 0x21) == 0x01;
  }

  /** Whether this read asked for the keys, by what {@link #seen} looks at: the keyboard always, the Kempston unless the bus answered. */
  public static boolean read(int port, int value) {
    return ofTheKeyboard(port) || ofTheKempston(port) && value != 0xFF;
  }

  /** The keys this read saw held: every half row the port selects answers in the same five bits. */
  public static long seen(int port, int value) {
    long held = 0;
    if (ofTheKeyboard(port)) {
      for (int row = 0; row < 8; row++)
        if ((port >> 8 + row & 1) == 0)
          for (int bit = 0; bit < 5; bit++)
            if ((value >> bit & 1) == 0)
              held |= 1L << row * 5 + bit;
    } else if (ofTheKempston(port) && value != 0xFF) // 0xFF is the bus with no interface on it
      held = (long) (value & 0x1F) << KEMPSTON;
    return held;
  }

  public static String name(int key) {
    return key >= 0 && key < NAMES.length ? NAMES[key] : "?" + key;
  }
}
