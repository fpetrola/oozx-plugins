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

package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.speccy.screen.ScreenContext;
import com.fpetrola.oozx.speccy.screen.ScreenEffect;

import java.awt.image.BufferedImage;

/**
 * How big the picture is before it is scaled, for what is drawn over the window after: the screen alone,
 * or the border around it as well. Without it the sight on the player lands right only in the middle of
 * the screen -the window is the same shape either way-. It does nothing to the picture.
 */
@dev.crystal.plugins.api.Offers(value = "The screen/Picture measured", description = "Where the game's screen is in the window, for the sight and the minimap", icon = "ruler")
public class PictureMeasured implements ScreenEffect {
  @Override
  public String label() {
    return "Picture measured";
  }

  @Override
  public When when() {
    return When.ON_THE_PICTURE;
  }

  @Override
  public BufferedImage apply(BufferedImage picture, ScreenContext context) {
    Sighting.pictured(picture.getWidth(), picture.getHeight());
    return picture;
  }
}
