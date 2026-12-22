package com.fpetrola.z80.method.colour;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The player's box and the memory as it was played: the original cell of x (walking right) and y (bobbing on its own), its
 * copy a frame behind, a counter. The box is drawn a frame after the original changes, so the copy fits it a little better than the original: near enough to be a tie, which
 * the tie break settles for the original - and for the copy when the keys write it.
 */
class PlayerCellsTest {
  private static final int KEMPSTON = 0x1F, RIGHT = 1, FRAMES = 320;
  private static final int X = 0x6000, Y = 0x6001, X_COPY = 0x7000, Y_COPY = 0x7001, COUNTER = 0x8000;
  private static final int[] CELLS = {COUNTER, X_COPY, Y_COPY, X, Y};

  private final Map<Integer, int[]> memory = new HashMap<>();
  private final BoxesByTag<String> boxes = new BoxesByTag<>();
  private final HeldKeys keys = new HeldKeys();

  private static int x(int frame) {
    return 10 + 5 * (Math.max(frame, 0) / 16);
  }

  private static int y(int frame) {
    return 20 + 2 * ((Math.max(frame, 0) + 8) / 24 % 5);
  }

  private void play(boolean keysHeld) {
    play(keysHeld ? f -> keys.read(f, KEMPSTON, RIGHT) : f -> keys.read(f, KEMPSTON, 0));
  }

  private void play(java.util.function.IntConsumer held) {
    for (int cell : CELLS) memory.put(cell, new int[FRAMES]);
    int e = 50;
    for (int f = 0; f < FRAMES; f++) {
      memory.get(X)[f] = x(f);
      memory.get(Y)[f] = y(f);
      memory.get(X_COPY)[f] = x(f - 1);
      memory.get(Y_COPY)[f] = y(f - 1);
      memory.get(COUNTER)[f] = f & 0xff;
      held.accept(f);
      boxes.add(f, "player", new Box(x(f - 1), y(f - 1), x(f - 1) + 15, y(f - 1) + 15));
      boxes.add(f, "enemy", new Box(e, 100, e + 7, 107));
      e += f / 7 % 2 == 0 ? 3 : -3;
    }
  }

  private Optional<PlayerCells.Answer<String>> answer(Set<Integer> keyWritten) {
    return new PlayerCells(List.of(ControlKeys.KEMPSTON)).of(boxes, keys, (cell, frame) -> memory.get(cell)[frame], CELLS, 0, FRAMES, keyWritten);
  }

  @Test
  void theOriginalWinsOverItsCopyThatFitsTheBoxAsWell() {
    play(true);
    PlayerCells.Answer<String> answer = answer(Set.of()).orElseThrow();
    assertEquals("player", answer.tag());
    assertEquals(X, answer.x(), answer.toString());
    assertEquals(Y, answer.y(), answer.toString());
    assertTrue(answer.xTies().contains(X_COPY), "the copy was a tie: " + answer);
  }

  @Test
  void theCellTheKeysWriteWinsTheTie() {
    play(true);
    PlayerCells.Answer<String> answer = answer(Set.of(X_COPY, Y_COPY)).orElseThrow();
    assertEquals(X_COPY, answer.x());
    assertEquals(Y_COPY, answer.y());
  }

  @Test
  void noBoxFollowingTheKeysIsNoAnswer() {
    play(false);
    assertTrue(answer(Set.of()).isEmpty());
  }

  @Test
  void theUsualControlsTellEachSchemeApart() {
    assertEquals(1L << 41, ControlKeys.KEMPSTON.left());
    assertEquals(1L << 26, ControlKeys.QAOP.left(), "O");
    assertEquals(1L << 10, ControlKeys.QAOP.up(), "Q");
    assertEquals(1L << 19, ControlKeys.CURSOR.left(), "5");
    assertEquals(1L << 24, ControlKeys.SINCLAIR.left(), "6");
    assertEquals(5, ControlKeys.USUAL.size());
  }

  @Test
  void keysOfTheGamesOwnTheUsualDoNotHaveAreFoundByTheKeysHeld() {
    // Three Weeks in Paradise: W walks right (FBFE bit 1), Q (bit 0) left: here Q is tapped while the box stands
    play(f -> keys.read(f, 0xFBFE, 0xFF ^ (f % 16 == 8 ? 0x01 : 0x02)));
    PlayerCells.Answer<String> answer = new PlayerCells(List.of(ControlKeys.KEMPSTON))
        .of(boxes, keys, (cell, frame) -> memory.get(cell)[frame], CELLS, 0, FRAMES, Set.of()).orElseThrow();
    assertEquals("player", answer.tag());
    assertEquals(X, answer.x());
  }

  @Test
  void aCrowdOfLaterCopiesIsCutToTheFewThatFitBestBeforeTheTieBreak() {
    play(true);
    int[] crowd = new int[CELLS.length + 40];
    System.arraycopy(CELLS, 0, crowd, 0, CELLS.length);
    for (int k = 0; k < 40; k++) {
      int cell = 0x9000 + k;
      crowd[CELLS.length + k] = cell;
      int[] later = new int[FRAMES];
      for (int f = 0; f < FRAMES; f++) later[f] = x(f - 3);
      memory.put(cell, later);
    }
    PlayerCells.Answer<String> answer = new PlayerCells(List.of(ControlKeys.KEMPSTON))
        .of(boxes, keys, (cell, frame) -> memory.get(cell)[frame], crowd, 0, FRAMES, Set.of()).orElseThrow();
    assertTrue(answer.xTies().size() <= 8, "ties: " + answer.xTies().size());
    assertEquals(X, answer.x(), "the original and its copy fit best, and are kept: " + answer);
  }

