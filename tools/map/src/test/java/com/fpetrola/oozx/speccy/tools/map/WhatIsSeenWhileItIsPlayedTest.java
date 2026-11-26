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

import com.fpetrola.z80.analysis.RecordedTimeline;
import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Engine;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.CoordinatesScenario;
import com.fpetrola.z80.method.techniques.PlayerPosition;
import com.fpetrola.z80.method.techniques.RoomCell;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/**
 * WHAT THE WINDOW SHOWS WHILE THE GAME IS PLAYED: the map made from the first tenth of a recording,
 * the first two tenths and so on, each as the window makes it -deduced from what was played so far and
 * nothing else-. Written to target/mientras-se-juega, one picture a step, with what each says.
 */
@EnabledIfSystemProperty(named = "coordenadas.banco", matches = "true")
class WhatIsSeenWhileItIsPlayedTest {
  @Test
  @Timeout(value = 20, unit = TimeUnit.MINUTES)
  void stepByStep() throws Exception {
    Path out = Files.createDirectories(Path.of("target/mientras-se-juega"));
    for (String game : System.getProperty("mientras.juegos", "detodo/spectrum/rzx-top/1553/dynamitedan2.rzx").split(",")) {
      File recording = new File(System.getenv("HOME"), game);
      dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", "Generated");
      Timeline whole;
      try {
        whole = RecordedTimeline.kept(recording, Path.of(System.getProperty("user.home"), ".cache/oozx/lineas-de-tiempo"));
      } finally {
        dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", null);
      }
      int steps = Integer.getInteger("mientras.pasos", 10);
      for (int step = 1; step <= steps; step++) {
        Timeline soFar = whole.first(whole.ticks() * step / steps);
        Blackboard board = Engine.run(new CoordinatesScenario(Deduced.QUIET), Capture.ofTimeline(soFar)).board();
        PlayerPosition.Kept kept = PlayerPosition.keptOn(board);
        if (kept == null) {
          System.out.printf("MIENTRAS %s %d/%d: el personaje todavia no se encuentra%n", recording.getName(), step, steps);
          continue;
        }
        LeapMap map = new LeapMap(soFar, kept, RoomCell.on(board));
        while (map.advance()) {
        }
        System.out.printf("MIENTRAS %s %d/%d (cuadro %d): %s%n", recording.getName(), step, steps, soFar.frame(soFar.ticks() - 1), map.told());
        javax.imageio.ImageIO.write(map.drawn(), "png", out.resolve(recording.getName().replace(".rzx", "") + "-" + (step < 10 ? "0" : "") + step + ".png").toFile());
      }
    }
  }
}
