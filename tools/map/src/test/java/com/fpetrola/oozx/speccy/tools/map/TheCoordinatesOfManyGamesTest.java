/*
 *
 *  * Copyright (c) 2023-2026 Fernando Damian Petrola
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *
 *  *      http://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */
package com.fpetrola.oozx.speccy.tools.map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fpetrola.z80.analysis.RecordedTimeline;
import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Engine;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Store;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.CoordinatesScenario;
import com.fpetrola.z80.method.techniques.PlayerPosition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * THE BENCH OF COORDINATES: every recording of banco-coordenadas.json, its timeline kept between
 * runs, deduced with the coordinates' scenario. One row each in target/banco-coordenadas.tsv, to be
 * compared game by game with the run before, and for each game whose player was found a sheet of
 * twelve moments with the box drawn where the board says the player is: looking at it is what
 * checks a game nobody wrote the truth of. What it holds the techniques to is verdad.json: the cells
 * it names have to be the ones found, and the row says besides whether they came out proven.
 */
@EnabledIfSystemProperty(named = "coordenadas.banco", matches = "true")
class TheCoordinatesOfManyGamesTest {
  private static final Path OUT = Path.of("target/banco-coordenadas"), TABLE = Path.of("target/banco-coordenadas.tsv");
  private static final Path KEPT = Path.of(System.getProperty("user.home"), ".cache/oozx/lineas-de-tiempo");

  @Test
  @Timeout(value = 120, unit = TimeUnit.MINUTES)
  void thePlayerOfEveryGameWhoseTruthIsKnownIsFound() throws Exception {
    ObjectMapper json = new ObjectMapper();
    JsonNode truth = json.readTree(getClass().getResourceAsStream("/verdad.json"));
    Files.createDirectories(OUT);
    dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", "Generated");
    List<String> rows = new ArrayList<>(List.of("juego\treloj\ttics\tcuadros por tic\tpares probados\tpares ambiguos\tX\tY\tveredicto\tverdad\tsegundos\tcandidatas\tse mueven solas\tmapa por saltos\tmapa del armador"));
    List<String> missed = new ArrayList<>();
    try {
      for (JsonNode game : json.readTree(getClass().getResourceAsStream("/banco-coordenadas.json")).get("juegos")) {
        String name = game.get("juego").asText();
        File recording = new File(System.getenv("HOME"), game.get("grabacion").asText());
        long started = System.currentTimeMillis();
        try {
          Timeline timeline = RecordedTimeline.kept(recording, KEPT);
          Blackboard board = Engine.run(new CoordinatesScenario(Deduced.QUIET), Capture.ofTimeline(timeline)).board();
          List<Fact> xs = board.ofType("player_x"), ys = board.ofType("player_y"), pairs = board.ofType("on_screen");
          String known = "sin verdad";
          Map<Integer, String> onTheirOwn = new java.util.TreeMap<>();
          board.ofType("autonomous").forEach(f -> onTheirOwn.put(f.lo(), String.valueOf(f.proof().evidence().get("kind"))));
          java.util.Set<Integer> human = new java.util.TreeSet<>();
          board.ofType("human_moves").forEach(f -> human.add(f.lo()));
          Map<Integer, String> notThePlayer = new java.util.TreeMap<>();
          board.ofType("not_the_player").forEach(f -> notThePlayer.put(f.lo(), String.valueOf(f.proof().evidence().get("why"))));
          for (JsonNode told : truth.get("juegos"))
            if (told.get("grabacion").asText().equals(game.get("grabacion").asText()) && told.get("jugador").size() > 0) {
              List<Integer> acceptable = new ArrayList<>();
              for (String field : new String[]{"jugador", "jugador_tambien"})
                if (told.has(field))
                  told.get(field).forEach(cell -> acceptable.add(Integer.decode(cell.asText())));
              if (!human.contains(Integer.decode(told.get("jugador").get(0).asText())))
                missed.add(name + ": " + told.get("jugador").get(0).asText() + " does not move as a person moves it");
              for (String field : new String[]{"jugador", "jugador_tambien", "sala"})
                if (told.has(field))
                  for (JsonNode cell : told.get(field).isArray() ? told.get(field) : List.of(told.get(field)))
                    if (onTheirOwn.containsKey(Integer.decode(cell.asText())))
                      missed.add(name + ": " + cell.asText() + " is taken for a " + onTheirOwn.get(Integer.decode(cell.asText())));
                    else if (!field.equals("sala") && notThePlayer.containsKey(Integer.decode(cell.asText())))
                      missed.add(name + ": " + cell.asText() + " is not the player because " + notThePlayer.get(Integer.decode(cell.asText())));
              boolean right = !xs.isEmpty() && acceptable.contains(xs.get(0).lo()) && (told.get("jugador").size() < 2 || acceptable.contains(ys.get(0).lo()));
              known = right ? "coincide" : "NO COINCIDE";
              if (!right)
                missed.add(name);
            }
          rows.add(String.join("\t", name, timeline.clock(), String.valueOf(timeline.ticks()), framesATick(timeline),
              String.valueOf(pairs.stream().filter(p -> p.proof().holds()).count()), String.valueOf(pairs.stream().filter(p -> !p.proof().holds()).count()),
              xs.isEmpty() ? "-" : xs.get(0).key() + " " + xs.get(0).proof().evidence().get("read"), ys.isEmpty() ? "-" : ys.get(0).key() + " " + ys.get(0).proof().evidence().get("read"),
              xs.isEmpty() ? "ninguno" : xs.get(0).proof().verdict() + ": " + xs.get(0).proof().reason(), known, String.valueOf((System.currentTimeMillis() - started) / 1000),
              candidates(timeline, board, onTheirOwn.keySet(), notThePlayer.keySet()) + "; se mueven como persona " + human.size()
                  + (xs.isEmpty() ? "" : human.contains(xs.get(0).lo()) ? " (la X hallada entre ellas)" : " (la X hallada NO)"),
              "se mueven solas: " + onTheirOwn.values().stream().collect(java.util.stream.Collectors.groupingBy(k -> k, java.util.TreeMap::new, java.util.stream.Collectors.counting()))
                  + (xs.isEmpty() ? "" : onTheirOwn.containsKey(xs.get(0).lo()) || onTheirOwn.containsKey(ys.get(0).lo()) ? "; EL JUGADOR HALLADO ENTRE ELLAS" : "")));
          if (!xs.isEmpty() && Boolean.getBoolean("coordenadas.mapas"))
            rows.set(rows.size() - 1, rows.get(rows.size() - 1) + "\t" + mapped(recording, PlayerPosition.keptOn(board), xs.get(0).key() + " " + ys.get(0).key(),
                OUT.resolve("mapa-" + name.replaceAll("[^A-Za-z0-9]+", "-") + ".png").toFile()));
          if (!xs.isEmpty())
            rows.set(rows.size() - 1, rows.get(rows.size() - 1) + "\t" + byLeaps(timeline, PlayerPosition.keptOn(board), com.fpetrola.z80.method.techniques.RoomCell.on(board),
                OUT.resolve("saltos-" + name.replaceAll("[^A-Za-z0-9]+", "-") + ".png").toFile()));
          if (!xs.isEmpty())
            sheet(timeline, board, xs.get(0).lo(), ys.get(0).lo(), OUT.resolve(name.replaceAll("[^A-Za-z0-9]+", "-") + ".png").toFile());
        } catch (Exception | LinkageError e) {
          rows.add(name + "\tno se pudo: " + e);
        }
        System.out.println(rows.get(rows.size() - 1));
      }
    } finally {
      dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", null);
    }
    Files.write(TABLE, rows);
    assertTrue(missed.isEmpty(), "the player was not found where the truth says, or a cell of the truth moves on its own, in " + missed + "; see " + TABLE.toAbsolutePath());
  }

