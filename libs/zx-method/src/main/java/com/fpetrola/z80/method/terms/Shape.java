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

package com.fpetrola.z80.method.terms;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * WHAT AN ADDRESS EQUATION ABSORBS TO, as data and not as a sentence.
 *
 * <p>The shape says which role each operation of the equation took and what the access IS; it
 * does <b>not</b> say what the target language calls it. That separation is the whole point:
 * a Java field name ({@code attrBuffer}, {@code defs}) is the port's contribution and cannot
 * travel in the sheet — the same shape has to render to a C struct member without re-deducing
 * anything. So the shape carries the ADDRESS and the consumer resolves address to name.
 *
 * <p>Measured: the sentences the laboratory produced named 8 Java identifiers, of which only 3
 * came from the contract — {@code attrBuffer}, {@code sprite}, {@code caminante}, {@code tabla}
 * and {@code spec} were invented in the consumer, and {@code attrBuffer} did not even agree
 * with the contract's own name for that zone ({@code buffer23552}).
 */
public record Shape(Kind kind, Verdict verdict, Map<String, Object> parts, String why) {

  /** the verdict about the absorption itself, independent of whether the port has the zone. */
  public enum Verdict {
    /** the arithmetic dissolves into a navigation over an instance. */
    ABSORBED,
    /** what is left is the game's own index arithmetic, and it stays. */
    GAME,
    /** the address travels through push/pop and the graph does not cross it. */
    STACK,
    /** operations with no rule yet: the honest hole. */
    UNSTUDIED,
    /** nothing to absorb: the equation carries no addressing arithmetic. */
    NONE
  }

  /**
   * The eighteen shapes, read off the laboratory's own returns. Each one names WHAT the access
   * is, and the parts carry the numbers the consumer needs to render it.
   */
  public enum Kind {
    /** {@code zone[index].fN()} over a table of words: the rotation was the stride 2. */
    TABLE_STRIDE2,
    /** {@code zone[index].f0()}: a table indexed by add16(base, index). */
    TABLE_INDEX,
    /** the +1 on a table of words is the HIGH byte of the same entry, not a neighbour. */
    WORD_HIGH_HALF,
    /** a walker over a graphics sheet: the next row, in steps of one. */
    WALKER_ROW,
    /** bit 7 of the index picks the band of a pair of parallel columns. */
    BAND_COLUMN,
    /** a row of a graphics sheet, reached by a recomposed pair. */
    GRAPHICS_ROW,
    /** a cell reached by a pair that was split into halves and glued back. */
    CELL_RECOMPOSED,
    /** the page constant lands in a zone: the zone is the identity, the inside is the index. */
    CELL_PAGE,
    /** a neighbour in the grid of 32: +-1 is left/right, +-32 is up/down. */
    GRID_NEIGHBOUR,
    /** the grid itself: {@code &31} is the column, {@code rl(&240)} the row, carry the half. */
    GRID_CELL,
    /** the position lives in the record: a reference that was stored, not computed. */
    STORED_CELL,
    /** a record reached by shifting: HL doubled n times is a stride of 2^n. */
    RECORD_BY_SHIFT,
    /** a sprite frame: the index times the entry size, in the low byte. */
    SPRITE_FRAME_ROW,
    /** the page is not named but PICKED: a bounded selector chooses among known instances. */
    PAGE_BY_SELECTOR,
    // NOTE: there is no shape for "the range this access WALKED in the recording". That
    // fallback asks whether the PORT has a zone covering the measured range, which is a
    // question about a contract and not about the game, so it lives with whoever holds it.
    /** a stored reference plus an offset the game computes: the reference stays. */
    GAME_OFFSET_ON_REF,
    /** no shape: see the verdict. */
    NONE
  }

  public static Shape of(Kind kind, Verdict verdict, String why) {
    return new Shape(kind, verdict, Map.of(), why);
  }

  /** the same shape with one more number attached, in the order it was written. */
  public Shape with(String key, Object value) {
    Map<String, Object> more = new LinkedHashMap<>(parts);
    more.put(key, value);
    return new Shape(kind, verdict, more, why);
  }

  public static final Shape NOTHING = new Shape(Kind.NONE, Verdict.NONE, Map.of(), "");
}
