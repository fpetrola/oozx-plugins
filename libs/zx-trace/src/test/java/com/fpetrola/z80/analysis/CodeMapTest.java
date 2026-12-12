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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Where the two ways of a decision meet again, as the run showed them. */
class CodeMapTest {
  @Test
  void aDecisionWhoseWaysMeetAtAnInstructionGovernsUntilThere() {
    // 8000 IN A,(FE) / AND 1 / JR Z,+3 / LD (9000),A / 8009 LD B,A / HALT
    TinyZ80 machine = new TinyZ80(0xDB, 0xFE, 0xE6, 0x01, 0x28, 0x03, 0x32, 0x00, 0x90, 0x47, 0x76);
    CodeMap map = new CodeMap(machine.state);
    machine.listen(map).keys(port -> 0xfe).run().keys(port -> 0xff).run();
    assertTrue(map.decides(0x8004));
    assertFalse(map.decides(0x8002));
    assertEquals(0x8009, map.joinOf(0x8004));
  }

  @Test
  void aJumpWhoseTargetCodeRewroteDecidesAndMeetsWhereItsWaysDo() {
    // 8000 LD A,(9000) / LD (8007),A / JP 8010 ; 8010 INC B / JR 8020 ; 8018 INC C / 8019 JR 8020 ; 8020 LD D,A / HALT
    TinyZ80 machine = new TinyZ80(0x3A, 0x00, 0x90, 0x32, 0x07, 0x80, 0xC3, 0x10, 0x80)
        .load(0x8010, 0x04, 0x18, 0x0D).load(0x8018, 0x0C, 0x18, 0x05).load(0x8020, 0x57, 0x76)
        .load(0x9000, 0x10);
    CodeMap map = new CodeMap(machine.state);
    machine.listen(map).run();
    machine.load(0x9000, 0x18).run();
    assertTrue(map.decides(0x8006));
    assertEquals(0x8020, map.joinOf(0x8006));
  }

  @Test
  void aJumpThatAlwaysGoesTheSameWayDecidesNothing() {
    // 8000 JP 8010 ; 8010 HALT
    TinyZ80 machine = new TinyZ80(0xC3, 0x10, 0x80).load(0x8010, 0x76);
    CodeMap map = new CodeMap(machine.state);
    machine.listen(map).run().run();
    assertFalse(map.decides(0x8000));
  }

  @Test
  void aConditionalReturnGovernsUntilTheRoutineReturns() {
    // 8000 CALL 8010 / HALT ... 8010 AND A / RET Z / INC C / RET
    TinyZ80 machine = new TinyZ80(0xCD, 0x10, 0x80, 0x76).load(0x8010, 0xA7, 0xC8, 0x0C, 0xC9);
    CodeMap map = new CodeMap(machine.state);
    machine.listen(map).run();
    machine.state.getRegister(com.fpetrola.z80.registers.RegisterName.A).write(0);
    machine.run();
    assertEquals(CodeMap.WHEN_IT_RETURNS, map.joinOf(0x8011));
  }

  @Test
  void aDecisionInsideAMainLoopThatNeverReturnsMeetsInsideTheLoop() {
    // 8000 IN A,(FE) / RRA / JR C,+1 / INC B / 8006 JR -8 (back to 8000), for ever
    TinyZ80 machine = new TinyZ80(0xDB, 0xFE, 0x1F, 0x38, 0x01, 0x04, 0x18, 0xF8);
    CodeMap map = new CodeMap(machine.state);
    int[] reads = {0};
    machine.listen(map).keys(port -> reads[0]++ % 2 == 0 ? 0xfe : 0xff).run().run();
    assertEquals(0x8006, map.joinOf(0x8003));
  }

  @Test
  void aDecisionWhoseOtherWayLeavesWhatRanGovernsUntilItLeaves() {
    // 8000 IN A,(FE) / RRA / JR C,-5 (back to 8000) / HALT, which never runs
    TinyZ80 machine = new TinyZ80(0xDB, 0xFE, 0x1F, 0x38, 0xFB, 0x76);
    CodeMap map = new CodeMap(machine.state);
    machine.listen(map).keys(port -> 0xfe).run();
    assertEquals(CodeMap.WHEN_IT_RETURNS, map.joinOf(0x8003));
  }
}
