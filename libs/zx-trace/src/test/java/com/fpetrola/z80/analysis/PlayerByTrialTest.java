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
package com.fpetrola.z80.analysis;

import com.fpetrola.z80.analysis.CellTrials.Change;
import com.fpetrola.z80.analysis.CellTrials.Outcome;
import com.fpetrola.z80.analysis.CellTrials.Role;
import com.fpetrola.z80.analysis.CellTrials.Seen;
import com.fpetrola.z80.analysis.CellTrials.Tried;
import com.fpetrola.z80.analysis.PlayerChoice.Exact;
import com.fpetrola.z80.analysis.PlayerChoice.Said;
import com.fpetrola.z80.method.DrawnAt;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The parts of finding the player by trial, each alone: which cells are tried, the shift of a screen, a moment, the vote and the choice. */
class PlayerByTrialTest {
  // ---------------- the shift ----------------

  /** An uneven drawing of 16 by 16, the same for the same seed. */
  private static long[] drawn(long[] screen, int x, int y, int seed) {
    Random random = new Random(seed);
    for (int j = 0; j < 16; j++)
      for (int i = 0; i < 16; i++)
        if (random.nextInt(100) < 55)
          screen[(y + j) * 4 + (x + i >> 6)] |= 1L << 63 - (x + i & 63);
    return screen;
  }

  private static long[] blank() {
    return new long[ScreenShift.WORDS];
  }

  private static void moves(int dx, int dy, long[] a, long[] b) {
    ScreenShift shift = ScreenShift.between(a, b);
    assertTrue(shift.good());
    assertEquals(dx + "," + dy, shift.dx() + "," + shift.dy());
  }

  @Test
  void aDrawingMovedIsAShift() {
    long[] here = drawn(blank(), 80, 80, 1);
    moves(4, 0, here, drawn(blank(), 84, 80, 1));
    moves(-8, 0, here, drawn(blank(), 72, 80, 1));
    moves(64, 0, here, drawn(blank(), 144, 80, 1));
    moves(0, 1, here, drawn(blank(), 80, 81, 1));
    moves(0, -32, here, drawn(blank(), 80, 48, 1));
    moves(4, 0, drawn(drawn(blank(), 10, 10, 7), 80, 80, 1), drawn(drawn(blank(), 10, 10, 7), 84, 80, 1));
  }

  @Test
  void theSameScreenIsNoneAndAnotherDrawingOrNoneInItsPlaceIsNotGood() {
    long[] here = drawn(blank(), 80, 80, 1);
    assertNull(ScreenShift.between(here, drawn(blank(), 80, 80, 1)));
    assertFalse(ScreenShift.between(here, drawn(blank(), 80, 80, 2)).score() >= .75);
    assertFalse(ScreenShift.between(here, blank()).good());
  }

  // ---------------- a cell ----------------

  @Test
  void whatIsAddedIsGoneAtTheFirstWriteOfACopy() {
    assertTrue(CellTrials.isWrittenOver(8, new int[]{8, 0, 0, 0}, new int[]{0, 1, 1, 1}));
    assertFalse(CellTrials.isWrittenOver(8, new int[]{8, 8, 8, 8}, new int[]{1, 1, 1, 1}));
    assertFalse(CellTrials.isWrittenOver(-8, new int[]{-8, -8, -8, 0}, new int[]{1, 1, 1, 1}));
    assertFalse(CellTrials.isWrittenOver(8, new int[]{8, 8, 8, 8}, new int[4]));
  }

  private static Role vote(String votes) {
    return CellTrials.majority(Arrays.stream(votes.split(" ")).map(Role::valueOf).toList()).role();
  }

  @Test
  void theMomentsThatSaySomethingRule() {
    assertEquals(Role.X, vote("X X X NOTHING X NOTHING"));
    assertEquals(Role.Y, vote("Y Y NOTHING NOTHING NOTHING Y"));
    assertEquals(Role.DOUBTFUL, vote("X NOTHING NOTHING NOTHING NOTHING NOTHING"));
    assertEquals(Role.DOUBTFUL, vote("X X X Y Y Y"));
    assertEquals(Role.COPY, vote("COPY COPY COPY COPY X COPY"));
    assertEquals(Role.NOTHING, vote("NOTHING NOTHING NOTHING"));
    assertEquals(Role.DOUBTFUL, vote("X X"));
    assertEquals(Role.BOTH, vote("BOTH BOTH X BOTH BOTH NOTHING"));
  }

  /** for the sums 1, 4, 8 and -8, two shifts each: x,y,x,y */
  private static Role moment(int[]... shifts) {
    List<Outcome> outcomes = new ArrayList<>();
    for (int[] two : shifts)
      outcomes.add(new Outcome(false, List.of(new Seen(two[0], two[1], 1), new Seen(two[2], two[3], 1)), false, List.of()));
    return CellTrials.moment(new int[]{1, 4, 8, -8}, outcomes).role();
  }

  @Test
  void aPlaceMovesTheDrawingAsMuchAsIsAdded() {
    int[] none = {0, 0, 0, 0};
    assertEquals(Role.X, moment(new int[]{1, 0, 1, 0}, new int[]{4, 0, 4, 0}, new int[]{8, 0, 5, 3}, new int[]{0, 7, 0, 9}));
    assertEquals(Role.X, moment(new int[]{8, 0, 8, 0}, new int[]{32, 0, 32, 0}, none, none));
    assertEquals(Role.Y, moment(none, new int[]{0, 2, 0, 2}, new int[]{0, 4, 0, 4}, new int[]{0, -4, 0, -4}));
    assertEquals(Role.DOUBTFUL, moment(new int[]{3, 0, 3, 0}, new int[]{3, 0, 3, 0}, new int[]{3, 0, 3, 0}, new int[]{3, 0, 3, 0}));
    assertEquals(Role.DOUBTFUL, moment(none, new int[]{4, 0, 4, 0}, none, none));
    assertEquals(Role.DOUBTFUL, moment(none, new int[]{4, 0, 0, 0}, new int[]{8, 0, 0, 0}, none));
  }

