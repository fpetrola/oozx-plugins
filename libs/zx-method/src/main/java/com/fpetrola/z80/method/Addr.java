/*
 * Copyright (c) 2024-2025 Fernando Damian Petrola
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package com.fpetrola.z80.method;

/**
 * How an address is written down when a technique names it. One place, so the radix is a decision
 * and not an accident.
 *
 * <p>It is decimal, because everything else the pipeline publishes already is: the sites carry
 * {@code "pc": 36288}, the evidence carries {@code "routine": 36288}, the database stores integers,
 * and the generated Java identifiers were put in decimal at V130. Hex survived only here, in the
 * keys and the prose, and it survived by being written by hand at 87 call sites, three of which
 * had grown their own private copy of the same two-line helper.
 *
 * <p>The argument for hex is cross-checking against the community disassemblies, which are written
 * that way. It did not survive contact with the rest of the sheet: the reader who wants to compare
 * against skoolkid is already converting, because the routine number next to the key is decimal.
 * If that judgement is ever reversed, it is reversed here, in one method, and every key and every
 * sentence follows.
 *
 * <p>What does NOT come through here, and the distinction cost a wrong diagnosis before it was
 * checked: the trace's method sigil. {@link Trace#entryOf} documents that a method is named
 * {@code $NNNNN} with the number in DECIMAL -- the spelling the sites table uses -- and nine
 * places recognise an unnamed routine by that leading {@code $}. So {@code glyph_table $38545}
 * is not a hex address missing its conversion; it is a routine, spelled the way the trace spells
 * it. Prose that points at a routine keeps the sigil. Whether the sigil should exist at all is a
 * separate question, and {@code RoomRebuilder.routineAt} already records why it is a hazard: a
 * dollar sign reads as hex, and 37380 once came back as $9204.
 *
 * <p>What also does NOT come through here: a bit pattern. Three call sites survive on
 * {@code toHexString} on purpose — two port masks, which are read against {@code $1f} bit by bit,
 * and the BCD ceiling, where {@code $99} shows both nibbles at once and {@code 153} hides them.
 * An address is a place and reads better as a number; a mask is a shape and reads better in hex.
 */
public final class Addr {

  private Addr() {
  }

  /** an address, as it appears inside a key or a sentence. */
  public static String of(int address) {
    return Integer.toString(address);
  }

  /** the span {@code lo..hi}, with both ends written the same way — which is what {@code $lo..hi}
   *  was failing to do. */
  public static String range(int lo, int hi) {
    return of(lo) + ".." + of(hi);
  }
}
