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

import dev.crystal.plugins.api.Needs;
import dev.crystal.plugins.api.Offers;

import com.fpetrola.oozx.speccy.devices.Equipment;
import com.fpetrola.oozx.speccy.devices.MachineFrame;

/** What it maps is a recording, which starts from a snapshot, and the mappings are what gives back its sound chip. */
@Needs("tool-mappings")
@Offers(value = "The game lab/Map", description = "A game of rooms, mapped as you play it", icon = "map")
public class MapEquipment implements Equipment {
  public String name() {
    return "Map";
  }

  public MachineFrame open() {
    return new MapFrame();
  }
}
