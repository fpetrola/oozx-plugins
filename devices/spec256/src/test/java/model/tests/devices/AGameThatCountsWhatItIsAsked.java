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

import com.fpetrola.oozx.games.GameData;
import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.games.TheGame;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/** A game that counts how often its data is asked for. */
class AGameThatCountsWhatItIsAsked implements TheGame {
  private final TheGame game;
  int asked;

  AGameThatCountsWhatItIsAsked(String chosen) {
    game = Shelf.create().of(chosen);
  }

  @Override
  public Optional<InTheCatalogue> inTheCatalogue() {
    return game.inTheCatalogue();
  }

  @Override
  public TheGame onMachine(String machine) {
    return game.onMachine(machine);
  }

  @Override
  public String origin() {
    return game.origin();
  }

  @Override
  public boolean isHere() {
    return game.isHere();
  }

  @Override
  public Optional<String> part() {
    return game.part();
  }

  @Override
  public <T> T fileHandedTo(Function<Path, T> whoReadsIt) {
    return game.fileHandedTo(whoReadsIt);
  }

  @Override
  public <T> Optional<T> offeredTo(Function<Path, Optional<T>> whoTakesIt) {
    return game.offeredTo(whoTakesIt);
  }

  @Override
  public boolean isTheSameAs(TheGame other) {
    return game.isTheSameAs(other);
  }

  @Override
  public List<GameData> dataOf(String kind) {
    asked++;
    return game.dataOf(kind);
  }

  @Override
  public List<GameData> dataOf(Predicate<String> name) {
    asked++;
    return game.dataOf(name);
  }

  @Override
  public void keep(String kind, String name, Map<String, byte[]> set) {
    game.keep(kind, name, set);
  }
}
