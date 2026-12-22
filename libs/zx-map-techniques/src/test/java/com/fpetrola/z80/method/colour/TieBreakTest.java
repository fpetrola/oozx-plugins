package com.fpetrola.z80.method.colour;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TieBreakTest {
  record Cell(int address) {}

  private final Cell ed80 = new Cell(0xED80), copy63bd = new Cell(0x63BD);
  private final Cell orig6cb6 = new Cell(0x6CB6), copy6cbf = new Cell(0x6CBF);

  /** The player walks right 2 px a frame for 20 frames; x is the original cell. */
  private Track walk(int frames) {
    Track track = new Track();
    for (int f = 0; f < frames; f++) track.add(f, new Box(10 + 2 * f, 50, 25 + 2 * f, 70));
    return track;
  }

  private CellHistory original(int frames) {
    CellHistory h = new CellHistory();
    for (int f = 0; f < frames; f++) h.at(f, 10 + 2 * f);
    return h;
  }

  /** Takes the original's value a frame later; on frames in enemyFrames it holds an enemy's x instead. */
  private CellHistory copyOf(CellHistory source, int frames, Set<Integer> enemyFrames) {
    CellHistory h = new CellHistory();
    for (int f = 0; f < frames; f++) h.at(f, enemyFrames.contains(f) ? 200 + f : f == 0 ? source.valueAt(0) - 2 : source.valueAt(f - 1));
    return h;
  }

  private <T> Map<T, CellHistory> cells(T a, CellHistory ha, T b, CellHistory hb) {
    Map<T, CellHistory> m = new LinkedHashMap<>();
    m.put(a, ha);
    m.put(b, hb);
    return m;
  }

  @Test
  void draconusTheCellTheKeysWriteWinsOverTheWorkCopy() {
    CellHistory orig = original(20);
    Map<Cell, CellHistory> cells = cells(copy63bd, copyOf(orig, 20, Set.of(5, 11)), ed80, orig);
    assertEquals(ed80, new TieBreak().choose(cells, walk(20), Set.of(ed80)));
  }

  @Test
  void keysDecideEvenAgainstTheOtherRules() {
    CellHistory orig = original(20);
    Map<Cell, CellHistory> cells = cells(ed80, orig, copy63bd, copyOf(orig, 20, Set.of()));
    assertEquals(copy63bd, new TieBreak().choose(cells, walk(20), Set.of(copy63bd)));
  }

  @Test
  void threeWeeksWithoutKeysTheSourceThatChangesFirstWins() {
    CellHistory orig = original(20);
    Map<Cell, CellHistory> cells = cells(copy6cbf, copyOf(orig, 20, Set.of()), orig6cb6, orig);
    assertEquals(orig6cb6, new TieBreak().choose(cells, walk(20), Set.of()));
  }

  @Test
  void withoutKeysAndChangingTogetherTheOneThatNeverStopsFollowingWins() {
    CellHistory orig = original(20);
    CellHistory shared = new CellHistory();
    for (int f = 0; f < 20; f++) shared.at(f, f == 7 || f == 13 ? 200 : orig.valueAt(f));
    Map<Cell, CellHistory> cells = cells(copy63bd, shared, ed80, orig);
    assertEquals(ed80, new TieBreak().choose(cells, walk(20), Set.of()));
  }

  @Test
  void twinsAlwaysEqualAndBothKeyedPickTheSameOneEveryTime() {
    CellHistory a = original(20), b = original(20);
    Map<Cell, CellHistory> cells = cells(orig6cb6, a, copy6cbf, b);
    Cell first = new TieBreak().choose(cells, walk(20), Set.of(orig6cb6, copy6cbf));
    assertEquals(orig6cb6, first);
    assertEquals(first, new TieBreak().choose(cells(orig6cb6, a, copy6cbf, b), walk(20), Set.of(orig6cb6, copy6cbf)));
  }

  @Test
  void changingFirstBeatsFollowingBetter() {
    CellHistory source = original(20);
    source.at(10, source.valueAt(9) - 1); // the source steps back once: one break the copy does not have
    CellHistory copy = copyOf(source, 20, Set.of());
    copy.at(11, source.valueAt(11) - 2);
    assertEquals(0, copy.breaksWith(walk(20)));
    assertEquals(1, source.breaksWith(walk(20)));
    assertEquals(orig6cb6, new TieBreak().choose(cells(copy6cbf, copy, orig6cb6, source), walk(20), Set.of()));
  }

  @Test
  void leadsCountOnlyAmongTheKeyWritten() {
    CellHistory source = original(20), copy = copyOf(source, 20, Set.of());
    Map<Cell, CellHistory> cells = new LinkedHashMap<>();
    cells.put(copy6cbf, copy); // two unkeyed cells copy it: among all cells it would tie the source and come first
    cells.put(orig6cb6, source);
    cells.put(ed80, copyOf(copy, 20, Set.of()));
    cells.put(copy63bd, copyOf(copy, 20, Set.of()));
    assertEquals(orig6cb6, new TieBreak().choose(cells, walk(20), Set.of(copy6cbf, orig6cb6)));
  }

  @Test
  void aBoxStandingStillWhileBothChangeBreaksBothEvenly() {
    Track still = new Track();
    for (int f = 0; f < 20; f++) still.add(f, new Box(10, 50, 25, 70));
    CellHistory source = original(20), copy = copyOf(source, 20, Set.of());
    assertEquals(19, source.breaksWith(still));
    assertEquals(19, copy.breaksWith(still));
    assertEquals(orig6cb6, new TieBreak().choose(cells(copy6cbf, copy, orig6cb6, source), still, Set.of()));
  }

  @Test
  void stepsAcrossGapsInTheTrackStillCount() {
    Track gaps = new Track();
    for (int f = 0; f < 20; f += 3) gaps.add(f, new Box(10 + 2 * f, 50, 25 + 2 * f, 70));
    CellHistory shared = original(20);
    shared.at(9, 0);
    assertEquals(0, original(20).breaksWith(gaps));
    assertEquals(1, shared.breaksWith(gaps));
  }

  /**
   * Draconus's y: the drawn box bobs two pixels up and down as the sprite is animated while the player walks. The work copy (63BC)
   * follows the bob, the player's y (ED81) does not. Steps within the jitter are no steps on that axis, so following the bob is no
   * merit and moving while the box stands is a break.
   */
  @Test
  void aBobWithinTheJitterIsNoStepToFollow() {
    Track track = new Track();
    CellHistory drawn = new CellHistory(), logical = new CellHistory();
    for (int f = 0; f < 20; f++) {
      int top = 50 + 2 * (f % 2);
      track.add(f, new Box(10 + 3 * f, top, 25 + 3 * f, top + 20));
      drawn.at(f, top);
      logical.at(f, 50);
    }
    Cell ed81 = new Cell(0xED81), copy63bc = new Cell(0x63BC);
    assertEquals(copy63bc, new TieBreak().choose(cells(copy63bc, drawn, ed81, logical), track, Set.of()), "with no jitter, as before");
    assertEquals(ed81, new TieBreak(2).choose(cells(copy63bc, drawn, ed81, logical), track, Set.of()));
  }
}