  @Test
  void theMomentsAreSpreadOverTheTime() {
    List<Integer> spread = CellTrials.spread(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 500, 1000, 2000, 3000), 4);
    assertEquals(4, spread.size());
    assertTrue(spread.get(3) - spread.get(0) > 1900);
    assertEquals(List.of(7), CellTrials.spread(List.of(7), 4));
  }

  @Test
  void aKeyIsHeldUntilAnotherReadSaysNot() {
    int[][] ports = {{0xFEFE}, {}, {}, {0xFEFE}, {}, {}, {}}, values = {{0xFE}, {}, {}, {0xFF}, {}, {}, {}};
    assertArrayEquals(new boolean[]{true, true, true, false, false, false, false}, RewindableReplay.held(ports, values, 7));
  }

  // ---------------- the cells to try ----------------

  private static KeyedCell keyed(int address, int up, int down, int small, int values) {
    int[] ups = new int[64], downs = new int[64];
    ups[1] = up;
    downs[2] = down;
    return new KeyedCell(address, up + down, small, up, down, values, ups, downs);
  }

  @Test
  void theCellsAKeyTakesUpAndAnotherDownAndTheirNeighboursAreTriedFirst() {
    List<KeyedCell> cells = List.of(keyed(0x9000, 5, 5, 10, 9), keyed(0x8001, 40, 0, 40, 40), keyed(0x8000, 30, 20, 50, 40), keyed(0x7FFF, 40, 0, 40, 40), keyed(0x8003, 9, 0, 9, 40));
    assertArrayEquals(new int[]{0x8000, 0x9000, 0x8001, 0x7FFF}, CellsToTry.first(cells));
    assertEquals(0, CellsToTry.first(List.of(keyed(0x8001, 40, 0, 40, 40))).length);
  }

  @Test
  void theSecondListAddsTheOnesThatComeAndGo() {
    KeyedCell both = new KeyedCell(0xA000, 60, 60, 30, 30, 40, new int[64], new int[64]), jumpy = new KeyedCell(0xA001, 60, 20, 30, 30, 40, new int[64], new int[64]);
    assertArrayEquals(new int[]{0xA000}, CellsToTry.second(List.of(both, jumpy)));
  }

  // ---------------- the choice ----------------

  private static Tried cell(int address, Role role, double player, double purity, int obeys, double reach, int moments) {
    return new Tried(address, role, moments, 1, player, reach, purity, obeys, 24);
  }

  private static Tried cell(int address, Role role) {
    return cell(address, role, 1, .8, 20, 100, 8);
  }

  private static final Set<Integer> NOBODY = Set.of();

  private static Tried x(int address, double purity, int obeys) {
    return cell(address, Role.X, 1, purity, obeys, 100, 8);
  }

  private static Integer y(List<Tried> cells, Exact exact) {
    Tried y = PlayerChoice.y(cells, cells.get(0), address -> exact, PlayerChoice.FAR, NOBODY).cell();
    return y == null ? null : y.cell();
  }

  @Test
  void theXIsTheOneThatObeysTheKeys() {
    assertEquals(0x9000, PlayerChoice.x(List.of(x(0x8000, .9, 2), x(0x9000, .7, 20)), NOBODY).cell().cell());
    assertNull(PlayerChoice.x(List.of(cell(0x8000, Role.X, 1, .8, 20, 10, 8)), NOBODY).cell());
    assertNull(PlayerChoice.x(List.of(x(0x8000, .9, 11), x(0x9000, .19, 20)), NOBODY).cell());
  }

  @Test
  void theYIsBesideTheX() {
    Tried x = cell(0x8000, Role.X), copy = cell(0x8001, Role.COPY);
    assertEquals(0x8003, y(List.of(x, copy, cell(0x8003, Role.Y)), new Exact(8, 4)));
    assertEquals(0x8001, y(List.of(x, copy), new Exact(7, 3)));
    assertNull(y(List.of(x, copy), new Exact(2, 1)));
    assertNull(y(List.of(x, cell(0x8100, Role.Y)), new Exact(8, 4)));
    assertEquals(0x8000, y(List.of(cell(0x8000, Role.BOTH), cell(0x8003, Role.COPY)), new Exact(8, 4)));
    assertEquals(0x8002, y(List.of(x, copy, cell(0x8002, Role.Y, .66, .22, 20, 100, 8)), new Exact(8, 4)));
    assertNull(y(List.of(x, cell(0x8001, Role.X), cell(0x8002, Role.Y, 1, .1, 20, 10, 8)), new Exact(8, 4)));
    assertNull(y(List.of(x, cell(0x8001, Role.COPY, 1, .8, 20, 100, 24)), new Exact(8, 4)));
    assertEquals(0x8001, y(List.of(x, cell(0x8001, Role.COPY, 1, .8, 20, 100, 24)), new Exact(16, 4)));
  }

  /** Moved up by the first key and down by the second, that many steps each; a key of -1 moves it not. */
  private static KeyedCell keyedBy(int address, int upKey, int up, int downKey, int down) {
    int[] ups = new int[64], downs = new int[64];
    if (upKey >= 0) ups[upKey] = up;
    if (downKey >= 0) downs[downKey] = down;
    return new KeyedCell(address, up + down, up + down, up, down, 40, ups, downs);
  }

  private static Integer farY(List<KeyedCell> keyed, List<Tried>... passes) {
    Tried y = PlayerChoice.farY(0x8000, Arrays.stream(passes).map(cells -> new CellTrials.Pass(cells, List.of())).toList(), keyed);
    return y == null ? null : y.cell();
  }

  private static final KeyedCell X_KEYS = keyedBy(0x8000, 7, 95, 6, 317), Y_KEYS = keyedBy(0x8100, 9, 22, 8, 19);

  @Test
  void theOnlyFarYWithKeysOfItsOwnIsTaken() {
    List<Tried> cells = List.of(cell(0x8000, Role.X), cell(0x8100, Role.Y));
    assertEquals(0x8100, farY(List.of(X_KEYS, Y_KEYS), cells));
    assertNull(farY(List.of(X_KEYS, Y_KEYS, keyedBy(0x9000, 9, 22, 8, 19)), List.of(cells.get(0), cells.get(1), cell(0x9000, Role.Y))), "two of them");
    assertEquals(0x8100, farY(List.of(X_KEYS, Y_KEYS, keyedBy(0x9000, 7, 22, 6, 19)), List.of(cells.get(0), cells.get(1), cell(0x9000, Role.Y))), "the other goes by the keys of the X");
    assertNull(farY(List.of(X_KEYS, Y_KEYS), List.of(cells.get(0), cell(0x8100, Role.Y, 1, .3, 20, 100, 8))), "not pure enough");
    assertNull(farY(List.of(X_KEYS, Y_KEYS), List.of(cells.get(0), cell(0x8100, Role.DOUBTFUL))), "not a Y");
  }

  @Test
  void aFarYMovedByAKeyOfTheXOrNotBothWaysIsNot() {
    List<Tried> cells = List.of(cell(0x8000, Role.X), cell(0x8100, Role.Y));
    assertNull(farY(List.of(X_KEYS, keyedBy(0x8100, 9, 22, 6, 19)), cells), "6 moves the X too");
    assertNull(farY(List.of(X_KEYS, keyedBy(0x8100, 9, 22, -1, 0)), cells), "nothing takes it down");
    assertNull(farY(List.of(X_KEYS, keyedBy(0x8100, 9, 22, 9, 19)), cells), "the same key both ways");
    assertNull(farY(List.of(X_KEYS), cells), "no key moves it");
  }

  @Test
  void anXSeenGoingOneWayIsComparedByTheKeysThatMoveIt() {
    List<Tried> cells = List.of(cell(0x8000, Role.X), cell(0x8100, Role.Y));
    KeyedCell oneWay = keyedBy(0x8000, -1, 0, 6, 119), seldom = keyedBy(0x8000, 9, 2, 6, 1);
    assertEquals(0x8100, farY(List.of(oneWay, Y_KEYS), cells));
    assertNull(farY(List.of(oneWay, keyedBy(0x8100, 9, 22, 6, 19)), cells));
    assertNull(farY(List.of(seldom, Y_KEYS), cells), "9 moved the X, though seldom");
    assertNull(farY(List.of(Y_KEYS), cells), "no key is known to move the X: nothing to compare");
  }

  @Test
  void thereIsNoFarYWithOneNearNorInAList() {
    assertNull(farY(List.of(X_KEYS, Y_KEYS), List.of(cell(0x8000, Role.X), cell(0x8100, Role.Y), cell(0x8010, Role.Y))));
    assertNull(farY(List.of(X_KEYS, Y_KEYS), List.of(cell(0x8000, Role.X), cell(0x8010, Role.X), cell(0x8020, Role.X), cell(0x8100, Role.Y))));
  }

  @Test
  void aCellIsJudgedByTheLastPassThatTriedIt() {
    Tried x = cell(0x8000, Role.X), y = cell(0x8100, Role.Y), not = cell(0x8100, Role.DOUBTFUL);
    assertNull(farY(List.of(X_KEYS, Y_KEYS), List.of(x, y), List.of(x, not)));
    assertEquals(0x8100, farY(List.of(X_KEYS, Y_KEYS), List.of(x, not), List.of(x, y)));
  }

  @Test
  void anAnswerWithAFarYIsNeverSure() {
    java.util.OptionalInt some = java.util.OptionalInt.of(1);
    assertTrue(new PlayerByTrial.Answer(some, some, by(1), by(1), 1, "", List.of(1)).sure());
    assertFalse(new PlayerByTrial.Answer(some, some, by(1), by(1), 1, "", List.of(1), Set.of(PlayerByTrial.Doubt.FAR_Y), PlayerByTrial.Way.USUAL).sure());
  }

  @Test
  void threeEvenlyApartThatObeyAreAList() {
    List<Tried> cells = List.of(cell(0x8F23, Role.X), cell(0x8F32, Role.X), cell(0x8F41, Role.X), cell(0x8F50, Role.X));
    assertEquals(15, PlayerChoice.list(cells, cells.get(2)));
    assertEquals(0, PlayerChoice.list(List.of(cell(0x8000, Role.X), cell(0x8010, Role.X), cell(0x8035, Role.X)), cell(0x8000, Role.X)));
    assertEquals(0, PlayerChoice.list(List.of(x(0x8000, .8, 20), x(0x8010, .8, 1), x(0x8020, .8, 1)), x(0x8000, .8, 20)));
  }

  @Test
  void inAListBothComeFromTheSameThing() {
    List<Tried> cells = List.of(x(0x8000, .9, 20), cell(0x8010, Role.X), cell(0x8020, Role.X), cell(0x8021, Role.Y));
    PlayerChoice.Pair pair = PlayerChoice.pair(cells, cells.get(0), address -> new Exact(0, 0), NOBODY);
    assertEquals(List.of(0x8020, 0x8021, 16), List.of(pair.x().cell(), pair.y().cell(), pair.size()));
    pair = PlayerChoice.pair(cells.subList(0, 3), cells.get(0), address -> new Exact(0, 0), NOBODY);
    assertEquals(0x8000, pair.x().cell());
    assertNull(pair.y());
  }

  @Test
  void theExactShiftsAreCountedByMomentAndSum() {
    List<Change> changes = List.of(new Change(0x8001, 10, 4, List.of(shift(0, 4, .9))), new Change(0x8001, 20, -8, List.of(shift(3, 1, .3), shift(-4, -8, .9))),
        new Change(0x8001, 30, 4, List.of(shift(0, 5, .9))), new Change(0x8002, 30, 4, List.of(shift(0, 4, .9))));
    assertEquals(new Exact(2, 2), PlayerChoice.exact(changes, 0x8001));
    assertEquals(new Exact(0, 0), PlayerChoice.exact(changes, 0x9000));
  }

  private static ScreenShift shift(int dx, int dy, double score) {
    return new ScreenShift(dx, dy, score, .1, 10, 20);
  }

  private static PlayerChoice.Resolved resolve(Map<Integer, Said> passes) {
    return PlayerChoice.resolve(passes::get);
  }

  @Test
  void moreMomentsAreAskedOnlyWhenSomethingIsMissing() {
    Said both = new Said(1, 2, ""), xAlone = new Said(1, null, "n"), nothing = new Said(null, null, "x");
    assertEquals(new PlayerChoice.Resolved(both, 1, 0), resolve(Map.of(1, both)));
    assertEquals(1, resolve(Map.of(1, xAlone)).again());
    assertEquals(2, resolve(Map.of(1, nothing, 2, new Said(null, null, "C corre mejor pero D obedece mas"))).again());
    assertEquals(new PlayerChoice.Resolved(both, 3, 0), resolve(Map.of(1, xAlone, 3, both)));
    assertEquals(new PlayerChoice.Resolved(xAlone, 1, 0), resolve(Map.of(1, xAlone, 3, new Said(3, null, ""))));
    assertEquals(new PlayerChoice.Resolved(nothing, 0, 0), resolve(Map.of(1, nothing)));
  }

  /** With no X by either list, the longest of them is tried again with more moments, unless that was done already. */
  @Test
  void withNoXTheLongestListIsTriedWithMoreMoments() {
    Said nothing = new Said(null, null, "x"), found = new Said(1, 2, "");
    PlayerChoice.Resolved none = new PlayerChoice.Resolved(nothing, 0, 0);
    assertEquals(2, PlayerChoice.lastTry(none, 5, 0));
    assertEquals(1, PlayerChoice.lastTry(none, 0, 0));
    assertEquals(2, PlayerChoice.lastTry(none, 5, 1), "it was the short one");
    assertEquals(0, PlayerChoice.lastTry(none, 5, 2));
    assertEquals(0, PlayerChoice.lastTry(new PlayerChoice.Resolved(new Said(1, null, ""), 1, 0), 5, 0), "there is an X");
    assertEquals(new PlayerChoice.Resolved(found, 4, 0), PlayerChoice.lastResolved(none, found));
    assertEquals(none, PlayerChoice.lastResolved(none, nothing));
    assertEquals(none, PlayerChoice.lastResolved(none, null));
  }

  /** Each search is made only when the ones before say no X, and only the usual one is sure. */
  @Test
  void theOtherSearchesAreMadeOnlyWithoutAnX() {
    java.util.OptionalInt some = java.util.OptionalInt.of(1), none = java.util.OptionalInt.empty();
    for (PlayerByTrial.Way found : PlayerByTrial.BY_THE_KEYS) {
      List<PlayerByTrial.Way> made = new java.util.ArrayList<>();
      PlayerByTrial.Answer answer = PlayerByTrial.firstWithAnX(way -> {
        made.add(way);
        return new PlayerByTrial.Found(new PlayerByTrial.Answer(way == found ? some : none, none, by(1), by(0), 1, way.name(), List.of(1), Set.of(), way), null);
      }).answer();
      assertEquals(PlayerByTrial.BY_THE_KEYS.subList(0, found.ordinal() + 1), made);
      assertEquals(found, answer.way());
      assertEquals(found == PlayerByTrial.Way.USUAL, answer.sure());
    }
    assertEquals("USUAL", PlayerByTrial.firstWithAnX(way -> new PlayerByTrial.Found(new PlayerByTrial.Answer(none, none, by(0), by(0), 0, way.name(), List.of(), Set.of(), way), null)).answer().note());
  }

  /** Tried without asking the keys, only a whole answer of an X that obeys them stands; and it is not sure. */
  @Test
  void whatWasTriedWithoutTheKeysStandsOnlyWhole() {
    assertTrue(PlayerByTrial.isEnough(withoutTheKeys(true, Set.of())));
    assertFalse(withoutTheKeys(true, Set.of()).sure());
    assertFalse(PlayerByTrial.isEnough(withoutTheKeys(false, Set.of())), "no Y");
    assertFalse(PlayerByTrial.isEnough(withoutTheKeys(true, Set.of(PlayerByTrial.Doubt.HARDLY_OBEYS))), "it may be an enemy");
  }

  private static PlayerByTrial.Answer withoutTheKeys(boolean withY, Set<PlayerByTrial.Doubt> doubts) {
    return new PlayerByTrial.Answer(java.util.OptionalInt.of(1), withY ? java.util.OptionalInt.of(2) : java.util.OptionalInt.empty(), by(1), by(1), 1, "", List.of(1), doubts, PlayerByTrial.Way.BY_ITS_MOVES);
  }

  // ---------------- the Y of last resort ----------------

  private static Tried weakY(int address, double player, double purity, int obeys) {
    return cell(address, Role.Y, player, purity, obeys, 7, 8);
  }

  private static String last(Tried... besidesTheX) {
    List<Tried> cells = new ArrayList<>(List.of(x(0x8000, .9, 20)));
    cells.addAll(List.of(besidesTheX));
    PlayerByTrial.Answer answer = trials(cells.toArray(Tried[]::new)).choose(Set.of());
    return answer.y().isEmpty() ? "none" : String.format("%04X", answer.y().getAsInt()) + (answer.doubts().contains(PlayerByTrial.Doubt.LAST_RESORT) ? " to check" : "");
  }

  /** Bumpy's goes up and down seven pixels in all: too little to pass, and there is no other. */
  @Test
  void withNoYThatPassesTheBestOfThoseNearIsSaidInDoubt() {
    assertEquals("8010 to check", last(weakY(0x8010, 1, .42, 5)));
    assertEquals("8010 to check", last(weakY(0x8010, .8, .5, 5), weakY(0x8020, 1, .3, 5), weakY(0x8018, .7, .5, 5)));
    assertEquals("8020", last(weakY(0x8010, 1, .9, 5), cell(0x8020, Role.Y)), "one that passes is the Y, and no doubt");
  }

  @Test
  void aYOfLastResortIsNearGoesWithThePlayerAndObeysTheKeys() {
    assertEquals("none", last(weakY(0x8041, 1, .4, 5)), "65 bytes away");
    assertEquals("8040 to check", last(weakY(0x8040, 1, .4, 5)));
    assertEquals("none", last(weakY(0x8010, .64, .4, 5)));
    assertEquals("8010 to check", last(weakY(0x8010, .65, .4, 1)));
    assertEquals("none", last(weakY(0x8010, 1, .4, 0)));
    assertEquals("none", last(cell(0x8010, Role.DOUBTFUL)));
  }

  /** What is said of the Y, when that cell moves the drawing just what was added though the game puts it back. */
  private static String just(int address, Tried... besidesTheX) {
    List<Tried> cells = new ArrayList<>(List.of(x(0x8000, .9, 20)));
    cells.addAll(List.of(besidesTheX));
    long[] before = new long[ScreenShift.WORDS], after = new long[ScreenShift.WORDS];
    before[40] = 0x3C7E5A00L;
    after[44] = 0x3C7E5A00L;
    List<CellTrials.Change> changes = new ArrayList<>();
    for (int frame = 0; frame < 8; frame++)
      for (int sum : new int[]{1, -1})
        changes.add(new CellTrials.Change(address, frame, sum, java.util.Collections.singletonList(sum > 0 ? ScreenShift.between(before, after) : ScreenShift.between(after, before))));
    PlayerByTrial.Answer answer = new Trials(PlayerByTrial.Way.USUAL, Map.of(1, new CellTrials.Pass(cells, changes)), List.of()).choose(Set.of());
    assertFalse(answer.sure());
    return answer.y().isEmpty() ? "none" : String.format("%04X %s", answer.y().getAsInt(), answer.doubts());
  }

  @Test
  void oneBesideTheXThatTheGamePutsBackIsNeverSure() {
    assertEquals("8001 [PUT_BACK]", just(0x8001, cell(0x8001, Role.COPY)));
  }

  /** Boid's E65D before the copy E659; Bumpy's AA04, purer than A9FF; and J4's 85CF stays, that obeys the player less than what is asked of a last resort. */
  @Test
  void oneThatWasSeenToBeAYIsBetterThanOneTheGamePutsBack() {
    assertEquals("8010 [LAST_RESORT]", just(0x8001, cell(0x8001, Role.COPY), weakY(0x8010, .9, .15, 5)));
    assertEquals("8001 [PUT_BACK]", just(0x8001, cell(0x8001, Role.COPY), weakY(0x8010, .6, .4, 5)));
    Tried aY = cell(0x8001, Role.Y, .7, .14, 13, 16, 8), farFromThePlayer = cell(0x8001, Role.Y, .41, .3, 13, 16, 8);
    assertEquals("8002 [LAST_RESORT]", just(0x8001, aY, weakY(0x8002, .96, .3, 13)));
    assertEquals("8001 [PUT_BACK]", just(0x8001, aY, weakY(0x8002, .7, .1, 13)));
    assertEquals("8001 [PUT_BACK]", just(0x8001, farFromThePlayer, weakY(0x8002, .9, .3, 13)));
  }

  /** Roland's 5B09 takes few values: enough for one stuck to the X. */
  @Test
  void ofOneStuckToTheXFewerValuesAreAsked() {
    assertTrue(CellTrials.changesEnough(1, 4, 10));
    assertTrue(CellTrials.changesEnough(-2, 4, 10));
    assertFalse(CellTrials.changesEnough(1, 3, 10));
    assertFalse(CellTrials.changesEnough(1, 4, 9));
    assertFalse(CellTrials.changesEnough(3, 7, 10));
    assertTrue(CellTrials.changesEnough(-4, 8, 10));
    assertFalse(CellTrials.changesEnough(5, 100, 100));
  }

  // ---------------- how the cells move ----------------

  private static Trials trials(Tried... cells) {
    return new Trials(PlayerByTrial.Way.USUAL, Map.of(1, new CellTrials.Pass(List.of(cells), List.of())), List.of());
  }

  private static String chosen(Trials trials, Integer... people) {
    PlayerByTrial.Answer answer = trials.choose(Set.of(people));
    return String.format("%04X %04X", answer.x().orElse(0), answer.y().orElse(0)) + (answer.doubts().contains(PlayerByTrial.Doubt.BY_ITS_MOVES) ? " by its moves" : "");
  }

  /** Bear Bovver's: the counters measure better than the player, that is the only one that moves as a person moves it. */
  @Test
  void ofSeveralThatPassTheOnesThatMoveAsAPersonAreChosenFrom() {
    Trials trials = trials(x(0x962F, .9, 20), cell(0x9630, Role.Y), x(0xCBB0, .5, 20), cell(0xCBB1, Role.Y));
    assertTrue(trials.contested());
    assertEquals("962F 9630", chosen(trials));
    assertEquals("CBB0 CBB1 by its moves", chosen(trials, 0xCBB0));
    assertEquals("962F 9630", chosen(trials, 0x1234), "none of them does: as without it");
    assertEquals("962F 9630", chosen(trials, 0x962F, 0xCBB0), "both do: the one that measures better");
    assertFalse(trials.choose(Set.of(0xCBB0)).sure());
  }

  /** Mummy Mummy's: an X alone at first; the longer pass finds one with a Y, that does not move as a person moves it. */
  @Test
  void whatALongerPassWouldHaveSaidCountsAsAnotherChoice() {
    CellTrials.Pass first = new CellTrials.Pass(List.of(x(0x629F, .9, 20)), List.of()),
        longer = new CellTrials.Pass(List.of(x(0x629F, .5, 20), x(0x63A0, .9, 20), cell(0x63A1, Role.Y)), List.of());
    Trials trials = new Trials(PlayerByTrial.Way.USUAL, Map.of(1, first, Trials.WITH_MORE, longer), List.of());
    assertEquals("63A0 63A1", chosen(trials));
    assertEquals("629F 0000 by its moves", chosen(trials, 0x629F));
  }

  @Test
  void theOnlyOneThatPassesIsNotLeftOutByHowItMoves() {
    Trials trials = trials(x(0x962F, .9, 20), cell(0x9630, Role.Y));
    assertFalse(trials.contested());
    assertEquals("962F 9630", chosen(trials, 0x1234));
    assertTrue(trials.choose(Set.of(0x1234)).sure());
  }

  private static Tried copied(int address, double purity) {
    return new Tried(address, Role.X, 8, 1, 1, 100, purity, 20, 24, true);
  }

  /** Mummy Mummy's: where he will be, written and copied to where he is, moves him cleaner when changed in between. */
  @Test
  void theOneThatIsACopyAsTheFrameBeginsIsLeftForAnotherThatIsNot() {
    assertEquals("629F 62A0", chosen(trials(copied(0x62A1, .9), x(0x629F, .67, 20), cell(0x62A0, Role.Y)), 0x62A1, 0x629F));
    assertEquals("62A1 62A0", chosen(trials(copied(0x62A1, .9), copied(0x62A5, .6), cell(0x62A0, Role.Y))), "all are: the best of them");
  }

  private static Trials trialsOf(List<KeyedCell> keyed, Tried... cells) {
    return new Trials(PlayerByTrial.Way.USUAL, Map.of(1, new CellTrials.Pass(List.of(cells), List.of())), keyed);
  }

  /** Bewarehouse's: a thing goes on by itself, faster when no key is pressed, so letting go of them changes it more than the player. */
  @Test
  void theOneAKeyTakesUpAndAnotherDownIsChosenBeforeOneTheyOnlyTakeOneWay() {
    KeyedCell player = keyedBy(0xE973, 1, 66, 2, 136), oneWay = keyedBy(0xE96F, 1, 147, -1, 0);
    Tried[] cells = {x(0xE973, .5, 9), x(0xE96F, .4, 20), cell(0xE977, Role.Y)};
    assertEquals("E96F E977", chosen(trialsOf(List.of(), cells)));
    assertEquals("E973 E977", chosen(trialsOf(List.of(player, oneWay), cells)));
    assertEquals("E973 E977", chosen(trialsOf(List.of(player, oneWay), cells), 0xE96F), "nor how it moves brings the other back");
    assertEquals("E96F E977", chosen(trialsOf(List.of(oneWay), cells)), "none goes both ways: as without it");
    assertEquals("E96F 0000", chosen(trialsOf(List.of(player, oneWay), x(0xE96F, .4, 20))), "the only one that passes stays");
  }

  // ---------------- an X that is the player only part of the time ----------------

  private static Tried partly(int address, Role role, double player, int obeys) {
    return cell(address, role, player, .6, obeys, 100, 24);
  }

  /** Castle Capers': he goes from one thing to another, and each is him half of the time. */
  @Test
  void anXThatIsThePlayerMoreThanHalfOfTheTimeIsSaidInDoubt() {
    PlayerByTrial.Answer answer = trials(partly(0x8F41, Role.X, .32, 9), partly(0x8F50, Role.X, .57, 14), partly(0x8F5F, Role.X, .33, 11),
        partly(0x8F40, Role.Y, .35, 5), partly(0x8F4F, Role.Y, .5, 5), partly(0x8F5E, Role.Y, .3, 5)).choose(Set.of());
    assertEquals("8F50 8F4F", String.format("%04X %04X", answer.x().orElse(0), answer.y().orElse(0)));
    assertTrue(answer.doubts().contains(PlayerByTrial.Doubt.PARTLY_THE_PLAYER));
    assertFalse(answer.sure());
    assertEquals(List.of(), answer.passed(), "none passed");
  }

  @Test
  void anXThatIsThePlayerLessThanHalfOfTheTimeOrHardlyObeysIsNotSaid() {
    assertEquals("0000 0000", chosen(trials(partly(0x8F50, Role.X, .49, 20))));
    assertEquals("0000 0000", chosen(trials(partly(0x8F50, Role.X, .69, 7))));
  }

  @Test
  void oneThatPassesIsAsSureWithAnotherThatDoesNotBesideIt() {
    PlayerByTrial.Answer answer = trials(x(0x9000, .9, 20), cell(0x9001, Role.Y), partly(0xA000, Role.X, .6, 20)).choose(Set.of());
    assertEquals(0x9000, answer.x().orElse(0));
    assertTrue(answer.sure());
  }

  /** Castle Capers': with few moments the Y seen was of another thing. */
  @Test
  void anXThatIsThePlayerPartOfTheTimeIsOnlySaidWithMoreMoments() {
    Said partly = new Said(0x8F5F, 0x8F63, "", true, false, null, true), more = new Said(0x8F50, 0x8F4F, "", true, false, null, true), nothing = new Said(null, null, "ninguna");
    assertEquals(new PlayerChoice.Resolved(partly, 1, 1), resolve(Map.of(1, partly)), "asks for them");
    assertEquals(new PlayerChoice.Resolved(more, 3, 0), resolve(Map.of(1, partly, 3, more)));
    assertEquals(new PlayerChoice.Resolved(nothing, 0, 0), resolve(Map.of(1, partly, 3, nothing)), "it is not said when they do not");
  }

  /** Funky Fungus': an enemy passes, and he does not for little. */
  @Test
  void oneThatPassesIsChosenBeforeOneThatDoesNotUnlessItHardlyObeysTheKeys() {
    Tried partly = partly(0x8CF2, Role.X, .65, 15), y = partly(0x8CF1, Role.Y, .66, 11);
    assertEquals("8CF2 8CF1", chosen(trials(partly, y, x(0xA000, .86, 2))));
    assertEquals(0xA000, trials(partly, y, x(0xA000, .2, 8)).choose(Set.of()).x().orElse(0));
  }

  /** Lode Runner's: the first search has the copy the game works on, part of the time his, and the third the place he is at. */
  @Test
  void anXInDoubtOfBeingThePlayerDoesNotEndTheSearches() {
    java.util.OptionalInt none = java.util.OptionalInt.empty();
    java.util.function.BiFunction<PlayerByTrial.Way, Boolean, PlayerByTrial.Found> found = (way, partly) -> new PlayerByTrial.Found(new PlayerByTrial.Answer(java.util.OptionalInt.of(way.ordinal()),
        none, by(1), by(0), 1, way.name(), List.of(), partly ? Set.of(PlayerByTrial.Doubt.PARTLY_THE_PLAYER) : Set.of(), way), null);
    assertEquals("BY_LABEL", PlayerByTrial.firstWithAnX(way -> found.apply(way, way != PlayerByTrial.Way.BY_LABEL)).answer().note());
    assertEquals("USUAL", PlayerByTrial.firstWithAnX(way -> found.apply(way, true)).answer().note(), "all are: the first of them");
  }

  // ---------------- a Y that no key was seen to move ----------------

  /** Colin the Cleaner's: the variables of a BASIC game, six bytes apart, and the row goes by what he falls and not by a key. */
  @Test
  void theNearestThatChangeAndWereNotTriedAreTriedAsYWithinALimit() {
    List<CellsToTry.Changing> changing = new ArrayList<>(List.of(new CellsToTry.Changing(0xA1FF, 20, 90, 90), new CellsToTry.Changing(0xA207, 20, 90, 90),
        new CellsToTry.Changing(0xA204, 7, 90, 90), new CellsToTry.Changing(0xA206, 20, 9, 9), new CellsToTry.Changing(0xA203, 20, 90, 44),
        new CellsToTry.Changing(0xA202, 20, 90, 90), new CellsToTry.Changing(0xA246, 20, 90, 90), new CellsToTry.Changing(0xA205, 20, 90, 90)));
    assertArrayEquals(new int[]{0xA207, 0xA1FF}, CellsToTry.near(0xA205, changing, Set.of(0xA202)));
    for (int away = 7; away < 40; away++)
      changing.add(new CellsToTry.Changing(0xA205 + away, 20, 90, 90));
    assertEquals(8, CellsToTry.near(0xA205, changing, Set.of()).length);
  }

  private static String withThoseNear(Trials trials, Tried... near) {
    trials.tried(new CellTrials.Pass(List.of(near), List.of()));
    PlayerByTrial.Answer answer = trials.choose(Set.of());
    return String.format("%04X %04X %s", answer.x().orElse(0), answer.y().orElse(0), answer.doubts());
  }

  @Test
  void theNearestOfThoseThatPassesIsTheYInDoubt() {
    assertEquals("A205 A1FF [BY_NO_KEY]", withThoseNear(trials(x(0xA205, .75, 20)), cell(0xA207, Role.COPY), cell(0xA1FF, Role.Y), cell(0xA1F0, Role.Y)));
    assertEquals("A205 0000 []", withThoseNear(trials(x(0xA205, .75, 20)), cell(0xA207, Role.COPY), cell(0xA1FF, Role.Y, .6, .8, 20, 100, 8), x(0xA210, .9, 20)));
  }

  // ---------------- the Y of the same thing ----------------

  /** Big Javi's: the player goes from one thing of the list to another, and no Y is his long enough but one that is of another thing. */
  @Test
  void inAListTheYIsAsFarFromTheXAsInTheOthers() {
    Trials trials = trials(cell(0x8F41, Role.X, .75, .67, 8, 218, 8), cell(0x8F50, Role.X, .54, .66, 9, 219, 8), cell(0x8F23, Role.X, .69, .69, 9, 212, 8),
        cell(0x8F4F, Role.Y, .94, .79, 4, 94, 8), cell(0x8F40, Role.Y, .32, .94, 5, 102, 8), cell(0x8F22, Role.Y, .2, .89, 6, 91, 8));
    assertEquals("8F41 8F40", chosen(trials));
    assertFalse(trials.choose(Set.of()).sure());
  }

  /** Bubble Monkey's: its own said it was a copy, but the things of three others say where the Y is. */
  @Test
  void threeOthersSayWhereTheYIsThoughItsOwnDoesNot() {
    Tried x = cell(0x8F32, Role.X, .7, .85, 4, 29, 8), own = cell(0x8F31, Role.COPY, -1, 0, 4, 0, 8), second = cell(0x8F41, Role.X, .43, .9, 7, 29, 8), its = cell(0x8F40, Role.Y, 1, .6, 5, 48, 8),
        third = cell(0x8F50, Role.X, .26, .9, 9, 29, 8), itsOwn = cell(0x8F4F, Role.Y, 1, .68, 5, 50, 8), fourth = cell(0x8F23, Role.X, .14, 1, 2, 29, 8), ofIt = cell(0x8F22, Role.Y, .8, .71, 0, 45, 8);
    assertEquals("8F32 8F31", chosen(trials(x, own, second, its, third, itsOwn, fourth, ofIt)));
    assertEquals("8F32 8F40", chosen(trials(x, own, second, its, fourth, ofIt)), "two do not, when its own was not seen to be one");
  }

  /** Binary's: two things are enough when its own was seen to be a Y; and it is not sure, as it was with the wrong one. */
  @Test
  void twoThingsAgreeOnWhereTheYIs() {
    Trials trials = trials(cell(0x986C, Role.X, .78, .7, 16, 81, 8), cell(0x985D, Role.X, .5, .73, 9, 81, 8), cell(0x986B, Role.Y, .39, .9, 9, 120, 8), cell(0x985C, Role.Y, .8, .79, 6, 106, 8));
    assertEquals("986C 986B", chosen(trials));
    assertFalse(trials.choose(Set.of()).sure());
  }

  /** The Y that was chosen already is as sure as it was, and one alone, or things with nothing at one same distance, say nothing. */
  @Test
  void theRestIsAsItWas() {
    Tried x = cell(0x9000, Role.X), y = cell(0x9001, Role.Y), otherX = cell(0x9020, Role.X, .3, .8, 20, 100, 8), otherY = cell(0x9021, Role.Y, .3, .8, 20, 100, 8);
    assertEquals("9000 9001", chosen(trials(x, y, otherX, otherY)));
    assertTrue(trials(x, y, otherX, otherY).choose(Set.of()).sure());
    assertEquals("9000 9001", chosen(trials(x, y, otherX, cell(0x9028, Role.Y, .3, .8, 20, 100, 8))));
    assertEquals("9000 9001", chosen(trials(x, y, otherX, cell(0x9003, Role.Y, .3, .2, 20, 100, 8), cell(0x9023, Role.Y, .3, .2, 20, 100, 8))), "seldom moved just by them: a jump");
  }

  /** The Snowman's: where the player was moves as a person moves it, and where he is was taken for one of a table; but this one obeys the keys twice as much. */
  @Test
  void howTheyMoveDoesNotLeaveOutOneThatObeysTheKeysMuchMore() {
    Trials trials = trials(x(0x6FB7, .46, 10), cell(0x6FB4, Role.Y), x(0x6FB3, .34, 20));
    assertEquals("6FB3 6FB4", chosen(trials, 0x6FB7));
    Trials alike = trials(x(0xBA02, .3, 19), x(0xBA00, .28, 13));
    assertEquals("BA00 0000 by its moves", chosen(alike, 0xBA00), "Kong's: not by so little");
  }

  /** Comando Quatro's: the only one that passed, though it did something else in 2 of the 24 moments the keys were let go. */
  @Test
  void oneThatHardlyObeysTheKeysIsNeverSure() {
    PlayerByTrial.Answer hardly = trials(x(0xBEA7, .88, 2), cell(0xBEA8, Role.Y)).choose(Set.of());
    assertEquals(0xBEA7, hardly.x().getAsInt());
    assertEquals(Set.of(PlayerByTrial.Doubt.HARDLY_OBEYS), hardly.doubts());
    assertFalse(hardly.sure());
    assertTrue(trials(x(0xBEA7, .88, 8), cell(0xBEA8, Role.Y)).choose(Set.of()).sure());
  }

  /** Brick Rick's: there was no memory to play it whole, and the answer already found was lost with it. */
  @Test
  void withNoMemoryToTellHowTheyMoveItIsChosenWithoutIt() {
    assertEquals(Set.of(), PlayerByTrial.orNobody(() -> {
      throw new OutOfMemoryError("Java heap space");
    }));
    assertEquals(Set.of(0x8000), PlayerByTrial.orNobody(() -> Set.of(0x8000)));
  }

  @Test
  void ofSeveralYsTheOneThatMovesAsAPersonIsTakenThoughAnotherIsNearer() {
    Trials trials = trials(x(0x8000, .9, 20), cell(0x8001, Role.Y), cell(0x8010, Role.Y));
    assertEquals("8000 8001", chosen(trials));
    assertEquals("8000 8010 by its moves", chosen(trials, 0x8010));
  }

  @Test
  void oneOfAListIsNeverSure() {
    Trials alone = trials(cell(0x8000, Role.X), cell(0x8001, Role.Y));
    assertTrue(alone.choose(Set.of()).sure());
    Tried x = cell(0x8F2E, Role.X), second = cell(0x8F3D, Role.X, .3, .8, 100, 100, 8), third = cell(0x8F4C, Role.X, .3, .8, 100, 100, 8);
    PlayerByTrial.Answer listed = trials(x, second, third, cell(0x8F2F, Role.Y)).choose(Set.of());
    assertEquals(List.of(0x8F2E), listed.passed());
    assertEquals(Set.of(PlayerByTrial.Doubt.IN_A_LIST), listed.doubts());
    assertFalse(listed.sure());
  }

  // ---------------- where it is drawn ----------------

  @Test
  void theDrawingMovedSaysWhereItWas() {
    long[] here = drawn(blank(), 80, 40, 1);
    assertEquals(new CellTrials.Sight(8, true, 10, 80, 16), sight(here, drawn(blank(), 88, 40, 1), 1));
    assertEquals(new CellTrials.Sight(1, true, 10, 80, 16), sight(here, drawn(blank(), 72, 40, 1), -8));
    assertEquals(new CellTrials.Sight(-1, false, 10, 40, 16), sight(here, drawn(blank(), 80, 36, 1), 4));
    long[] elsewhere = drawn(blank(), 88, 40, 1);
    elsewhere[150 * 4] = 0xF0F0L;
    assertEquals(new CellTrials.Sight(8, true, 10, 80, 16), sight(here, elsewhere, 1), "what else changed does not count");
    assertNull(sight(here, blank(), 1), "gone, it was not moved");
  }

  private static CellTrials.Sight sight(long[] before, long[] after, int sum) {
    return CellTrials.sight(ScreenShift.between(before, after), before, after, sum, 10);
  }

  @Test
  void whereItIsDrawnForAValueOfZeroIsTheMiddleOfWhatWasSeen() {
    List<CellTrials.Sight> seen = List.of(new CellTrials.Sight(8, false, 13, 96, 16), new CellTrials.Sight(8, false, 12, 88, 16), new CellTrials.Sight(8, false, 12, 96, 15),
        new CellTrials.Sight(8, true, 12, 5, 16), new CellTrials.Sight(2, false, 12, 5, 16));
    assertEquals(new DrawnAt(8, -8, 16), CellTrials.drawnAt(8, false, seen));
    assertEquals(new DrawnAt(8, 0, 0), CellTrials.drawnAt(8, false, seen.subList(0, 2)), "too few to say");
  }

  /** The player's own cells, known by a copy of them: each has to be seen to take him its way. */
  @Test
  void twoCellsGivenAreThePlayerOnlyWhenBothAreSeenToBe() {
    java.util.OptionalInt y = java.util.OptionalInt.of(0x699A), none = java.util.OptionalInt.empty();
    Tried down = cell(0x699A, Role.Y, .9, .9, 20, 100, 8), copy = cell(0x699A, Role.COPY);
    assertEquals(Set.of(), PlayerByTrial.ofThese(0x6999, y, pass(x(0x6999, .9, 20), down)));
    assertEquals(Set.of(PlayerByTrial.Doubt.HARDLY_OBEYS), PlayerByTrial.ofThese(0x6999, y, pass(x(0x6999, .9, 2), down)));
    assertNull(PlayerByTrial.ofThese(0x6999, y, pass(x(0x6999, .9, 20), copy)));
    assertNull(PlayerByTrial.ofThese(0x6999, y, pass(cell(0x6999, Role.COPY), down)));
    assertEquals(Set.of(), PlayerByTrial.ofThese(0x6999, none, pass(x(0x6999, .9, 20))));
    assertEquals(Set.of(), PlayerByTrial.ofThese(0x6999, java.util.OptionalInt.of(0x6999), pass(cell(0x6999, Role.BOTH, .9, .9, 20, 100, 8))));
  }

  private static CellTrials.Pass pass(Tried... cells) {
    return new CellTrials.Pass(List.of(cells), List.of(), Map.of(), Map.of(), Map.of());
  }

  // ---------------- a list of recordings ----------------

  @Test
  void anAnswerIsComparedWithTheOneBefore() {
    PlayersOfAList.Told told = PlayersOfAList.Told.of(new PlayerByTrial.Answer(java.util.OptionalInt.of(0x5B98), java.util.OptionalInt.empty(), by(8), by(0), 1, "sin Y", List.of(0x5B98)));
    assertEquals("same", told.against("a\tb\t7000\t5B98\t-\t5B98".split("\t")));
    assertEquals("DIFFERENT: Y was 5B99 passed were 5B98 6000", told.against("a\tb\t7000\t5B98\t5B99\t5B98 6000".split("\t")));
    assertEquals("", told.against("a\tb\t7000".split("\t")));
  }

  /** Seen to move by that step, but not where. */
  private static DrawnAt by(double step) {
    return new DrawnAt(step, 0, 0);
  }
}