  /** how many cells change, and follow the screen, before and after taking away those that move on their own. */
  private static String candidates(Timeline timeline, Blackboard board, java.util.Set<Integer> onTheirOwn, java.util.Set<Integer> notThePlayer) {
    java.util.BitSet copies = new java.util.BitSet(0x10000), axis = new java.util.BitSet(0x10000);
    board.ofType("screen_copy").forEach(f -> copies.set(f.lo(), f.hi() + 1));
    board.ofType("screen_column").forEach(f -> axis.set(f.lo()));
    board.ofType("screen_row").forEach(f -> axis.set(f.lo()));
    int changing = 0, changingLeft = 0, changingNotThePlayer = 0, followed = axis.cardinality(), followedLeft = 0, followedNotThePlayer = 0;
    for (int cell = 0x5B00; cell < 0x10000; cell++) {
      boolean moves = !copies.get(cell) && timeline.changesOf(cell).length >= 20, left = !onTheirOwn.contains(cell), player = left && !notThePlayer.contains(cell);
      changing += moves ? 1 : 0;
      changingLeft += moves && left ? 1 : 0;
      changingNotThePlayer += moves && player ? 1 : 0;
      followedLeft += axis.get(cell) && left ? 1 : 0;
      followedNotThePlayer += axis.get(cell) && player ? 1 : 0;
    }
    return String.format("cambian %d, sin las solas %d, pueden ser el jugador %d; la pantalla sigue %d, sin las solas %d, pueden ser el jugador %d",
        changing, changingLeft, changingNotThePlayer, followed, followedLeft, followedNotThePlayer);
  }

