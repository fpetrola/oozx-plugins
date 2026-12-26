package model.tests.remotedata;

import com.fpetrola.oozx.games.GameData;
import com.fpetrola.oozx.speccy.tools.remotedata.RemoteRepository;
import com.google.common.hash.Hashing;
import com.sun.net.httpserver.HttpServer;
import dev.crystal.plugins.api.Needs;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class RemoteRepositoryTest {
  private static final int BANK = 16384;
  private final Map<String, byte[]> served = new HashMap<>();
  private final List<String> asked = new ArrayList<>();
  private final String realHome = System.getProperty("user.home");
  private HttpServer server;
  private RemoteRepository repository;
  @TempDir Path temp;

  @BeforeEach
  void serve() throws IOException {
    System.setProperty("user.home", temp.toString());
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      String path = URLDecoder.decode(exchange.getRequestURI().getRawPath().substring(1), StandardCharsets.UTF_8);
      asked.add(path);
      byte[] body = served.get(path);
      exchange.sendResponseHeaders(body == null ? 404 : 200, body == null ? -1 : body.length);
      if (body != null) exchange.getResponseBody().write(body);
      exchange.close();
    });
    server.start();
    String index = """
        {"kind": "gfx", "from": "somebody/Games", "base": "http://127.0.0.1:%d/", "games": [
          {"folder": "Jilly's Game ’1", "keys": ["0000001", "sha256-ab"], "by": "Jane", "files": {
             "gfx": %s, "sna": %s, "gfb": %s}},
          {"folder": "Packed", "keys": ["0000002"], "files": {"ezx": %s}, "carries": ["gfx", "cfg"]}]}
        """.formatted(server.getAddress().getPort(),
        offer("Jilly's Game ’1", "A Game.GFX", "colours"), offer("Jilly's Game ’1", "A Game.SNA", "snapshot"),
        offer("Jilly's Game ’1", "ROM0.GFX", "of the rom"), offer("Packed", "packed.ezx", ezx()));
    repository = new RemoteRepository(List.of(Files.writeString(temp.resolve("index.json"), index).toUri().toURL()));
  }

  @AfterEach
  void stop() {
    server.stop(0);
    System.setProperty("user.home", realHome);
  }

  private String offer(String folder, String file, String content) {
    return offer(folder, file, content.getBytes(StandardCharsets.UTF_8));
  }

  private String offer(String folder, String file, byte[] content) {
    served.put(folder + "/" + file, content);
    return "[\"%s\", \"%s\"]".formatted(file, Hashing.sha256().hashBytes(content));
  }

  private GameData loose() {
    return repository.of("0000001", "gfx").get(0);
  }

  @Test
  void whatTheIndexHasIsToldWithoutAskingForAnything() {
    GameData data = loose();
    assertEquals("Jilly's Game ’1, recoloured by Jane (somebody/Games)", data.name());
    assertEquals("Packed (somebody/Games)", repository.of("0000002", "gfx").get(0).name());
    assertEquals("remote", data.origin());
    assertEquals(Set.of("gfx", "sna", "gfb"), data.companions());
    assertFalse(data.isHere());
    assertEquals(1, repository.of("sha256-ab", "gfx").size());
    assertEquals(List.of(), repository.of("0000009", "gfx"));
    assertEquals(List.of(), repository.of("0000001", "map"));
    assertEquals(List.of(), asked);
  }

  @Test
  void eachFileIsBroughtOnce() {
    GameData data = loose();
    for (int again = 0; again < 2; again++) {
      assertArrayEquals("colours".getBytes(), data.content());
      assertArrayEquals("of the rom".getBytes(), data.with("GFB").orElseThrow());
      assertArrayEquals("snapshot".getBytes(), data.with("sna").orElseThrow());
    }
    assertTrue(data.with("cfg").isEmpty());
    assertEquals(3, asked.size());
    assertTrue(data.isHere());
  }

  @Test
  void withTheServerGoneWhatWasBroughtIsReadAndTheRestSaysWhy() {
    GameData data = loose();
    data.content();
    server.stop(0);
    assertArrayEquals("colours".getBytes(), data.content());
    assertFalse(data.isHere());
    UncheckedIOException failed = assertThrows(UncheckedIOException.class, () -> data.with("sna"));
    assertNotNull(failed.getCause().getMessage());
  }

  @Test
  void aFileThatIsNotWhatTheIndexListsIsNotKept() {
    served.put("Jilly's Game ’1/A Game.GFX", "colo".getBytes());
    GameData data = loose();
    assertThrows(UncheckedIOException.class, data::content);
    data.with("sna");
    data.with("gfb");
    assertFalse(data.isHere());
    served.put("Jilly's Game ’1/A Game.GFX", "colours".getBytes());
    assertArrayEquals("colours".getBytes(), data.content());
    assertTrue(data.isHere());
  }

  @Test
  void whatWasBroughtAndCannotBeReadCountsAsNotHere() throws IOException {
    GameData data = loose();
    data.content();
    Path gfx;
    try (Stream<Path> kept = Files.walk(temp)) {
      gfx = kept.filter(file -> file.endsWith("A Game.GFX")).findFirst().orElseThrow();
    }
    Files.setPosixFilePermissions(gfx, Set.of());

    assertFalse(data.isHere());
    assertThrows(UncheckedIOException.class, data::content);
  }

  @Test
  void anEzxGivesTheColoursItCarriesAndWhatComesWithThem() {
    GameData data = repository.of("0000002", "gfx").get(0);
    assertEquals(Set.of("gfx", "cfg"), data.companions());
    assertEquals(List.of(), asked);
    assertEquals(3 * 8 * BANK, data.content().length);
    assertEquals("config", new String(data.with("cfg").orElseThrow()));
    assertEquals(1, asked.size());
    assertTrue(data.isHere());
  }

  @Test
  void theIndexThatShipsNamesEachGameOnceAndEveryEntryHasColours() {
    Map<String, List<String>> folders = new LinkedHashMap<>();
    RemoteRepository.shipped().forEach(index -> index.games().forEach(game -> {
      assertFalse(game.keys().isEmpty(), game.folder());
      assertTrue(game.files().containsKey("gfx") || game.carries().contains("gfx"), game.folder());
      game.keys().forEach(key -> folders.computeIfAbsent(key, any -> new ArrayList<>()).add(game.folder()));
    }));
    assertEquals(36, RemoteRepository.shipped().get(0).games().size());
    Set<List<String>> shared = folders.values().stream().filter(of -> of.size() > 1).collect(Collectors.toSet());
    assertEquals(Set.of(List.of("Game Over 1", "Game Over 2"), List.of("Sink Feel", "That Sink Filling")), shared);
  }

  @Test
  void noGameIsBroughtWithItsColoursButWhereTheyCannotBeLaidWithoutIt() {
    assertEquals(List.of("Bruce Lee", "Silk Worm"), RemoteRepository.shipped().get(0).games().stream()
        .filter(game -> game.files().containsKey("sna")).map(RemoteRepository.Entry::folder).toList());
  }

  @Test
  void aSpec256ThatWouldBringEverythingAtOnceCannotHaveIt() {
    assertArrayEquals(new String[]{"device-spec256"}, RemoteRepository.class.getAnnotation(Needs.class).value());
  }

  private static byte[] ezx() {
    ByteArrayOutputStream file = new ByteArrayOutputStream();
    file.writeBytes("Emuz".getBytes());
    file.writeBytes(new byte[10 * BANK]);
    byte[] state = new byte[95];
    state[0] = 1;
    file.writeBytes(state);
    chunk(file, "GFXM", new byte[1 + 8 * BANK]);
    chunk(file, "GFXC", "config".getBytes());
    return file.toByteArray();
  }

  private static void chunk(ByteArrayOutputStream file, String name, byte[] data) {
    file.writeBytes(name.getBytes());
    file.writeBytes(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(data.length).array());
    file.writeBytes(data);
  }
}
