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

package com.fpetrola.oozx.speccy.tools.cassette;

import com.fpetrola.oozx.games.GameData;
import com.fpetrola.oozx.games.TheGame;

import javax.swing.JButton;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/** The media a game brought, of the endings a device takes: shown only while one of them is not in the device. */
class FromTheGame extends JButton {

  private record Medium(String name, Set<File> files) {
  }

  private final List<String> endings;
  private final Consumer<File> choose;
  private Optional<TheGame> asked = Optional.empty();
  private Collection<Medium> brought = List.of();
  private Collection<File> in = List.of();

  FromTheGame(List<String> endings, Consumer<File> choose) {
    super("From the game");
    this.endings = endings;
    this.choose = choose;
    setToolTipText("Put in another one of those the game came with");
    addActionListener(e -> menu().show(this, 0, getHeight()));
    setVisible(false);
  }

  /** Cheap enough for every refresh: the game is asked once, away from the screen. */
  void offer(Optional<TheGame> game, Collection<File> in) {
    this.in = in;
    if (!asked.equals(game)) {
      asked = game;
      brought = List.of();
      game.ifPresent(now -> CompletableFuture.supplyAsync(() -> broughtBy(now)).whenComplete((media, failed) ->
          SwingUtilities.invokeLater(() -> arrived(game, media, failed))));
    }
    setVisible(brought.stream().anyMatch(medium -> Collections.disjoint(medium.files(), this.in)));
  }

  JPopupMenu menu() {
    JPopupMenu menu = new JPopupMenu();
    brought.forEach(medium -> menu.add(medium.name()).addActionListener(e -> choose.accept(medium.files().iterator().next())));
    return menu;
  }

  private void arrived(Optional<TheGame> game, Collection<Medium> media, Throwable failed) {
    if (failed != null) {
      System.err.println("The media of the game could not be read: " + failed);
    } else if (asked.equals(game)) {
      brought = media;
      offer(game, in);
    }
  }

  private Collection<Medium> broughtBy(TheGame game) {
    Map<ByteBuffer, Medium> byContent = new LinkedHashMap<>();
    for (String ending : endings) {
      for (GameData datum : game.dataOf(ending)) {
        datum.fileHandedTo(Path::toFile).ifPresent(file -> byContent.computeIfAbsent(ByteBuffer.wrap(datum.content()),
            content -> new Medium(datum.name(), new LinkedHashSet<>())).files().add(file));
      }
    }
    return List.copyOf(byContent.values());
  }
}
