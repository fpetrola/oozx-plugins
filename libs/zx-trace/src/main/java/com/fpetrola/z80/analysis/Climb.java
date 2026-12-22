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

/** Where the climb from the call that drew the player stopped, and why. */
public record Climb(Invocation object, Stop stop) {
  public enum Stop {
    /** its caller called the same routine more than once: each of those calls is one object (player apart from enemies). */
    SAME_ROUTINE_TWICE,
    /** its caller's drawing no longer looks like one thing (too big or too sparse): the caller paints more than the object. */
    TOO_BIG_OR_SPARSE,
    /** it reached the root of the frame still looking like one thing. */
    ROOT,
    /** the call that drew the player already draws more than one thing: no call per object here (known limit, colour zone only). */
    NO_CUT
  }
}