  /**
   * The game mapped as the plugin maps it, with the player's place told from the cells the board keeps
   * instead of found out by the plugin: once to find the room's memory, once more knowing it. The map
   * is drawn beside the sheets; what comes back is how many rooms and ways it has.
   */
  private static String mapped(File recording, PlayerPosition.Kept kept, String how, File into) throws Exception {
    long started = System.currentTimeMillis();
    com.fpetrola.oozx.rzx.RzxSession session = Mapping.open(recording);
    Mapping.Pass found = Mapping.play(session, new RoomVariable(session.getSpeccy().memory::peek), told(session, kept, how), new Mapping.Watching() {
    });
    session = Mapping.open(recording);
    Mapping.Pass known = Mapping.play(session, new RoomVariable(session.getSpeccy().memory::peek, found.roomVariable().survivors()), told(session, kept, how), new Mapping.Watching() {
    });
    Mapping.draw(known.rooms(), into);
    return String.format("%d salas, %d caminos votados, %d no dibujados como se votaron, sala en %d bytes, %d s", known.rooms().rooms().size(), Mapping.votedWays(known.rooms()),
        Mapping.undrawn(known.rooms()), known.roomVariable().survivors().size(), (System.currentTimeMillis() - started) / 1000);
  }

  private static PlayerVariable told(com.fpetrola.oozx.rzx.RzxSession session, PlayerPosition.Kept kept, String how) {
    var memory = session.getSpeccy().memory;
    return new PlayerVariable(memory::peek).told(() -> {
      int[] box = kept.box(memory.peek(kept.xCell()) & 0xff, memory.peek(kept.yCell()) & 0xff);
      return new int[]{box[0], box[2]};
    }, how);
  }

  /** The map by the player's leaps, made a tick at a time to the end of the recording and drawn. */
  private static String byLeaps(Timeline timeline, PlayerPosition.Kept kept, int[] roomCell, File into) throws Exception {
    LeapMap map = new LeapMap(timeline, kept, roomCell);
    while (map.advance()) {
    }
    BufferedImage drawn = map.drawn();
    if ((long) drawn.getWidth() * drawn.getHeight() < 60_000_000L)
      javax.imageio.ImageIO.write(drawn, "png", into);
    return "por saltos: " + map.told();
  }

  /** how many frames most ticks last, and the share of the ticks that last that. */
  private static String framesATick(Timeline timeline) {
    int[] lasting = new int[65];
    for (int tick = 1; tick < timeline.ticks(); tick++)
      lasting[Math.min(64, timeline.frame(tick) - timeline.frame(tick - 1))]++;
    int most = 0;
    for (int frames = 0; frames < lasting.length; frames++)
      if (lasting[frames] > lasting[most])
        most = frames;
    return most + " (" + 100L * lasting[most] / Math.max(1, timeline.ticks() - 1) + "%)";
  }

  /** twelve moments spread over the changes of the player's cells, each with the box the board says the player is in. */
  private static void sheet(Timeline timeline, Blackboard board, int x, int y, File into) throws Exception {
    int[] xs = timeline.trail(x), ys = timeline.trail(y);
    List<Integer> moved = new ArrayList<>();
    for (int tick = 1; tick + 1 < xs.length; tick++)
      if (xs[tick] != xs[tick - 1] || ys[tick] != ys[tick - 1])
        moved.add(tick + 1);
    BufferedImage sheet = new BufferedImage(4 * 256, 3 * 192, BufferedImage.TYPE_INT_RGB);
    Graphics2D on = sheet.createGraphics();
    int[] display = new int[0x1B00];
    for (int address = 0x4000; address < 0x5B00; address++)
      display[address - 0x4000] = timeline.initial(address);
    for (int tick = 0, moment = 0; tick < timeline.ticks() && moment < 12 && !moved.isEmpty(); tick++) {
      for (int change = timeline.firstChange(tick); change < timeline.firstChange(tick + 1) && timeline.address(change) < 0x5B00; change++)
        display[timeline.address(change) - 0x4000] = timeline.value(change);
      if (tick != moved.get(Math.min(moved.size() - 1, moment * moved.size() / 12 + moved.size() / 24)))
        continue;
      int left = moment % 4 * 256, top = moment / 4 * 192;
      byte[] screen = new byte[display.length];
      for (int offset = 0; offset < screen.length; offset++)
        screen[offset] = (byte) display[offset];
      on.drawImage(Screens.picture(screen, null), left, top, null);
      int[] box = PlayerPosition.keptOn(board).box(xs[tick - 1], ys[tick - 1]);
      on.setColor(Color.RED);
      on.drawRect(left + box[0] * 8 - 1, top + box[2] - 1, box[1] * 8 + 1, box[3] + 1);
      on.setColor(Color.YELLOW);
      on.drawString("tic " + tick, left + 4, top + 12);
      moment++;
    }
    on.dispose();
    javax.imageio.ImageIO.write(sheet, "png", into);
  }

}
