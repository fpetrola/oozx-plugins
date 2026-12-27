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
package com.fpetrola.z80.scenario;

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.HumanMoves;
import com.fpetrola.z80.method.techniques.HumanPlace;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.function.IntUnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A person holds a key as long as they please and rests as long as they please: the column they walk
 * takes stretches of many lengths, seldom the last one again, and rests of many lengths. A guardian
 * patrols the same stretch over and over, a counter never rests, and what chases the player goes where
 * he went, as human as he is, but four of them in a table one after the other.
 */
class HumanMovesTest {
  private static final int X = 0x9000, GUARDIAN = 0x9001, COUNTER = 0x9002, CHASERS = 0x9100, EVERY_TICK = 0x5C00, CHASER_SIZE = 4, CHASER_SLOTS = 4;

  @Test
  void onlyThePlaceAPersonWalksMovesLikeAPerson() {
    com.fpetrola.z80.method.Technique.Result result = new HumanMoves().run(Capture.ofTimeline(theGame()), Blackboard.EMPTY);
    assertEquals(List.of("9000"), result.facts().stream().filter(f -> f.type().equals("human_moves")).map(Fact::key).toList());
    assertEquals(List.of("9100", "9104", "9108", "910C"), result.facts().stream().filter(f -> f.type().equals("human_in_a_table")).map(Fact::key).toList());
    assertEquals(Set.of(X), HumanMoves.cells(theGame()));
    assertEquals(CHASER_SLOTS, result.data().get("in tables"), "what chases the player moves as humanly as he does, but in a table");
  }

  @Test
  void leavingTheRoomByOneSideAndComingInByTheOtherIsNoStep() {
    // the column goes 0 to 27, and only the menu took it out of there -Draconus-
    int[] column = walked(6, 20, 0, 27, 0), menu = column.clone();
    menu[0] = 200;
    assertEquals(itsMoves(column), itsMoves(menu));
  }

  @Test
  void aLongStepIsStillAStep() {
    int[] column = walked(7, 20, 0, 28, 0);
    assertEquals(itsMoves(column), itsMoves(Arrays.stream(column).map(at -> at * 8).toArray()));
  }

  @Test
  void whatIsLeastToBeForetoldComesFirst() {
    Map<Integer, Double> cells = HumanMoves.byHowUnpredictable(theGame());
    List<Integer> order = List.copyOf(cells.keySet());
    assertEquals(order.size() - 1, order.indexOf(GUARDIAN), "the guardian goes the same way over and over");
    assertEquals(-1, order.indexOf(COUNTER), "the counter never turns nor rests");
    assertTrue(cells.get(X) > 2 * cells.get(GUARDIAN));
  }

  @Test
  void goingOneWayOnlyIsAsHumanAsGoingBack() {
    int[] right = walked(8, 200, 0, 250, 1);
    assertTrue(howUnpredictable(right) > 2 * howUnpredictable(patrol(70, 1)));
  }

  @Test
  void aSlowWalkIsAWalk() {
    // a step every twelve ticks: only a rest far longer than that ends a stretch
    int[] walked = walked(9, 60, 0, 250, 0), slow = new int[8000];
    for (int tick = 0; tick < slow.length; tick++)
      slow[tick] = walked[tick / 12];
    assertTrue(howUnpredictable(slow) > 2 * howUnpredictable(patrol(5, 12)));
  }

  @Test
  void aColumnKeptWithItsRowMovesAsTheColumn() {
    // it goes up and down on its own as he walks
    int[] column = walked(10, 20, 0, 31, 0), row = patrol(6, 3);
    HumanPlace both = placeOf(X, places(tick -> new int[] {column[tick] + 32 * (row[tick] - 20)}));
    assertEquals("column of a row and column", both.reading());
    assertEquals(howUnpredictable(column), both.score(), 0.4);
  }

  @Test
  void aRowKeptWithAColumnThatPatrolsMovesAsTheRow() {
    int[] row = walked(12, 6, 0, 7, 0), column = patrol(6, 25);
    assertEquals("row of a row and column", placeOf(X, places(tick -> new int[] {column[tick] - 20 + 32 * row[tick]})).reading());
  }

  @Test
  void whatIsNoTwoInOneIsReadAsItIs() {
    assertEquals("plain", placeOf(X, HumanMoves.places(played(walked(6, 20, 0, 27, 0)))).reading());
  }