  /**
   * Three Weeks in Paradise's y: the player mostly stays on a floor and climbs eight pixels at a time, so a cell that counts in rows of
   * eight (79B3) fits it as well as the plain one (6CB7) and changes on the same frames. Still tied, the plainest line wins, as in
   * {@code PixelLines}, whichever cell comes first.
   */
  @Test
  void stillTiedThePlainestLineWins() {
    int coarse = 0x5000, plain = 0x6CB7;
    Map<Integer, int[]> values = Map.of(coarse, new int[FRAMES], plain, new int[FRAMES]);
    for (int f = 0; f < FRAMES; f++) {
      int y = 40 + 8 * (f / 40 % 5), x = 10 + 3 * (f / 16);
      values.get(plain)[f] = y;
      values.get(coarse)[f] = y / 8 + 50;
      keys.read(f, KEMPSTON, RIGHT);
      boxes.add(f, "player", new Box(x, y, x + 15, y + 15));
    }
    PlayerCells.Answer<String> answer = new PlayerCells(List.of(ControlKeys.KEMPSTON))
        .of(boxes, keys, (cell, frame) -> values.get(cell)[frame], new int[]{coarse, plain}, 0, FRAMES, Set.of()).orElseThrow();
    assertEquals(plain, answer.y(), answer.toString());
  }

  /**
   * Draconus over the whole RAM: the zone of 1 KB holds only part of the sprite, the box is off on many frames and 63BD fits 0.72
   * of them, ED80 0.69. The least share is asked of the best fit only: a cell about as good is a tie however low both are.
   */
  @Test
  void theLeastShareIsAskedOfTheBestAndATieMayFallBelowIt() {
    play(true);
    BoxesByTag<String> off = new BoxesByTag<>();
    boxes.eachTrack((tag, track) -> track.eachBox((f, box) -> off.add(f, tag,
        tag.equals("player") && f % 25 < 7 ? new Box(0, box.top(), 15, box.bottom()) : box)));
    PlayerCells.Answer<String> answer = new PlayerCells(List.of(ControlKeys.KEMPSTON))
        .of(off, keys, (cell, frame) -> memory.get(cell)[frame], CELLS, 0, FRAMES, Set.of()).orElseThrow();
    assertEquals(X, answer.x(), answer.toString());
  }

  /**
   * Saboteur 2's 96D3 and Saboteur's 9C41: the cell holds the column of eight pixels and the fine place is elsewhere, so the box is
   * anywhere in that column. The column is followed all the same.
   */
  @Test
  void aCellOfColumnsFollowsTheBoxAnywhereInItsColumn() {
    int column = 0x6100;
    int[] held = new int[FRAMES];
    for (int f = 0; f < FRAMES; f++) {
      int x = 10 + f / 2;
      held[f] = x / 8 + 3;
      keys.read(f, KEMPSTON, RIGHT);
      boxes.add(f, "player", new Box(x, 40, x + 15, 55));
    }
    PlayerCells.Answer<String> answer = new PlayerCells(List.of(ControlKeys.KEMPSTON))
        .of(boxes, keys, (cell, frame) -> held[frame], new int[]{column}, 0, FRAMES, Set.of()).orElseThrow();
    assertEquals(column, answer.x(), answer.toString());
  }

  /**
   * Three Weeks in Paradise from frame 3000: the player walks one floor, the top of the box stays the same in all but three frames
   * of 2000, and a cell that moves slowly fits it as a line of v / 4. A box that keeps still on an axis says nothing of that axis:
   * a cell that never changes would fit it about as well.
   */
  @Test
  void anAxisTheBoxKeepsStillOnIsNotAnswered() {
    int walker = 0x6100, slow = 0x6200;
    Map<Integer, int[]> values = Map.of(walker, new int[FRAMES], slow, new int[FRAMES]);
    for (int f = 0; f < FRAMES; f++) {
      int x = 10 + f / 2, top = f == 100 || f == 200 ? 120 : 88;
      values.get(walker)[f] = x;
      values.get(slow)[f] = f < 4 ? f : 8 + f / 200;
      keys.read(f, KEMPSTON, RIGHT);
      boxes.add(f, "player", new Box(x, top, x + 15, top + 15));
    }
    PlayerCells.Answer<String> answer = new PlayerCells(List.of(ControlKeys.KEMPSTON))
        .of(boxes, keys, (cell, frame) -> values.get(cell)[frame], new int[]{walker, slow}, 0, FRAMES, Set.of()).orElseThrow();
    assertEquals(walker, answer.x(), answer.toString());
    assertEquals(-1, answer.y(), answer.toString());
  }

  /** A player holds a handful of keys; a recording that held more is mashing them, and every two of them would be thousands of tries. */
  @Test
  void theKeysHeldArePairedOnlyWhenTheyAreAFew() {
    assertEquals(6, ControlKeys.sidewaysOf(0b111).size());
    assertTrue(ControlKeys.sidewaysOf((1L << 45) - 1).isEmpty());
  }
}
