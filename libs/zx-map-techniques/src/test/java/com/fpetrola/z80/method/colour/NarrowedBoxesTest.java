package com.fpetrola.z80.method.colour;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NarrowedBoxesTest {
  private static final int KEMPSTON = 0x1F, RIGHT = 1, LEFT = 2;
  private static final ZoneTag MIXED = new ZoneTag(0x9000, 0x9400, ZoneTag.AT_THE_START, false);
  /** where the player's drawing is inside the mixed zone, and the enemy's */
  private static final int PLAYER_AT = 0x9010, ENEMY_AT = 0x9300;

  private final HeldKeys keys = new HeldKeys();
  private final int[] player = new int[300], enemy = new int[300];
  private final List<List<ZoneTag>> asked = new ArrayList<>();

  NarrowedBoxesTest() {
    int x = 100, e = 50;
    for (int f = 0; f < 300; f++) {
      int way = f / 20 % 2 == 0 ? RIGHT : LEFT;
      keys.read(f, KEMPSTON, way);
      player[f] = x;
      enemy[f] = e;
      x += way == RIGHT ? 2 : -2;
      e += f / 7 % 2 == 0 ? 3 : -3;
    }
  }

  /** What a zone colours on the screen: the player's box, the enemy's, both or none, as it holds their drawings. */
  private BoxesByTag<ZoneTag> boxesOf(List<ZoneTag> zones) {
    asked.add(zones);
    BoxesByTag<ZoneTag> boxes = new BoxesByTag<>();
    for (ZoneTag zone : zones)
      for (int f = 0; f < 300; f++) {
        if (zone.from() <= PLAYER_AT && PLAYER_AT < zone.to()) boxes.add(f, zone, new Box(player[f], 80, player[f] + 15, 95));
        if (zone.from() <= ENEMY_AT && ENEMY_AT < zone.to()) boxes.add(f, zone, new Box(enemy[f], 40, enemy[f] + 15, 55));
      }
    return boxes;
  }

  private Optional<ZoneTag> playerOf(BoxesByTag<ZoneTag> boxes) {
    return new PlayerByBoxes(ControlKeys.KEMPSTON, 2).playerOf(boxes, keys);
  }

  @Test
  void aZoneHoldingThePlayerAndAnEnemyIsNobody() {
    assertEquals(Optional.empty(), playerOf(boxesOf(List.of(MIXED))));
  }

  @Test
  void cutInEightAndAgainThePlayersDrawingIsSeparatedFromTheEnemys() {
    BoxesByTag<ZoneTag> first = boxesOf(List.of(MIXED));
    BoxesByTag<ZoneTag> narrowed = new NarrowedBoxes(ControlKeys.USUAL, 4, 16, () -> 0L, 60_000).of(first, keys, 0, 300, this::boxesOf);
    ZoneTag found = playerOf(narrowed).orElseThrow();
    assertTrue(found.from() <= PLAYER_AT && PLAYER_AT < found.to(), "holds the player's drawing: " + found);
    assertTrue(found.to() <= ENEMY_AT, "and not the enemy's: " + found);
  }

  @Test
  void noTimeLeftAsksNothingMoreAndKeepsWhatWasSeen() {
    BoxesByTag<ZoneTag> first = boxesOf(List.of(MIXED));
    asked.clear();
    long[] now = {0};
    BoxesByTag<ZoneTag> narrowed = new NarrowedBoxes(ControlKeys.USUAL, 4, 16, () -> now[0] += 1000, 500).of(first, keys, 0, 300, this::boxesOf);
    assertTrue(asked.isEmpty());
    assertTrue(narrowed.trackOf(MIXED) != null);
  }

  @Test
  void aZoneThatNeverMovesIsNotCut() {
    BoxesByTag<ZoneTag> still = new BoxesByTag<>();
    for (int f = 0; f < 300; f++) still.add(f, MIXED, new Box(30, 30, 40, 40));
    new NarrowedBoxes(ControlKeys.USUAL, 4, 16, () -> 0L, 60_000).of(still, keys, 0, 300, this::boxesOf);
    assertTrue(asked.isEmpty());
  }
}
