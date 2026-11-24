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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PUBLISHING A NAME, ONCE. Naming an object is a contract with five obligations - the key,
 * the rank that sustains it, what kind of thing it is, its aliases and its certainty - and
 * <b>none of them is the technique's business</b>. Sixteen techniques emit names and every
 * one of them writes the five {@code .with(...)} calls out by hand, 111 of them in total.
 *
 * <p><b>Two bugs came out of exactly that, and they are the argument for this class.</b>
 *
 * <ul>
 *   <li>The producers spell the certainty key {@code "certeza"} and the sheet read
 *       {@code "certainty"}, so {@code getOrDefault} never hit and the column was a constant
 *       for as long as it existed - all 706 names of {@code emlyn-r2.json} said
 *       {@code unverified} while phase 6's re-verification was computed and thrown away.</li>
 *   <li>Fixing that uncovered TWO vocabularies living in the same field: {@code Names}
 *       computes {@code sin_verificar} / {@code ambigua} in Spanish, and the other 21
 *       techniques hand-write the English {@code unverified}. Nobody could see it while the
 *       reader was broken.</li>
 * </ul>
 *
 * <p>So the default here is {@code "unverified"}: it is what those 21 write today and this
 * class exists to change how a name is PUBLISHED, not what it says. Which of the two
 * vocabularies is the right one is a naming decision and it is still open - but from here on
 * it gets decided in ONE place instead of twenty-two.
 *
 * <p>What it does not touch: the {@code why}. That prose is measured and it is the thing the
 * {@code EVERY_FACT_HAS_A_REASON} invariant exists to protect. Nor the report text of the
 * techniques that format their own - {@code Technique.Result} calls that a free regression
 * point on purpose.
 */
public final class Emit {
  private final Decl decl;
  private final List<Fact> facts = new ArrayList<>();
  private final Map<String, Object> data = new LinkedHashMap<>();
  private final StringBuilder report = new StringBuilder();

  private Emit(Decl decl) {
    this.decl = decl;
  }

  /** an emitter of {@code name} facts for this technique, at the phase it declared. */
  public static Emit names(Decl decl) {
    return new Emit(decl);
  }

  /**
   * Starts one name. {@code key} is the word of the closed vocabulary; unless
   * {@link Name#called} says otherwise the name itself is {@code key_<address>}, which is
   * what fifteen of the sixteen emitters spell by hand.
   */
  public Name name(String key) {
    return new Name(key);
  }

  /** a line of the technique's report, in its own format. */
  public Emit row(String format, Object... args) {
    report.append(String.format(format, args));
    return this;
  }

  /** a number for the sheet, under a key of the technique's choosing. */
  public Emit data(String key, Object value) {
    data.put(key, value);
    return this;
  }

  public boolean isEmpty() {
    return facts.isEmpty();
  }

  public int size() {
    return facts.size();
  }

  public List<Fact> facts() {
    return List.copyOf(facts);
  }

  /**
   * The close, in the shape eleven techniques already write: the banner with the count, then
   * the rows - and {@code noData} when nothing was emitted, which is a fact about the capture
   * and not a failure.
   */
  public Technique.Result result(String title, String noun, String nothingFound) {
    if (facts.isEmpty())
      return Technique.Result.noData(nothingFound);
    return Technique.Result.of(facts, data,
        "\n===== " + title + ": " + facts.size() + " " + noun + " =====\n" + report);
  }

  /** the same close for a technique that builds its own text: the banner is not imposed. */
  public Technique.Result result(String ownReport, String nothingFound) {
    if (facts.isEmpty())
      return Technique.Result.noData(nothingFound);
    return Technique.Result.of(facts, data, ownReport);
  }

  /** what is being named, and everything the contract asks about it. */
  public final class Name {
    private final String key;
    private String called;
    private int lo, hi;
    private int rank;
    private String kind = "cell";
    private String why;
    private String certainty = "unverified";
    private List<?> aliases = List.of();
    private final Map<String, Object> extra = new LinkedHashMap<>();

    private Name(String key) {
      this.key = key;
    }

    /** one address: a variable. */
    public Name at(int addr) {
      this.lo = addr;
      this.hi = addr;
      return this;
    }

    /** a stretch: a zone, a record, a table. */
    public Name over(int lo, int hi) {
      this.lo = lo;
      this.hi = hi;
      return this;
    }

    /** how far down the deduction this name stands: the phase that produced the evidence. */
    public Name rank(int r) {
      this.rank = r;
      return this;
    }

    /**
     * What KIND of thing it is, and it is not decoration: the engine's composition rule reads
     * it. A cell or field name inside a structure or zone name is a different granularity of
     * the same truth and both stand, while two names of the same granularity over one memory
     * cannot - which is the alias rule the cross-constraint enforces.
     */
    public Name cell() {
      this.kind = "cell";
      return this;
    }

    public Name zone() {
      this.kind = "zone";
      return this;
    }

    public Name field() {
      this.kind = "field";
      return this;
    }

    public Name structure() {
      this.kind = "structure";
      return this;
    }

    /** the name, when it is not {@code key_<address>}: an offset, a precomputed word. */
    public Name called(String name) {
      this.called = name;
      return this;
    }

    /** the reason, which is mandatory and which nothing here writes for the technique. */
    public Name because(String reason) {
      this.why = reason;
      return this;
    }

    /** a number of this technique's own, between the contract's keys and the aliases. */
    public Name evidence(String key, Object value) {
      extra.put(key, value);
      return this;
    }

    public Name aliases(List<?> a) {
      this.aliases = a;
      return this;
    }

    /** the certainty, for the caller that computes one instead of taking the default. */
    public Name certainty(String c) {
      this.certainty = c;
      return this;
    }

    /**
     * Publishes it. The evidence goes out in the order the sixteen emitters already wrote it
     * by hand - key, rank, type, whatever the technique added, aliases, certainty - because
     * that order IS the product and {@link Proof} keeps it now.
     */
    public Emit emit() {
      Proof proof = Proof.proven(why).with("key", key).with("rank", rank).with("type", kind);
      for (Map.Entry<String, Object> e : extra.entrySet())
        proof = proof.with(e.getKey(), e.getValue());
      proof = proof.with("aliases", aliases).with("certeza", certainty);
      facts.add(Fact.of(decl.phase(), decl.name(), "name",
          called != null ? called : key + "_" + Addr.of(lo), lo, hi, proof));
      return Emit.this;
    }
  }
}