  @Test
  void aPointerToTheScreenMovesAsTheLineItPointsTo() {
    int[] line = walked(13, 40, 0, 191, 0);
    HumanPlace high = placeOf(X + 1, places(tick -> new int[] {(line[tick] & 56) << 2 | 5, 64 | line[tick] >> 3 & 24 | line[tick] & 7}));
    assertEquals("line of a pointer to the screen", high.reading());
    assertEquals(howUnpredictable(line), high.score(), 0.4);
  }

  @Test
  void copiesOfOneAnotherHaveOneRank() {
    int[] column = walked(14, 30, 0, 100, 0), other = walked(15, 30, 0, 100, 0);
    List<HumanPlace> places = places(tick -> new int[] {column[tick], column[Math.max(0, tick - 7)] + 50, other[tick]});
    assertEquals(placeOf(X, places).rank(), placeOf(X + 1, places).rank());
    assertTrue(placeOf(X + 2, places).rank() != placeOf(X, places).rank(), "another person's moves are no copy");
    assertEquals(Set.of(1, 2), Set.copyOf(places.stream().map(HumanPlace::rank).toList()));
  }

  @Test
  void whatTakesValuesAtRandomIsNoWalk() {
    Random random = new Random(16);
    int[] noise = random.ints(8000, 0, 256).toArray();
    assertTrue(howUnpredictable(noise) < 0.5, "never three steps alike in a row");
    assertTrue(howUnpredictable(walked(17, 20, 0, 250, 0)) > HumanPlace.HUMAN);
  }

  @Test
  void aRecordThatChangesRowsIsFollowedByItsLabel() {
    // four records of six cells: label, two that never matter, the column, the row, a drawing; every so often two change rows
    int[] column = walked(18, 40, 0, 240, 0), row = walked(19, 15, 0, 100, 0);
    int[][] rows = new int[8000][24];
    int[] order = {0, 1, 2, 3};
    Random random = new Random(20);
    for (int tick = 0; tick < rows.length; tick++) {
      if (tick % 9 == 8) {
        int one = random.nextInt(3), its = order[one];
        order[one] = order[one + 1];
        order[one + 1] = its;
      }
      for (int at = 0; at < order.length; at++) {
        int who = order[at];
        int[] record = who == 0 ? new int[] {0, 7, 9, column[tick], row[tick], tick / 3 % 4}
            : new int[] {who, 7 + who, 9 + who, 100 + patrol(10 * who, 1)[tick % 200], 30 * who, 40 + tick / 5 % 4};
        System.arraycopy(record, 0, rows[tick], at * 6, 6);
      }
    }
    Timeline played = played(tick -> rows[tick]);
    HumanPlace first = HumanMoves.places(played).get(0);
    HumanPlace.InRecord where = assertInstanceOf(HumanPlace.InRecord.class, first.where());
    assertEquals(List.of(X, 6, 4, 0), List.of(where.start(), where.length(), where.rows(), where.label()));
    assertEquals(Set.of(3, 4), Set.of(where.offset(), where.y()));
    int last = rows.length - 1;
    IntUnaryOperator memory = address -> rows[last][address - X];
    int its = where.address(memory);
    assertEquals(where.offset() == 3 ? column[last] : row[last], memory.applyAsInt(its));
    assertEquals(where.offset() == 3 ? row[last] : column[last], memory.applyAsInt(where.addressOfY(memory)));
    assertEquals(HumanPlace.Where.NOWHERE, where.address(address -> 0), "with the label in every row, which one is it");
    assertTrue(HumanMoves.byHowUnpredictable(played).keySet().stream().allMatch(cell -> cell >= X && cell < X + 24), "told by cells, the table's are as they are");
  }

  @Test
  void aPlaceInACellIsAlwaysThere() {
    assertEquals(X, placeOf(X, HumanMoves.places(theGame())).where().address(address -> 0));
    assertEquals(List.of(), HumanMoves.places(null));
    assertEquals(Map.of(), HumanMoves.byHowUnpredictable(null));
  }

  private static HumanPlace placeOf(int cell, List<HumanPlace> places) {
    return places.stream().filter(place -> place.where().equals(new HumanPlace.Cell(cell))).findFirst().orElseThrow();
  }

  private static List<HumanPlace> places(IntFunction<int[]> cellsFromX) {
    return HumanMoves.places(played(cellsFromX));
  }

