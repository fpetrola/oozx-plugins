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


package com.fpetrola.oozx.speccy.devices.spec256;

import com.fpetrola.oozx.Extension;
import com.fpetrola.oozx.speccy.peripherals.Peripheral;
import com.fpetrola.z80.cpu.Core;
import com.google.inject.AbstractModule;
import com.google.inject.multibindings.Multibinder;

/**
 * The game beside the colours is a snapshot of whatever kind, read by whoever reads that kind:
 * nothing here names one of their classes, so only this says they have to be here.
 */
@dev.crystal.plugins.api.Needs({"device-snapshots"})
public class Spec256Devices extends AbstractModule implements Extension {
  protected void configure() {
    Multibinder.newSetBinder(binder(), Core.class).addBinding().to(Spec256Core.class);
    com.fpetrola.oozx.config.Settings.mirror(binder(), Spec256Peripheral.SETTINGS, Spec256Peripheral.class, "colourless");
  }

  @Override
  public java.util.List<Class<? extends Peripheral>> devices() {
    return java.util.List.of(Spec256Peripheral.class);
  }
}
