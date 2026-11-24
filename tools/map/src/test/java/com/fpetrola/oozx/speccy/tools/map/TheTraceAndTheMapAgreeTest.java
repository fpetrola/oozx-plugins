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
package com.fpetrola.oozx.speccy.tools.map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fpetrola.z80.ide.rzx.RzxParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * THE SMALL BENCH: every game whose truth is known (verdad.json), mapped as the plugin maps it and
 * deduced from its trace, one row each in target/banco-mapas.tsv. What it holds the techniques to is
 * the truth; what it reports besides is whether the map and the trace agree.
 */
class TheTraceAndTheMapAgreeTest {
  private static final Path TABLE = Path.of("target/banco-mapas.tsv");

  @Test
  @Timeout(value = 40, unit = TimeUnit.MINUTES)
  void theTraceFindsTheRoomOfEveryGameWhoseRoomIsKnown() throws Exception {
    JsonNode truth = new ObjectMapper().readTree(getClass().getResourceAsStream("/verdad.json"));
    List<String> rows = new ArrayList<>(List.of("juego\tsala\tselectores\tla traza la tiene\tel mapa la tiene\tcoinciden\tsegundos"));
    List<String> missed = new ArrayList<>();
    for (JsonNode game : truth.get("juegos")) {
      File recording = new File(System.getenv("HOME"), game.get("grabacion").asText());
      if (!game.has("sala"))
        continue;
      if (!recording.isFile()) {
        rows.add(game.get("juego").asText() + "\tsin grabacion: " + recording);
        continue;
      }
      int room = Integer.decode(game.get("sala").asText());
      Deduced deduced = Deduced.of(new RzxParser().parseFile(recording.getPath()));
      Mapping.Pass pass = Mapping.twice(recording, new Mapping.Watching() {
      }, new Mapping.Watching() {
      });
      boolean traced = deduced.selectors().contains(room), mapped = pass.roomVariable().survivors().contains(room);
      rows.add(String.join("\t", game.get("juego").asText(), hex(room), deduced.selectors().stream().map(TheTraceAndTheMapAgreeTest::hex).toList().toString(),
          String.valueOf(traced), String.valueOf(mapped), String.valueOf(deduced.agreesWith(pass.roomVariable())), String.valueOf(deduced.took / 1000)));
      if (!traced)
        missed.add(game.get("juego").asText());
    }
    Files.write(TABLE, rows);
    assertTrue(missed.isEmpty(), "the trace did not find the room of " + missed + "; see " + TABLE.toAbsolutePath());
  }

  private static String hex(int address) {
    return String.format("0x%04X", address);
  }
}