  /** a game of 8000 ticks where these are the cells from X on. */
  private static Timeline played(IntFunction<int[]> cellsFromX) {
    int[] memory = new int[0x10000];
    System.arraycopy(cellsFromX.apply(0), 0, memory, X, cellsFromX.apply(0).length);
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 8000; tick++) {
      int[] now = cellsFromX.apply(tick);
      System.arraycopy(now, 0, memory, X, now.length);
      memory[EVERY_TICK] = tick & 1;
      builder.sample(0, tick, address -> memory[address]);
    }
    return builder.build();
  }

  private static double howUnpredictable(int[] values) {
    return HumanMoves.byHowUnpredictable(played(values)).get(X);
  }

  /** from 20 to so much further and back, a step every so many ticks. */
  private static int[] patrol(int far, int every) {
    int[] values = new int[8000];
    for (int tick = 0; tick < values.length; tick++)
      values[tick] = 20 + Math.abs(tick / every % (2 * far) - far);
    return values;
  }

  /** what is said of how those values move, which has to be as a person moves. */
  private static String itsMoves(int[] values) {
    return new HumanMoves().run(Capture.ofTimeline(played(values)), Blackboard.EMPTY).facts().stream().filter(f -> f.type().equals("human_moves")).findFirst().orElseThrow().proof().reason();
  }

  /**
   * 8000 ticks of a column a person walks for as long as they please, up to the longest, and rests between: from one side of
   * the room to the other, and on into the next one.
   *
   * @param only the one way they go, 0 for any
   */
  private static int[] walked(long seed, int longest, int first, int last, int only) {
    Random random = new Random(seed);
    int[] values = new int[8000];
    int holding = 0, resting = 0, way = 1, at = (first + last) / 2;
    for (int tick = 0; tick < values.length; tick++) {
      if (holding > 0) {
        holding--;
        at = first + Math.floorMod(at + way - first, last - first + 1);
      } else if (resting > 0)
        resting--;
      else {
        holding = 1 + random.nextInt(longest);
        resting = random.nextInt(41);
        way = only != 0 ? only : random.nextBoolean() ? 1 : -1;
      }
      values[tick] = at;
    }
    return values;
  }

  private static Timeline played(int[] values) {
    int[] memory = new int[0x10000];
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < values.length; tick++) {
      memory[X] = values[tick];
      memory[COUNTER] = tick & 0xFF;
      builder.sample(0, tick, address -> memory[address]);
    }
    return builder.build();
  }

  /**
   * 8000 ticks. The person holds right or left for 1 to 60 ticks and rests 0 to 40 between, the column
   * stepping by 2 inside 4..230; four chasers in a table go where the player was 5, 10, 15 and 20 ticks
   * before. The guardian walks 20 to 90 and back, the counter steps every tick.
   */
  private static Timeline theGame() {
    int[] memory = new int[0x10000];
    memory[X] = 100;
    memory[GUARDIAN] = 20;
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    long seed = 12345;
    int holding = 0, resting = 0, way = 1, guardianWay = 1;
    int[] was = new int[8000];
    for (int tick = 0; tick < 8000; tick++) {
      seed = seed * 6364136223846793005L + 1442695040888963407L;
      int chance = (int) (seed >>> 33);
      long keys = 0;
      if (holding > 0) {
        holding--;
        keys = way > 0 ? 1 : 2;
        memory[X] = Math.max(4, Math.min(230, memory[X] + 2 * way));
        if (holding == 0)
          resting = chance % 41;
      } else if (resting > 0)
        resting--;
      else {
        holding = 1 + chance % 60;
        way = chance / 60 % 2 == 0 ? 1 : -1;
      }
      was[tick] = memory[X];
      for (int chaser = 0; chaser < CHASER_SLOTS; chaser++)
        memory[CHASERS + chaser * CHASER_SIZE] = was[Math.max(0, tick - 5 * (chaser + 1))];
      if (memory[GUARDIAN] == 20 || memory[GUARDIAN] == 90)
        guardianWay = memory[GUARDIAN] == 20 ? 1 : -1;
      memory[GUARDIAN] += guardianWay;
      memory[COUNTER] = memory[COUNTER] + 1 & 0xFF;
      builder.sample(keys, tick, address -> memory[address]);
    }
    return builder.build();
  }
}
