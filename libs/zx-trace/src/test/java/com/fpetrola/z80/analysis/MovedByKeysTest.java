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
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Keys;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace.Decided;
import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.method.Trace.ScreenReach;
import com.fpetrola.z80.method.techniques.MovedByKeys;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * From the key pressed to the cell it moves, followed and not watched, in the shapes the games
 * showed: a key masked out of its half row deciding a jump over a 16-bit pointer (Jet Set Willy),
 * the keys turned into a code by a routine that returns early and the caller choosing what to call
 * on it (Dynamite Dan), a write that changes nothing, and a key kept in memory before it is used.
 */
class MovedByKeysTest {
  /** the half row Q W E R T, and the keyboard answering one key of it pressed (or none) per frame. */
  static IntUnaryOperator only(int port, int pressedBit) {
    return p -> p == port && pressedBit >= 0 ? 0xff & ~(1 << pressedBit) : 0xff;
  }

  /** both passes over the same frames: the map of the code, then the keys followed through it, the cells given kept apart. */
  static KeyFlow flow(int[] program, int[] cells, IntUnaryOperator... frames) {
    return flow(program, new int[0][], cells, frames);
  }

  static KeyFlow flow(int[] program, int[][] data, int[] cells, IntUnaryOperator... frames) {
    return flow(program, data, cells, true, frames);
  }

  /** the cells are followed with the bits the keys moved in a first flow with no cells, as {@link KeyTrace} does. */
  static KeyFlow flow(int[] program, int[][] data, int[] cells, boolean keepingWrites, IntUnaryOperator... frames) {
    int[] moved = cells.length == 0 ? cells : KeyTrace.movedBits(flow(program, data, new int[0], true, frames).writes(), cells);
    TinyZ80 mapping = new TinyZ80(program);
    TinyZ80 following = new TinyZ80(program);
    for (int[] block : data) {
      mapping.load(block[0], Arrays.copyOfRange(block, 1, block.length));
      following.load(block[0], Arrays.copyOfRange(block, 1, block.length));
    }
    CodeMap map = new CodeMap(mapping.state);
    mapping.listen(map);
    for (IntUnaryOperator keys : frames)
      mapping.keys(keys).run();
    KeyFlow flow = new KeyFlow(following.state, map, () -> following.frame, cells, moved);
    if (!keepingWrites)
      flow.forgetWrites();
    following.listen(flow);
    for (IntUnaryOperator keys : frames)
      following.keys(keys).run();
    return flow;
  }

  static List<KeyWrite> follow(int[] program, IntUnaryOperator... frames) {
    List<KeyWrite> writes = flow(program, new int[0], frames).writes();
    List<int[]> batches = KeyTrace.batches(KeyTrace.candidates(writes));
    if (!batches.isEmpty())
      assertEquals(writes, flow(program, batches.get(0), frames).writes(), "the cells kept apart change what the keys moved");
    return writes;
  }

  static List<String> moved(List<KeyWrite> writes, String type) {
    Technique.Result result = new MovedByKeys().run(Capture.onlyTrace(new KeyedTrace(new AnalysisDB(), writes, List.of())), Blackboard.EMPTY);
    return result.facts().stream().filter(f -> f.type().equals(type))
        .map(f -> f.key() + " " + f.proof().evidence().get("steps")).sorted().toList();
  }

  static final long Q = 1L << 10;
  static final int[] KEYS_IN_A = {0x01, 0xFE, 0xFB, 0xED, 0x78};

  static final int[] POINTER = {
      0x01, 0xFE, 0xFB,         // 8000 LD BC,FBFE   the half row Q W E R T
      0xED, 0x78,               // 8003 IN A,(C)
      0x5F,                     // 8005 LD E,A
      0xE6, 0x01,               // 8006 AND 1        Q
      0x20, 0x07,               // 8008 JR NZ,8011
      0x2A, 0x00, 0x90,         // 800A LD HL,(9000)
      0x2B,                     // 800D DEC HL
      0x22, 0x00, 0x90,         // 800E LD (9000),HL
      0x7B,                     // 8011 LD A,E
      0xE6, 0x02,               // 8012 AND 2        W
      0x20, 0x07,               // 8014 JR NZ,801D
      0x2A, 0x00, 0x90,         // 8016 LD HL,(9000)
      0x23,                     // 8019 INC HL
      0x22, 0x00, 0x90,         // 801A LD (9000),HL
      0x3A, 0x00, 0x92,         // 801D LD A,(9200)  a write that changes nothing
      0x32, 0x00, 0x92,         // 8020 LD (9200),A
      0x18, 0xDB};              // 8023 JR 8000

  @Test
  void aKeyMaskedOutOfItsRowDecidesAJumpOverAPointerThatMovesByOne() {
    List<KeyWrite> writes = follow(POINTER, only(0xFBFE, 0), only(0xFBFE, 1), only(0xFBFE, -1), only(0xFBFE, 0));
    assertEquals(List.of("Q@36864 [-1]", "W@36864 [1]"), moved(writes, "moved_by_key"));
  }

  @Test
  void aWriteThatChangesNothingMovesNothing() {
    List<KeyWrite> writes = follow(POINTER, only(0xFBFE, 0), only(0xFBFE, 1));
    assertTrue(moved(writes, "moved_by_key").stream().noneMatch(m -> m.contains("@37376")));
  }

  static final int[] CODED = new int[0x48];

  static {
    int[] main = {
        0x3E, 0xEF,             // 8000 LD A,EF       the half row 0 9 8 7 6
        0xCD, 0x20, 0x80,       // 8002 CALL 8020     the keys as a code in C
        0x79,                   // 8005 LD A,C
        0xFE, 0x01,             // 8006 CP 1
        0x20, 0x03,             // 8008 JR NZ,800D
        0xCD, 0x30, 0x80,       // 800A CALL 8030     to the right
        0x79,                   // 800D LD A,C
        0xFE, 0x02,             // 800E CP 2
        0x20, 0x03,             // 8010 JR NZ,8015
        0xCD, 0x40, 0x80,       // 8012 CALL 8040     to the left
        0x18, 0xE9};            // 8015 JR 8000
    int[] code = {
        0xDB, 0xFE,             // 8020 IN A,(FE)
        0xE6, 0x1F,             // 8022 AND 1F
        0x0E, 0x00,             // 8024 LD C,0
        0xFE, 0x1F,             // 8026 CP 1F         nothing
        0xC8,                   // 8028 RET Z
        0x0C,                   // 8029 INC C
        0xFE, 0x17,             // 802A CP 17         7
        0xC8,                   // 802C RET Z
        0x0C,                   // 802D INC C         6
        0xC9};                  // 802E RET
    int[] right = {0x3A, 0x00, 0x91, 0x3C, 0x32, 0x00, 0x91, 0xC9};   // 8030 LD A,(9100) / INC A / LD (9100),A / RET
    int[] left = {0x3A, 0x00, 0x91, 0x3D, 0x32, 0x00, 0x91, 0xC9};    // 8040 LD A,(9100) / DEC A / LD (9100),A / RET
    System.arraycopy(main, 0, CODED, 0, main.length);
    System.arraycopy(code, 0, CODED, 0x20, code.length);
    System.arraycopy(right, 0, CODED, 0x30, right.length);
    System.arraycopy(left, 0, CODED, 0x40, left.length);
  }

  @Test
  void theKeysTurnedIntoACodeChooseTheRoutineThatMoves() {
    List<KeyWrite> writes = follow(CODED, only(0xEFFE, 3), only(0xEFFE, 4), only(0xEFFE, -1), only(0xEFFE, 3));
    assertEquals(List.of("6@37120 [-1]", "7@37120 [1]"), moved(writes, "moved_by_key"));
  }

