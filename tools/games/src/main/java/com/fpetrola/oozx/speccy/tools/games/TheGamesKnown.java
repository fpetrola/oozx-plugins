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


package com.fpetrola.oozx.speccy.tools.games;

import com.fpetrola.oozx.api.Catalogues;
import com.fpetrola.oozx.api.GameDetail;
import com.fpetrola.oozx.api.GameSummary;
import com.fpetrola.oozx.api.Hit;
import com.fpetrola.oozx.api.KnowsTheGames;
import com.fpetrola.oozx.api.ZxInfoApiHandler;
import com.fpetrola.oozx.api.Zxdb;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.games.WhoTheGameIs;
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.oozx.speccy.devices.Desk;
import com.fpetrola.oozx.speccy.devices.WhatGameThisIs;
import com.fpetrola.oozx.speccy.media.DownloadAndUnzip;
import com.fpetrola.oozx.speccy.media.LocalGames;
import dev.crystal.plugins.api.Needs;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lo que este jar sabe de juegos, que es lo que el escritorio no sabe: cual es el que esta
 * cargado y que dice el catalogo de el.
 * <p>
 * Antes esto vivia en el escritorio, que para mostrar una caratula tenia que hablarle al
 * catalogo de ZXInfo. Un emulador sin este jar ahora no muestra detalles, y lo dice.
 * <p>
 * Un snapshot se reconoce por su RAM, que dice su formato: sin formatos quedaria anotado como desconocido.
 */
@Needs("device-snapshots")
public class TheGamesKnown implements WhatGameThisIs, WhoTheGameIs {

  @Override
  public Optional<TheGame.InTheCatalogue> gameIn(TheGame game) {
    try {
      // the start taken out of a recording is nobody's copy: it is asked about and not written down
      boolean recorded = game.offeredTo(step -> Optional.of(step).filter(one -> RzxSession.isRecording(one.toString()))).isPresent();
      return game.fileHandedTo(file -> whoIs(file, !recorded))
          .map(known -> TheGame.InTheCatalogue.of(known.id, known.title, Optional.ofNullable(machineOf(known.id))));
    } catch (RuntimeException notTakenApart) {
      return Optional.empty();
    }
  }

  @Override
  public Optional<String> screenOf(TheGame.InTheCatalogue game) {
    return screenIn(new Zxdb().details(game.id())).or(() -> screenIn(Catalogues.details(game.id())));
  }

  private static Optional<String> screenIn(GameDetail known) {
    return Optional.ofNullable(known).flatMap(game -> Optional.ofNullable(game.screenshots))
        .flatMap(screens -> screens.stream().findFirst()).map(ZxInfoApiHandler::mediaUrl);
  }

  @Override
  public Optional<String> keyOf(Path file) {
    return whoIs(file, false).map(known -> known.id);
  }

  /** Asked of the file itself, never of the shelf, which asks here. A recording is not a copy of a game. */
  private static Optional<GameSummary> whoIs(Path file, boolean writtenDown) {
    try {
      return Optional.ofNullable(writtenDown && !RzxSession.isRecording(file.toString()) ? LocalGames.whoIs(file)
          : TheSameGameOnThisMachine.askedOnly(LocalGames.library(), file));
    } catch (RuntimeException notRead) {
      return Optional.empty();
    }
  }

  /**
   * The machine the game was made for, as the catalogue that travels with the emulator says, so that a tape, which
   * does not say what it wants, starts on the right one. Only that catalogue is asked: this is on the way of
   * opening a file, and the one on the web can take seconds.
   */
  private static String machineOf(String id) {
    try {
      return GamesFrame.emulated(new Zxdb().game(id).machineType);
    } catch (RuntimeException notInIt) {
      return null;
    }
  }

  @Override
  public void show(TheGame game) {
    Optional<TheGame.InTheCatalogue> known = game.inTheCatalogue();
    about(Optional.of(game), known.map(TheGame.InTheCatalogue::id).orElse(null),
        known.map(TheGame.InTheCatalogue::title).orElse(null));
  }

  /** The card of a game, or of one there is no file of: what is known of it is its number, its name or both. */
  void about(Optional<TheGame> asked, String id, String title) {
    GameCard card = new GameCard(asked, again -> about(Optional.empty(), null, again));
    Desk.theOne().place(card);
    // At the right edge of the desk and no taller than it, so that it lands whole beside the machine playing the game.
    card.setSize(card.getWidth(), Math.min(card.getHeight(), Math.max(300, card.getParent().getHeight() - 24)));
    card.setLocation(Math.max(0, card.getParent().getWidth() - card.getWidth() - 12), 12);
    new SwingWorker<GameDetail, Void>() {
      protected GameDetail doInBackground() {
        return lookUp(asked, id, title);
      }

      protected void done() {
        try {
          card.fill(get());
        } catch (Exception itWouldNot) {
          card.fill(null);
        }
      }
    }.execute();
  }

  /**
   * Por su numero cuando se lo sabe, por el archivo cuando el catalogo lo reconoce, y recien al
   * final por el nombre, que es una adivinanza: el primer resultado de una busqueda no tiene por
   * que ser el juego que esta corriendo.
   */
  private GameDetail lookUp(Optional<TheGame> asked, String id, String title) {
    Optional<TheGame.InTheCatalogue> recognised = id == null ? asked.flatMap(this::gameIn) : Optional.empty();
    String number = recognised.map(TheGame.InTheCatalogue::id).orElse(id);
    String name = recognised.map(TheGame.InTheCatalogue::title).orElse(title);
    if (name == null || name.isEmpty()) {
      name = asked.map(game -> fileName(game).replaceAll("\\.(z80|sna|tap|tzx|szx|dsk|vg)$", "")).orElse(null);
    }
    if (number != null) {
      return withSomethingToShow(Catalogues.details(number), number, name);
    }
    if (name == null || name.isEmpty()) return null;
    List<Hit> found = Catalogues.search(name, KnowsTheGames.Slice.EVERYTHING);
    return found == null || found.isEmpty() ? null
        : withSomethingToShow(Catalogues.details(found.get(0)._id), null, name);
  }

  /** Lo que el catalogo no contesto, dicho con lo poco que se sabe, en vez de una ventana vacia. */
  private static GameDetail withSomethingToShow(GameDetail detail, String id, String name) {
    if (detail != null) return detail;
    GameDetail little = new GameDetail();
    little.id = id;
    little.title = name;
    little.screenshots = new ArrayList<>();
    little.description = "Game description not available";
    return little;
  }

  /** The name of its file: the part taken out of an archive when there were several. */
  static String fileName(TheGame game) {
    return game.part().orElseGet(() -> DownloadAndUnzip.nameOf(game.origin()));
  }
}
