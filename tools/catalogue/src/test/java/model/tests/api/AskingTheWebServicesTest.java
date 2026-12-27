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

package model.tests.api;

import com.fpetrola.oozx.api.Catalogues;
import com.fpetrola.oozx.api.Hit;
import com.fpetrola.oozx.api.KnowsTheGames;
import com.fpetrola.oozx.api.ZxInfoApiHandler;
import com.fpetrola.oozx.api.Zxdb;
import com.sun.net.httpserver.HttpServer;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Which web service is asked first, and how its answers travel. */
class AskingTheWebServicesTest {
  @Test
  void thisProjectsServiceIsAskedFirstThenZxInfosThenZxdbHere() {
    List<String> asked = Catalogues.all().stream().map(KnowsTheGames::where).toList();

    assertEquals(List.of("zxinfo.zxinfo-worker.workers.dev", "zxinfo.dk", new Zxdb().where()), asked.subList(0, 3));
  }

  @Test
  void anAnswerIsAskedForCompressedAndRead() throws IOException {
    assertEquals("Manic Miner", titleAnswered("Manic Miner", true));
  }

  @Test
  void anAnswerThatComesUncompressedIsReadToo() throws IOException {
    assertEquals("Manic Miner", titleAnswered("Manic Miner", false));
  }

  /** A walk of the catalogue asks for a thousand entries at once, some sixteen megabytes once decompressed. */
  @Test
  void anAnswerOfManyMegabytesIsReadWhole() throws IOException {
    String title = "x".repeat(16_000_000);

    assertEquals(title.length(), titleAnswered(title, true).length());
  }

  /** With no page of its own the server answers 404 to everything, as a retired service does. */
  @Test
  void aGameItDoesNotHaveIsNoAnswerButASearchItDoesNotHaveIsAFailure() throws IOException {
    HttpServer web = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    web.start();
    try {
      ZxInfoApiHandler service = new ZxInfoApiHandler("http://127.0.0.1:" + web.getAddress().getPort());

      assertNull(service.game("9999999"));
      assertNull(service.details("9999999"));
      assertThrows(NotFoundException.class, () -> service.search("manic"));
      assertThrows(NotFoundException.class, service::metadata);
    } finally {
      web.stop(0);
    }
  }

  @Test
  void anAnswerThatNeverEndsOnceDecompressedIsRefused() {
    assertThrows(ProcessingException.class, () -> titleAnswered("Manic Miner", true, 80_000_000));
  }

  /** Page after page as the gallery goes on: as many as it draws at a time, none twice, and an empty one at the end. */
  @Test
  void aSearchGoesOnWhereItsLastPageEnded() throws IOException {
    List<String> sizes = new ArrayList<>();
    HttpServer web = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    web.createContext("/v3/search", exchange -> {
      Map<String, String> asked = Arrays.stream(exchange.getRequestURI().getQuery().split("&")).map(one -> one.split("=", 2))
          .collect(Collectors.toMap(one -> one[0], one -> one[1]));
      sizes.add(asked.get("size"));
      byte[] page = IntStream.range(0, 130).skip(Integer.parseInt(asked.get("offset"))).limit(Integer.parseInt(asked.get("size")))
          .mapToObj(id -> "{\"_id\":\"" + id + "\"}").collect(Collectors.joining(",", "{\"hits\":{\"hits\":[", "]}}")).getBytes();
      exchange.getResponseHeaders().add("Content-Type", "application/json");
      exchange.sendResponseHeaders(200, page.length);
      exchange.getResponseBody().write(page);
      exchange.close();
    });
    web.start();
    try {
      ZxInfoApiHandler service = new ZxInfoApiHandler("http://127.0.0.1:" + web.getAddress().getPort());
      List<String> found = new ArrayList<>();
      List<Hit> page;
      do {
        page = service.search("game", KnowsTheGames.Slice.EVERYTHING, found.size());
        page.forEach(hit -> found.add(hit._id));
      } while (!page.isEmpty());

      assertEquals(IntStream.range(0, 130).mapToObj(String::valueOf).toList(), found);
      assertEquals(List.of("60", "60", "60", "60"), sizes);
    } finally {
      web.stop(0);
    }
  }

  private static String titleAnswered(String title, boolean compressed) throws IOException {
    return titleAnswered(title, compressed, 0);
  }

  private static String titleAnswered(String title, boolean compressed, int blanksBefore) throws IOException {
    AtomicReference<String> accepted = new AtomicReference<>();
    byte[] json = ("{\"hits\":{\"hits\":[{\"_id\":\"1\",\"_source\":{\"title\":\"" + title + "\"}}]}}").getBytes();
    ByteArrayOutputStream body = new ByteArrayOutputStream();
    try (var out = compressed ? new GZIPOutputStream(body) : body) {
      out.write(" ".repeat(blanksBefore).getBytes());
      out.write(json);
    }
    HttpServer web = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    web.createContext("/v3/search", exchange -> {
      accepted.set(exchange.getRequestHeaders().getFirst("Accept-Encoding"));
      exchange.getResponseHeaders().add("Content-Type", "application/json");
      if (compressed) exchange.getResponseHeaders().add("Content-Encoding", "gzip");
      exchange.sendResponseHeaders(200, body.size());
      exchange.getResponseBody().write(body.toByteArray());
      exchange.close();
    });
    web.start();
    try {
      String answered = new ZxInfoApiHandler("http://127.0.0.1:" + web.getAddress().getPort())
          .search("manic").getFirst()._source.title;
      assertEquals("gzip", accepted.get(), "only what it can decompress");
      return answered;
    } finally {
      web.stop(0);
    }
  }
}
