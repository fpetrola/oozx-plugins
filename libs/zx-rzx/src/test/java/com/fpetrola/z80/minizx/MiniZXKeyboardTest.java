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

package com.fpetrola.z80.minizx;

import org.junit.jupiter.api.Test;

import java.awt.Component;
import java.awt.event.KeyEvent;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MiniZXKeyboardTest {
  private final MiniZXKeyboard keyboard = new MiniZXKeyboard();

  private static KeyEvent event(int id, int code) {
    return new KeyEvent(new Component() {
    }, id, 0, 0, code, KeyEvent.CHAR_UNDEFINED);
  }

  private void press(int... codes) {
    for (int code : codes) keyboard.keyPressed(event(KeyEvent.KEY_PRESSED, code));
  }

  private void release(int code) {
    keyboard.keyReleased(event(KeyEvent.KEY_RELEASED, code));
  }

  private int row(int high) {
    return keyboard.readKeyboardPort(high << 8 | 0xfe, true) & 0x1f;
  }

  @Test
  void nothingPressedReadsAllUp() {
    assertEquals(0x1f, row(0x00));
  }

  @Test
  void aReadAndsEverySelectedRow() {
    press(KeyEvent.VK_A, KeyEvent.VK_2);
    assertEquals(0x1e, row(0xfd));
    assertEquals(0x1d, row(0xf7));
    assertEquals(0x1c, row(0xf5));
    assertEquals(0x1f, row(0xfe));
  }

  @Test
  void releaseAndReset() {
    press(KeyEvent.VK_A, KeyEvent.VK_S);
    release(KeyEvent.VK_A);
    assertEquals(0x1d, row(0xfd));
    keyboard.reset();
    assertEquals(0x1f, row(0x00));
  }

  @Test
  void enterSpaceAndShifts() {
    press(KeyEvent.VK_ENTER, KeyEvent.VK_SPACE);
    assertEquals(0x1e, row(0xbf));
    assertEquals(0x1e, row(0x7f));
    press(KeyEvent.VK_SHIFT, KeyEvent.VK_CONTROL);
    assertEquals(0x1e, row(0xfe));
    assertEquals(0x1c, row(0x7f));
    release(KeyEvent.VK_CONTROL);
    press(KeyEvent.VK_ALT);
    assertEquals(0x1c, row(0x7f));
  }

  @Test
  void cursorsAreFiveToEightAndBackspaceIsCapsShiftZero() {
    press(KeyEvent.VK_LEFT);
    assertEquals(0x0f, row(0xf7));
    press(KeyEvent.VK_DOWN, KeyEvent.VK_UP, KeyEvent.VK_RIGHT);
    assertEquals(0x1f & ~0x1c, row(0xef));
    keyboard.reset();
    press(KeyEvent.VK_BACK_SPACE);
    assertEquals(0x1e, row(0xfe));
    assertEquals(0x1e, row(0xef));
  }

  @Test
  void punctuationTypesItsSymbol() {
    press(KeyEvent.VK_PERIOD);
    assertEquals(0x19, row(0x7f));
  }

  @Test
  void keysWhoseCodeMatchesACharacterTypeNothing() {
    press(KeyEvent.VK_F1, KeyEvent.VK_DELETE, KeyEvent.VK_PAGE_UP, KeyEvent.VK_NUMPAD0);
    assertEquals(0x1f, row(0x00));
  }
}
