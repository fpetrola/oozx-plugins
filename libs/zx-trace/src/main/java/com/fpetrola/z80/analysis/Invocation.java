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
import java.util.Collections;
import java.util.List;

/**
 * One call of a routine inside one frame: where it started, who called it and from which
 * instruction, and the calls it made in order. The root of a frame has no parent.
 */
public final class Invocation {
  private final int routine;
  private final Invocation parent;
  private final int callSite;
  private final int entrySp;
  private final int ordinal;
  private final boolean interrupt;
  private List<Invocation> children;

  Invocation(int routine, Invocation parent, int callSite, int entrySp, int ordinal) {
    this(routine, parent, callSite, entrySp, ordinal, false);
  }

  Invocation(int routine, Invocation parent, int callSite, int entrySp, int ordinal, boolean interrupt) {
    this.interrupt = interrupt;
    this.routine = routine;
    this.parent = parent;
    this.callSite = callSite;
    this.entrySp = entrySp;
    this.ordinal = ordinal;
    if (parent != null)
      parent.adopt(this);
  }

  private void adopt(Invocation child) {
    if (children == null)
      children = new ArrayList<>(2);
    children.add(child);
  }

  /** the pc this invocation started at: the routine's entry. */
  public int routine() {
    return routine;
  }

  /** who called it; null for the root of the frame. */
  public Invocation parent() {
    return parent;
  }

  /** the pc of the instruction that made the call (CALL, RST, the interrupted one); -1 for the root. */
  public int callSite() {
    return callSite;
  }

  /** its order of creation within the frame: the root is 0. */
  public int ordinal() {
    return ordinal;
  }

  /** the calls it made, in order. */
  public List<Invocation> children() {
    return children == null ? List.of() : Collections.unmodifiableList(children);
  }

  /** whether an interrupt, not an instruction, made this call. */
  public boolean interrupt() {
    return interrupt;
  }

  int entrySp() {
    return entrySp;
  }

  /** the next invocation this one called with the given routine and site. */
  Invocation call(int routine, int callSite, int sp, int ordinal) {
    return new Invocation(routine, this, callSite, sp, ordinal, false);
  }

  /** the next invocation this one called, made by the given kind of call. */
  Invocation call(int routine, int callSite, int sp, int ordinal, boolean interrupt) {
    return new Invocation(routine, this, callSite, sp, ordinal, interrupt);
  }

  @Override
  public String toString() {
    return String.format("#%d $%04X", ordinal, routine);
  }
}
