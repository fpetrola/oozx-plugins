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
package com.fpetrola.oozx.speccy.devices.spec256.tags;

import com.fpetrola.oozx.Speccy;

import java.nio.file.Path;

/**
 * What tagging needs of a recording: its machine as the recording starts, the colours laid beside it, and its frames
 * one after another. A session on an RZX answers it (back to the first frame when colours are laid, as
 * {@code RzxSession.besideOf} does), and so does a machine a test sets up. Each run of tags takes one of its own:
 * runs in parallel never share a machine.
 */
public interface Recording {
  /** The machine, at the recording's first frame until frames are played. */
  Speccy machine();

  /** The game's colours, and its rules, from the files beside this one: from here the recording plays on the nine. */
  void colouredBy(Path colours);

  /** One more frame; false when the recording has no more. */
  boolean playFrame();
}
