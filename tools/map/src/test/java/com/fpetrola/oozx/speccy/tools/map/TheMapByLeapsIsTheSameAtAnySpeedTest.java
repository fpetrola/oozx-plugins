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

import java.io.File;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * The map the window shows is made from what was recorded and from nothing else: the same stretch of
 * a game played with the map clipped on gives the same map however long the machine takes over it.
 */
class TheMapByLeapsIsTheSameAtAnySpeedTest {
  @Test
  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  void theSameStretchOfJetSetWillyGivesTheSameMapPlayedFastOrSlow() throws Exception {
    assertEquals(told(0), told(2), "played flat out and played with a pause every 200 frames");
  }

  /**
   * What the map by leaps says of the first 12000 frames of the recording, played with so many
   * milliseconds of pause every 200 frames while maps are made on the way, and made once more at the end.
   */
  private static String told(int pause) throws Exception {
    RzxSession session = Mapping.open(new File(System.getenv("HOME"), "detodo/spectrum/jsw/jsw-full.rzx"));
    System.setProperty(KeysFollowed.OLD, "old");
    LiveMap live = new LiveMap(session.getSpeccy(), new LiveMap.Twins() {
      @Override
      public void started(Twin twin) {
      }
    });
    try {
      for (int frame = 0; frame < 12000 && session.playFrame(); frame++)
        if (pause > 0 && frame % 200 == 0) Thread.sleep(pause);
      live.leapAgain();
      assertNotNull(live.leaps(), "no map by leaps was made: " + live.leapsTold());
      System.out.println("pause " + pause + ": " + live.leapsTold());
      return live.leapsTold();
    } finally {
      System.clearProperty(KeysFollowed.OLD);
      live.stop();
      session.release();
    }
  }
}
