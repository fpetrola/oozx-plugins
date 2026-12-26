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
package model.tests.devices;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.nio.file.Files;
import java.nio.file.Path;

/** A home of its own for each test: what is chosen for a game is kept there, by what is in the game. */
public class AHomeOfItsOwn implements BeforeEachCallback, AfterEachCallback {
  private String was;

  @Override
  public void beforeEach(ExtensionContext context) throws Exception {
    was = System.getProperty("user.home");
    System.setProperty("user.home", Files.createTempDirectory(Files.createDirectories(Path.of(was)), "own-").toString());
  }

  @Override
  public void afterEach(ExtensionContext context) {
    System.setProperty("user.home", was);
  }
}