  @Test
  void aKeyKeptInMemoryBeforeItIsUsedMovesThroughOneStore() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0x32, 0x00, 0x93,       // 8005 LD (9300),A   kept
        0x3A, 0x00, 0x93,       // 8008 LD A,(9300)
        0xE6, 0x01,             // 800B AND 1         Q
        0x20, 0x04,             // 800D JR NZ,8013
        0x21, 0x00, 0x90,       // 800F LD HL,9000
        0x34,                   // 8012 INC (HL)
        0x18, 0xEB};            // 8013 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0));
    Technique.Result result = new MovedByKeys().run(Capture.onlyTrace(new KeyedTrace(new AnalysisDB(), writes, List.of())), Blackboard.EMPTY);
    List<Fact> moved = result.facts().stream().filter(f -> f.type().equals("moved_by_key")).toList();
    assertEquals(1, moved.size(), result.report());
    assertEquals(0x9000, moved.get(0).lo());
    assertEquals(1, moved.get(0).proof().evidence().get("stores"));
  }

  @Test
  void aCellMovedOnACopyToWorkOnAndWrittenBackIsStillItself() {
    int[] program = {
        0x3A, 0x00, 0x90,       // 8000 LD A,(9000)   the cell
        0x32, 0x00, 0x91,       // 8003 LD (9100),A   its copy to work on
        0x01, 0xFE, 0xFB,       // 8006 LD BC,FBFE
        0xED, 0x78,             // 8009 IN A,(C)
        0xE6, 0x01,             // 800B AND 1         Q
        0x20, 0x04,             // 800D JR NZ,8013
        0x21, 0x00, 0x91,       // 800F LD HL,9100
        0x34,                   // 8012 INC (HL)
        0x3A, 0x00, 0x91,       // 8013 LD A,(9100)
        0x32, 0x00, 0x90,       // 8016 LD (9000),A   written back
        0x18, 0xE5};            // 8019 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1));
    assertEquals(List.of(1), writes.stream().filter(w -> w.address() == 0x9000 && w.self()).map(KeyWrite::delta).distinct().toList());
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9000 && !w.self()).toList());
  }

  @Test
  void aCellCopiedByABlockMoveAndWrittenBackByAnotherIsStillItself() {
    int[] program = {
        0x21, 0x00, 0x90,       // 8000 LD HL,9000    the cell
        0x11, 0x00, 0x91,       // 8003 LD DE,9100    its copy to work on
        0x01, 0x01, 0x00,       // 8006 LD BC,1
        0xED, 0xB0,             // 8009 LDIR
        0x01, 0xFE, 0xFB,       // 800B LD BC,FBFE
        0xED, 0x78,             // 800E IN A,(C)
        0xE6, 0x01,             // 8010 AND 1         Q
        0x20, 0x04,             // 8012 JR NZ,8018
        0x21, 0x00, 0x91,       // 8014 LD HL,9100
        0x34,                   // 8017 INC (HL)
        0x21, 0x00, 0x91,       // 8018 LD HL,9100
        0x11, 0x00, 0x90,       // 801B LD DE,9000
        0x01, 0x01, 0x00,       // 801E LD BC,1
        0xED, 0xB0,             // 8021 LDIR          written back
        0x18, 0xD9};            // 8023 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1));
    assertSelfSteps(writes, 1);
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9000 && !w.self()).toList());
  }

  /**
   * Draconus: 63BC is copied from ED81 every frame and then shifted (the second piece of the sprite, 0x11 above): the shift
   * is no step of its own, for the value it starts from was just given to it, and it keeps the keys of the cell it came from.
   */
  @Test
  void aCellCopiedFromAnotherEveryFrameAndShiftedIsNoCandidateAndKeepsTheKeysOfItsSource() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x07,             // 8007 JR NZ,8010
        0x3A, 0x00, 0x90,       // 8009 LD A,(9000)   the cell
        0x3C,                   // 800C INC A
        0x32, 0x00, 0x90,       // 800D LD (9000),A
        0x3A, 0x00, 0x90,       // 8010 LD A,(9000)
        0x32, 0x00, 0x91,       // 8013 LD (9100),A   copied to work on
        0x3A, 0x00, 0x91,       // 8016 LD A,(9100)
        0xD6, 0x11,             // 8019 SUB 11
        0x32, 0x00, 0x91,       // 801B LD (9100),A   and shifted
        0x18, 0xE0};            // 801E JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0));
    List<KeyWrite> shifted = writes.stream().filter(w -> w.address() == 0x9100 && w.pc() == 0x801B).toList();
    assertTrue(!shifted.isEmpty(), writes.toString());
    assertTrue(shifted.stream().noneMatch(KeyWrite::self), shifted.toString());
    assertTrue(shifted.stream().allMatch(w -> (w.keys() & Q) != 0), shifted.toString());
    assertTrue(moved(writes, "moved_by_key").stream().noneMatch(m -> m.contains("@37120")), moved(writes, "moved_by_key").toString());
  }

  /** a shot: given the place of another cell once, and from then on moved by the key in its place, is itself from its second step. */
  @Test
  void aCellGivenAnotherValueOnceAndThenMovedByTheKeyIsItselfFromItsSecondStep() {
    int[] program = {
        0x3A, 0x00, 0x92,       // 8000 LD A,(9200)   done once?
        0xB7,                   // 8003 OR A
        0x20, 0x0A,             // 8004 JR NZ,8010
        0x3C,                   // 8006 INC A
        0x32, 0x00, 0x92,       // 8007 LD (9200),A
        0x3A, 0x00, 0x90,       // 800A LD A,(9000)   the other cell
        0x32, 0x00, 0x91,       // 800D LD (9100),A   given to the shot once
        0x01, 0xFE, 0xFB,       // 8010 LD BC,FBFE
        0xED, 0x78,             // 8013 IN A,(C)
        0xE6, 0x01,             // 8015 AND 1         Q
        0x20, 0x04,             // 8017 JR NZ,801D
        0x21, 0x00, 0x91,       // 8019 LD HL,9100
        0x34,                   // 801C INC (HL)      the shot moves in its place
        0x18, 0xE1};            // 801D JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0));
    List<Boolean> selves = writes.stream().filter(w -> w.address() == 0x9100 && w.pc() == 0x801C).map(KeyWrite::self).toList();
    assertEquals(false, selves.get(0), writes.toString());
    assertTrue(selves.size() > 2 && selves.subList(1, selves.size()).stream().allMatch(b -> b), selves.toString());
  }

  /** a constant is given by no cell: a cell set to one and moved by the key is itself from its first step. */
  @Test
  void aCellSetToAConstantAndMovedByTheKeyIsItselfFromItsFirstStep() {
    int[] program = {
        0x3A, 0x00, 0x92,       // 8000 LD A,(9200)   done once?
        0xB7,                   // 8003 OR A
        0x20, 0x09,             // 8004 JR NZ,800F
        0x3C,                   // 8006 INC A
        0x32, 0x00, 0x92,       // 8007 LD (9200),A
        0x3E, 0x05,             // 800A LD A,5
        0x32, 0x00, 0x91,       // 800C LD (9100),A   a constant
        0x01, 0xFE, 0xFB,       // 800F LD BC,FBFE
        0xED, 0x78,             // 8012 IN A,(C)
        0xE6, 0x01,             // 8014 AND 1         Q
        0x20, 0x04,             // 8016 JR NZ,801C
        0x21, 0x00, 0x91,       // 8018 LD HL,9100
        0x34,                   // 801B INC (HL)
        0x18, 0xE2};            // 801C JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0));
    List<Boolean> selves = writes.stream().filter(w -> w.address() == 0x9100 && w.pc() == 0x801B).map(KeyWrite::self).toList();
    assertTrue(!selves.isEmpty() && selves.stream().allMatch(b -> b), writes.toString());
  }

  @Test
  void aBlockMoveCarriesTheKeysOfEachByteNotOfTheRegistersItAdvances() {
    int[] program = {
        0x21, 0x01, 0x90,       // 8000 LD HL,9001    unrelated cell
        0x34,                   // 8003 INC (HL)
        0x01, 0xFE, 0xFB,       // 8004 LD BC,FBFE
        0xED, 0x78,             // 8007 IN A,(C)
        0xE6, 0x01,             // 8009 AND 1         Q
        0x20, 0x04,             // 800B JR NZ,8011
        0x21, 0x00, 0x90,       // 800D LD HL,9000
        0x34,                   // 8010 INC (HL)
        0x21, 0x00, 0x90,       // 8011 LD HL,9000
        0x11, 0x00, 0x91,       // 8014 LD DE,9100
        0x01, 0x02, 0x00,       // 8017 LD BC,2
        0xED, 0xB0,             // 801A LDIR
        0x18, 0xE2};            // 801C JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1));
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9101).toList());
  }

  @Test
  void aBackwardsBlockMoveCarriesTheKeysOfEachByteNotOfTheRegistersItAdvances() {
    int[] program = {
        0x21, 0x00, 0x90,       // 8000 LD HL,9000    unrelated cell
        0x34,                   // 8003 INC (HL)
        0x01, 0xFE, 0xFB,       // 8004 LD BC,FBFE
        0xED, 0x78,             // 8007 IN A,(C)
        0xE6, 0x01,             // 8009 AND 1         Q
        0x20, 0x04,             // 800B JR NZ,8011
        0x21, 0x01, 0x90,       // 800D LD HL,9001
        0x34,                   // 8010 INC (HL)
        0x21, 0x01, 0x90,       // 8011 LD HL,9001
        0x11, 0x01, 0x91,       // 8014 LD DE,9101
        0x01, 0x02, 0x00,       // 8017 LD BC,2
        0xED, 0xB8,             // 801A LDDR
        0x18, 0xE2};            // 801C JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1));
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9100).toList());
  }

  private static void assertSelfSteps(List<KeyWrite> writes, int delta) {
    assertEquals(List.of(delta), writes.stream().filter(w -> w.address() == 0x9000 && w.self()).map(KeyWrite::delta).distinct().toList());
  }

  @Test
  void aCellAddedToAConstantThroughAnExchangeOfRegistersIsStillItself() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x0B,             // 8007 JR NZ,8014
        0x2A, 0x00, 0x90,       // 8009 LD HL,(9000)  compiled code, as Abu Simbel's AD54
        0xEB,                   // 800C EX DE,HL
        0x21, 0x02, 0x00,       // 800D LD HL,2
        0x19,                   // 8010 ADD HL,DE     2 + the cell
        0x22, 0x00, 0x90,       // 8011 LD (9000),HL
        0x18, 0xEA};            // 8014 JR 8000
    assertSelfSteps(follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1)), 2);
  }

  @Test
  void aCellAddedToAConstantWrittenFirstIsStillItself() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x0B,             // 8007 JR NZ,8014
        0xED, 0x5B, 0x00, 0x90, // 8009 LD DE,(9000)
        0x21, 0x02, 0x00,       // 800D LD HL,2
        0x19,                   // 8010 ADD HL,DE     2 + the cell
        0x22, 0x00, 0x90,       // 8011 LD (9000),HL
        0x18, 0xEA};            // 8014 JR 8000
    assertSelfSteps(follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1)), 2);
  }

  @Test
  void aCellKeptInTheAlternateAccumulatorIsStillItself() {
    int[] program = {
        0x3A, 0x00, 0x90,       // 8000 LD A,(9000)   the cell
        0x08,                   // 8003 EX AF,AF'     parked
        0x01, 0xFE, 0xFB,       // 8004 LD BC,FBFE
        0xED, 0x78,             // 8007 IN A,(C)
        0xE6, 0x01,             // 8009 AND 1         Q
        0x20, 0x05,             // 800B JR NZ,8012
        0x08,                   // 800D EX AF,AF'     the cell is back
        0x3C,                   // 800E INC A
        0x32, 0x00, 0x90,       // 800F LD (9000),A
        0x18, 0xEC};            // 8012 JR 8000
    assertSelfSteps(follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1)), 1);
  }

  @Test
  void aCellAddedToAnotherCellIsNotItself() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x0B,             // 8007 JR NZ,8014
        0xED, 0x5B, 0x01, 0x90, // 8009 LD DE,(9001)  another cell
        0x21, 0x02, 0x00,       // 800D LD HL,2
        0x19,                   // 8010 ADD HL,DE
        0x22, 0x00, 0x90,       // 8011 LD (9000),HL
        0x18, 0xEA};            // 8014 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1));
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9000 && w.self()).toList());
  }

  private static final int[] STEP_THEN_LOAN = {
      0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
      0xED, 0x78,             // 8003 IN A,(C)
      0xE6, 0x01,             // 8005 AND 1         Q
      0x20, 0x07,             // 8007 JR NZ,8010
      0x3A, 0x00, 0x90,       // 8009 LD A,(9000)
      0x3C,                   // 800C INC A         the step, under Q
      0x32, 0x00, 0x90,       // 800D LD (9000),A
      0x3A, 0x00, 0x90,       // 8010 LD A,(9000)
      0xC6, 0x0F,             // 8013 ADD A,15      lent, no decision open
      0x32, 0x00, 0x90,       // 8015 LD (9000),A
      0xD6, 0x0F,             // 8018 SUB 15        paid back
      0x32, 0x00, 0x90,       // 801A LD (9000),A
      0x18, 0xE1};            // 801D JR 8000

  @Test
  void aCellLoanedAndPaidBackWithNoDecisionOpenIsNotTheKeysDoing() {
    List<KeyWrite> writes = follow(STEP_THEN_LOAN, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1));
    assertEquals(List.of(), writes.stream().filter(w -> w.delta() == 15 || w.delta() == -15).toList());
    assertEquals(List.of(Q), writes.stream().filter(w -> w.delta() == 1).map(KeyWrite::keys).distinct().toList());
  }

  @Test
  void aStepOfACellKeepsItsKeyWhenTheBaseCarriedAnotherOne() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0x5F,                   // 8005 LD E,A
        0xE6, 0x01,             // 8006 AND 1         Q
        0x20, 0x07,             // 8008 JR NZ,8011
        0x3A, 0x00, 0x90,       // 800A LD A,(9000)
        0x3C,                   // 800D INC A
        0x32, 0x00, 0x90,       // 800E LD (9000),A
        0x7B,                   // 8011 LD A,E
        0xE6, 0x02,             // 8012 AND 2         W
        0x20, 0x07,             // 8014 JR NZ,801D
        0x3A, 0x00, 0x90,       // 8016 LD A,(9000)   carries Q
        0x3C,                   // 8019 INC A
        0x32, 0x00, 0x90,       // 801A LD (9000),A
        0x18, 0xE1};            // 801D JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), port -> port == 0xFBFE ? 0xFC : 0xFF, only(0xFBFE, -1));
    assertEquals(List.of(Q << 1), writes.stream().filter(w -> w.pc() == 0x801A).map(KeyWrite::keys).distinct().toList());
  }

  @Test
  void aCellAddedToAConstantStillCarriesTheDecisionOfItsStretch() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x08,             // 8007 JR NZ,8011
        0x3A, 0x00, 0x90,       // 8009 LD A,(9000)
        0xC6, 0x02,             // 800C ADD A,2
        0x32, 0x00, 0x90,       // 800E LD (9000),A
        0x18, 0xED};            // 8011 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1));
    assertEquals(List.of(Q), writes.stream().filter(w -> w.delta() == 2).map(KeyWrite::keys).distinct().toList());
  }

  @Test
  void aCellAddedToAConstantAndStoredInAnotherCellStillCarriesTheKeysOfTheSource() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x07,             // 8007 JR NZ,8010
        0x3A, 0x00, 0x90,       // 8009 LD A,(9000)
        0x3C,                   // 800C INC A         under Q
        0x32, 0x00, 0x90,       // 800D LD (9000),A
        0x3A, 0x00, 0x90,       // 8010 LD A,(9000)   carries Q
        0xC6, 0x02,             // 8013 ADD A,2
        0x32, 0x01, 0x90,       // 8015 LD (9001),A   another cell
        0x18, 0xE6};            // 8018 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1));
    assertEquals(List.of(Q), writes.stream().filter(w -> w.address() == 0x9001).map(KeyWrite::keys).distinct().toList());
  }

  @Test
  void aPairLoanedAndPaidBackWithNoDecisionOpenIsNotTheKeysDoing() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x07,             // 8007 JR NZ,8010
        0x2A, 0x00, 0x90,       // 8009 LD HL,(9000)
        0x23,                   // 800C INC HL        the step, under Q
        0x22, 0x00, 0x90,       // 800D LD (9000),HL
        0x2A, 0x00, 0x90,       // 8010 LD HL,(9000)
        0x11, 0x0F, 0x00,       // 8013 LD DE,15
        0x19,                   // 8016 ADD HL,DE     lent, no decision open
        0x22, 0x00, 0x90,       // 8017 LD (9000),HL
        0xB7,                   // 801A OR A
        0xED, 0x52,             // 801B SBC HL,DE     paid back
        0x22, 0x00, 0x90,       // 801D LD (9000),HL
        0x18, 0xDE};            // 8020 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1));
    assertEquals(List.of(), writes.stream().filter(w -> w.delta() == 15 || w.delta() == -15).toList());
    assertEquals(List.of(Q), writes.stream().filter(w -> w.delta() == 1).map(KeyWrite::keys).distinct().toList());
  }

  @Test
  void aStepOfAPairKeepsItsKeyWhenTheBaseCarriedAnotherOne() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0x5F,                   // 8005 LD E,A
        0xE6, 0x01,             // 8006 AND 1         Q
        0x20, 0x07,             // 8008 JR NZ,8011
        0x2A, 0x00, 0x90,       // 800A LD HL,(9000)
        0x23,                   // 800D INC HL
        0x22, 0x00, 0x90,       // 800E LD (9000),HL
        0x7B,                   // 8011 LD A,E
        0xE6, 0x02,             // 8012 AND 2         W
        0x20, 0x07,             // 8014 JR NZ,801D
        0x2A, 0x00, 0x90,       // 8016 LD HL,(9000)  carries Q
        0x23,                   // 8019 INC HL
        0x22, 0x00, 0x90,       // 801A LD (9000),HL
        0x18, 0xE1};            // 801D JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), port -> port == 0xFBFE ? 0xFC : 0xFF, only(0xFBFE, -1));
    assertEquals(List.of(Q << 1), writes.stream().filter(w -> w.pc() == 0x801A).map(KeyWrite::keys).distinct().toList());
  }

  @Test
  void aStepKeptInTheAlternateAccumulatorKeepsItsKeyWhenTheBaseCarriedAnotherOne() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0x5F,                   // 8005 LD E,A
        0xE6, 0x01,             // 8006 AND 1         Q
        0x20, 0x07,             // 8008 JR NZ,8011
        0x3A, 0x00, 0x90,       // 800A LD A,(9000)
        0x3C,                   // 800D INC A
        0x32, 0x00, 0x90,       // 800E LD (9000),A
        0x7B,                   // 8011 LD A,E
        0xE6, 0x02,             // 8012 AND 2         W
        0x20, 0x0A,             // 8014 JR NZ,8020
        0x3A, 0x00, 0x90,       // 8016 LD A,(9000)   carries Q
        0x3C,                   // 8019 INC A
        0x08,                   // 801A EX AF,AF'     the step parked
        0x7B,                   // 801B LD A,E
        0x08,                   // 801C EX AF,AF'     and back
        0x32, 0x00, 0x90,       // 801D LD (9000),A
        0x18, 0xDE};            // 8020 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), port -> port == 0xFBFE ? 0xFC : 0xFF, only(0xFBFE, -1));
    assertEquals(List.of(Q << 1), writes.stream().filter(w -> w.pc() == 0x801D).map(KeyWrite::keys).distinct().toList());
  }

  @Test
  void theBitsAConditionTestedStayWithTheCellAfterTheFlagsAreExchanged() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0x32, 0x00, 0x90,       // 8005 LD (9000),A   the cell holds the key
        0x3A, 0x00, 0x90,       // 8008 LD A,(9000)
        0xE6, 0x01,             // 800B AND 1         tests bit 0 of 9000
        0x08,                   // 800D EX AF,AF'     parked
        0x3A, 0x01, 0x90,       // 800E LD A,(9001)
        0xE6, 0x02,             // 8011 AND 2         tests bit 1 of 9001
        0x08,                   // 8013 EX AF,AF'     the first flags are back
        0x20, 0x04,             // 8014 JR NZ,801A
        0x21, 0x02, 0x90,       // 8016 LD HL,9002
        0x34,                   // 8019 INC (HL)
        0x18, 0xE2};            // 801A JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1));
    List<Decided> by = writes.stream().filter(w -> w.address() == 0x9002).flatMap(w -> w.by().stream()).distinct().toList();
    assertEquals(List.of(0x9000), by.stream().map(Decided::cell).distinct().toList());
    assertEquals(List.of(1), by.stream().map(Decided::mask).distinct().toList());
  }

  @Test
  void aWorkCellHoldingSomethingUnrelatedWrittenToTheCellIsNotItself() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x32, 0x00, 0x91,       // 8007 LD (9100),A   unrelated to 9000
        0x3A, 0x00, 0x91,       // 800A LD A,(9100)
        0x32, 0x00, 0x90,       // 800D LD (9000),A
        0x18, 0xEE};            // 8010 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0));
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9000 && w.self()).toList());
    assertEquals(false, writes.stream().noneMatch(w -> w.address() == 0x9000));
  }

  @Test
  void aCellCarriedThroughThePushAndPopOfItsRegisterAcrossACallIsStillItself() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x3A, 0x00, 0x91,       // 8007 LD A,(9100)   (flags kept)
        0x6F,                   // 800A LD L,A
        0x20, 0x01,             // 800B JR NZ,800E
        0x2C,                   // 800D INC L
        0xE5,                   // 800E PUSH HL
        0x26, 0x00,             // 800F LD H,0
        0x2E, 0x00,             // 8011 LD L,0
        0xCD, 0x1D, 0x80,       // 8013 CALL 801D     its RET leaves what is above alone
        0xE1,                   // 8016 POP HL
        0x7D,                   // 8017 LD A,L
        0x32, 0x00, 0x91,       // 8018 LD (9100),A
        0x18, 0xE3,             // 801B JR 8000
        0xC9};                  // 801D RET
    List<KeyWrite> writes = follow(program, only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0));
    assertEquals(List.of("Q@37120 [1]"), moved(writes, "moved_by_key"));
  }

  /** Exolon 82D2-823A: the key leaves 1 in a byte, X = byte + X, and the player is drawn between the sum and the store. */
  @Test
  void aCellAddedToItsStepIsStillItselfAfterAPushAndAPop() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x17,             // 8007 JR NZ,8020
        0x3E, 0x01,             // 8009 LD A,1        the step the key chose
        0x32, 0x00, 0x91,       // 800B LD (9100),A
        0xED, 0x5B, 0x00, 0x90, // 800E LD DE,(9000)  the X and the Y
        0x3A, 0x00, 0x91,       // 8012 LD A,(9100)
        0x83,                   // 8015 ADD A,E
        0x5F,                   // 8016 LD E,A
        0xD5,                   // 8017 PUSH DE
        0x11, 0x00, 0x00,       // 8018 LD DE,0
        0xD1,                   // 801B POP DE
        0xED, 0x53, 0x00, 0x90, // 801C LD (9000),DE
        0x18, 0xDE};            // 8020 JR 8000
    assertSelfSteps(follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1)), 1);
  }

  @Test
  void aKeyThatPicksAnEntryOfATableOfStatesMovesThroughTheState() {
    int[] program = new int[0x40];
    int[] main = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0x0E, 0x00,             // 8005 LD C,0
        0xE6, 0x01,             // 8007 AND 1         Q
        0x20, 0x02,             // 8009 JR NZ,800D
        0x0E, 0x01,             // 800B LD C,1        the entry for Q
        0x06, 0x00,             // 800D LD B,0
        0x21, 0x00, 0x95,       // 800F LD HL,9500    the table of states
        0x09,                   // 8012 ADD HL,BC
        0x7E,                   // 8013 LD A,(HL)
        0x32, 0x00, 0x94,       // 8014 LD (9400),A   the state
        0x3A, 0x00, 0x94,       // 8017 LD A,(9400)
        0xE6, 0x01,             // 801A AND 1
        0x28, 0x07,             // 801C JR Z,8025
        0x2A, 0x00, 0x90,       // 801E LD HL,(9000)
        0x23,                   // 8021 INC HL
        0x22, 0x00, 0x90,       // 8022 LD (9000),HL
        0x18, 0xD6};            // 8025 JR 8000
    System.arraycopy(main, 0, program, 0, main.length);
    List<KeyWrite> writes = followOn(program, new int[][]{{0x9500, 0x00, 0x01}}, only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0));
    assertEquals(List.of("Q@36864 [1]"), moved(writes, "moved_by_key"));
  }

  /**
   * JSW's shape: the keys pick an entry of a table of states, the state's bit 0 picks the way the
   * pointer goes, each way stores it on its own, and while jumping the table keeps the state
   * whatever is pressed: Q held in the air still goes right, and E, which only jumps, moves only the jump.
   */
  static final int[] STATES = {
      0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
      0xED, 0x78,             // 8003 IN A,(C)
      0x2F,                   // 8005 CPL
      0x57,                   // 8006 LD D,A         what is pressed
      0xE6, 0x04,             // 8007 AND 4          E jumps
      0x28, 0x05,             // 8009 JR Z,8010
      0x3E, 0x02,             // 800B LD A,2
      0x32, 0x00, 0x95,       // 800D LD (9500),A    jumping
      0x0E, 0x00,             // 8010 LD C,0
      0x7A,                   // 8012 LD A,D
      0xE6, 0x01,             // 8013 AND 1          Q
      0x28, 0x02,             // 8015 JR Z,8019
      0x0E, 0x01,             // 8017 LD C,1
      0x7A,                   // 8019 LD A,D
      0xE6, 0x02,             // 801A AND 2          W
      0x28, 0x02,             // 801C JR Z,8020
      0x0E, 0x02,             // 801E LD C,2
      0x3A, 0x00, 0x95,       // 8020 LD A,(9500)
      0xB7,                   // 8023 OR A
      0x28, 0x02,             // 8024 JR Z,8028
      0x3E, 0x08,             // 8026 LD A,8         the rows of the air
      0x47,                   // 8028 LD B,A
      0x3A, 0x00, 0x94,       // 8029 LD A,(9400)    the state
      0x87,                   // 802C ADD A,A
      0x87,                   // 802D ADD A,A
      0x80,                   // 802E ADD A,B
      0x81,                   // 802F ADD A,C
      0x6F,                   // 8030 LD L,A
      0x26, 0x96,             // 8031 LD H,96
      0x7E,                   // 8033 LD A,(HL)
      0x32, 0x00, 0x94,       // 8034 LD (9400),A
      0x79,                   // 8037 LD A,C
      0xB7,                   // 8038 OR A
      0x20, 0x06,             // 8039 JR NZ,8041     a key moves
      0x3A, 0x00, 0x95,       // 803B LD A,(9500)
      0xB7,                   // 803E OR A
      0x28, 0x14,             // 803F JR Z,8055      or the jump does
      0x3A, 0x00, 0x94,       // 8041 LD A,(9400)
      0xE6, 0x01,             // 8044 AND 1          the way
      0x3A, 0x00, 0x90,       // 8046 LD A,(9000)
      0x20, 0x06,             // 8049 JR NZ,8051
      0x3D,                   // 804B DEC A
      0x32, 0x00, 0x90,       // 804C LD (9000),A
      0x18, 0x04,             // 804F JR 8055
      0x3C,                   // 8051 INC A
      0x32, 0x00, 0x90,       // 8052 LD (9000),A
      0x3A, 0x00, 0x95,       // 8055 LD A,(9500)
      0xB7,                   // 8058 OR A
      0x28, 0x04,             // 8059 JR Z,805F
      0x3D,                   // 805B DEC A
      0x32, 0x00, 0x95,       // 805C LD (9500),A
      0x18, 0x9F};            // 805F JR 8000

  @Test
  void aCellClearedWithXorAIsNotAStepOfItsOwn() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x0E,             // 8007 JR NZ,8017
        0x3A, 0x00, 0x91,       // 8009 LD A,(9100)
        0xFE, 0x02,             // 800C CP 2
        0x20, 0x03,             // 800E JR NZ,8013
        0xAF,                   // 8010 XOR A         the edge: back to 0, as Dynamite Dan's D505
        0x18, 0x01,             // 8011 JR 8014
        0x3C,                   // 8013 INC A
        0x32, 0x00, 0x91,       // 8014 LD (9100),A
        0x18, 0xE7};            // 8017 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0));
    assertEquals(List.of("Q@37120 [1]"), moved(writes, "moved_by_key"));
  }

  @Test
  void aStepSavedBetweenTwoReadsOfTheSameKeyKeepsTheKey() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0xEE, 0x01,             // 8007 XOR 1         the step: 1 while Q is down
        0x32, 0x00, 0x93,       // 8009 LD (9300),A   saved, as Rex's A091
        0xED, 0x78,             // 800C IN A,(C)      the same key read again, still down
        0x3A, 0x00, 0x90,       // 800E LD A,(9000)   the X, as Rex's A0B6
        0x21, 0x00, 0x93,       // 8011 LD HL,9300
        0x86,                   // 8014 ADD A,(HL)    plus the step saved
        0x32, 0x00, 0x90,       // 8015 LD (9000),A
        0x18, 0xE6};            // 8018 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, 0));
    assertTrue(moved(writes, "moved_by_key").contains("Q@36864 [1]"), moved(writes, "moved_by_key").toString());
  }

  @Test
  void aKeyStoredInTheOperandOfALoadReachesTheCell() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0xEE, 0x01,             // 8007 XOR 1         the step: 1 while Q is down
        0x32, 0x10, 0x80,       // 8009 LD (8010),A   into the operand of the ADD, as Switchblade's 850D
        0x3A, 0x00, 0x90,       // 800C LD A,(9000)   the X
        0xC6, 0x00,             // 800F ADD A,n       n is what the key left there
        0x32, 0x00, 0x90,       // 8011 LD (9000),A
        0x18, 0xEA};            // 8014 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, 0));
    assertTrue(moved(writes, "moved_by_key").contains("Q@36864 [1]"), moved(writes, "moved_by_key").toString());
  }

  @Test
  void aKeyThatPicksTheTargetOfAJumpGovernsWhatItRuns() {
    int[] program = new int[0x36];
    int[][] parts = {
        {0x8000, 0x01, 0xFE, 0xFB},       // LD BC,FBFE
        {0x8003, 0xED, 0x78},             // IN A,(C)
        {0x8005, 0xE6, 0x01},             // AND 1         Q
        {0x8007, 0x21, 0x20, 0x80},       // LD HL,8020    where to go while Q is up
        {0x800A, 0x20, 0x03},             // JR NZ,800F
        {0x800C, 0x21, 0x30, 0x80},       // LD HL,8030    and while it is down
        {0x800F, 0x22, 0x13, 0x80},       // LD (8013),HL  into the operand of the JP, as Saboteur's C165
        {0x8012, 0xC3, 0x20, 0x80},       // JP nn         the way the key picked
        {0x8020, 0x18, 0xDE},             // JR 8000       nothing moves
        {0x8030, 0x21, 0x00, 0x90},       // LD HL,9000
        {0x8033, 0x34},                   // INC (HL)      the X
        {0x8034, 0x18, 0xCA}};            // JR 8000
    for (int[] part : parts)
      for (int i = 1; i < part.length; i++)
        program[part[0] - 0x8000 + i - 1] = part[i];
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0));
    assertTrue(moved(writes, "moved_by_key").contains("Q@36864 [1]"), moved(writes, "moved_by_key").toString());
  }

  @Test
  void aKeyStoredInTheOperandOfALoadOfAPairReachesTheCell() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0xEE, 0x01,             // 8007 XOR 1         the step: 1 while Q is down
        0x32, 0x0D, 0x80,       // 8009 LD (800D),A   into the low byte of the LD DE,nn
        0x11, 0x00, 0x00,       // 800C LD DE,nn
        0x2A, 0x00, 0x90,       // 800F LD HL,(9000)  the X, a word
        0x19,                   // 8012 ADD HL,DE
        0x22, 0x00, 0x90,       // 8013 LD (9000),HL
        0x18, 0xE8};            // 8016 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, 0));
    assertTrue(moved(writes, "moved_by_key").stream().anyMatch(m -> m.startsWith("Q@36864")), moved(writes, "moved_by_key").toString());
  }

  @Test
  void aKeyInTheOperandOfAJumpThatAlwaysGoesTheSameWayDecidesNothing() {
    int[] program = new int[0x36];
    int[][] parts = {
        {0x8000, 0x01, 0xFE, 0xFB},       // LD BC,FBFE
        {0x8003, 0xED, 0x78},             // IN A,(C)
        {0x8005, 0xE6, 0x01},             // AND 1         Q
        {0x8007, 0x3E, 0x30},             // LD A,30
        {0x8009, 0x20, 0x02},             // JR NZ,800D
        {0x800B, 0x3E, 0x30},             // LD A,30       the same on both ways, but now it carries Q
        {0x800D, 0x32, 0x11, 0x80},       // LD (8011),A   the target, always 8030
        {0x8010, 0xC3, 0x30, 0x80},       // JP 8030
        {0x8030, 0x21, 0x00, 0x90},       // LD HL,9000
        {0x8033, 0x34},                   // INC (HL)      moves whatever the key
        {0x8034, 0x18, 0xCA}};            // JR 8000
    for (int[] part : parts)
      for (int i = 1; i < part.length; i++)
        program[part[0] - 0x8000 + i - 1] = part[i];
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0));
    assertTrue(moved(writes, "moved_by_key").isEmpty(), moved(writes, "moved_by_key").toString());
  }

  @Test
  void aJumpThroughATableIndexedByTheKeyGovernsWhatItRuns() {
    int[] program = new int[0x44];
    int[][] parts = {
        {0x8000, 0x01, 0xFE, 0xFB},       // LD BC,FBFE
        {0x8003, 0xED, 0x78},             // IN A,(C)
        {0x8005, 0xE6, 0x01},             // AND 1         Q: 0 down, 1 up
        {0x8007, 0x87},                   // ADD A,A
        {0x8008, 0x5F},                   // LD E,A
        {0x8009, 0x16, 0x00},             // LD D,0
        {0x800B, 0x21, 0x40, 0x80},       // LD HL,8040    a table of routines, as King's Valley's states
        {0x800E, 0x19},                   // ADD HL,DE
        {0x800F, 0x7E},                   // LD A,(HL)
        {0x8010, 0x23},                   // INC HL
        {0x8011, 0x66},                   // LD H,(HL)
        {0x8012, 0x6F},                   // LD L,A
        {0x8013, 0xE9},                   // JP (HL)       the routine the key picked
        {0x8020, 0x18, 0xDE},             // JR 8000       nothing moves
        {0x8030, 0x21, 0x00, 0x90},       // LD HL,9000
        {0x8033, 0x34},                   // INC (HL)      the X
        {0x8034, 0x18, 0xCA},             // JR 8000
        {0x8040, 0x30, 0x80, 0x20, 0x80}};
    for (int[] part : parts)
      for (int i = 1; i < part.length; i++)
        program[part[0] - 0x8000 + i - 1] = part[i];
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0));
    assertTrue(moved(writes, "moved_by_key").contains("Q@36864 [1]"), moved(writes, "moved_by_key").toString());
  }

  @Test
  void aJumpThroughATableIndexedByACounterDoesNotTakeTheKey() {
    int[] program = new int[0x52];
    int[][] parts = {
        {0x8000, 0x01, 0xFE, 0xFB},       // LD BC,FBFE
        {0x8003, 0xED, 0x78},             // IN A,(C)      the key is read, but not used
        {0x8005, 0x3A, 0x50, 0x80},       // LD A,(8050)   a counter
        {0x8008, 0x3C},                   // INC A
        {0x8009, 0xE6, 0x01},             // AND 1
        {0x800B, 0x32, 0x50, 0x80},       // LD (8050),A
        {0x800E, 0x87},                   // ADD A,A
        {0x800F, 0x5F},                   // LD E,A
        {0x8010, 0x16, 0x00},             // LD D,0
        {0x8012, 0x21, 0x40, 0x80},       // LD HL,8040
        {0x8015, 0x19},                   // ADD HL,DE
        {0x8016, 0x7E},                   // LD A,(HL)
        {0x8017, 0x23},                   // INC HL
        {0x8018, 0x66},                   // LD H,(HL)
        {0x8019, 0x6F},                   // LD L,A
        {0x801A, 0xE9},                   // JP (HL)       the routine the counter picked
        {0x8020, 0x18, 0xDE},             // JR 8000
        {0x8030, 0x21, 0x00, 0x90},       // LD HL,9000
        {0x8033, 0x34},                   // INC (HL)
        {0x8034, 0x18, 0xCA},             // JR 8000
        {0x8040, 0x30, 0x80, 0x20, 0x80}};
    for (int[] part : parts)
      for (int i = 1; i < part.length; i++)
        program[part[0] - 0x8000 + i - 1] = part[i];
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0));
    assertTrue(moved(writes, "moved_by_key").isEmpty(), moved(writes, "moved_by_key").toString());
  }

  @Test
  void aStepReadThroughAPointerAKeyDecidedCarriesTheKey() {
    int[] program = new int[0x42];
    int[][] parts = {
        {0x8000, 0x01, 0xFE, 0xFB},       // LD BC,FBFE
        {0x8003, 0xED, 0x78},             // IN A,(C)
        {0x8005, 0xE6, 0x01},             // AND 1         Q
        {0x8007, 0x21, 0x40, 0x80},       // LD HL,8040    the step while Q is up
        {0x800A, 0x20, 0x03},             // JR NZ,800F
        {0x800C, 0x21, 0x41, 0x80},       // LD HL,8041    and while it is down
        {0x800F, 0x3A, 0x00, 0x90},       // LD A,(9000)   the Y
        {0x8012, 0x86},                   // ADD A,(HL)    plus the step the pointer finds
        {0x8013, 0x32, 0x00, 0x90},       // LD (9000),A
        {0x8016, 0x18, 0xE8},             // JR 8000
        {0x8040, 0x00, 0x01}};
    for (int[] part : parts)
      for (int i = 1; i < part.length; i++)
        program[part[0] - 0x8000 + i - 1] = part[i];
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, 0));
    assertTrue(moved(writes, "moved_by_key").contains("Q@36864 [1]"), moved(writes, "moved_by_key").toString());
  }

  @Test
  void aJumpStartedByAKeyHeldKeepsMovingTheYWithIt() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x0B,             // 8007 JR NZ,8014
        0x3A, 0x00, 0x94,       // 8009 LD A,(9400)   the jump
        0xB7,                   // 800C OR A
        0x20, 0x05,             // 800D JR NZ,8014    already in the air
        0x3E, 0x08,             // 800F LD A,8
        0x32, 0x00, 0x94,       // 8011 LD (9400),A   it starts
        0xED, 0x78,             // 8014 IN A,(C)      the same key read again, still down
        0x3A, 0x00, 0x94,       // 8016 LD A,(9400)
        0xB7,                   // 8019 OR A
        0x28, 0x08,             // 801A JR Z,8024
        0x3D,                   // 801C DEC A
        0x32, 0x00, 0x94,       // 801D LD (9400),A
        0x21, 0x00, 0x90,       // 8020 LD HL,9000
        0x35,                   // 8023 DEC (HL)      the Y goes up while the jump lasts
        0x18, 0xDA};            // 8024 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, 0));
    assertTrue(moved(writes, "moved_by_key").contains("Q@36864 [-1]"), moved(writes, "moved_by_key").toString());
  }

  @Test
  void aKeyReleasedStillExpiresWhatItWrote() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x05,             // 8007 JR NZ,800E
        0x3E, 0x01,             // 8009 LD A,1
        0x32, 0x00, 0x93,       // 800B LD (9300),A   left there once Q is let go
        0xED, 0x78,             // 800E IN A,(C)
        0x3A, 0x00, 0x93,       // 8010 LD A,(9300)
        0x21, 0x00, 0x90,       // 8013 LD HL,9000
        0x86,                   // 8016 ADD A,(HL)
        0x77,                   // 8017 LD (HL),A
        0x18, 0xE6};            // 8018 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, -1));
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9000 && (w.keys() & Q) != 0 && (w.pressed() & Q) == 0).toList());
  }

  @Test
  void aKeyLeftUpKeepsNothingAcrossItsReadings() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q: 1 while it is up
        0x32, 0x00, 0x93,       // 8007 LD (9300),A
        0xED, 0x78,             // 800A IN A,(C)      Q read again, still up
        0x3A, 0x00, 0x90,       // 800C LD A,(9000)
        0x21, 0x00, 0x93,       // 800F LD HL,9300
        0x86,                   // 8012 ADD A,(HL)
        0x32, 0x00, 0x90,       // 8013 LD (9000),A
        0x18, 0xE8};            // 8016 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, -1), only(0xFBFE, -1));
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9000 && (w.keys() & Q) != 0).toList());
  }

  @Test
  void whatIsWrittenAfterTheOnlyReadingOfAFrameIsKeptOneFrameMoreAndNoLonger() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)      the only reading of the frame
        0x57,                   // 8005 LD D,A
        0x3A, 0x00, 0x93,       // 8006 LD A,(9300)
        0xB7,                   // 8009 OR A
        0x28, 0x04,             // 800A JR Z,8010
        0x21, 0x00, 0x90,       // 800C LD HL,9000
        0x34,                   // 800F INC (HL)      the X moves by what Q left
        0x3A, 0x00, 0x95,       // 8010 LD A,(9500)
        0xB7,                   // 8013 OR A
        0x20, 0x0D,             // 8014 JR NZ,8023    written only the first time
        0x7A,                   // 8016 LD A,D
        0xE6, 0x01,             // 8017 AND 1         Q
        0x20, 0x08,             // 8019 JR NZ,8023
        0x3C,                   // 801B INC A
        0x32, 0x00, 0x93,       // 801C LD (9300),A   after the reading
        0x32, 0x00, 0x95,       // 801F LD (9500),A
        0x00,                   // 8022 NOP
        0x18, 0xDB};            // 8023 JR 8000
    IntUnaryOperator down = only(0xFBFE, 0);
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), down, down, down, down, down);
    int first = writes.stream().filter(w -> w.address() == 0x9300).mapToInt(KeyWrite::frame).min().orElseThrow();
    assertTrue(writes.stream().anyMatch(w -> w.address() == 0x9000 && w.frame() == first + 1 && (w.keys() & Q) != 0), writes.toString());
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9000 && w.frame() > first + 1 && (w.keys() & Q) != 0).toList());
  }

  @Test
  void aKeyHeldDoesNotKeepOwningWhatItWroteLongAgo() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x0D,             // 8007 JR NZ,8016
        0x3A, 0x00, 0x95,       // 8009 LD A,(9500)
        0xB7,                   // 800C OR A
        0x20, 0x07,             // 800D JR NZ,8016    written only the first time
        0x3C,                   // 800F INC A
        0x32, 0x00, 0x93,       // 8010 LD (9300),A
        0x32, 0x00, 0x95,       // 8013 LD (9500),A
        0xED, 0x78,             // 8016 IN A,(C)      Q read again, still down
        0x3A, 0x00, 0x93,       // 8018 LD A,(9300)   what Q left there long ago
        0xB7,                   // 801B OR A
        0x28, 0x04,             // 801C JR Z,8022
        0x21, 0x00, 0x90,       // 801E LD HL,9000
        0x34,                   // 8021 INC (HL)      the X goes on moving by it
        0x18, 0xDC};            // 8022 JR 8000
    IntUnaryOperator down = only(0xFBFE, 0);
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), down, down, down, down, down, down);
    int first = writes.stream().filter(w -> w.address() == 0x9300).mapToInt(KeyWrite::frame).min().orElseThrow();
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9000 && w.frame() > first + 1 && (w.keys() & Q) != 0).toList());
  }

  @Test
  void aKeyReadAgainLeavesTheDecisionsItOpenedWhileTheyStayOpenForTheOthers() {
    int[] program = {
        0x3A, 0x00, 0x94,       // 8000 LD A,(9400)   last frame's Q and SPACE
        0xE6, 0x01,             // 8003 AND 1
        0x20, 0x0C,             // 8005 JR NZ,8013
        0x01, 0xFE, 0xFB,       // 8007 LD BC,FBFE
        0xED, 0x78,             // 800A IN A,(C)      Q read again, SPACE not yet
        0x3A, 0x00, 0x91,       // 800C LD A,(9100)
        0x3C,                   // 800F INC A
        0x32, 0x00, 0x91,       // 8010 LD (9100),A
        0x01, 0xFE, 0xFB,       // 8013 LD BC,FBFE
        0xED, 0x78,             // 8016 IN A,(C)
        0x5F,                   // 8018 LD E,A
        0x06, 0x7F,             // 8019 LD B,7F
        0xED, 0x78,             // 801B IN A,(C)
        0xA3,                   // 801D AND E
        0x32, 0x00, 0x94,       // 801E LD (9400),A
        0x18, 0xDD};            // 8021 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, -1));
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9100 && w.onlyPressedKey() == 10).toList());
  }

  @Test
  void theReadingThatRenewsAKeyDoesNotTakeItsOldPressFromTheDecisionsOpen() {
    int[] program = {
        0x3A, 0x00, 0x94,       // 8000 LD A,(9400)   last frame's Q and SPACE
        0xE6, 0x01,             // 8003 AND 1
        0x20, 0x0F,             // 8005 JR NZ,8016
        0x01, 0xFE, 0xFB,       // 8007 LD BC,FBFE
        0xED, 0x78,             // 800A IN A,(C)      Q read again inside the decision it opened
        0xE6, 0x02,             // 800C AND 2
        0x47,                   // 800E LD B,A
        0x3A, 0x00, 0x91,       // 800F LD A,(9100)
        0x80,                   // 8012 ADD A,B
        0x32, 0x00, 0x91,       // 8013 LD (9100),A
        0x01, 0xFE, 0xFB,       // 8016 LD BC,FBFE
        0xED, 0x78,             // 8019 IN A,(C)
        0x5F,                   // 801B LD E,A
        0x06, 0x7F,             // 801C LD B,7F
        0xED, 0x78,             // 801E IN A,(C)
        0xA3,                   // 8020 AND E
        0x32, 0x00, 0x94,       // 8021 LD (9400),A
        0x18, 0xDA};            // 8024 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, -1));
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9100 && w.onlyPressedKey() == 10).toList());
  }

  /** jump * 8 + state * 4 + key: on the ground Q turns left and W right, in the air nothing turns. */
  static final int[] TABLE = {0x9600, 0, 0, 1, 0, 1, 0, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1};

  @Test
  void aKeyThatTurnsAStateMovesWhatTheStateSteersEvenIfInTheAirItDoesNotTurnIt() {
    List<KeyWrite> writes = followOn(STATES, new int[][]{TABLE}, only(0xFBFE, 1), only(0xFBFE, 1), only(0xFBFE, 2),
        only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, 0));
    assertEquals(List.of("Q@36864 [-1]", "W@36864 [1]"),
        moved(writes, "moved_by_key").stream().filter(f -> f.contains("@36864")).toList());
  }

  static final int[] WAITS = {
      0x76,                   // 8000 HALT          the frame starts when the interrupt wakes it
      0x01, 0xFE, 0xFB,       // 8001 LD BC,FBFE
      0xED, 0x78,             // 8004 IN A,(C)
      0xE6, 0x01,             // 8006 AND 1         Q
      0x20, 0x07,             // 8008 JR NZ,8011
      0x2A, 0x00, 0x90,       // 800A LD HL,(9000)
      0x23,                   // 800D INC HL
      0x22, 0x00, 0x90,       // 800E LD (9000),HL
      0x18, 0xED};            // 8011 JR 8000

  static final int[][] ROUTINE = {{0x38, 0xC9}};

  @Test
  void aKeyReadAfterAHaltWaitingForTheInterruptStillReachesTheCell() {
    List<KeyWrite> writes = followOn(WAITS, ROUTINE, new int[]{0x8000}, only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0));
    assertEquals(List.of("Q@36864 [1]"), moved(writes, "moved_by_key"));
  }

  @Test
  void anInterruptTakenOutsideAHaltIsStillLeftWhenItsRetReturns() {
    int[] noHalt = WAITS.clone();
    noHalt[0] = 0x00;
    List<KeyWrite> writes = followOn(noHalt, ROUTINE, new int[]{0x8004}, only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0));
    assertEquals(List.of("Q@36864 [1]"), moved(writes, "moved_by_key"));
  }

  @Test
  void aKeyReadInsideTheInterruptAndLeftInAByteMovesTheCellThatReadsTheByte() {
    int[] program = {
        0x76,                   // 8000 HALT
        0x3A, 0x00, 0x91,       // 8001 LD A,(9100)   what the interrupt left
        0xB7,                   // 8004 OR A
        0x28, 0x07,             // 8005 JR Z,800E
        0x2A, 0x00, 0x90,       // 8007 LD HL,(9000)
        0x23,                   // 800A INC HL
        0x22, 0x00, 0x90,       // 800B LD (9000),HL
        0x18, 0xF0};            // 800E JR 8000
    int[][] routine = {{0x38,
        0x06, 0x00,             // 0038 LD B,0
        0xDB, 0x1F,             // 003A IN A,(1F)     Kempston
        0xE6, 0x01,             // 003C AND 1         right
        0x28, 0x02,             // 003E JR Z,0042
        0x06, 0x01,             // 0040 LD B,1
        0x78,                   // 0042 LD A,B
        0x32, 0x00, 0x91,       // 0043 LD (9100),A
        0xC9}};                 // 0046 RET
    IntUnaryOperator right = p -> (p & 0xff) == 0x1f ? 1 : 0xff, none = p -> (p & 0xff) == 0x1f ? 0 : 0xff;
    List<KeyWrite> writes = followOn(program, routine, new int[]{0x8000}, none, right, none, right, right);
    assertEquals(List.of("KEMPSTON RIGHT@36864 [1]"), moved(writes, "moved_by_key"));
  }

  @Test
  void theStretchesTheGameHadOpenAreBackWhenTheInterruptReturns() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x08,             // 8007 JR NZ,8011
        0x00,                   // 8009 NOP           the interrupt lands here, inside the stretch
        0x3A, 0x00, 0x90,       // 800A LD A,(9000)
        0x3C,                   // 800D INC A
        0x32, 0x00, 0x90,       // 800E LD (9000),A
        0x18, 0xED};            // 8011 JR 8000
    int[][] routine = {{0x38, 0x3E, 0x05, 0x32, 0x00, 0x92, 0xC9}};
    List<KeyWrite> writes = followOn(program, routine, new int[]{0x8009}, only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0));
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9200).toList());
    assertTrue(writes.stream().anyMatch(w -> w.address() == 0x9000));
  }

  /** both passes, with data loaded beside the program: {address, bytes...}. */
  static List<KeyWrite> followOn(int[] program, int[][] data, IntUnaryOperator... frames) {
    return followOn(program, data, new int[0], frames);
  }

  /** the same, with an interrupt landing at each of the addresses. */
  static List<KeyWrite> followOn(int[] program, int[][] data, int[] interruptsAt, IntUnaryOperator... frames) {
    TinyZ80 mapping = new TinyZ80(program).interruptsAt(interruptsAt);
    TinyZ80 following = new TinyZ80(program).interruptsAt(interruptsAt);
    for (int[] block : data) {
      mapping.load(block[0], Arrays.copyOfRange(block, 1, block.length));
      following.load(block[0], Arrays.copyOfRange(block, 1, block.length));
    }
    CodeMap map = new CodeMap(mapping.state);
    mapping.listen(map);
    for (IntUnaryOperator keys : frames)
      mapping.keys(keys).run();
    KeyFlow flow = new KeyFlow(following.state, map, () -> following.frame);
    following.listen(flow);
    for (IntUnaryOperator keys : frames)
      following.keys(keys).run();
    return flow.writes();
  }

  /** the keys the cell 9000 got from the instructions after the keys were read, which end with LD (9000),A. */
  static long keysAt9000(int... body) {
    return keysAt9000On(new IntUnaryOperator[]{only(0xFBFE, -1)}, body);
  }

  static long keysAt9000On(IntUnaryOperator[] frames, int... body) {
    int[] program = new int[KEYS_IN_A.length + body.length + 4];
    System.arraycopy(KEYS_IN_A, 0, program, 0, KEYS_IN_A.length);
    System.arraycopy(body, 0, program, KEYS_IN_A.length, body.length);
    System.arraycopy(new int[]{0x32, 0x00, 0x90, 0x76}, 0, program, KEYS_IN_A.length + body.length, 4);
    long keys = 0;
    for (KeyWrite write : followOn(program, new int[][]{{0x9000, 0xFF}}, frames))
      if (write.address() == 0x9000)
        keys |= write.keys();
    return keys;
  }

  /** the bits of F that carry a key after the body, each read back from the stack through PUSH AF, LD A,(FEFE) and AND mask. */
  static List<Integer> flagsWithKeys(int... body) {
    int[] open = new int[body.length + 5];
    System.arraycopy(body, 0, open, 0, body.length);
    System.arraycopy(new int[]{0xF5, 0x3A, 0xFE, 0xFE, 0xE6}, 0, open, body.length, 5);
    List<Integer> bits = new ArrayList<>();
    for (int bit = 0; bit < 8; bit++) {
      int[] program = Arrays.copyOf(open, open.length + 1);
      program[open.length] = 1 << bit;
      if (keysAt9000(program) != 0)
        bits.add(bit);
    }
    return bits;
  }

  @Test
  void incLeavesTheCarryFlagWithTheKeysItHad() {
    assertEquals(Q, keysAt9000(0xE6, 0x01, 0x0F, 0x3E, 0x00, 0x3C, 0x17));
  }

  @Test
  void sbcOfAWithItselfDependsOnTheCarryAlone() {
    assertEquals(0, keysAt9000(0xE6, 0x10, 0x3E, 0x00, 0x9F));
  }

  @Test
  void cpWritesNothingToTheAccumulator() {
    assertEquals(0, keysAt9000(0x5F, 0x3E, 0x55, 0xBB));
  }

  @Test
  void aKeyInAHighBitOfAnOperandDoesNotReachTheLowBitsOfASum() {
    assertEquals(0, keysAt9000(0xE6, 0x10, 0xC6, 0x01, 0xE6, 0x0F));
  }

  @Test
  void aKeyInTheLowBitReachesTheHighBitsOfASumThroughTheCarry() {
    assertEquals(Q, keysAt9000(0xE6, 0x01, 0xC6, 0x0F, 0xE6, 0xF0));
  }

  @Test
  void theCarryInOfAnAddWithCarryReachesTheResult() {
    assertEquals(Q, keysAt9000(0xE6, 0x01, 0x0F, 0x3E, 0x00, 0xCE, 0x00, 0xE6, 0x01));
  }

  @Test
  void aKeyInAHighBitOfNegReachesNoLowBit() {
    assertEquals(0, keysAt9000(0xE6, 0x10, 0xED, 0x44, 0xE6, 0x0F));
  }

  @Test
  void theFlagsOfASumDependOnTheBitsBelowThem() {
    assertEquals(List.of(0, 2, 5, 6, 7), flagsWithKeys(0xE6, 0x10, 0xC6, 0xF0));
  }

  @Test
  void theFlagsOfNegDependOnTheBitsBelowThem() {
    assertEquals(List.of(0, 2, 5, 6, 7), flagsWithKeys(0xE6, 0x10, 0xED, 0x44));
  }

  @Test
  void incKeepsTheCarryFlagAndTakesTheRestFromTheBitsBelowThem() {
    assertEquals(List.of(2, 5, 6, 7), flagsWithKeys(0xE6, 0x10, 0x3C));
  }

  @Test
  void cpTakesBitsThreeAndFiveFromTheOperandAlone() {
    assertEquals(List.of(0, 2, 6, 7), flagsWithKeys(0xE6, 0x10, 0x5F, 0x3E, 0x00, 0xBB));
  }

  static final int[] KEY_IN_H = {0xE6, 0x10, 0x67, 0x2E, 0x00, 0x11, 0x00, 0x00}, KEY_IN_E = {0xE6, 0x01, 0x5F, 0x16, 0x00, 0x21, 0xFF, 0x00};

  static int[] then(int[] before, int... after) {
    return IntStream.concat(Arrays.stream(before), Arrays.stream(after)).toArray();
  }

  @Test
  void aKeyInTheHighByteDoesNotReachTheLowByteOfASixteenBitSum() {
    assertEquals(0, keysAt9000(then(KEY_IN_H, 0x19, 0x7D)));
  }

  @Test
  void aKeyInTheLowByteReachesTheHighByteOfASixteenBitSumThroughTheCarry() {
    assertEquals(Q, keysAt9000(then(KEY_IN_E, 0x19, 0x7C)));
  }

  @Test
  void aSixteenBitSumTouchesOnlyTheFlagsItSets() {
    assertEquals(List.of(2, 6, 7), flagsWithKeys(0xE6, 0x10, 0x21, 0x00, 0x00, 0x11, 0x00, 0x00, 0x19));
  }

  @Test
  void theFlagsOfASixteenBitSumDependOnTheBitsBelowThem() {
    assertEquals(List.of(0, 2, 5, 6, 7), flagsWithKeys(then(KEY_IN_H, 0x16, 0xF0, 0x19)));
  }

  @Test
  void aSixteenBitAddOrSubtractWithCarryReadsTheCarryFlagAlone() {
    assertEquals(0, keysAt9000(0xE6, 0x10, 0x21, 0x00, 0x00, 0x11, 0x00, 0x00, 0xED, 0x5A, 0x7D));
    assertEquals(0, keysAt9000(0xE6, 0x10, 0x21, 0x00, 0x00, 0x11, 0x00, 0x00, 0xED, 0x52, 0x7D));
  }

  @Test
  void theCarryInOfASixteenBitAddWithCarryReachesTheLowByte() {
    assertEquals(Q, keysAt9000(0xE6, 0x01, 0x0F, 0x21, 0x00, 0x00, 0x11, 0x00, 0x00, 0xED, 0x5A, 0x7D));
  }

  @Test
  void aSixteenBitSubtractionWithCarryTakesAllTheFlagsFromTheResult() {
    assertEquals(List.of(0, 2, 5, 6, 7), flagsWithKeys(then(KEY_IN_H, 0x16, 0x10, 0xED, 0x52)));
  }

  @Test
  void incrementingAPairLeavesTheFlagsAsTheyWere() {
    assertEquals(flagsWithKeys(0xE6, 0x10), flagsWithKeys(0xE6, 0x10, 0x23));
  }

  @Test
  void incrementingAPairCarriesAKeyOfTheLowByteToTheHighByte() {
    assertEquals(Q, keysAt9000(0xE6, 0x01, 0xF6, 0xFE, 0x6F, 0x26, 0x00, 0x23, 0x7C));
    assertEquals(0, keysAt9000(0xE6, 0x01, 0x6F, 0x26, 0x00, 0x23, 0x7C));
  }

  @Test
  void steppingAPairDoesNotMoveAKeyOfTheHighByteToTheLowByte() {
    assertEquals(0, keysAt9000(0xE6, 0x10, 0x67, 0x2E, 0x00, 0x23, 0x7D));
    assertEquals(0, keysAt9000(0xE6, 0x10, 0x67, 0x2E, 0x00, 0x2B, 0x7D));
  }

  @Test
  void stepsOfTheStackPointerLeaveTheKeysOfTheAccumulatorAlone() {
    assertEquals(Q, keysAt9000(0xE6, 0x01, 0x33, 0x3B, 0x21, 0x00, 0x00, 0x39));
  }

  @Test
  void aKeyInTheCarryGoesThroughAShiftAndSubtractStepOfADivision() {
    assertEquals(Q, keysAt9000(0xE6, 0x01, 0x21, 0x00, 0x00, 0x11, 0x03, 0x00, 0x17, 0xED, 0x6A, 0xED, 0x52, 0x30, 0x01, 0x19, 0x3F, 0x17));
  }

  @Test
  void aCellCountedDownByDjnzInBAndWrittenBackIsStillItself() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x0A,             // 8007 JR NZ,8013
        0x3A, 0x00, 0x90,       // 8009 LD A,(9000)   the cell
        0x47,                   // 800C LD B,A
        0x10, 0x00,             // 800D DJNZ 800F     B - 1, whatever B was
        0x78,                   // 800F LD A,B
        0x32, 0x00, 0x90,       // 8010 LD (9000),A
        0x18, 0xEB};            // 8013 JR 8000
    assertSelfSteps(followOn(program, new int[][]{{0x9000, 0x05}}, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1)), -1);
  }

  @Test
  void aKeyInTheLowBitOfBReachesTheHighBitsOfBThroughDjnzWhenItBorrowsFromThem() {
    assertEquals(Q, keysAt9000On(new IntUnaryOperator[]{only(0xFBFE, 0)}, 0xE6, 0x01, 0x47, 0x10, 0x00, 0x78, 0xE6, 0x80)); // 00 to FF
    assertEquals(0, keysAt9000(0xE6, 0x01, 0x47, 0x10, 0x00, 0x78, 0xE6, 0xFE));                                            // 01 to 00: nothing is borrowed
  }

  @Test
  void aKeyInAHighBitOfBDoesNotReachTheLowBitsOfBThroughDjnz() {
    assertEquals(0, keysAt9000(0xE6, 0x10, 0x47, 0x10, 0x00, 0x78, 0xE6, 0x0F));
  }

  @Test
  void djnzLeavesTheFlagsAsTheyWere() {
    assertEquals(flagsWithKeys(0xE6, 0x10), flagsWithKeys(0xE6, 0x10, 0x47, 0x10, 0x00));
  }

  @Test
  void aKeyInBGovernsWhatTheLoopDoes() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x47,                   // 8007 LD B,A
        0x3E, 0x00,             // 8008 LD A,0
        0x10, 0x02,             // 800A DJNZ 800E
        0x3E, 0x07,             // 800C LD A,7
        0x32, 0x00, 0x90,       // 800E LD (9000),A
        0x18, 0xED};            // 8011 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0));
    assertTrue(writes.stream().anyMatch(w -> w.address() == 0x9000 && w.keys() == Q));
  }

  /** the writes at 9000 of a pair read from there, added to the constant, and stored back under Q. */
  static List<String> pairAddedUnderQ(int low, int high, int addLow, int addHigh) {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x0A,             // 8007 JR NZ,8013
        0x2A, 0x00, 0x90,       // 8009 LD HL,(9000)
        0x11, addLow, addHigh,  // 800C LD DE,nn
        0x19,                   // 800F ADD HL,DE
        0x22, 0x00, 0x90,       // 8010 LD (9000),HL
        0x76};                  // 8013 HALT
    return followOn(program, new int[][]{{0x9000, low, high}}, only(0xFBFE, -1), only(0xFBFE, 0)).stream()
        .map(w -> w.address() + " x" + w.width() + " " + w.delta() + (w.self() ? " self" : "")).toList();
  }

  @Test
  void aPairStoredAtOnceWithNoCarryBetweenItsBytesIsTwoCells() {
    assertEquals(List.of("36864 x1 2 self", "36865 x1 2 self"), pairAddedUnderQ(0x00, 0x00, 0x02, 0x02));
  }

  @Test
  void aPairStoredAtOnceWithACarryBetweenItsBytesStaysOneCell() {
    assertEquals(List.of("36864 x2 2 self"), pairAddedUnderQ(0xFF, 0x00, 0x02, 0x00));
  }

  @Test
  void aPairStoredAtOnceWhereOnlyTheHighByteMovesIsOneCellOfOneByte() {
    assertEquals(List.of("36865 x1 1 self"), pairAddedUnderQ(0x00, 0x00, 0x00, 0x01));
  }

  static final long W = Q << 1;
  static final int[] TWO_KEYS_IN_E = {0x5F, 0xE6, 0x01, 0x28, 0x02};

  /** the keys of one bit of B or of (HL) after the body, read back with LD A,r and AND mask. */
  private static long keysOfBit(int bit, int reader, int... body) {
    return keysAt9000On(new IntUnaryOperator[]{p -> p == 0xFBFE ? 0xFC : 0xFF, only(0xFBFE, -1)}, then(body, reader, 0xE6, 1 << bit));
  }

  private static int[] setUnderEachKey(int set, int setOne) {
    return then(TWO_KEYS_IN_E, 0xCB, set, 0x7B, 0xE6, 0x02, 0x28, 0x02, 0xCB, setOne);
  }

  @Test
  void aSetBitTakesOnlyTheLabelOfTheKeyThatDecidedIt() {
    int[] body = then(new int[]{0x06, 0x00}, setUnderEachKey(0xC0, 0xC8));
    assertEquals(List.of(Q, W, 0L, 0L), List.of(keysOfBit(0, 0x78, body), keysOfBit(1, 0x78, body), keysOfBit(2, 0x78, body), keysOfBit(7, 0x78, body)));
  }

  @Test
  void aResetBitLeavesTheOtherBitsOfTheRegisterAsTheyWere() {
    int[] body = {0xE6, 0x03, 0x47, 0xCB, 0x80};
    assertEquals(List.of(0L, W, 0L), List.of(keysOfBit(0, 0x78, body), keysOfBit(1, 0x78, body), keysOfBit(2, 0x78, body)));
  }

  @Test
  void aSetBitOfACellThatWasASelfStepStopsBeingASelfStep() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x11,             // 8007 JR NZ,801A
        0x3A, 0x00, 0x91,       // 8009 LD A,(9100)
        0xFE, 0x02,             // 800C CP 2
        0x20, 0x04,             // 800E JR NZ,8014
        0xCB, 0xE7,             // 8010 SET 4,A       the edge: not a step of the cell
        0x18, 0x01,             // 8012 JR 8015
        0x3C,                   // 8014 INC A
        0x32, 0x00, 0x91,       // 8015 LD (9100),A
        0x18, 0xE6};            // 8018 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0));
    assertEquals(List.of("Q@37120 [1]"), moved(writes, "moved_by_key"));
  }

  @Test
  void aSetBitOfACellInMemoryTakesOnlyTheLabelOfTheKeyThatDecidedIt() {
    int[] body = then(new int[]{0x21, 0x00, 0x91}, setUnderEachKey(0xC6, 0xCE));
    assertEquals(List.of(Q, W, 0L, 0L), List.of(keysOfBit(0, 0x7E, body), keysOfBit(1, 0x7E, body), keysOfBit(2, 0x7E, body), keysOfBit(7, 0x7E, body)));
  }

  @Test
  void aResetBitOfACellInMemoryLeavesTheOtherBitsAsTheyWere() {
    int[] body = {0xE6, 0x03, 0x21, 0x00, 0x91, 0x77, 0xCB, 0x86};
    assertEquals(List.of(0L, W, 0L), List.of(keysOfBit(0, 0x7E, body), keysOfBit(1, 0x7E, body), keysOfBit(2, 0x7E, body)));
  }

  @Test
  void aSetBitOfAnInPlaceCellInMemoryStopsBeingASelfStep() {
    int[] program = {
        0x01, 0xFE, 0xFB,       // 8000 LD BC,FBFE
        0xED, 0x78,             // 8003 IN A,(C)
        0xE6, 0x01,             // 8005 AND 1         Q
        0x20, 0x0F,             // 8007 JR NZ,8018
        0x21, 0x00, 0x91,       // 8009 LD HL,9100
        0x7E,                   // 800C LD A,(HL)
        0xFE, 0x02,             // 800D CP 2
        0x20, 0x04,             // 800F JR NZ,8015
        0xCB, 0xE6,             // 8011 SET 4,(HL)    the edge: not a step of the cell
        0x18, 0x01,             // 8013 JR 8016
        0x34,                   // 8015 INC (HL)
        0x18, 0xE8};            // 8016 JR 8000
    List<KeyWrite> writes = follow(program, only(0xFBFE, 0), only(0xFBFE, 0), only(0xFBFE, -1), only(0xFBFE, 0), only(0xFBFE, 0));
    assertEquals(List.of("Q@37120 [1]"), moved(writes, "moved_by_key"));
  }

  @Test
  void aSetBitLabelsOnlyItsBitAndTheNextInstructionUnderTheStretchLabelsAllOfItsBits() {
    int[] body = {0x06, 0x00, 0x5F, 0xE6, 0x01, 0x28, 0x04, 0xCB, 0xC0, 0x0E, 0x00};
    assertEquals(List.of(Q, 0L, Q), List.of(keysOfBit(0, 0x78, body), keysOfBit(7, 0x78, body), keysOfBit(7, 0x79, body)));
  }

  @Test
  void aKeyThatComesBackToARegisterThroughPopSurvivesItsFirstRead() {
    assertEquals(Q, keysAt9000(0xE6, 0x01, 0xF5, 0xD1, 0x7A));
  }

  @Test
  void exchangingWithTheTopOfTheStackSwapsTheKeysOfHAndTheStackByte() {
    assertEquals(List.of(0L, Q), List.of(keysAt9000(0xE6, 0x01, 0x67, 0xE3, 0x7C), keysAt9000(0xE6, 0x01, 0xF5, 0x21, 0x00, 0x00, 0xE3, 0x7C)));
  }

  private static IntUnaryOperator kempston(int value) {
    return p -> (p & 0xff) == 0x1f ? value : 0xff;
  }

  private static List<Integer> stepsOf(List<KeyWrite> writes, int address, int key) {
    return writes.stream().filter(w -> w.address() == address && w.self() && w.onlyPressedKey() == key).map(KeyWrite::delta).distinct().toList();
  }

  @Test
  void aKeyThatPressedJumpsOverTheInstructionThatWouldHaveMarkedItStillMoves() {
    int[] program = {
        0xDB, 0x1F,             // 8000 IN A,(1F)     Kempston, as Crimbo's 9A55
        0x06, 0x00,             // 8002 LD B,0
        0xCB, 0x47,             // 8004 BIT 0,A       right
        0x20, 0x02,             // 8006 JR NZ,800A    pressed: over the mark
        0xCB, 0xC8,             // 8008 SET 1,B       not pressed: marked
        0xCB, 0x4F,             // 800A BIT 1,A       left
        0x20, 0x02,             // 800C JR NZ,8010
        0xCB, 0xD0,             // 800E SET 2,B
        0xCB, 0x48,             // 8010 BIT 1,B       right not marked is right pressed
        0x20, 0x07,             // 8012 JR NZ,801B
        0x3A, 0x00, 0x90,       // 8014 LD A,(9000)
        0x3C,                   // 8017 INC A
        0x32, 0x00, 0x90,       // 8018 LD (9000),A
        0xCB, 0x50,             // 801B BIT 2,B
        0x20, 0x07,             // 801D JR NZ,8026
        0x3A, 0x00, 0x90,       // 801F LD A,(9000)
        0x3D,                   // 8022 DEC A
        0x32, 0x00, 0x90,       // 8023 LD (9000),A
        0x18, 0xD8};            // 8026 JR 8000
    List<KeyWrite> writes = follow(program, kempston(0), kempston(1), kempston(1), kempston(0), kempston(2), kempston(2));
    assertEquals(List.of(1), stepsOf(writes, 0x9000, Keys.KEMPSTON));
    assertEquals(List.of(-1), stepsOf(writes, 0x9000, Keys.KEMPSTON + 1));
  }

  @Test
  void theJoystickIsReadAtAnyOddPortWithA5Low() {
    int[] program = {
        0xDB, 0xDF,             // 8000 IN A,(DF)     Kempston, as Phantomas
        0x06, 0x00,             // 8002 LD B,0
        0xCB, 0x47,             // 8004 BIT 0,A       right
        0x20, 0x02,             // 8006 JR NZ,800A    pressed: over the mark
        0xCB, 0xC8,             // 8008 SET 1,B       not pressed: marked
        0xCB, 0x4F,             // 800A BIT 1,A       left
        0x20, 0x02,             // 800C JR NZ,8010
        0xCB, 0xD0,             // 800E SET 2,B
        0xCB, 0x48,             // 8010 BIT 1,B       right not marked is right pressed
        0x20, 0x07,             // 8012 JR NZ,801B
        0x3A, 0x00, 0x90,       // 8014 LD A,(9000)
        0x3C,                   // 8017 INC A
        0x32, 0x00, 0x90,       // 8018 LD (9000),A
        0xCB, 0x50,             // 801B BIT 2,B
        0x20, 0x07,             // 801D JR NZ,8026
        0x3A, 0x00, 0x90,       // 801F LD A,(9000)
        0x3D,                   // 8022 DEC A
        0x32, 0x00, 0x90,       // 8023 LD (9000),A
        0x18, 0xD8};            // 8026 JR 8000
    List<KeyWrite> writes = follow(program, atDF(0), atDF(1), atDF(1), atDF(0), atDF(2), atDF(2));
    assertEquals(List.of(1), stepsOf(writes, 0x9000, Keys.KEMPSTON));
    assertEquals(List.of(-1), stepsOf(writes, 0x9000, Keys.KEMPSTON + 1));
  }

  private static IntUnaryOperator atDF(int value) {
    return p -> (p & 0xff) == 0xdf ? value : 0xff;
  }

  @Test
  void aByteThePressedKeyWroteAndTheOtherFramesLeftAloneDoesNotLabelWhatReadsIt() {
    int[] program = {
        0xDB, 0x1F,             // 8000 IN A,(1F)
        0x21, 0x00, 0x90,       // 8002 LD HL,9000
        0xCB, 0x47,             // 8005 BIT 0,A
        0x28, 0x01,             // 8007 JR Z,800A
        0x34,                   // 8009 INC (HL)
        0x3A, 0x00, 0x90,       // 800A LD A,(9000)
        0x21, 0x01, 0x90,       // 800D LD HL,9001
        0x86,                   // 8010 ADD A,(HL)
        0x77,                   // 8011 LD (HL),A
        0x18, 0xEC};            // 8012 JR 8000
    List<KeyWrite> writes = follow(program, kempston(1), kempston(0), kempston(0));
    assertEquals(List.of(), writes.stream().filter(w -> w.address() == 0x9001 && w.pressed() == 0).toList());
  }

  static KeyWrite step(int cell, int key, int before, int after) {
    return new KeyWrite(0, 0x8000, cell, 1, before, after, true, 1L << key, 1L << key, 0, List.of());
  }

  static ScreenReach reach(int pc, List<Integer> horizontal, List<Integer> vertical) {
    return new ScreenReach(pc, false, horizontal, vertical, List.of(), 1);
  }

  static List<Fact> positions(List<KeyWrite> writes, ScreenReach... reaches) {
    Technique.Result result = new MovedByKeys().run(Capture.onlyTrace(new KeyedTrace(new AnalysisDB(), writes, List.of(reaches))), Blackboard.EMPTY);
    return result.facts().stream().filter(f -> f.type().startsWith("position_")).sorted(java.util.Comparator.comparingInt(Fact::lo)).toList();
  }

  static List<String> where(List<KeyWrite> writes, ScreenReach... reaches) {
    return positions(writes, reaches).stream().map(f -> f.type() + "@" + f.lo()).toList();
  }

  @Test
  void aFewStepsTheOtherWayLeftByTheSpeedOfBeforeDoNotTakeTheWayFromTheKey() {
    List<KeyWrite> writes = new java.util.ArrayList<>();
    for (int i = 0; i < 8; i++)
      writes.add(step(0x9000, 10, 50 + 2 * i, 52 + 2 * i));
    writes.add(step(0x9000, 10, 66, 64));
    assertEquals(List.of("Q@36864 [2]"), moved(writes, "moved_by_key"));
  }

  @Test
  void aCellThatGoesBothWaysAsMuchIsOnlyAffected() {
    List<KeyWrite> writes = new java.util.ArrayList<>();
    for (int i = 0; i < 4; i++) {
      writes.add(step(0x9000, 10, 50 - i, 49 - i));
      writes.add(step(0x9000, 10, 40 + i, 41 + i));
    }
    assertEquals(List.of(), moved(writes, "moved_by_key"));
    assertEquals(List.of("Q@36864 [-1, 1]"), moved(writes, "affected_by_key"));
  }

  static final List<KeyWrite> WALKS = List.of(step(0x9000, 10, 5, 6), step(0x9000, 11, 6, 5));

  @Test
  void aCellMovedByAKeyAndReachingTheColumnIsTheX() {
    assertEquals(List.of("position_x@36864"), where(WALKS, reach(0x9100, List.of(0x9000), List.of())));
  }

  @Test
  void aCellMovedByAKeyAndReachingTheRowsIsTheY() {
    assertEquals(List.of("position_y@36864"), where(WALKS, reach(0x9100, List.of(), List.of(0x9000))));
  }

  @Test
  void aCellMovedByAKeyThatNeverReachesTheScreenIsNotAPosition() {
    assertEquals(List.of(), where(WALKS));
    assertEquals(List.of(), where(WALKS, new ScreenReach(0x9100, false, List.of(), List.of(), List.of(0x9000), 1)));
  }

  @Test
  void aCellThatReachesTheScreenAndNoKeyMovesIsNotAPosition() {
    assertEquals(List.of(), where(WALKS, reach(0x9100, List.of(0x9100), List.of(0x9101))));
  }

  @Test
  void aCellWithOneSingleStepOfOneSideStillIsTheYWhenItReachesTheRows() {
    assertEquals(List.of("position_y@36864"), where(List.of(step(0x9000, 9, 68, 30)), reach(0x9100, List.of(), List.of(0x9000))));
  }

  @Test
  void aCopyOfTheXIsNotTheRoot() {
    KeyWrite copy = new KeyWrite(0, 0x8000, 0x9200, 1, 5, 6, false, 1L << 10, 1L << 10, 0, List.of());
    assertEquals(List.of("position_x@36864"), where(List.of(WALKS.get(0), copy), reach(0x9100, List.of(0x9000, 0x9200), List.of())));
  }

  @Test
  void twoSelfCellsInAChainAreToldAmbiguous() {
    List<KeyWrite> chain = List.of(step(0x9000, 10, 5, 6), step(0x9002, 10, 70, 71));
    List<Fact> found = positions(chain, reach(0x9100, List.of(0x9000, 0x9002), List.of()));
    assertEquals(List.of("position_x@36864", "position_x@36866"), found.stream().map(f -> f.type() + "@" + f.lo()).toList());
    assertTrue(found.stream().noneMatch(f -> f.proof().holds()), found.toString());
  }

  @Test
  void anXAndAnYMovedByDifferentKeysAreEachTheRootOfItsAxis() {
    List<KeyWrite> both = List.of(step(0x9000, 10, 5, 6), step(0x9001, 12, 70, 71));
    List<Fact> found = positions(both, reach(0x9100, List.of(0x9000), List.of(0x9001)));
    assertEquals(List.of("position_x@36864", "position_y@36865"), found.stream().map(f -> f.type() + "@" + f.lo()).toList());
    assertTrue(found.stream().allMatch(f -> f.proof().holds()), found.toString());
  }

  @Test
  void aCellReachingBothTheColumnAndTheRowsWhileAnotherOneReachesTheRowsAloneIsTheX() {
    List<KeyWrite> both = List.of(step(0x9000, 10, 5, 6), step(0x9001, 12, 70, 71));
    assertEquals(List.of("position_x@36864", "position_y@36865"),
        where(both, reach(0x9100, List.of(0x9000), List.of(0x9000, 0x9001))));
  }

  @Test
  void aKeyKeptBehindAnIntermediateByteOfTheKeyIsStillReported() {
    KeyWrite far = new KeyWrite(0, 0x8000, 0x9000, 1, 5, 6, true, 1L << 10, 1L << 10, 3, List.of());
    KeyWrite near = new KeyWrite(0, 0x8000, 0x9001, 1, 5, 6, true, 1L << 10, 1L << 10, 0, List.of());
    Technique.Result result = new MovedByKeys().run(Capture.onlyTrace(new KeyedTrace(new AnalysisDB(), List.of(far, near), List.of())), Blackboard.EMPTY);
    assertEquals(List.of(0x9000, 0x9001), result.facts().stream().filter(f -> f.type().equals("moved_by_key")).map(Fact::lo).sorted().toList());
  }

  @Test
  void aCellReachingTheColumnAndTheRowsWithNoOtherOneOnTheRowsAloneGivesBothAxes() {
    assertEquals(List.of("position_xy@36864"), where(WALKS, reach(0x9100, List.of(0x9000), List.of(0x9000))));
  }

  @Test
  void twoCellsReachingBothTheColumnAndTheRowsAtEveryDrawingAreEachBothAxes() {
    List<KeyWrite> both = List.of(step(0x9000, 10, 5, 6), step(0x9001, 12, 70, 71));
    List<Fact> found = positions(both, reach(0x9100, List.of(0x9000, 0x9001), List.of(0x9000, 0x9001)));
    assertEquals(List.of("position_xy@36864", "position_xy@36865"), found.stream().map(f -> f.type() + "@" + f.lo()).toList());
  }

  @Test
  void aCellWritingMostlyTheColumnIsTheXEvenIfItReachesTheRowsSometimes() {
    assertEquals(List.of("position_x@36864"), where(WALKS,
        new ScreenReach(0x9100, false, List.of(0x9000), List.of(), List.of(), 400),
        new ScreenReach(0x9200, false, List.of(0x9000), List.of(0x9000), List.of(), 100)));
  }

  @Test
  void aCellWritingMostlyTheRowsIsTheYEvenIfItReachesTheColumnSometimes() {
    assertEquals(List.of("position_y@36864"), where(WALKS,
        new ScreenReach(0x9100, false, List.of(), List.of(0x9000), List.of(), 500),
        new ScreenReach(0x9200, false, List.of(0x9000), List.of(), List.of(), 100)));
  }

  @Test
  void aCellWritingBothAxesAlikeStaysBoth() {
    assertEquals(List.of("position_xy@36864"), where(WALKS,
        new ScreenReach(0x9100, false, List.of(0x9000), List.of(), List.of(), 300),
        new ScreenReach(0x9200, false, List.of(), List.of(0x9000), List.of(), 100)));
  }

  @Test
  void aCellThatReachesOnlyTheAttributesIsNotAPosition() {
    assertEquals(List.of(), where(WALKS, new ScreenReach(0x9100, true, List.of(0x9000), List.of(), List.of(), 1)));
  }

  @Test
  void theCellOnTheRowsAloneCountsEvenWhenItWasFollowedInAnotherReplayOfTheSameDrawing() {
    List<KeyWrite> both = List.of(step(0x9000, 10, 5, 6), step(0x9001, 12, 70, 71));
    assertEquals(List.of("position_x@36864", "position_y@36865"),
        where(both, reach(0x9100, List.of(0x9000), List.of(0x9000)), reach(0x9100, List.of(), List.of(0x9001))));
  }

  @Test
  void aCellOnTheRowsAloneMovedByTheSameKeysIsNoPartner() {
    List<KeyWrite> same = List.of(step(0x9000, 10, 5, 6), step(0x9001, 10, 70, 71));
    assertEquals(List.of("position_xy@36864", "position_y@36865"),
        where(same, reach(0x9100, List.of(0x9000), List.of(0x9000, 0x9001))));
  }

  @Test
  void aCellOnTheRowsAloneThatNoKeyAloneMovesIsNoPartner() {
    KeyWrite weak = new KeyWrite(0, 0x8000, 0x9001, 1, 70, 71, true, 1L << 12, 0, 0, List.of());
    assertEquals(List.of("position_xy@36864", "position_y@36865"),
        where(List.of(WALKS.get(0), weak), reach(0x9100, List.of(0x9000), List.of(0x9000, 0x9001))));
  }

  @Test
  void aPackedCellAndAnXInAChainMovedByOneKeyShareTheirXAndAreToldAmbiguous() {
    List<KeyWrite> chain = List.of(step(0x9000, 10, 5, 6), step(0x9002, 10, 70, 71));
    List<Fact> found = positions(chain, reach(0x9100, List.of(0x9000, 0x9002), List.of(0x9000)));
    assertEquals(List.of("position_xy@36864", "position_x@36866"), found.stream().map(f -> f.type() + "@" + f.lo()).toList());
    assertTrue(found.stream().noneMatch(f -> f.proof().holds()), found.toString());
  }

  @Test
  void twoXsOfOneKeyDrawnAtDifferentSitesAreEachTheRootOfItsOwn() {
    List<KeyWrite> apart = List.of(step(0x9000, 10, 5, 6), step(0x9002, 10, 70, 71));
    List<Fact> found = positions(apart, reach(0x9100, List.of(0x9000), List.of()), reach(0x9200, List.of(0x9002), List.of()));
    assertTrue(found.stream().allMatch(f -> f.proof().holds()), found.toString());
  }

  @Test
  void aPointerOfTwoBytesWithTheColumnInTheLowAndTheRowsInTheHighIsBothAxes() {
    KeyWrite pointer = new KeyWrite(0, 0x8000, 0x9000, 2, 0x6005, 0x6006, true, 1L << 10, 1L << 10, 0, List.of());
    assertEquals(List.of("position_xy@36864"), where(List.of(pointer), reach(0x9100, List.of(0x9000), List.of(0x9001))));
  }

  /** a player kept twice, as in Saboteur: 9000 = 30*Y + X + 1 is what draws, 9010 the Y and 9011 the X; the keys were seen moving each once. */
  static final List<KeyWrite> KEPT_TWICE = List.of(wide(0x9000, 10, 152, 153), step(0x9010, 12, 5, 6), step(0x9011, 10, 1, 2));
  static final int[][] WALK = {{0, 1, 5}, {10, 2, 5}, {20, 2, 6}, {30, 3, 6}, {40, 3, 7}, {50, 4, 7}, {60, 4, 9}, {70, 5, 9}};

  static KeyWrite wide(int cell, int key, int before, int after) {
    return new KeyWrite(0, 0x8000, cell, 2, before, after, true, 1L << key, 1L << key, 0, List.of());
  }

  /** the positions, when each {frame, x, y} was what the cells held, the drawn one adding up. */
  static List<Fact> keptTwice(List<KeyWrite> writes, int[][] places) {
    return heldAs(writes, Arrays.stream(places).map(p -> new int[]{p[0], 30 * p[2] + p[1] + 1, p[2], p[1]}).toArray(int[][]::new));
  }

  /** each {frame, drawn, y, x}; 9012 is always what 9011 is. */
  static List<Fact> heldAs(List<KeyWrite> writes, int[][] held) {
    return heldAs(reach(0x9100, List.of(0x9000), List.of(0x9000)), writes, held);
  }

  static List<Fact> heldAs(ScreenReach packed, List<KeyWrite> writes, int[][] held) {
    KeyedTrace trace = new KeyedTrace(new AnalysisDB(), writes, List.of(packed), cells -> Arrays.stream(held).map(h -> IntStream.concat(IntStream.of(h[0]),
        Arrays.stream(cells).map(c -> c == 0x9000 ? h[1] & 0xff : c == 0x9001 ? h[1] >> 8 : c == 0x9010 ? h[2] : h[3])).toArray()).toList());
    return new MovedByKeys().run(Capture.onlyTrace(trace), Blackboard.EMPTY).facts().stream().filter(f -> f.type().startsWith("position_"))
        .sorted(java.util.Comparator.comparingInt(Fact::lo)).toList();
  }

  static List<String> named(List<Fact> facts) {
    return facts.stream().map(f -> f.type() + "@" + f.lo()).toList();
  }

  static final List<String> ALL_THREE = List.of("position_xy@36864", "position_y@36880", "position_x@36881"), ONLY_THE_DRAWN = List.of("position_xy@36864");

  @Test
  void theXAndTheYOfAPositionKeptTwiceAreToldFromTheOneThatDraws() {
    List<Fact> found = keptTwice(KEPT_TWICE, WALK);
    assertEquals(ALL_THREE, named(found));
    assertTrue(found.stream().allMatch(f -> f.proof().holds()), found.toString());
  }

  @Test
  void aCellThatChoosesASquareOfAnotherLayoutIsThePositionOnlyWhenItAddsUp() {
    ScreenReach square = new ScreenReach(0x9100, false, List.of(), List.of(), List.of(), List.of(0x9000), 1);
    int[][] adding = {{0, 152, 5, 1}, {10, 153, 5, 2}, {20, 183, 6, 2}, {30, 184, 6, 3}, {40, 214, 7, 3}, {50, 215, 7, 4}};
    assertEquals(ALL_THREE, named(heldAs(square, KEPT_TWICE, adding)));
    int[][] failing = {{0, 152, 5, 1}, {10, 153, 5, 2}, {20, 183, 6, 2}, {30, 184, 6, 3}, {40, 214, 7, 3}, {50, 214, 7, 4}};
    assertEquals(List.of(), named(heldAs(square, KEPT_TWICE, failing)));
  }

  @Test
  void aSumThatFailsOnceIsNotThePosition() {
    int[][] held = {{0, 152, 5, 1}, {10, 153, 5, 2}, {20, 183, 6, 2}, {30, 184, 6, 3}, {40, 214, 7, 3}, {50, 214, 7, 4}};
    assertEquals(ONLY_THE_DRAWN, named(heldAs(KEPT_TWICE, held)));
  }

  @Test
  void aYOfTwoValuesOnlySolvesTheWidthAndProvesNothing() {
    assertEquals(ONLY_THE_DRAWN, named(keptTwice(KEPT_TWICE, new int[][]{{0, 1, 5}, {10, 2, 5}, {20, 3, 5}, {30, 3, 6}, {40, 4, 6}})));
  }

  /** as Saboteur 2: X and Y are bytes that go below zero (255 is -1), the word 32*Y + X going below zero with them. */
  @Test
  void aPositionWhosePartsGoBelowZeroAsBytesStillAddsUp() {
    int[][] places = {{0, 254, 250}, {10, 255, 250}, {20, 255, 251}, {30, 0, 252}, {40, 1, 255}, {50, 2, 0}, {60, 29, 3}, {70, 28, 11}};
    int[][] held = Arrays.stream(places).map(p -> new int[]{p[0], 32 * (byte) p[2] + (byte) p[1] & 0xffff, p[2], p[1]}).toArray(int[][]::new);
    List<Fact> found = heldAs(KEPT_TWICE, held);
    assertEquals(ALL_THREE, named(found));
    assertTrue(found.get(1).proof().toString().contains("9000 = 32*9010 + 9011"), found.toString());
  }

  /**
   * as Saboteur 2 seen whole: the X goes -3..38, wider than the row of 32, stepping one at a time, and leaving the screen at
   * 29 it comes back at -3 on the same row, a whole row over that the word shows. No step goes more than a row with the Y still.
   */
  @Test
  void anXWiderThanTheRowThatNeverCrossesARowAloneIsStillTheColumn() {
    int[][] places = {{0, 36, 7}, {10, 37, 7}, {20, 38, 7}, {30, 37, 8}, {40, 36, 9}, {50, 35, 11}, {60, 34, 250}, {70, 33, 0},
        {80, 29, 8}, {90, 253, 8}, {100, 254, 8}, {110, 255, 9}, {120, 0, 10}, {130, 1, 255}};
    int[][] held = Arrays.stream(places).map(p -> new int[]{p[0], 32 * (byte) p[2] + (byte) p[1] & 0xffff, p[2], p[1]}).toArray(int[][]::new);
    List<Fact> found = heldAs(KEPT_TWICE, held);
    assertEquals(ALL_THREE, named(found));
    assertTrue(found.get(1).proof().toString().contains("9000 = 32*9010 + 9011"), found.toString());
  }

  /**
   * Saboteur 2 whole: X wider than the row, so one word is two places (0106 is 38,7 and 6,8) and the word does not tell the X
   * alone. The sum, read going round, holds every time and no step crosses a row alone: they are still the X and the Y.
   */
  @Test
  void anXWiderThanTheRowIsTheColumnEvenWhereOneWordIsTwoPlaces() {
    int[][] places = {{0, 38, 7}, {10, 37, 7}, {20, 36, 7}, {30, 6, 8}, {40, 7, 8}, {50, 6, 9}, {60, 5, 250}, {70, 29, 8},
        {80, 253, 8}, {90, 254, 255}, {100, 255, 0}, {110, 1, 11}};
    int[][] held = Arrays.stream(places).map(p -> new int[]{p[0], 32 * (byte) p[2] + (byte) p[1] & 0xffff, p[2], p[1]}).toArray(int[][]::new);
    List<Fact> found = heldAs(KEPT_TWICE, held);
    assertEquals(ALL_THREE, named(found));
    assertTrue(found.get(1).proof().toString().contains("9000 = 32*9010 + 9011"), found.toString());
  }

  /** the same words, two places each, but the X once crosses more than a row with the Y still: the sum is a coincidence. */
  @Test
  void anXWhereOneWordIsTwoPlacesThatCrossesARowAloneIsNoColumn() {
    int[][] places = {{0, 38, 7}, {10, 37, 7}, {20, 36, 7}, {30, 6, 8}, {40, 7, 8}, {50, 6, 9}, {60, 5, 250}, {70, 29, 8},
        {80, 252, 8}, {90, 254, 255}, {100, 255, 0}, {110, 1, 11}};
    int[][] held = Arrays.stream(places).map(p -> new int[]{p[0], 32 * (byte) p[2] + (byte) p[1] & 0xffff, p[2], p[1]}).toArray(int[][]::new);
    assertEquals(ONLY_THE_DRAWN, named(heldAs(KEPT_TWICE, held)));
  }

  /**
   * as Saboteur 2 among all it keeps: another cell the keys move changes every frame, so the cells all together are never
   * still; the position is still whenever its own cells are.
   */
  @Test
  void aPositionIsStillWhenItsOwnCellsAreThoughAnotherChangesEveryFrame() {
    List<KeyWrite> writes = new ArrayList<>(KEPT_TWICE);
    writes.add(step(0x9020, 11, 70, 71));
    int[][] walk = {{1, 5}, {2, 5}, {2, 6}, {3, 6}, {3, 7}, {4, 7}, {4, 9}, {5, 9}};
    int[][] held = IntStream.range(0, 10 * walk.length).mapToObj(f -> {
      int[] p = walk[f / 10];
      return new int[]{f, 30 * p[1] + p[0] + 1, p[1], p[0], f & 0xff};
    }).toArray(int[][]::new);
    KeyedTrace trace = new KeyedTrace(new AnalysisDB(), writes, List.of(reach(0x9100, List.of(0x9000), List.of(0x9000))), cells -> Arrays.stream(held)
        .map(h -> IntStream.concat(IntStream.of(h[0]), Arrays.stream(cells).map(c -> c == 0x9000 ? h[1] & 0xff : c == 0x9001 ? h[1] >> 8 : c == 0x9010 ? h[2] : c == 0x9011 ? h[3] : h[4])).toArray()).toList());
    List<Fact> found = new MovedByKeys().run(Capture.onlyTrace(trace), Blackboard.EMPTY).facts().stream().filter(f -> f.type().startsWith("position_"))
        .sorted(java.util.Comparator.comparingInt(Fact::lo)).toList();
    assertTrue(named(found).containsAll(ALL_THREE), found.toString());
  }

  @Test
  void anXAsWideAsTheRowIsNoColumnOfIt() {
    assertEquals(ONLY_THE_DRAWN, named(keptTwice(KEPT_TWICE, new int[][]{{0, 1, 5}, {10, 40, 5}, {20, 40, 6}, {30, 3, 7}})));
  }

  @Test
  void aPositionBeingWrittenIsNotLookedAtUntilItSettles() {
    // the drawn one had moved by the start of frame 80, the X only by that of frame 81
    int[][] held = {{0, 152, 5, 1}, {10, 153, 5, 2}, {20, 183, 6, 2}, {40, 214, 7, 3}, {80, 215, 7, 3}, {81, 215, 7, 4}};
    assertEquals(ALL_THREE, named(heldAs(KEPT_TWICE, held)));
  }

  static final int[][] ADDING = {{0, 152, 5, 1}, {10, 153, 5, 2}, {20, 183, 6, 2}, {30, 184, 6, 3}, {40, 214, 7, 3}, {50, 215, 7, 4}};
  static final int[][] NOT_ADDING = {{0, 152, 5, 1}, {10, 153, 5, 2}, {20, 183, 6, 2}, {30, 184, 6, 3}, {40, 214, 7, 3}, {50, 214, 7, 4}};

  /** as Saboteur once its game is played whole: the X and the Y draw too, where others the same keys move draw. */
  static List<Fact> drawnWithOthers(int[][] held) {
    List<KeyWrite> writes = new ArrayList<>(KEPT_TWICE);
    writes.add(step(0x9020, 10, 70, 73));
    writes.add(step(0x9021, 12, 70, 73));
    List<ScreenReach> all = List.of(reach(0x9100, List.of(0x9000), List.of(0x9000)), reach(0x9200, List.of(0x9011, 0x9020), List.of(0x9010, 0x9021)));
    KeyedTrace trace = new KeyedTrace(new AnalysisDB(), writes, all, cells -> Arrays.stream(held).map(h -> IntStream.concat(IntStream.of(h[0]),
        Arrays.stream(cells).map(c -> c == 0x9000 ? h[1] & 0xff : c == 0x9001 ? h[1] >> 8 : c == 0x9010 ? h[2] : c == 0x9011 ? h[3] : h[0] & 0x10)).toArray()).toList());
    return new MovedByKeys().run(Capture.onlyTrace(trace), Blackboard.EMPTY).facts().stream().filter(f -> f.type().startsWith("position_")).toList();
  }

  static List<Integer> proven(List<Fact> facts) {
    return facts.stream().filter(f -> f.proof().holds()).map(Fact::lo).sorted().toList();
  }

  @Test
  void anXAndAYNotToldFromOthersAreProvenWhenTheyAddUpToTheOneKeptTwice() {
    List<Fact> before = drawnWithOthers(NOT_ADDING), found = drawnWithOthers(ADDING);
    assertEquals(List.of(0x9000), proven(before), before.toString());
    assertEquals(List.of(0x9000, 0x9010, 0x9011), proven(found), found.toString());
    assertEquals(named(before).stream().sorted().toList(), named(found).stream().sorted().toList());
  }

  /** as Saboteur: 9100 = 30*(9110) + (9111) is another that walks on its own, with the other steps of the same keys. */
  @Test
  void twoCharactersKeptTwiceHaveEachItsOwnXAndY() {
    int[][] held = {{0, 5, 1, 7, 3}, {10, 5, 2, 7, 4}, {20, 6, 2, 8, 4}, {30, 6, 3, 8, 6}, {40, 7, 3, 9, 6}, {50, 7, 4, 10, 3}};
    List<KeyWrite> writes = new ArrayList<>(KEPT_TWICE);
    writes.addAll(List.of(wide(0x9100, 10, 213, 214), step(0x9110, 12, 7, 8), step(0x9111, 10, 3, 4)));
    List<ScreenReach> all = List.of(reach(0x9200, List.of(0x9000), List.of(0x9000)), reach(0x9300, List.of(0x9100), List.of(0x9100)));
    KeyedTrace trace = new KeyedTrace(new AnalysisDB(), writes, all, cells -> Arrays.stream(held).map(h -> IntStream.concat(IntStream.of(h[0]), Arrays.stream(cells).map(c -> {
      int who = c >= 0x9100 ? 3 : 1, sum = 30 * h[who] + h[who + 1];
      return switch (c & 0xff) {
        case 0 -> sum & 0xff;
        case 1 -> sum >> 8;
        case 0x10 -> h[who];
        default -> h[who + 1];
      };
    })).toArray()).toList());
    List<Fact> found = new MovedByKeys().run(Capture.onlyTrace(trace), Blackboard.EMPTY).facts().stream().filter(f -> f.type().startsWith("position_")).toList();
    assertEquals(List.of(0x9000, 0x9010, 0x9011, 0x9100, 0x9110, 0x9111), proven(found), found.toString());
  }

  @Test
  void twoCellsThatAreTheSameXAreToldAmbiguous() {
    List<KeyWrite> writes = new ArrayList<>(KEPT_TWICE);
    writes.add(step(0x9012, 10, 1, 2));
    List<Fact> xs = keptTwice(writes, WALK).stream().filter(f -> f.type().equals("position_x")).toList();
    assertEquals(List.of(0x9011, 0x9012), xs.stream().map(Fact::lo).toList());
    assertTrue(xs.stream().noneMatch(f -> f.proof().holds()), xs.toString());
  }
}
