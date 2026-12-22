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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The calls of a frame, followed by the SP: each pc named by the routine it really runs in. */
class TheCallsFollowTheStackTest {
  private TraceListener listener;

  @BeforeEach
  void fresh() {
    Tracer.reset();
    Tracer.initDone();
  }

  private TinyZ80 machine(int... program) {
    TinyZ80 z = new TinyZ80(program);
    listener = new TraceListener(z.state, null, false);
    z.listen(listener);
    return z;
  }

  private String in(int pc) {
    return listener.methodOf.get(pc);
  }

  private static String r(int entry) {
    return "$" + entry;
  }

  @Test
  void aCallAndItsReturnNestAndNameTheRoutine() {
    TinyZ80 z = machine(0xCD, 0x00, 0x90, 0x00, 0x76);
    z.load(0x9000, 0xCD, 0x00, 0x91, 0xC9).load(0x9100, 0xC9).run();
    assertEquals(r(0x9000), in(0x9003));
    assertEquals(r(0x9000), in(0x9000)); // its own entry
    assertEquals(r(0x9100), in(0x9100));
    assertEquals(r(0x8000), in(0x8003));
    CallTree calls = listener.calls();
    assertSame(calls.root(), calls.current());
    Invocation outer = calls.root().children().get(0);
    assertEquals(0x9000, outer.routine());
    assertEquals(0x8000, outer.callSite());
    assertEquals(1, outer.ordinal());
    Invocation inner = outer.children().get(0);
    assertEquals(0x9100, inner.routine());
    assertSame(outer, inner.parent());
    assertEquals(0x9000, inner.callSite());
    assertEquals(2, inner.ordinal());
    assertNull(calls.root().parent());
  }

  @Test
  void aPushAndRetIsAJumpInsideTheSameRoutine() {
    TinyZ80 z = machine(0xCD, 0x00, 0x90, 0x00, 0x76);
    z.load(0x9000, 0x21, 0x00, 0x92, 0xE5, 0xC9).load(0x9200, 0xC9).run();
    assertEquals(r(0x9000), in(0x9200));
    assertEquals(r(0x8000), in(0x8003));
    assertEquals(1, listener.calls().root().children().size());
    assertEquals(2, listener.calls().size());
  }

  @Test
  void aRoutineThatPopsItsReturnAndJumpsOutIsLeft() {
    TinyZ80 z = machine(0xCD, 0x00, 0x90, 0xCD, 0x00, 0x91, 0x76);
    z.load(0x9000, 0xE1, 0xC3, 0x03, 0x80).load(0x9100, 0xC9).run();
    assertEquals(r(0x8000), in(0x8003));
    assertEquals(r(0x9100), in(0x9100));
    List<Invocation> calls = listener.calls().root().children();
    assertEquals(List.of(0x9000, 0x9100), calls.stream().map(Invocation::routine).toList());
    assertEquals(0x8003, calls.get(1).callSite());
  }

  @Test
  void anInterruptIsACallAndItsRetiLeavesIt() {
    TinyZ80 z = machine(0xED, 0x56, 0xFB, 0x00, 0xCD, 0x00, 0x90, 0x00, 0x76);
    z.load(0x0038, 0xED, 0x4D).load(0x9000, 0x00, 0xC9).interruptsAt(0x9001).run();
    assertEquals(r(0x38), in(0x38));
    assertEquals(r(0x9000), in(0x9001));
    assertEquals(r(0x8000), in(0x8007));
    Invocation routine = listener.calls().root().children().get(0);
    Invocation isr = routine.children().get(0);
    assertEquals(0x38, isr.routine());
    assertEquals(0x9000, isr.callSite());
  }

  @Test
  void theCallerOfC1IsTheSiteOfTheLiveCall() {
    TinyZ80 z = machine(0xCD, 0x00, 0x90, 0x00, 0x76);
    z.load(0x9000, 0x00, 0xC9);
    z.cpu.execute(); // CALL
    z.cpu.execute(); // NOP inside
    assertEquals(0x8000, Tracer.currentCaller);
    z.cpu.execute(); // RET
    z.cpu.execute(); // NOP back
    assertEquals(-1, Tracer.currentCaller);
  }

  @Test
  void aNewFrameKeepsOnlyTheLivePath() {
    CallTree t = new CallTree();
    t.step(0x8000, 0xFF00, 3);
    t.step(0x9000, 0xFEFE, 3);
    t.step(0x9003, 0xFEFE, 3);
    t.step(0x9100, 0xFEFC, 1);
    t.step(0x9006, 0xFEFE, 3); // returned
    t.newFrame();
    assertEquals(2, t.size());
    assertEquals(0x8000, t.root().routine());
    assertEquals(1, t.root().children().size());
    assertEquals(0x9000, t.current().routine());
    assertEquals(0x8000, t.current().callSite());
    assertTrue(t.current().children().isEmpty());
    t.step(0x9009, 0xFEFE, 1);
    t.step(0x8003, 0xFF00, 1); // RET in the new frame
    assertSame(t.root(), t.current());
  }

