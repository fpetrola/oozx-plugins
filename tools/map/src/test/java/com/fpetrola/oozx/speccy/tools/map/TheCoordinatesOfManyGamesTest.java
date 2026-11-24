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
  private static final int[] COLOURS = {0x000000, 0x0000D7, 0xD70000, 0xD700D7, 0x00D700, 0x00D7D7, 0xD7D700, 0xD7D7D7};

  @Test
  @Timeout(value = 120, unit = TimeUnit.MINUTES)
  void thePlayerOfEveryGameWhoseTruthIsKnownIsFound() throws Exception {
    ObjectMapper json = new ObjectMapper();
    JsonNode truth = json.readTree(getClass().getResourceAsStream("/verdad.json"));
    Files.createDirectories(OUT);
    dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", "Generated");
    List<String> rows = new ArrayList<>(List.of("juego\treloj\ttics\tcuadros por tic\tpares probados\tpares ambiguos\tX\tY\tveredicto\tverdad\tsegundos\tmapa por saltos\tmapa del armador"));
    List<String> missed = new ArrayList<>();
    try {
      for (JsonNode game : json.readTree(getClass().getResourceAsStream("/banco-coordenadas.json")).get("juegos")) {
        String name = game.get("juego").asText();
        File recording = new File(System.getenv("HOME"), game.get("grabacion").asText());
        long started = System.currentTimeMillis();
        try {
          Timeline timeline = RecordedTimeline.kept(recording, KEPT);
          Blackboard board = Engine.run(new CoordinatesScenario(QUIET), Capture.ofTimeline(timeline)).board();
          List<Fact> xs = board.ofType("player_x"), ys = board.ofType("player_y"), pairs = board.ofType("on_screen");
          String known = "sin verdad";
          for (JsonNode told : truth.get("juegos"))
            if (told.get("grabacion").asText().equals(game.get("grabacion").asText()) && told.get("jugador").size() > 0) {
              List<Integer> acceptable = new ArrayList<>();
              for (String field : new String[]{"jugador", "jugador_tambien"})
                if (told.has(field))
                  told.get(field).forEach(cell -> acceptable.add(Integer.decode(cell.asText())));
              boolean right = !xs.isEmpty() && acceptable.contains(xs.get(0).lo()) && (told.get("jugador").size() < 2 || acceptable.contains(ys.get(0).lo()));
              known = right ? "coincide" : "NO COINCIDE";
              if (!right)
                missed.add(name);
            }
          rows.add(String.join("\t", name, timeline.clock(), String.valueOf(timeline.ticks()), framesATick(timeline),
              String.valueOf(pairs.stream().filter(p -> p.proof().holds()).count()), String.valueOf(pairs.stream().filter(p -> !p.proof().holds()).count()),
              xs.isEmpty() ? "-" : xs.get(0).key() + " " + xs.get(0).proof().evidence().get("read"), ys.isEmpty() ? "-" : ys.get(0).key() + " " + ys.get(0).proof().evidence().get("read"),
              xs.isEmpty() ? "ninguno" : xs.get(0).proof().verdict() + ": " + xs.get(0).proof().reason(), known, String.valueOf((System.currentTimeMillis() - started) / 1000)));
          if (!xs.isEmpty() && Boolean.getBoolean("coordenadas.mapas"))
            rows.set(rows.size() - 1, rows.get(rows.size() - 1) + "\t" + mapped(recording, PlayerPosition.keptOn(board), xs.get(0).key() + " " + ys.get(0).key(),
                OUT.resolve("mapa-" + name.replaceAll("[^A-Za-z0-9]+", "-") + ".png").toFile()));
          if (!xs.isEmpty())
            rows.set(rows.size() - 1, rows.get(rows.size() - 1) + "\t" + byLeaps(timeline, PlayerPosition.keptOn(board),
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
    assertTrue(missed.isEmpty(), "the player was not found where the truth says in " + missed + "; see " + TABLE.toAbsolutePath());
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

  /**
   * THE MAP BY THE PLAYER'S LEAPS ALONE, with no memory of the room: when the column or the row goes
   * from one end of its range to the other, having last stepped towards that end, a room was left by that side -unless the room come into is
   * the one just left, which is a world that goes round inside one screen-, and the next one is the square beside it. When the screen is drawn again with
   * no such leap -a death, a door, a teleport- the room is the one whose picture this one's is, or,
   * when none is, the first of a new block, since nothing says where it lies. A room come into by a
   * side whose picture is a known room's elsewhere is that room: the way went round. Each square keeps the
   * screen as it was just before it was left.
   */
  private static String byLeaps(Timeline timeline, PlayerPosition.Kept kept, File into) throws Exception {
    int ticks = timeline.ticks();
    int[] xs = timeline.trail(kept.xCell()), ys = timeline.trail(kept.yCell()), column = new int[ticks], row = new int[ticks], pixels = new int[ticks + 1];
    int[] least = {99999, 99999}, most = {-99999, -99999};
    for (int tick = 0; tick < ticks; tick++) {
      int[] box = kept.box(xs[tick], ys[tick]);
      column[tick] = box[0];
      row[tick] = box[2];
      for (int change = timeline.firstChange(tick); change < timeline.firstChange(tick + 1) && timeline.address(change) < 0x5800; change++)
        pixels[tick]++;
    }
    for (int tick = 1; tick < ticks; tick++)
      if (Math.abs(column[tick] - column[tick - 1]) <= 2 && Math.abs(row[tick] - row[tick - 1]) < 16 && (column[tick] != column[tick - 1] || row[tick] != row[tick - 1])) {
        least[0] = Math.min(least[0], column[tick]);
        most[0] = Math.max(most[0], column[tick]);
        least[1] = Math.min(least[1], row[tick]);
        most[1] = Math.max(most[1], row[tick]);
      }
    // every tick a room is left in: by a side (one leap, with the screen drawn again about then) or with no side told (drawn again alone)
    int[] across = new int[ticks], down = new int[ticks];
    boolean[] left = new boolean[ticks];
    int goingAcross = 0, goingDown = 0, unmoved = 0;
    for (int tick = 1; tick < ticks; tick++) {
      int sideways = leap(column[tick - 1], column[tick], least[0], most[0]), upOrDown = leap(row[tick - 1], row[tick], least[1], most[1]);
      // a way out is walked out by: the last step taken along that way went towards the side left by
      if (sideways != 0 && sideways != goingAcross || upOrDown != 0 && upOrDown != goingDown) {
        unmoved++;
        sideways = upOrDown = 0;
      }
      if (Math.abs(column[tick] - column[tick - 1]) <= 2 && column[tick] != column[tick - 1])
        goingAcross = Integer.signum(column[tick] - column[tick - 1]);
      if (Math.abs(row[tick] - row[tick - 1]) < 16 && row[tick] != row[tick - 1])
        goingDown = Integer.signum(row[tick] - row[tick - 1]);
      if (sideways != 0 ^ upOrDown != 0) {
        across[tick] = sideways;
        down[tick] = upOrDown;
        left[tick] = true;
      }
    }
    if (Boolean.getBoolean("coordenadas.choques")) {
      int unread = 0, shown = 0;
      for (int tick = 1; tick < ticks; tick++) {
        boolean big = Math.abs(column[tick] - column[tick - 1]) >= 8 || Math.abs(row[tick] - row[tick - 1]) >= 40;
        if (!big || left[tick])
          continue;
        boolean redrawn = false;
        for (int around = Math.max(0, tick - 3); around <= Math.min(ticks - 1, tick + 8); around++)
          redrawn |= pixels[around] > 1024;
        unread++;
        if (shown++ < 12)
          System.out.printf("  SALTO NO LEIDO tic %d: columna %d->%d fila %d->%d (rangos %d..%d y %d..%d); redibujo cerca %b, pixeles %d %d %d%n", tick, column[tick - 1], column[tick], row[tick - 1], row[tick],
              least[0], most[0], least[1], most[1], redrawn, pixels[tick - 1], pixels[tick], pixels[Math.min(ticks - 1, tick + 1)]);
      }
      System.out.println("  saltos grandes no leidos como salida: " + unread);
    }
    for (int tick = 1; tick < ticks; tick++) {
      boolean aLeapNear = false;
      for (int around = Math.max(0, tick - 8); around <= Math.min(ticks - 1, tick + 8); around++)
        aLeapNear |= across[around] != 0 || down[around] != 0;
      if (pixels[tick] > 1024 && pixels[tick - 1] <= 1024 && !aLeapNear)
        left[tick] = true;
    }
    // where the game is played: as far as the player ever gets, with what is drawn of them; the rest is a panel
    int[] size = kept.box(xs[0], ys[0]);
    int[] area = {Math.max(0, least[0]), Math.min(31, most[0] + size[1] - 1), Math.max(0, least[1]) & ~7, Math.min(191, most[1] + size[3] - 1) | 7};
    // one square a room: beside the one left when a side was told; otherwise the square whose picture this one's is, or a new block
    java.util.Map<Long, int[]> screens = new java.util.LinkedHashMap<>(), pictures = new java.util.LinkedHashMap<>();
    boolean[] moved = new boolean[0x1800];
    int[] display = new int[0x1B00];
    for (int address = 0x4000; address < 0x5B00; address++)
      display[address - 0x4000] = timeline.initial(address);
    int x = 0, y = 0, block = 0, blocks = 1, sidewaysLeft = 0, upOrDownLeft = 0, backToAKnownRoom = 0, newBlocks = 0, joined = 0, clashes = 0, entered = 0, wentRound = 0;
    long cameFrom = at(0, 0, 0);
    boolean bySide = true;
    for (int tick = 1; tick <= ticks; tick++) {
      if (tick == ticks || left[tick]) {
        int[] shown = display.clone(), picture = display.clone();
        for (int at = 0; at < 0x1800; at++)
          if (moved[at])
            picture[at] = -1;
        if (bySide && tick - entered >= 5 && screens.containsKey(cameFrom) && alike(screens.get(cameFrom), picture, area)) {
          block = (int) (cameFrom >> 40);
          x = xOf(cameFrom);
          y = yOf(cameFrom);
          wentRound++;
        }
        if (tick - entered >= 5) {
          Long known = null;
          long here = at(block, x, y);
          if (screens.containsKey(here) && alike(screens.get(here), picture, area))
            known = here;
          for (java.util.Map.Entry<Long, int[]> square : screens.entrySet())
            if (known == null && alike(square.getValue(), picture, area))
              known = square.getKey();
          if (Boolean.getBoolean("coordenadas.choques"))
            LIKENESS[(int) Math.min(10, screens.values().stream().mapToDouble(other -> likeness(other, picture, area)).max().orElse(0) * 10)]++;
          if (known != null && known != here && bySide && known >> 40 != block && joins(screens, block, (int) (known >> 40), xOf(known) - x, yOf(known) - y, area)) {
            // come by a side into a room known in another block: the two are one space, and this block moves over to fit
            java.util.Map<Long, int[]> shifted = new java.util.LinkedHashMap<>();
            for (java.util.Map.Entry<Long, int[]> square : screens.entrySet())
              shifted.put(square.getKey() >> 40 == block ? at((int) (known >> 40), xOf(square.getKey()) + xOf(known) - x, yOf(square.getKey()) + yOf(known) - y) : square.getKey(), square.getValue());
            screens.clear();
            screens.putAll(shifted);
            java.util.Map<Long, int[]> shownMoved = new java.util.LinkedHashMap<>();
            for (java.util.Map.Entry<Long, int[]> square : pictures.entrySet())
              shownMoved.put(square.getKey() >> 40 == block ? at((int) (known >> 40), xOf(square.getKey()) + xOf(known) - x, yOf(square.getKey()) + yOf(known) - y) : square.getKey(), square.getValue());
            pictures.clear();
            pictures.putAll(shownMoved);
            joined++;
          }
          if (known != null) {
            backToAKnownRoom += known == here ? 0 : 1;
            block = (int) (known >> 40);
            x = xOf(known);
            y = yOf(known);
          } else if (!bySide || screens.containsKey(here)) {
            // no side told, or the square beside holds another room: nothing says where this one lies
            clashes += bySide ? 1 : 0;
            if (Boolean.getBoolean("coordenadas.choques"))
              System.out.printf("  BLOQUE %d en tic %d (cuadro %d), estadia %d tics, %s; venia de casilla %d,%d bloque %d; parecido con la mejor conocida %.2f; el personaje entro en columna %d fila %d%n", blocks, tick, timeline.frame(Math.min(tick, ticks - 1)), tick - entered,
                  bySide ? String.format("entro por un lado a una casilla ocupada (parecido %.2f)", likeness(screens.get(here), picture, area)) : "redibujo sin salto", x, y, block,
                  screens.values().stream().mapToDouble(other -> likeness(other, picture, area)).max().orElse(0), column[entered], row[entered]);
            block = blocks++;
            x = y = 0;
            newBlocks++;
          }
        }
        if (tick - entered >= 5 || bySide && !screens.containsKey(at(block, x, y))) {
          screens.put(at(block, x, y), picture);
          pictures.put(at(block, x, y), shown);
        }
        if (tick == ticks)
          break;
        bySide = across[tick] != 0 || down[tick] != 0;
        cameFrom = at(block, x, y);
        x += across[tick];
        y += down[tick];
        sidewaysLeft += Math.abs(across[tick]);
        upOrDownLeft += Math.abs(down[tick]);
        entered = tick;
      }
      // the room is drawn in the first ticks of the stay; what changes after that is something moving in it
      if (tick - entered == 4)
        java.util.Arrays.fill(moved, false);
      for (int change = timeline.firstChange(tick); change < timeline.firstChange(tick + 1) && timeline.address(change) < 0x5B00; change++) {
        display[timeline.address(change) - 0x4000] = timeline.value(change);
        if (timeline.address(change) < 0x5800)
          moved[timeline.address(change) - 0x4000] = true;
      }
    }
    // the blocks one under another, each as wide and high as its squares reach, each square cut to where the game is played
    int wide = (area[1] - area[0] + 1) * 8, high = area[3] - area[2] + 1, width = 1, height = 0, drawnBlocks = 0;
    int[] top = new int[blocks], leftmost = new int[blocks];
    for (int one = 0; one < blocks; one++) {
      int which = one, minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
      for (long square : screens.keySet())
        if (square >> 40 == which) {
          minX = Math.min(minX, xOf(square));
          maxX = Math.max(maxX, xOf(square));
          minY = Math.min(minY, yOf(square));
          maxY = Math.max(maxY, yOf(square));
        }
      if (minX > maxX)
        continue;
      drawnBlocks++;
      leftmost[one] = minX;
      top[one] = height - minY;
      width = Math.max(width, maxX - minX + 1);
      height += maxY - minY + 2;
    }
    if (width * height > 900)
      return screens.size() + " casillas, demasiado desparramadas para dibujar";
    BufferedImage map = new BufferedImage(width * wide, height * high, BufferedImage.TYPE_INT_RGB);
    Graphics2D on = map.createGraphics();
    on.setColor(Color.DARK_GRAY);
    on.fillRect(0, 0, map.getWidth(), map.getHeight());
    BufferedImage whole = new BufferedImage(256, 192, BufferedImage.TYPE_INT_RGB);
    for (java.util.Map.Entry<Long, int[]> square : pictures.entrySet()) {
      paint(whole, square.getValue(), 0, 0);
      on.drawImage(whole.getSubimage(area[0] * 8, area[2], wide, high), (xOf(square.getKey()) - leftmost[(int) (square.getKey() >> 40)]) * wide,
          (yOf(square.getKey()) + top[(int) (square.getKey() >> 40)]) * high, null);
    }
    on.dispose();
    javax.imageio.ImageIO.write(map, "png", into);
    if (Boolean.getBoolean("coordenadas.choques")) {
      System.out.println("  parecido de cada llegada con la sala conocida que mas se le parece, por decimos: " + java.util.Arrays.toString(LIKENESS));
      java.util.Arrays.fill(LIKENESS, 0);
    }
    return String.format("por saltos: %d casillas en %d bloques (%d x %d); zona de juego columnas %d..%d filas %d..%d; %d salidas de costado, %d hacia arriba o abajo; %d vueltas a una sala conocida, %d bloques enganchados, %d casillas ya ocupadas por otra sala, %d vueltas dentro de la misma pantalla, %d saltos de punta a punta sin venir caminando hacia ese lado",
        screens.size(), drawnBlocks, width, height, area[0], area[1], area[2], area[3], sidewaysLeft, upOrDownLeft, backToAKnownRoom, joined, clashes, wentRound, unmoved);
  }

  private static final int[] LIKENESS = new int[11];

  private static long at(int block, int x, int y) {
    return (long) block << 40 | (long) (x + 0x80000) << 20 | y + 0x80000;
  }

  private static int xOf(long square) {
    return (int) (square >> 20 & 0xFFFFF) - 0x80000;
  }

  private static int yOf(long square) {
    return (int) (square & 0xFFFFF) - 0x80000;
  }

  /** whether a block moved by so much fits another: no square of the one lands on a square of the other that holds another room. */
  private static boolean joins(java.util.Map<Long, int[]> screens, int moving, int onto, int byX, int byY, int[] area) {
    for (java.util.Map.Entry<Long, int[]> square : screens.entrySet()) {
      int[] there = square.getKey() >> 40 == moving ? screens.get(at(onto, xOf(square.getKey()) + byX, yOf(square.getKey()) + byY)) : null;
      if (there != null && !alike(there, square.getValue(), area))
        return false;
    }
    return true;
  }

  /**
   * Whether two pictures are one room: of the pixel bytes of where the game is played that stood still
   * in both stays and that either has something in, seven in ten are the same. What moves in a room is
   * left out, so a room is itself whatever its guardians were doing.
   */
  private static boolean alike(int[] one, int[] other, int[] area) {
    return likeness(one, other, area) >= 0.7;
  }

  private static double likeness(int[] one, int[] other, int[] area) {
    int drawn = 0, same = 0;
    for (int row = area[2]; row <= area[3]; row++)
      for (int column = area[0]; column <= area[1]; column++) {
        int at = (row & 0xC0) << 5 | (row & 7) << 8 | (row & 0x38) << 2 | column;
        if (one[at] >= 0 && other[at] >= 0 && (one[at] != 0 || other[at] != 0)) {
          drawn++;
          same += one[at] == other[at] ? 1 : 0;
        }
      }
    return drawn == 0 ? 0 : (double) same / drawn;
  }

  /** +1 when the place goes from the far end of its range to the near one -left by the far side-, -1 the other way, 0 otherwise. */
  private static int leap(int from, int to, int least, int most) {
    int margin = (most - least) / 4;
    return from >= most - margin && to <= least + margin ? 1 : from <= least + margin && to >= most - margin ? -1 : 0;
  }

  private static void paint(BufferedImage on, int[] display, int left, int top) {
    for (int row = 0; row < 192; row++)
      for (int column = 0; column < 32; column++) {
        int bits = display[(row & 0xC0) << 5 | (row & 7) << 8 | (row & 0x38) << 2 | column], colours = display[0x1800 + (row >> 3) * 32 + column];
        for (int bit = 0; bit < 8; bit++)
          on.setRGB(left + column * 8 + bit, top + row, COLOURS[(bits << bit & 0x80) != 0 ? colours & 7 : colours >> 3 & 7]);
      }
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
      paint(sheet, display, left, top);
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

  private static final Store QUIET = new Store() {
    public void intermediates(int round, Blackboard board) {
    }

    public void result(String technique, java.util.Map<String, Object> data) {
    }

    public void report(String text) {
    }
  };
}
