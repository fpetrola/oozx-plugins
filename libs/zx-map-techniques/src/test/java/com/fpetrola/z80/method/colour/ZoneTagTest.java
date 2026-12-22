package com.fpetrola.z80.method.colour;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ZoneTagTest {
  @Test
  void aTagIsSaidAsItsZoneAndReadBack() {
    ZoneTag player = new ZoneTag(0xB700, 0xBB00, ZoneTag.AT_THE_START, true), banked = new ZoneTag(0xC000, 0x10000, 3, false);
    assertEquals("~B700-BB00", player.toString());
    assertEquals("C000-10000@3", banked.toString());
    assertEquals(player, ZoneTag.parse(player.toString()));
    assertEquals(banked, ZoneTag.parse(banked.toString()));
  }
}
