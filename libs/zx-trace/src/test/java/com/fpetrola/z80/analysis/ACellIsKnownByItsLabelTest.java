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

import com.fpetrola.z80.method.Trace.KeyWrite;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.IntUnaryOperator;

import static com.fpetrola.z80.analysis.MovedByKeysTest.Q;
import static com.fpetrola.z80.analysis.MovedByKeysTest.only;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A labelled cell is moved by a key when what is stored in it brings its own label back and the key, whatever it went through:
 * a working copy, the step of another cell, a copy of a block. The label goes with the value, never with what is decided by it.
 */
class ACellIsKnownByItsLabelTest {
  private static final IntUnaryOperator DOWN = only(0xFBFE, 0), UP = only(0xFBFE, -1);
  private static final int X = 0x9000, STEP = 0x9100, WORK = 0x9200, OTHER = 0x9300;

  /** 1 in 9100 while Q is held, 0 otherwise. */
  private static final int[] STEP_BY_Q = {
      0x3E, 0xFB,             // LD A,FB
      0xDB, 0xFE,             // IN A,(FE)
      0x2F,                   // CPL
      0xE6, 0x01,             // AND 1
      0x32, 0x00, 0x91};      // LD (9100),A

  private static KeyFlowByLaps follow(int[] labelled, int[]... code) {
    int[] program = java.util.stream.Stream.concat(java.util.stream.Stream.of(STEP_BY_Q), java.util.stream.Stream.of(code)).flatMapToInt(java.util.Arrays::stream).toArray();
    program = java.util.Arrays.copyOf(program, program.length + 1);
    program[program.length - 1] = 0x76;
    IntUnaryOperator[] frames = {UP, DOWN, DOWN, UP, DOWN, DOWN};
    TinyZ80 mapping = new TinyZ80(program), following = new TinyZ80(program);
    for (TinyZ80 each : List.of(mapping, following))
      for (int cell : new int[]{X, OTHER})
        each.load(cell, 0x20);
    CodeMap map = new CodeMap(mapping.state);
    mapping.listen(map);
    for (IntUnaryOperator keys : frames)
      mapping.keys(keys).run();
    KeyFlowByLaps flow = new KeyFlowByLaps(following.state, map, () -> following.frame, false, labelled);
    following.listen(flow);
    for (IntUnaryOperator keys : frames)
      following.keys(keys).run();
    return flow;
  }

  /** The steps of a cell by Q that come from itself: 1 for each frame it is held. */
  private static long own(KeyFlowByLaps flow, int cell) {
    return flow.writes().stream().filter(KeyWrite::self).filter(write -> write.address() == cell && (write.keys() & Q) != 0).count();
  }

  /** The step is loaded last, so that the sum has it in A and the X beside: Lode Runner's 9994. */
  private static final int[] OUT_AND_BACK = {
      0x21, 0x00, 0x90, 0x11, 0x00, 0x92, 0x01, 0x02, 0x00, 0xED, 0xB0,   // LD HL,9000 / LD DE,9200 / LD BC,2 / LDIR
      0x3A, 0x00, 0x92, 0x47,                                             // LD A,(9200) / LD B,A
      0x3A, 0x00, 0x91, 0x80,                                             // LD A,(9100) / ADD A,B
      0x32, 0x00, 0x92,                                                   // LD (9200),A
      0x21, 0x00, 0x92, 0x11, 0x00, 0x90, 0x01, 0x02, 0x00, 0xED, 0xB0};  // LD HL,9200 / LD DE,9000 / LD BC,2 / LDIR

  @Test
  void movedInAWorkingCopyByTheStepOfAnotherCellAndBroughtBackItIsItsOwn() {
    assertEquals(4, own(follow(new int[]{X}, OUT_AND_BACK), X));
  }

  /** LD A,(9000) / RLCA / LD B,A / LD A,(9100) / RLCA / ADD A,B / RRCA / LD (9000),A */
  private static final int[] ROTATED = {0x3A, 0x00, 0x90, 0x07, 0x47, 0x3A, 0x00, 0x91, 0x07, 0x80, 0x0F, 0x32, 0x00, 0x90};

  @Test
  void rotatedAndBroughtBackItIsStillItsOwnAndWithoutLabelsThatIsNotSeen() {
    assertEquals(4, own(follow(new int[]{X}, ROTATED), X));
    assertEquals(0, own(follow(new int[0], ROTATED), X));
  }

  private static final int[] X_BY_Q = {0x3A, 0x00, 0x91, 0x21, 0x00, 0x90, 0x86, 0x77};   // LD A,(9100) / LD HL,9000 / ADD A,(HL) / LD (HL),A

  @Test
  void aCellThatOnlyCopiesTheXIsNotMovedByItself() {
    KeyFlowByLaps flow = follow(new int[]{X, OTHER}, X_BY_Q, new int[]{0x7E, 0x32, 0x00, 0x93});   // LD A,(HL) / LD (9300),A
    assertEquals(4, own(flow, X));
    assertEquals(0, own(flow, OTHER));
    assertTrue(flow.labelReached(X, OTHER));
  }

  /** What decides by the X does not take its label; what moves by itself is its own as it is without labels. */
  @Test
  void anEnemyThatDecidesByTheXDoesNotTakeItsLabel() {
    int[] chase = {0x7E, 0x21, 0x00, 0x93, 0xBE, 0x28, 0x01, 0x34};   // LD A,(HL) / LD HL,9300 / CP (HL) / JR Z,+1 / INC (HL)
    KeyFlowByLaps flow = follow(new int[]{X, OTHER}, X_BY_Q, chase);
    assertFalse(flow.labelReached(X, OTHER));
    assertEquals(own(follow(new int[0], X_BY_Q, chase), OTHER), own(flow, OTHER));
  }

  /** The place and the next place, each taken from the other: a label goes round and both are their own. The trial is to tell them. */
  @Test
  void twoCellsThatFeedEachOtherAreBothTheirOwn() {
    int[] next = {0x3A, 0x00, 0x90, 0x47, 0x3A, 0x00, 0x91, 0x80, 0x32, 0x00, 0x93,   // LD A,(9000) / LD B,A / LD A,(9100) / ADD A,B / LD (9300),A
        0x3A, 0x00, 0x93, 0x32, 0x00, 0x90};                                          // LD A,(9300) / LD (9000),A
    KeyFlowByLaps flow = follow(new int[]{X, OTHER}, next);
    assertEquals(4, own(flow, X));
    assertEquals(4, own(flow, OTHER));
  }

  @Test
  void aConstantBringsNoLabelBack() {
    int[] code = {0x3A, 0x00, 0x91, 0xB7, 0x28, 0x05, 0x3E, 0x30, 0x32, 0x00, 0x90,   // LD A,(9100) / OR A / JR Z,+5 / LD A,30 / LD (9000),A
        0x3E, 0x20};                                                                 // LD A,20
    assertEquals(0, own(follow(new int[]{X}, code), X));
  }
}
