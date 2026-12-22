package com.fpetrola.z80.method.colour;

/**
 * What a track of boxes by colour is of: a zone of memory, {@code from} up to, not including, {@code to} - in a bank of a 128K at
 * C000-FFFF, or {@link #AT_THE_START} - as it is or complemented (a CPL or an XOR FF of it). Said as {@code B700-BB00},
 * {@code ~B700-BB00} or {@code C000-10000@3}, and read back from that.
 */
public record ZoneTag(int from, int to, int bank, boolean complemented) {
  /** The bank paged at C000 when the recording starts. */
  public static final int AT_THE_START = -1;

  public static ZoneTag parse(String said) {
    boolean complemented = said.startsWith("~");
    String[] bank = (complemented ? said.substring(1) : said).split("@");
    String[] ends = bank[0].split("-");
    return new ZoneTag(Integer.parseInt(ends[0], 16), Integer.parseInt(ends[1], 16), bank.length > 1 ? Integer.parseInt(bank[1]) : AT_THE_START, complemented);
  }

  @Override
  public String toString() {
    return (complemented ? "~" : "") + String.format("%04X-%04X", from, to) + (bank == AT_THE_START ? "" : "@" + bank);
  }
}
