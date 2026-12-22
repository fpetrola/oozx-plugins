package com.fpetrola.z80.method.colour;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerByBoxesTest {
  private static final int KEMPSTON = 0x1F, RIGHT = 1, LEFT = 2;

  private final ControlKeys kempston = new ControlKeys(1L << 41, 1L << 40, 1L << 43, 1L << 42);

  @Test
  void aTagIsBoxedByTheUnionOfItsPixelsInAFrame() {
    BoxesByTag<String> boxes = new BoxesByTag<>();
    boxes.add(3, "a", new Box(10, 20, 12, 22));
    boxes.add(3, "a", new Box(8, 25, 9, 26));
    assertEquals(new Box(8, 20, 12, 26), boxes.trackOf("a").at(3));
  }

  @Test
  void aFrameWithoutAReadKeepsTheLastValueRead() {
    HeldKeys keys = new HeldKeys();
    keys.read(10, KEMPSTON, RIGHT);
    keys.read(18, KEMPSTON, 0);
    assertEquals(0, keys.at(5));
    assertEquals(1L << 40, keys.at(10));
    assertEquals(1L << 40, keys.at(17));
    assertEquals(0, keys.at(18));
  }

  @Test
  void theKeyboardIsActiveLowAndRowsReadInOneFrameAddUp() {
    HeldKeys keys = new HeldKeys();
    keys.read(4, 0xFEFE, 0xFF ^ 0x02); // Z
    keys.read(4, 0xFDFE, 0xFF ^ 0x01); // A
    assertEquals(1L << 1 | 1L << 5, keys.at(4));
  }

  @Test
  void theBoxThatFollowsTheKeysIsThePlayerAndNotTheOneMovingOnItsOwn() {
    BoxesByTag<String> boxes = new BoxesByTag<>();
    HeldKeys keys = new HeldKeys();
    int x = 100, e = 50;
    for (int f = 0; f < 200; f++) {
      int way = f / 20 % 2 == 0 ? RIGHT : LEFT;
      keys.read(f, KEMPSTON, way);
      boxes.add(f, "player", new Box(x, 80, x + 15, 95));
      boxes.add(f, "enemy", new Box(e, 40, e + 15, 55));
      x += way == RIGHT ? 2 : -2;
      e += f / 7 % 2 == 0 ? 3 : -3;
    }
    assertEquals(Optional.of("player"), new PlayerByBoxes(kempston, 2).playerOf(boxes, keys));
  }

  @Test
  void aJoystickReadEveryEightFramesStillTellsThePlayer() {
    BoxesByTag<String> boxes = new BoxesByTag<>();
    HeldKeys keys = new HeldKeys();
    int x = 100, e = 50;
    for (int f = 0; f < 320; f++) {
      int way = f / 32 % 2 == 0 ? RIGHT : LEFT;
      if (f % 8 == 0) keys.read(f, KEMPSTON, way);
      boxes.add(f, "player", new Box(x, 80, x + 15, 95));
      boxes.add(f, "enemy", new Box(e, 40, e + 15, 55));
      if (f % 8 == 1) x += way == RIGHT ? 4 : -4; // the game moves a frame after it read
      e += f / 13 % 2 == 0 ? 2 : -2;
    }
    assertEquals(Optional.of("player"), new PlayerByBoxes(kempston, 2).playerOf(boxes, keys));
  }

  @Test
  void aTagThatNeverMovesLoses() {
    BoxesByTag<String> boxes = new BoxesByTag<>();
    HeldKeys keys = new HeldKeys();
    for (int f = 0; f < 100; f++) {
      keys.read(f, KEMPSTON, f / 10 % 2 == 0 ? RIGHT : LEFT);
      boxes.add(f, "still", new Box(30, 30, 40, 40));
    }
    assertTrue(new PlayerByBoxes(kempston, 2).playerOf(boxes, keys).isEmpty());
  }

  @Test
  void aPlayerFallingWithNoKeyIsStillChosenByItsHorizontalSteps() {
    BoxesByTag<String> boxes = new BoxesByTag<>();
    HeldKeys keys = new HeldKeys();
    int x = 100, y = 0, e = 50;
    for (int f = 0; f < 200; f++) {
      int way = f / 20 % 2 == 0 ? RIGHT : LEFT;
      keys.read(f, KEMPSTON, way);
      boxes.add(f, "player", new Box(x, y, x + 15, y + 15));
      boxes.add(f, "enemy", new Box(e, 40, e + 15, 55));
      x += way == RIGHT ? 2 : -2;
      y = (y + 1) % 150; // gravity: down with no key
      e += f / 7 % 2 == 0 ? 3 : -3;
    }
    assertEquals(Optional.of("player"), new PlayerByBoxes(kempston, 2).playerOf(boxes, keys));
  }

  @Test
  void aGameThatMovesAfterTheReadStoppedNeedsTheDelay() {
    BoxesByTag<String> boxes = new BoxesByTag<>();
    HeldKeys keys = new HeldKeys();
    int x = 100;
    for (int f = 0; f < 200; f++) {
      int way = f / 10 % 2 == 0 ? RIGHT : LEFT;
      keys.read(f, KEMPSTON, f % 10 == 0 ? way : 0);
      if (f % 10 == 2) x += way == RIGHT ? 4 : -4;
      boxes.add(f, "player", new Box(x, 80, x + 15, 95));
    }
    assertTrue(new PlayerByBoxes(kempston, 0).playerOf(boxes, keys).isEmpty());
    assertEquals(Optional.of("player"), new PlayerByBoxes(kempston, 2).playerOf(boxes, keys));
  }

  @Test
  void bothOppositeKeysHeldDoNotAgreeWithAStep() {
    BoxesByTag<String> boxes = new BoxesByTag<>();
    HeldKeys keys = new HeldKeys();
    for (int f = 0; f < 100; f++) {
      keys.read(f, KEMPSTON, RIGHT | LEFT);
      boxes.add(f, "a", new Box(f, 0, f + 5, 5));
    }
    assertEquals(0.0, new PlayerByBoxes(kempston, 0).agreementOf(boxes.trackOf("a"), keys).ratio());
  }

  @Test
  void onAnEqualRatioTheTagWithMoreStepsWins() {
    BoxesByTag<String> boxes = new BoxesByTag<>();
    HeldKeys keys = new HeldKeys();
    for (int f = 0; f < 100; f++) {
      keys.read(f, KEMPSTON, RIGHT);
      boxes.add(f, "often", new Box(f, 0, f + 5, 5));
      boxes.add(f, "seldom", new Box(f / 2, 20, f / 2 + 5, 25));
    }
    assertEquals(Optional.of("often"), new PlayerByBoxes(kempston, 0).playerOf(boxes, keys));
  }

  /**
   * Saboteur from frame 1500: a tag that barely moves agrees 10 of 11 steps, the player's 85 of 100. Few steps say little: the
   * agreement is weighed by how many there are, and the one of many steps wins.
   */
  @Test
  void anAgreementOfFewStepsLosesToOneOfManyAlmostAsGood() {
    Agreement few = agreement(10, 11), many = agreement(85, 100);
    assertTrue(many.beats(few), many + " against " + few);
    assertFalse(few.beats(many), few + " against " + many);
    assertTrue(agreement(95, 100).beats(agreement(85, 100)), "same steps: the better share");
  }

  private static Agreement agreement(int agreed, int steps) {
    Agreement agreement = new Agreement();
    for (int k = 0; k < steps; k++) agreement.count(k < agreed);
    return agreement;
  }
}
