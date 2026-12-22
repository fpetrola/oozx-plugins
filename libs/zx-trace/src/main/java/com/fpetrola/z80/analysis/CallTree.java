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

import java.util.ArrayList;
import java.util.List;

/**
 * The calls of one frame as a tree, followed by the stack pointer itself rather than by counting
 * CALL and RET: Z80 code returns in ways a counter cannot survive (PUSH addr + RET, a routine that
 * pops its own return and jumps out, an interrupt in the middle of anything).
 * <p>
 * The rule, ported from lift's TaintReplay: only when the PC lands somewhere other than right
 * after the previous instruction does the stack count. Then every live invocation whose return
 * slot is below the SP has been left (as many levels as needed), and if the SP went down it is a
 * call (conditional ones, RSTs and interrupts included). PUSH and POP never move the PC, so they
 * never look like either. A SP above the highest stack seen is a stack re-pointed to read or
 * draw with it, not a return: it leaves nothing.
 * <p>
 * An interrupt is told apart by the SP after the previous instruction ({@link #after}): if the SP
 * moved between that instruction's end and the next one's start, nothing but an interrupt moved it.
 * Unwinding uses that SP too, so an interrupt right after a POP or a RET is still seen, and the RET
 * still leaves its routine. Without {@link #after} the SP before the next step stands for it.
 * A stack that starts at 0x0000 is taken as 0x10000, so its first push wraps downward.
 */
public final class CallTree {
  private Invocation root;
  private Invocation current;
  private int count;
  private int lastPc = -1, lastLen, lastSp = -1, lastAfter = -1;
  private int top = -1;
  private boolean wrap;

  /** the invocation running now. */
  public Invocation current() {
    return current;
  }

  /** the root of this frame (null before the first instruction). */
  public Invocation root() {
    return root;
  }

  /** how many invocations this frame has, the root included. */
  public int size() {
    return count;
  }

  /** one executed instruction: its pc, the SP before it runs and its length. */
  public void step(int pc, int sp, int len) {
    sp = sp & 0xffff;
    if (root == null && sp == 0)
      wrap = true;
    if (wrap && sp == 0)
      sp = 0x10000;
    int after = lastAfter < 0 ? sp : lastAfter;
    if (root == null) {
      root = new Invocation(pc, null, -1, sp, count++);
      current = root;
      top = sp;
    } else if (pc != ((lastPc + lastLen) & 0xffff) && pc != lastPc) {
      int left = Math.max(sp, after);
      if (left <= top)
        while (current != root && current.entrySp() < left)
          current = current.parent();
      boolean interrupt = sp < after;
      if (interrupt || sp < lastSp) {
        top = Math.max(top, Math.max(lastSp, after));
        current = current.call(pc, lastPc, sp, count++, interrupt);
      }
    }
    lastPc = pc;
    lastSp = sp;
    lastAfter = -1;
    lastLen = Math.max(1, len);
  }

  /** the SP right after the instruction last stepped ran: an interrupt is what moves it before the next. */
  public void after(int sp) {
    sp = sp & 0xffff;
    lastAfter = wrap && sp == 0 ? 0x10000 : sp;
  }

  /** the site that called the code running now, skipping interrupts: an ISR keeps the caller it interrupted. */
  public int caller() {
    Invocation i = current;
    while (i != null && i.interrupt())
      i = i.parent();
    return i == null ? -1 : i.callSite();
  }

  /**
   * A new frame: a fresh tree whose live path is the one running now (same routines, same sites),
   * so what is running keeps its name; the old frame's tree is dropped.
   */
  public void newFrame() {
    if (root == null)
      return;
    List<Invocation> path = new ArrayList<>();
    for (Invocation i = current; i != null; i = i.parent())
      path.add(0, i);
    count = 0;
    Invocation copy = null;
    for (Invocation i : path)
      copy = copy == null ? new Invocation(i.routine(), null, -1, i.entrySp(), count++)
          : copy.call(i.routine(), i.callSite(), i.entrySp(), count++, i.interrupt());
    root = path.isEmpty() ? null : rootOf(copy);
    current = copy;
  }

  private static Invocation rootOf(Invocation i) {
    while (i.parent() != null)
      i = i.parent();
    return i;
  }
}
