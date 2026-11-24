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

package com.fpetrola.z80.method;

import java.util.ArrayList;
import java.util.List;

/**
 * WHAT A TECHNIQUE DECLARES ABOUT ITSELF, before running. It is the paragraph of
 * {@code doc/arquitectura/cadena/TECNICAS-DETECCION.md} as data: what it claims, which game it was measured on,
 * with which thresholds, which test freezes it, and where it falls down.
 *
 * <p>This is not documentation on the side: it is what the engine uses. The report and the
 * JSON sheet come from here, the pre-flight checks read the thresholds from here, and whoever
 * adds a technique does not write a single header {@code println}.
 *
 * <p><b>{@code cautions} and {@code failureNote} are not ornament.</b> They are the two fields
 * where what was learnt by breaking things goes: "it also holds for LOAD-TIME because DD
 * decompresses itself entirely while loading" and "asking for consecutive bases was asking the
 * game to draw the whole font, in order". That kind of sentence lives today in javadocs nobody
 * re-reads when touching the code.
 *
 * <p>Note on language: identifiers and comments are English, but the declared strings -what a
 * technique <i>says</i>, its cautions, its reports- stay in Spanish, because they are the
 * product: they are printed to the console and end up in {@code analysis/<game>/deducido.json}
 * next to everything the rest of the pipeline writes.
 */
public record Decl(int phase, String name, String says, String witness, List<Knob> knobs,
                   String frozenIn, List<String> cautions, String failureNote) {
  public Decl {
    if (name == null || name.isBlank())
      throw new IllegalArgumentException("a technique with no name cannot be reported");
    if (says == null || says.isBlank())
      throw new IllegalArgumentException("technique with no claim: " + name);
    knobs = knobs == null ? List.of() : List.copyOf(knobs);
    cautions = cautions == null ? List.of() : List.copyOf(cautions);
  }

  public static Decl phase(int n) {
    return new Decl(n, "unnamed", "no claim", null, List.of(), null, List.of(), null);
  }

  public Decl name(String v) {
    return new Decl(phase, v, says, witness, knobs, frozenIn, cautions, failureNote);
  }

  /** the claim, in one line and in plain words: it is what can be refuted. */
  public Decl says(String v) {
    return new Decl(phase, name, v, witness, knobs, frozenIn, cautions, failureNote);
  }

  /** the game it was measured on, with the number. With no witness a technique is a hunch. */
  public Decl witness(String game, String measurement) {
    return new Decl(phase, name, says, game + ": " + measurement, knobs, frozenIn, cautions,
        failureNote);
  }

  public Decl knob(Knob k) {
    List<Knob> more = new ArrayList<>(knobs);
    more.add(k);
    return new Decl(phase, name, says, witness, more, frozenIn, cautions, failureNote);
  }

  public Decl frozenIn(String test) {
    return new Decl(phase, name, says, witness, knobs, test, cautions, failureNote);
  }

  /** a measured trap whoever touches this has to know before simplifying it. */
  public Decl caution(String v) {
    List<String> more = new ArrayList<>(cautions);
    more.add(v);
    return new Decl(phase, name, says, witness, knobs, frozenIn, more, failureNote);
  }

  /** how this technique once failed, so the next person recognises it. */
  public Decl failureNote(String v) {
    return new Decl(phase, name, says, witness, knobs, frozenIn, cautions, v);
  }

  public Knob knob(String id) {
    for (Knob k : knobs)
      if (k.id().equals(id))
        return k;
    throw new IllegalArgumentException(name + " did not declare the threshold " + id);
  }
}
