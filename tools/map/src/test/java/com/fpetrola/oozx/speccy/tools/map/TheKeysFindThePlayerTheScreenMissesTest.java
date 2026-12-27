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

import com.fpetrola.oozx.rzx.RzxSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.File;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Played on the machine as anybody plays: watching the screen, the map takes for the player of Bruce Lee a copy of
 * them a step behind and finds no room; following the keys it finds them, and the cell that says the room, the one
 * its disassembly names current_room.
 */
@EnabledIfSystemProperty(named = "coordenadas.banco", matches = "true")
class TheKeysFindThePlayerTheScreenMissesTest {
  @Test
  @Timeout(value = 30, unit = TimeUnit.MINUTES)
  void bruceLee() throws Exception {
    System.setProperty(KeysFollowed.OLD, "old");
    RzxSession session = Mapping.open(new File(System.getenv("HOME"), "detodo/spectrum/rzx-top/718/bruce.rzx"));
    LiveMap live = new LiveMap(session.getSpeccy(), new LiveMap.Twins() {
      @Override
      public void started(Twin twin) {
      }
    });
    try {
      while (session.playFrame()) {
      }
      live.followTheKeys();
      live.leapAgain();
      System.out.println(live.leapsTold());
      assertTrue(live.leapsTold().startsWith("player at CCAB and CCAC by the keys; "), live.leapsTold() + live.asking());
      assertEquals("[FE03]", live.roomCells());
    } finally {
      System.clearProperty(KeysFollowed.OLD);
      live.stop();
      session.release();
    }
  }
}
