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

package com.fpetrola.oozx.speccy.devices.ay;

import com.fpetrola.oozx.speccy.peripherals.Peripheral;
import com.google.inject.AbstractModule;
import com.fpetrola.oozx.Extension;

/** The sound chip a machine has, the one a +3 wires differently, and the box for a machine with none. */
@dev.crystal.plugins.api.Offers(value = "Inside the machine/AY sound chip", description = "The three-voice sound chip of the 128 and later, for every machine and box that has one", icon = "wave-sine")
public class AyDevices extends AbstractModule implements Extension {
  @Override
  public java.util.List<Class<? extends Peripheral>> devices() {
    return java.util.List.of(AyPeripheral.class, AyPlus3Peripheral.class, AyTimexPeripheral.class);
  }
}
