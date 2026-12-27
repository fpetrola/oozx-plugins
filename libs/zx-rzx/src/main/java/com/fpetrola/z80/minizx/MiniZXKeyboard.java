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

import com.fpetrola.oozx.speccy.modules.input.Input.InputKey;
import com.fpetrola.oozx.speccy.modules.keyboard.Combination;
import com.fpetrola.oozx.speccy.modules.keyboard.KeyMatrix;
import com.fpetrola.oozx.speccy.modules.keyboard.PcLayout;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Arrays;

/** The emulator's keyboard, typed on through an AWT component. */
public class MiniZXKeyboard implements KeyListener {
  private final KeyMatrix matrix = new KeyMatrix();
  private final PcLayout layout = new PcLayout();

  public final void reset() {
    matrix.releaseAll();
  }

  public int readKeyboardPort(int port, boolean mapJoysticks) {
    return matrix.read(port >> 8) & 0xff;
  }

  @Override
  public void keyPressed(KeyEvent event) {
    produces(event).pressOn(matrix);
  }

  @Override
  public void keyReleased(KeyEvent event) {
    produces(event).releaseOn(matrix);
  }

  @Override
  public void keyTyped(KeyEvent event) {
  }

  private Combination produces(KeyEvent event) {
    return layout.produces(inputKey(event.getKeyCode()));
  }

  private static InputKey inputKey(int code) {
    return switch (code) {
      case KeyEvent.VK_ENTER -> InputKey.INPUT_KEY_Return;
      case KeyEvent.VK_BACK_SPACE -> InputKey.INPUT_KEY_BackSpace;
      case KeyEvent.VK_CAPS_LOCK -> InputKey.INPUT_KEY_Caps_Lock;
      case KeyEvent.VK_SHIFT -> InputKey.INPUT_KEY_Shift_L;
      case KeyEvent.VK_CONTROL -> InputKey.INPUT_KEY_Control_L;
      case KeyEvent.VK_ALT -> InputKey.INPUT_KEY_Alt_L;
      case KeyEvent.VK_META -> InputKey.INPUT_KEY_Meta_L;
      case KeyEvent.VK_LEFT -> InputKey.INPUT_KEY_Left;
      case KeyEvent.VK_DOWN -> InputKey.INPUT_KEY_Down;
      case KeyEvent.VK_UP -> InputKey.INPUT_KEY_Up;
      case KeyEvent.VK_RIGHT -> InputKey.INPUT_KEY_Right;
      default -> ascii(code);
    };
  }

  /** AWT numbers these keys as their characters, which is how InputKey numbers them too; the rest of its codes collide. */
  private static InputKey ascii(int code) {
    boolean letter = code >= KeyEvent.VK_A && code <= KeyEvent.VK_Z;
    boolean same = letter || code >= KeyEvent.VK_0 && code <= KeyEvent.VK_9 || " \t\u001b,-./;=".indexOf(code) >= 0;
    int value = letter ? Character.toLowerCase(code) : code;
    return Arrays.stream(InputKey.values()).filter(key -> same && key.getValue() == value).findFirst()
        .orElse(InputKey.INPUT_KEY_NONE);
  }
}
