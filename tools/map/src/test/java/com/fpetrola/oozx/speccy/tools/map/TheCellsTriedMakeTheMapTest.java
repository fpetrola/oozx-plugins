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

import com.fpetrola.oozx.rzx.RzxSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.File;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Played with the map clipped on, the search by trial runs by itself on its own thread and the map is made from the cells it says. */
@EnabledIfSystemProperty(named = "coordenadas.banco", matches = "true")
class TheCellsTriedMakeTheMapTest {
  /** Twice as fast as a person plays, so that the test does not take as long as the game. */
  private static final int FRAMES_A_SECOND = 100;

  @Test
  @Timeout(value = 15, unit = TimeUnit.MINUTES)
  void jungleTroubleKeptInSquares() throws Exception {
    foundWhilePlayed("detodo/spectrum/investigacion/tools/lista-100/bajados/jungle-trouble/jungle.rzx", "5B98", "5B99", ", sure");
  }

  @Test
  @Timeout(value = 15, unit = TimeUnit.MINUTES)
  void bigBenStrikesAgainKeptInPixels() throws Exception {
    foundWhilePlayed("detodo/spectrum/rzx-archive/bigben.rzx", "7691", "7692", ", sure");
  }

  @Test
  @Timeout(value = 15, unit = TimeUnit.MINUTES)
  void cauldronWhoseYIsFarFromTheX() throws Exception {
    foundWhilePlayed("detodo/spectrum/rzx-archive/cauldron.rzx", "A13D", "A195", ", to check, the Y is far from the X");
  }

  @Test
  @Timeout(value = 15, unit = TimeUnit.MINUTES)
  void alterEgoFoundByTheSecondSearch() throws Exception {
    foundWhilePlayed("detodo/spectrum/rzx-archive/alterego.rzx", "EA5A", "EA5B", ", to check, by the second search: the keys counted in laps of the game");
  }

  /** Without a Y the map is not made from it: only that the X is said, and by which search. */
  @Test
  @Timeout(value = 25, unit = TimeUnit.MINUTES)
  void bolalelaFoundByItsLabel() throws Exception {
    RzxSession session = Mapping.open(new File(System.getenv("HOME"), "detodo/spectrum/rzx-archive/bolalela.rzx"));
    LiveMap live = new LiveMap(session.getSpeccy(), new LiveMap.Twins() {
    });
    try {
      long started = System.currentTimeMillis();
      String told = "";
      boolean more = true;
      for (int frame = 0; !live.found().search().contains("8783"); frame++) {
        if (more) more = session.playFrame();
        long ahead = started + frame * 1000L / FRAMES_A_SECOND - System.currentTimeMillis();
        if (ahead > 0) Thread.sleep(ahead);
        String now = live.found().foundBy() + " | " + live.found().search();
        if (!now.replaceAll("[0-9]+", "").equals(told)) {
          told = now.replaceAll("[0-9]+", "");
          System.out.printf("%5d s, frame %d: %s, %s %s%n", (System.currentTimeMillis() - started) / 1000, frame, now, live.found().playerX(), live.found().playerY());
        }
      }
      for (int second = 0; second < 90; second++, Thread.sleep(1000))
        if (second % 10 == 0) System.out.printf("after: %s | %s | %s %s%n", live.found().foundBy(), live.found().search(), live.found().playerX(), live.found().playerY());
    } finally {
      live.stop();
      session.release();
    }
  }

  private static void foundWhilePlayed(String path, String x, String y, String sureness) throws Exception {
    RzxSession session = Mapping.open(new File(System.getenv("HOME"), path));
    LiveMap live = new LiveMap(session.getSpeccy(), new LiveMap.Twins() {
    });
    try {
      long started = System.currentTimeMillis(), most = 0;
      String told = "";
      boolean more = true;
      for (int frame = 0; !(live.found().foundBy().startsWith(LiveMap.BY_TRIAL + ",") && live.found().playerX().equals(x) && live.found().playerY().equals(y)); frame++) {
        if (more) more = session.playFrame();
        long ahead = started + frame * 1000L / FRAMES_A_SECOND - System.currentTimeMillis();
        if (ahead > 0) Thread.sleep(ahead);
        most = Math.max(most, Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        String now = live.found().foundBy() + " | " + live.found().search();
        if (!now.replaceAll("[0-9]+/", "").equals(told)) {
          told = now.replaceAll("[0-9]+/", "");
          System.out.printf("%5d s, frame %d: %s, %s %s%n", (System.currentTimeMillis() - started) / 1000, frame, now, live.found().playerX(), live.found().playerY());
        }
        assertTrue(more || !live.found().search().startsWith("not known") || frame < 40000, live.found().search());
      }
      System.out.printf("%s: %d s; heap at most %d MB; %s%n", path, (System.currentTimeMillis() - started) / 1000, most >> 20, live.leapsTold());
      assertEquals(LiveMap.BY_TRIAL + sureness, live.found().foundBy());
      assertFalse(live.found().search().contains("may be drawn wrong"), live.found().search());
      LeapMap map = live.leaps();
      assertTrue(map.rooms() > 0);
      javax.imageio.ImageIO.write(map.drawn(), "png", new File("target", new File(path).getName() + ".png"));
    } finally {
      live.stop();
      session.release();
    }
    long stopped = System.currentTimeMillis();
    while (Thread.getAllStackTraces().keySet().stream().anyMatch(thread -> thread.getName().equals("map-keys")) && System.currentTimeMillis() - stopped < 10_000)
      Thread.sleep(20);
    assertFalse(Thread.getAllStackTraces().keySet().stream().anyMatch(thread -> thread.getName().equals("map-keys")), "the search ends when the map is stopped");
    System.out.println("the search ended " + (System.currentTimeMillis() - stopped) + " ms after the map was stopped");
  }
}
