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

import com.fpetrola.oozx.speccy.modules.input.AwtKeyTable;
import com.fpetrola.oozx.speccy.modules.keyboard.Combination;
import com.fpetrola.oozx.speccy.modules.keyboard.KeyMatrix;
import com.fpetrola.oozx.speccy.modules.keyboard.PcLayout;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/** The emulator's keyboard, typed on through an AWT component. */
public class MiniZXKeyboard implements KeyListener {
  private final KeyMatrix matrix = new KeyMatrix();
  private final PcLayout layout = new PcLayout();
  private final AwtKeyTable keys = new AwtKeyTable();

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
    return layout.produces(keys.keyOf(event.getKeyCode()));
  }
}
