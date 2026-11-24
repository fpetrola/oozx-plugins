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
package com.fpetrola.z80.analysis;

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.method.techniques.MovedByKeys;
import com.fpetrola.z80.method.techniques.PlacedOnScreen;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.IntUnaryOperator;

import static com.fpetrola.z80.analysis.MovedByKeysTest.only;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PlacedOnScreenTest {
  /**
   * X at 9000 moved by Q and W, which also step the frame of the walk at 9003; Y at 9001 falling a
   * pixel with E and copied to 9002; the frame drawn at 4000 | (9002) << 8 | X.
   */
  static final int[] FALLING = {
      0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
      0xED, 0x78,             // 8003 IN A,(C)
      0x5F,                   // 8005 LD E,A
      0x21, 0x00, 0x90,       // 8006 LD HL,9000
      0xE6, 0x01,             // 8009 AND 1         Q
      0x20, 0x08,             // 800B JR NZ,8015
      0x35,                   // 800D DEC (HL)
      0x21, 0x03, 0x90,       // 800E LD HL,9003
      0x34,                   // 8011 INC (HL)      the frame of the walk
      0x21, 0x00, 0x90,       // 8012 LD HL,9000
      0x7B,                   // 8015 LD A,E
      0xE6, 0x02,             // 8016 AND 2         W
      0x20, 0x08,             // 8018 JR NZ,8022
      0x34,                   // 801A INC (HL)
      0x21, 0x03, 0x90,       // 801B LD HL,9003
      0x34,                   // 801E INC (HL)
      0x21, 0x00, 0x90,       // 801F LD HL,9000
      0x7B,                   // 8022 LD A,E
      0xE6, 0x04,             // 8023 AND 4         E
      0x20, 0x04,             // 8025 JR NZ,802B
      0x21, 0x01, 0x90,       // 8027 LD HL,9001
      0x34,                   // 802A INC (HL)      falls
      0x3A, 0x01, 0x90,       // 802B LD A,(9001)
      0x32, 0x02, 0x90,       // 802E LD (9002),A   the row, kept apart as Dynamite Dan's C87C
      0x3A, 0x02, 0x90,       // 8031 LD A,(9002)
      0xF6, 0x40,             // 8034 OR 40
      0x67,                   // 8036 LD H,A
      0x3A, 0x00, 0x90,       // 8037 LD A,(9000)
      0x6F,                   // 803A LD L,A
      0x3A, 0x03, 0x90,       // 803B LD A,(9003)   what is drawn: the frame
      0x77,                   // 803E LD (HL),A
      0x18, 0xBF};            // 803F JR 8000

  @Test
  void theCellThatPlacesTheDrawingOfWhatTheKeysMoveIsTheOtherCoordinateAndNotTheCopyOfIt() {
    IntUnaryOperator[] frames = {only(0xFBFE, 1), only(0xFBFE, 1), only(0xFBFE, 2), only(0xFBFE, 2), only(0xFBFE, 0),
        only(0xFBFE, 1), only(0xFBFE, 2)};
    int[][] data = {{0x9000, 10, 0}};
    List<KeyWrite> writes = MovedByKeysTest.followOn(FALLING, data, frames);
    Technique.Result moved = new MovedByKeys().run(Capture.onlyTrace(new KeyedTrace(new AnalysisDB(), writes)), Blackboard.EMPTY);

    TinyZ80 machine = new TinyZ80(FALLING).load(0x9000, 10, 0);
    PlaceFlow flow = new PlaceFlow(machine.state, () -> machine.frame, 0x9000);
    machine.listen(flow);
    for (IntUnaryOperator keys : frames)
      machine.keys(keys).run();
    Technique.Result result = new PlacedOnScreen().run(
        Capture.onlyTrace(new KeyedTrace(new AnalysisDB(), writes, flow)), Blackboard.of(moved.facts()));
    assertEquals(List.of("36864 x = 1 * v", "36865 y = 1 * v"),
        result.facts().stream().filter(f -> f.type().equals("placed_by") && f.key().endsWith("@36864")).map(f -> f.lo() + " " + f.proof().evidence().get("relation")).sorted().toList());
  }
}
