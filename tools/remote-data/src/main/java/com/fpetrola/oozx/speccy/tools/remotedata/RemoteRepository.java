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

package com.fpetrola.oozx.speccy.tools.remotedata;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fpetrola.oozx.speccy.modules.snapshot.SnapshotFormat;
import com.fpetrola.oozx.games.GameData;
import com.fpetrola.oozx.games.GameDataSource;
import com.fpetrola.oozx.speccy.media.Download;
import com.fpetrola.oozx.speccy.media.DownloadAndUnzip;
import com.google.common.hash.Hashing;
import dev.crystal.plugins.api.Needs;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Data of games kept in somebody's public repository, listed by an index that travels here: what there is of a game is
 * told from the index alone, and a file is brought from its owner the first time its content is read.
 * <p>
 * It needs Spec256 by version: one that reads the content of all there is when a game is opened would bring it all.
 */
@Needs("device-spec256")
public class RemoteRepository implements GameDataSource {
  public record Index(String kind, String from, String base, List<Entry> games) {
  }

  /** A packed one has a single "ezx" file, and says in {@code carries} what is inside. */
  public record Entry(String folder, List<String> keys, String by, Map<String, Filed> files, List<String> carries) {
  }

  @JsonFormat(shape = JsonFormat.Shape.ARRAY)
  public record Filed(String name, String sha256) {
  }

  private final List<Index> indexes;

  public RemoteRepository() {
    indexes = shipped();
  }

  public RemoteRepository(List<URL> indexes) {
    this.indexes = indexes.stream().map(RemoteRepository::read).toList();
  }

  public static List<Index> shipped() {
    return List.of(read(RemoteRepository.class.getResource("/spec256-games.json")));
  }

  private static Index read(URL index) {
    try {
      return new ObjectMapper().readValue(index, Index.class);
    } catch (IOException unreadable) {
      throw new UncheckedIOException(unreadable);
    }
  }

  @Override
  public List<GameData> of(String key, String kind) {
    return indexes.stream().filter(index -> index.kind().equals(kind)).flatMap(index -> index.games().stream()
        .filter(game -> game.keys().contains(key)).map(game -> data(index, game))).toList();
  }

  private static GameData data(Index index, Entry game) {
    Filed packed = game.files().get("ezx");
    return new GameData() {
      @Override
      public String name() {
        return game.folder() + (game.by() == null ? "" : ", recoloured by " + game.by()) + " (" + index.from() + ")";
      }

      @Override
      public String origin() {
        return "remote";
      }

      @Override
      public byte[] content() {
        return with(index.kind()).orElseThrow();
      }

      @Override
      public boolean isHere() {
        return game.files().values().stream().allMatch(file -> kept(address(index, game, file), file));
      }

      @Override
      public Optional<byte[]> with(String kind) {
        String part = kind.toLowerCase();
        if (packed == null) {
          return Optional.ofNullable(game.files().get(part)).map(file -> bytes(address(index, game, file), file));
        }
        if (!game.carries().contains(part)) return Optional.empty();
        bytes(address(index, game, packed), packed);
        Path file = DownloadAndUnzip.placeFor(address(index, game, packed));
        return dev.plugdesk.app.Plugins.found(SnapshotFormat.class).stream()
            .flatMap(format -> Optional.ofNullable(format.carriedIn(file.toFile()).get(part)).stream()).findFirst();
      }

      @Override
      public Set<String> companions() {
        return packed == null ? game.files().keySet() : Set.copyOf(game.carries());
      }
    };
  }

  private static String address(Index index, Entry game, Filed file) {
    return index.base() + escaped(game.folder()) + "/" + escaped(file.name());
  }

  private static String escaped(String name) {
    return URLEncoder.encode(name, StandardCharsets.UTF_8).replace("+", "%20");
  }

  /** Whether what the index lists was brought already; anything else found in its place is dropped. */
  private static boolean kept(String address, Filed listed) {
    Path place = DownloadAndUnzip.placeFor(address);
    try {
      if (!Files.isRegularFile(place)) return false;
      if (Hashing.sha256().hashBytes(Files.readAllBytes(place)).toString().equals(listed.sha256())) return true;
      Files.delete(place);
      return false;
    } catch (IOException unreadable) {
      return false;
    }
  }

  private static byte[] bytes(String address, Filed listed) {
    try {
      if (!kept(address, listed)) {
        Download.of(address).brought();
        if (!kept(address, listed)) throw new IOException(listed.name() + " did not arrive as the index lists it");
      }
      return Files.readAllBytes(DownloadAndUnzip.placeFor(address));
    } catch (IOException notBrought) {
      throw new UncheckedIOException(notBrought);
    }
  }
}
