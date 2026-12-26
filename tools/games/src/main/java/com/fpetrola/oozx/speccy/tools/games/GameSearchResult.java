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

import com.fpetrola.oozx.games.KeptGame;
import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.games.TheGame;

import com.fpetrola.oozx.plugins.BesideTheGame;
import com.fpetrola.oozx.rzx.RzxOption;
import com.fpetrola.oozx.speccy.devices.Desk;
import com.fpetrola.oozx.speccy.media.Download;
import com.fpetrola.oozx.speccy.media.LocalGames;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

/** A row of the list: what the catalogue or the disk says about one game. */
public class GameSearchResult {
  public String id;
  String title;
  String url;
  String screenshot1;
  String screenshot2;
  String filename;
  /** What the entry offers that cannot be loaded, for saying so instead of "no tape". */
  String offers;
  /** Whether the chosen file can be expected to come down; false for what the archive withholds. */
  boolean available;
  /** Every file the entry offers that could be loaded, best first, for choosing among them. */
  java.util.List<String> files = java.util.List.of();
  /** Extras the entry carries, for filters the server cannot apply itself. */
  /** The score World of Spectrum's voters gave it, 1 to 10, and how many voted; null when nobody did. */
  Double score;
  Integer votes;

  boolean hasRzx;
  boolean hasMap;
  /** The machine the catalogue says it is for, as the catalogue names it; null when it does not say. */
  String machine;
  /** The kind of thing the catalogue says it is; null when it does not say. */
  String genreType;
  /** The copies of this game on the disk; none for an entry to fetch. */
  java.util.List<String> here = java.util.List.of();
  /** Whether one of them had something beside it when the folders were last gone through. */
  boolean accompanied;
  private Boolean inColour;
  /** Whether ZXDB has been asked what a card shows of it and its name does not say. */
  boolean told;
  Integer year;
  /** The year and publisher, or what the file is called when the catalogue did not know it. */
  String subtitle;
  /** Whether it is on the disk, in how many copies, or on the net; null where that is not said. */
  String where;
  /** Recordings of this game offered for playing, from both catalogues. */
  java.util.List<RzxOption> recordings = java.util.List.of();
  /** The machine somebody picked on this card; null leaves it to the catalogue and the file. */
  String picked;
  /** The favourite or history entry this card stands for; null for a search result. */
  KeptGame kept;
  static Learner learner = LocalGames::learn;

  interface Learner {
    void learn(Path file, String id, String title, String genreType);
  }

  boolean onThisMachine() {
    return !here.isEmpty();
  }

  /** Whether a copy on this machine has Spec256's own colours beside it: a look at the disk, for those that are seen. */
  boolean inColour() {
    if (inColour == null) inColour = here.stream().anyMatch(copy -> BesideTheGame.whatIsBeside(copy) != null);
    return inColour;
  }

  String line() {
    return subtitle == null ? where : where == null ? subtitle : subtitle + "  -  " + where;
  }

  static Function<List<String>, String> asking(String label) {
    return parts -> Desk.theOne().choosePart(label, parts);
  }

  /** Brings nothing. Of a zip, the card's own file takes the best; a recording of it, or what was kept with no part, asks. */
  TheGame game(String from) {
    Function<List<String>, String> which = from.equals(filename) ? parts -> "" : asking(title);
    TheGame game = kept != null ? kept.on(Shelf.create(), asking(title))
        : id == null ? Shelf.create().of(from, which) : Shelf.create().of(from, which, TheGame.InTheCatalogue.of(id, title,
        Optional.ofNullable(GamesFrame.emulated(machine))));
    return picked == null ? game : game.onMachine(picked);
  }

  /** Opens the card's game. One of the catalogue brought from the net is then learnt, behind, from the file it got. */
  void open(Runnable whenDone) {
    TheGame game = game(filename);
    String known = id, called = title, kind = genreType;
    boolean catalogued = kept == null && known != null && Download.of(game.origin()).onThisDisk().isEmpty();
    Desk.theOne().open(game, () -> {
      whenDone.run();
      // A game that did not come down is not asked for again.
      if (catalogued && game.isHere())
        CompletableFuture.runAsync(() -> learner.learn(game.fileHandedTo(file -> file), known, called, kind)).exceptionally(failed -> {
          System.err.println("could not learn " + game.origin() + ": " + failed);
          return null;
        });
    });
  }

  public GameSearchResult(String _id, String title, String url, String screenshot1, String screenshot2, String filename) {
    id = _id;
    this.title = title;
    this.url = url;
    this.screenshot1 = screenshot1;
    this.screenshot2 = screenshot2;
    this.filename = filename;
  }
}
