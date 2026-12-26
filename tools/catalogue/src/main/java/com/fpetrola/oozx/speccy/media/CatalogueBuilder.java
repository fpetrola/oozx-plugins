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
package com.fpetrola.oozx.speccy.media;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fpetrola.oozx.api.GameFingerprint;
import com.fpetrola.oozx.api.AdditionalDownload;
import com.fpetrola.oozx.api.GameEntry;
import com.fpetrola.oozx.speccy.modules.snapshot.SnapshotFormat;
import dev.plugdesk.app.Plugins;
import com.fpetrola.oozx.api.GameSummary;
import com.fpetrola.oozx.api.Screen;
import com.fpetrola.oozx.api.ZxInfoApiHandler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Builds the fingerprint catalogue: asks ZXInfo for the games people actually voted for, downloads
 * one image of each, and writes what they look like next to what they are.
 * <p>
 * It sits beside {@link DownloadAndUnzip} rather than in the zxinfo module because it is the one
 * that downloads; that module answers questions about the catalogue and knows nothing about files
 * on disk. It is a main rather than a test: it runs once against somebody else's server, takes
 * hours, and leaves an artefact behind.
 */
public class CatalogueBuilder {
  private static final long POLITE_PAUSE = 400;
  private static final int MOST_VOTED_KEPT = 5000;

  /** Args: the directory of the downloads and the catalogue, and how many games; or "aprendidos" and the catalogue. */
  public static void main(String[] args) throws Exception {
    if (args.length > 0 && args[0].equals("aprendidos")) {
      Path at = args.length == 2 ? Path.of(args[1]) : null;
      if (at == null) System.out.println("uso: CatalogueBuilder aprendidos <catalogue.json o su directorio>");
      else addLearnt(Files.isDirectory(at) ? at.resolve("catalogue.json") : at, LocalGames.learntFile(),
          new BufferedReader(new InputStreamReader(System.in)), System.out);
      return;
    }
    build(Path.of(args.length > 0 ? args[0] : "games"), args.length > 1 ? Integer.parseInt(args[1]) : 1000);
  }

  public static int addLearnt(Path catalogue, Path learnt, BufferedReader in, PrintStream out) throws IOException {
    GameFingerprint.Index index = new GameFingerprint.Index(), taught = new GameFingerprint.Index();
    index.load(catalogue);
    if (Files.exists(learnt)) {
      taught.load(learnt);
    }
    int before = index.size();
    for (GameFingerprint.Known known : taught.all()) {
      String said = known.game().id + "  " + known.game().title;
      GameFingerprint.Match other = index.identify(known.fingerprint());
      if (index.knows(known.game().id)) {
        out.println("ya estaba  " + said);
      } else if (other != null && other.score() >= LocalGames.CERTAINTY) {
        out.printf("dudoso     %s  se parece %.2f a %s  %s%n", said, other.score(), other.game().id, other.game().title);
      } else {
        out.println("nuevo      " + said);
        index.add(GameFingerprint.named(known.game().id, known.game().title), known.fingerprint());
      }
    }
    int fresh = index.size() - before;
    if (fresh > 0) {
      out.print("agregar " + fresh + " a " + catalogue + "? (los dudosos no) [s/N] ");
      out.flush();
      if ("s".equalsIgnoreCase(in.readLine())) {
        index.save(catalogue);
        return fresh;
      }
    }
    return 0;
  }

  public static void build(Path directory, int howMany) throws Exception {
    if (Plugins.found(SnapshotFormat.class).isEmpty()) throw new IllegalStateException(
        "Nothing here reads a snapshot, and its packed bytes would be written down as the game: put device-snapshots on the classpath.");
    Path catalogue = directory.resolve("catalogue.json");
    GameFingerprint.Index index = new GameFingerprint.Index();
    if (Files.exists(catalogue)) {
      index.load(catalogue);
    }
    ZxInfoApiHandler api = new ZxInfoApiHandler();
    List<GameSummary> wanted = mostVoted(api, directory).stream().limit(howMany).toList();
    System.out.println("juegos a fichar: " + wanted.size() + ", ya en el catalogo: " + index.size());
    int done = 0, failed = 0;
    for (GameSummary game : wanted) {
      if (index.knows(game.id)) {
        continue;
      }
      try {
        GameEntry entry = api.game(game.id);
        Path image = imageOf(api, entry, directory.resolve(game.id));
        if (image == null) {
          failed++;
          continue;
        }
        index.add(new GameFingerprint.Known(GameFingerprint.named(game.id, game.title), GameFingerprint.of(SnapshotPayload.of(image.toFile()))));
        index.save(catalogue);
        done++;
        System.out.println(done + "/" + wanted.size() + "  " + game + "  <- " + image.getFileName());
      } catch (IOException | RuntimeException failure) {
        failed++;
        System.out.println("  sin bajar: " + game + " (" + failure.getMessage() + ")");
      }
      Thread.sleep(POLITE_PAUSE);
    }
    System.out.println("fichados: " + done + ", sin bajar: " + failed + ", catalogo: " + index.size());
  }

  /**
   * The ranking, kept on disk: walking the whole catalogue for it takes far longer than the
   * downloads it feeds, and it does not change between runs. Asks for many more than any one run
   * needs, so that raising the count later costs downloads and not another walk.
   */
  private static List<GameSummary> mostVoted(ZxInfoApiHandler api, Path directory) throws IOException {
    Path ranking = directory.resolve("most-voted.json");
    ObjectMapper json = new ObjectMapper();
    if (Files.exists(ranking)) {
      return List.of(json.readValue(ranking.toFile(), GameSummary[].class));
    }
    List<GameSummary> voted = api.mostVoted(MOST_VOTED_KEPT);
    Files.createDirectories(directory);
    json.writeValue(ranking.toFile(), voted);
    return voted;
  }

  /** The one already on disk from an earlier run, or the best download the entry offers. */
  private static Path imageOf(ZxInfoApiHandler api, GameEntry entry, Path directory) throws IOException {
    if (Files.isDirectory(directory)) {
      try (var kept = Files.walk(directory)) {
        Path already = DownloadAndUnzip.chooseLoadable(kept.filter(Files::isRegularFile).toList());
        if (already != null) {
          return already;
        }
      }
    }
    Map<String, String> offers = ZxInfoApiHandler.filesOf(entry, DownloadAndUnzip::loadable);
    List<String> loadable = DownloadAndUnzip.byPreference(
        offers.keySet().stream().filter(DownloadAndUnzip::loadable).toList(), url -> url);
    // Down the list, not just its head: an entry offers several files and the first can come
    // back with nothing to load in it, which is not the same as the game having no file.
    for (String url : loadable) {
      Path image = DownloadAndUnzip.available(url) ? DownloadAndUnzip.fetch(url, directory) : null;
      if (image != null) {
        return image;
      }
    }
    return null;
  }
}
