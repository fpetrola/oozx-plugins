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
import com.fpetrola.z80.analysis.RecordedTimeline;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Engine;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.CoordinatesScenario;
import com.fpetrola.z80.method.techniques.PlayerPosition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What the window shows at the end of a whole recording played with the map clipped on is what the
 * recording itself gives: the same timeline, byte for byte, and so the same map.
 */
@EnabledIfSystemProperty(named = "coordenadas.banco", matches = "true")
class TheLiveMapIsTheRecordedMapTest {
  @Test
  @Timeout(value = 20, unit = TimeUnit.MINUTES)
  void jetSetWilly() throws Exception {
    theSame("detodo/spectrum/jsw/jsw-full.rzx");
  }

  @Test
  @Timeout(value = 20, unit = TimeUnit.MINUTES)
  void equinox() throws Exception {
    theSame("detodo/spectrum/equinox/equinox.rzx");
  }

  /** The screen's map: the search by trial would be waited for, and its cells taken over the screen's. */
  private static void theSame(String path) throws Exception {
    System.setProperty(KeysFollowed.OLD, "old");
    File recording = new File(System.getenv("HOME"), path);
    dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", "Generated");
    try {
      Timeline recorded = RecordedTimeline.of(recording);
      String fromTheRecording = told(recorded);
      byte[] recordedBytes = bytesOf(recorded);
      recorded = null;
      RzxSession session = Mapping.open(recording);
      LiveMap live = new LiveMap(session.getSpeccy(), new LiveMap.Twins() {
        @Override
        public void started(Twin twin) {
        }
      });
      try {
        while (session.playFrame()) {
        }
        assertArrayEquals(recordedBytes, bytesOf(live.played()), "the timeline played and the recorded one");
        long started = System.currentTimeMillis();
        live.leapAgain();
        System.out.printf("%s: hecho de nuevo en %d ms; %s%n", recording.getName(), System.currentTimeMillis() - started, live.leapsTold());
        assertEquals(fromTheRecording, live.leapsTold());
      } finally {
        live.stop();
        session.release();
      }
    } finally {
      System.clearProperty(KeysFollowed.OLD);
      dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", null);
    }
  }

  private static String told(Timeline timeline) {
    com.fpetrola.z80.method.Blackboard board = Engine.run(new CoordinatesScenario(Deduced.QUIET), Capture.ofTimeline(timeline)).board();
    PlayerPosition.Kept kept = PlayerPosition.keptOn(board);
    LeapMap map = new LeapMap(timeline, kept, com.fpetrola.z80.method.techniques.RoomCell.on(board));
    while (map.advance()) {
    }
    return String.format("player at %04X and %04X by the screen; %s", kept.xCell(), kept.yCell(), map.told());
  }

  private static byte[] bytesOf(Timeline timeline) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    timeline.write(bytes);
    return bytes.toByteArray();
  }
}