  @Test
  void aStackRePointedAboveToReadWithPopIsNoReturn() {
    CallTree t = new CallTree();
    t.step(0x8000, 0x6000, 3); // CALL
    t.step(0x9000, 0x5FFE, 3); // LD SP,A000
    t.step(0x9003, 0xA000, 1); // POP
    t.step(0x9004, 0xA002, 2); // DJNZ back
    t.step(0x9003, 0xA002, 1);
    assertEquals(0x9000, t.current().routine());
    t.step(0x9004, 0xA004, 2);
    t.step(0x9006, 0xA004, 3); // LD SP,5FFE
    t.step(0x9009, 0x5FFE, 1); // RET
    t.step(0x8003, 0x6000, 1);
    assertSame(t.root(), t.current());
    assertEquals(2, t.size());
  }

  @Test
  void anInterruptRightAfterAPopIsACall() {
    // IM 1; EI; LD BC,1234; PUSH BC; POP BC; NOP; HALT
    TinyZ80 z = machine(0xED, 0x56, 0xFB, 0x01, 0x34, 0x12, 0xC5, 0xC1, 0x00, 0x76);
    z.load(0x0038, 0xED, 0x4D).interruptsAt(0x8008).run();
    assertEquals(r(0x38), in(0x38));
    assertEquals(r(0x8000), in(0x8008));
    Invocation isr = listener.calls().root().children().get(0);
    assertEquals(0x38, isr.routine());
    assertEquals(0x8007, isr.callSite());
    assertTrue(isr.interrupt());
    assertSame(listener.calls().root(), listener.calls().current());
  }

  @Test
  void anInterruptRightAfterARetLeavesTheRoutineAndIsACall() {
    // IM 1; EI; CALL 9000; NOP; HALT   9000: RET
    TinyZ80 z = machine(0xED, 0x56, 0xFB, 0xCD, 0x00, 0x90, 0x00, 0x76);
    z.load(0x0038, 0xED, 0x4D).load(0x9000, 0xC9).interruptsAt(0x8006).run();
    List<Invocation> calls = listener.calls().root().children();
    assertEquals(List.of(0x9000, 0x38), calls.stream().map(Invocation::routine).toList());
    assertTrue(calls.get(0).children().isEmpty());
    assertEquals(0x9000, calls.get(1).callSite());
    assertEquals(r(0x8000), in(0x8006));
    assertSame(listener.calls().root(), listener.calls().current());
  }

  @Test
  void anInterruptKeepsTheCallerOfTheCodeItInterrupted() {
    // IM 1; EI; CALL 9000; HALT   9000: NOP; RET   0038: NOP; RETI
    TinyZ80 z = machine(0xED, 0x56, 0xFB, 0xCD, 0x00, 0x90, 0x76);
    z.load(0x0038, 0x00, 0xED, 0x4D).load(0x9000, 0x00, 0xC9);
    for (int i = 0; i < 4; i++)
      z.cpu.execute(); // IM, EI, CALL, NOP
    assertEquals(0x8003, Tracer.currentCaller);
    z.cpu.interruption();
    z.cpu.execute(); // NOP in the ISR
    assertEquals(0x38, listener.calls().current().routine());
    assertEquals(0x8003, Tracer.currentCaller);
  }

  @Test
  void aStackStartingAtZeroWrapsIntoACall() {
    CallTree t = new CallTree();
    t.step(0x8000, 0x0000, 3); // CALL
    t.step(0x9000, 0xFFFE, 1); // RET
    assertEquals(0x9000, t.current().routine());
    t.step(0x8003, 0x0000, 1);
    assertSame(t.root(), t.current());
    assertEquals(2, t.size());
  }

  @Test
  void aStackRePointedHigherThenAJumpAtTheRootIsNothing() {
    CallTree t = new CallTree();
    t.step(0x8000, 0x6000, 3); // LD SP,A000
    t.step(0x8003, 0xA000, 3); // JP 8100
    t.step(0x8100, 0xA000, 1);
    assertSame(t.root(), t.current());
    assertEquals(1, t.size());
  }

  @Test
  void finishDeliversTheLastFrameOnce() {
    TinyZ80 z = machine(0xCD, 0x00, 0x90, 0x76);
    z.load(0x9000, 0xC9);
    List<Integer> ended = new java.util.ArrayList<>();
    listener.onFrameEnd((frame, calls, accesses) -> ended.add(calls.size()));
    z.run();
    assertTrue(ended.isEmpty());
    listener.finish();
    listener.finish();
    assertEquals(List.of(2), ended);
  }
}
