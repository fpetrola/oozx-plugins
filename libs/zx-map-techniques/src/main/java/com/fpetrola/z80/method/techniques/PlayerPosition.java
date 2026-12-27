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
package com.fpetrola.z80.method.techniques;

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Decl;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Knob;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.Screen.Line;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * WHERE THE PLAYER IS KEPT: of the pairs the screen follows, the one the keys govern. Its column
 * cell is the X and its row cell the Y, each with how it is read; the Y comes with the pair even
 * when nobody jumped in the recording. Governed means walked: a column one key sends one way and another the
 * other. What a key only sets going is something the player throws -Exolon's shots start with fire-,
 * and counts only where nothing on the screen is walked. Of two pairs where one only repeats the other a tick behind -where it means to go and where it is- the one the screen follows soonest is the player's, and the other is not a second thing. Two pairs governed alike are two players, or something that
 * follows the player, and then nothing is said for sure; but a pair the screen does not follow in
 * every change is no rival of one it does -Chuckie Egg's place pushed on the stack as he is drawn,
 * which holds other words at times-. With no pair the keys govern, or a column in no pair they walk far
 * more than any pair, that column and the row they govern most are where he is, not for sure: Rick
 * Dangerous is not drawn at every step; nor is a pair, when a column in none that moves as a person moves
 * it ({@link HumanMoves}) is walked far more -in Jack the Nipper II a pair the keys barely nudge stood
 * alone-. When some column moves as a person does, the player is for sure only if his does, and only such
 * pairs are his rivals: a bird in Three Weeks in Paradise follows Wally as irregularly as a person, while
 * Wally walks the same stretches over and over, and the keys govern Wally far more.
 * A column whose drawing always touches the player's is his place kept another way, and no rival.
 */
public final class PlayerPosition implements Technique {
  private static final Decl DECL = Decl.phase(7)
      .name("player position")
      .says("of the pairs the screen follows in every change, the one the keys govern is where the player is")
      .witness("jsw", "85D3 with 85CF, governed 0.73 against 0.01 for the next pair; Dynamite Dan C873 with C872, 0.89 against 0")
      .knob(Knob.of("clear.of.the.next", 2, "how many times more governed than the next pair the player's has"
          + " to be: measured 50 times and more; closer than twice, they are told apart by nothing"))
      .frozenIn("CoordinatesTest");

  /** the cells the keys say keep the player -{@link PlayerByKeys}-, -1 while they say none. */
  private final int keysX, keysY;

  public PlayerPosition() {
    this(-1, -1);
  }

  /**
   * Knowing besides which cells the keys say keep the player: of a cell and its copy -one only repeats the other-,
   * the keys' one, whether the screen pairs it or not. The screen alone takes the one it follows soonest, which may be the working copy
   * of the routine that draws -Three Weeks in Paradise's 6CBF, that holds another figure's place as it is drawn-;
   * the keys follow what the player's place is made from. Nothing changes while they say none, nor between pairs
   * that are not one thing: the one first may be where he means to go -Sir Fred, Abu Simbel-.
   */
  public PlayerPosition(int keysX, int keysY) {
    this.keysX = keysX;
    this.keysY = keysY;
  }

  /**
   * the cell the keys say instead of the one chosen when one only repeats the other: the screen may pair only the
   * copy -Three Weeks in Paradise's 6CBF, never 6CB6-; the cell chosen when they say none, or another thing.
   */
  private static int byTheKeys(Blackboard board, int chosen, int keys) {
    if (keys < 0 || keys == chosen)
      return chosen;
    for (Fact copy : board.ofType("copy_of"))
      if (copy.proof().holds() && (copy.lo() == chosen && copy.proof().evidence().get("source").equals(keys)
          || copy.lo() == keys && copy.proof().evidence().get("source").equals(chosen)))
        return keys;
    return chosen;
  }

  public Decl decl() {
    return DECL;
  }

  /** Where the board says the player is kept: the two cells, and the box of the screen their values name. */
  public interface Kept {
    int xCell();

    int yCell();

    /** column, columns wide, row and rows high, for what the two cells hold, as {@link #trail} reads them. */
    int[] box(int x, int y);

    /** the column cell's values tick by tick, or the row cell's, as they are read as a place. */
    int[] trail(Timeline timeline, boolean ofTheRow);

    /** the box, as {@link #box}, for what the two cells hold now in the memory given. */
    default int[] boxIn(java.util.function.IntUnaryOperator memory) {
      return box(memory.applyAsInt(xCell()) & 0xff, memory.applyAsInt(yCell()) & 0xff);
    }
  }

  /** What the board says of where the player is kept; null while it says nothing. */
  public static Kept keptOn(Blackboard board) {
    List<Fact> xs = board.ofType("player_x"), ys = board.ofType("player_y");
    if (xs.isEmpty() || ys.isEmpty())
      return null;
    if (xs.get(0).proof().evidence().get(PlaceInAMap.class.getSimpleName()) instanceof PlaceInAMap place)
      return place;
    int xCell = xs.get(0).lo(), yCell = ys.get(0).lo();
    Line column = lineOf(board, "screen_column", xCell), row = lineOf(board, "screen_row", yCell);
    return new Kept() {
      public int xCell() {
        return xCell;
      }

      public int yCell() {
        return yCell;
      }

      public int[] box(int x, int y) {
        return new int[]{column.at(x), column.size(), row.at(y), row.size()};
      }

      public int[] trail(Timeline timeline, boolean ofTheRow) {
        return ofTheRow ? row.trail(timeline, yCell) : column.trail(timeline, xCell);
      }

      public int[] boxIn(java.util.function.IntUnaryOperator memory) {
        return box(column.now(memory, xCell), row.now(memory, yCell));
      }
    };
  }

  /** whether the two pairs are one thing: the same pair, or the cells of one only repeat the other's a tick or two behind. */
  private static boolean repeats(Blackboard board, Fact one, Fact other) {
    if (one == other)
      return true;
    for (Fact copy : board.ofType("copy_of")) {
      Object source = copy.proof().evidence().get("source");
      for (Fact[] way : new Fact[][]{{one, other}, {other, one}})
        for (String role : new String[]{"x", "y"})
          if (way[0].proof().evidence().get(role).equals(copy.lo()) && way[1].proof().evidence().get(role).equals(source))
            return true;
    }
    return false;
  }

  /**
   * whether whenever the column cell changes, what it names, read its own way, touches the drawing of the
   * player's column then, or a tick before or after: the same place kept another way -Monty Mole keeps his
   * on the screen besides in the room, Monty on the Run and Sir Fred where he was, Abu Simbel where he means
   * to go, Auf Wiedersehen Monty in an address of the attributes-. Columns go round the 32 of the screen.
   * Only as a room is left, as the screen is drawn again, may it name another, or while the player stands
   * still: Monty on the Run's copy holds something else while he is out of play.
   */
  private static boolean samePlace(Timeline timeline, Blackboard board, boolean[] redrawn, int cell, int player) {
    Line own = lineOf(board, "screen_column", cell), players = lineOf(board, "screen_column", player);
    int[] at = own.trail(timeline, cell), playerAt = players.trail(timeline, player);
    for (int change : timeline.changesOf(cell)) {
      int tick = change >>> 8;
      boolean leaving = false, inside = false, still = true;
      for (int near = Math.max(0, tick - 2); near <= Math.min(redrawn.length - 1, tick + 2); near++)
        leaving |= redrawn[near];
      for (int near = Math.max(1, tick - 2); near <= Math.min(playerAt.length - 1, tick + 2); near++)
        still &= playerAt[near] == playerAt[near - 1];
      if (still)
        continue;
      for (int other = Math.max(0, tick - 1); other <= Math.min(at.length - 1, tick + 1) && !inside; other++) {
        int apart = Math.floorMod(own.at(at[tick]) - players.at(playerAt[other]), Screen.COLUMNS);
        inside = apart < players.size() || (Screen.COLUMNS - apart) % Screen.COLUMNS < own.size();
      }
      if (!leaving && !inside)
        return false;
    }
    return true;
  }

  /** the share of its changes the screen follows the pair in. */
  private static double followed(Fact pair) {
    return (double) (Integer) pair.proof().evidence().get("hits") / (Integer) pair.proof().evidence().get("samples");
  }

  private static Line lineOf(Blackboard board, String type, int cell) {
    List<Fact> lines = board.ofType(type).stream().filter(f -> f.lo() == cell).toList();
    // one told comes before the one the screen offers for the same cell
    return Line.of(lines.stream().filter(f -> f.proof().evidence().containsKey("told")).findFirst().orElseGet(() -> lines.stream().findFirst().orElseThrow()));
  }

  public Result run(Capture capture, Blackboard board) {
    if (capture.timeline() == null)
      return Result.noData("this run has no timeline");
    Map<Integer, Double> governed = new LinkedHashMap<>(), steered = new LinkedHashMap<>();
    for (Fact fact : board.ofType("governed_by_keys")) {
      steered.put(fact.lo(), (Double) fact.proof().evidence().get("steered"));
      governed.put(fact.lo(), Math.max((Double) fact.proof().evidence().get("steered"), (Double) fact.proof().evidence().get("set_going")));
    }
    java.util.Set<Integer> walkers = new java.util.HashSet<>();
    board.ofType("human_moves").forEach(fact -> walkers.add(fact.lo()));
    // a table of things alike that move as a person is what chases the player, and the player himself when the game keeps him as its first row -Finders Keepers-: the row the keys walk most
    board.ofType("human_in_a_table").stream().map(Fact::lo).filter(cell -> steered.getOrDefault(cell, 0.0) > 0)
        .max(Comparator.comparingDouble(cell -> steered.get(cell))).ifPresent(walkers::add);
    walkers.retainAll(board.ofType("screen_column").stream().map(Fact::lo).toList());
    List<Fact> pairs = board.ofType("on_screen");
    boolean walked = pairs.stream().anyMatch(pair -> steered.getOrDefault((Integer) pair.proof().evidence().get("x"), 0.0) > 0);
    record Scored(Fact pair, double governed) {
    }
    List<Scored> scored = new ArrayList<>();
    for (Fact pair : pairs)
      scored.add(new Scored(pair, walked ? steered.getOrDefault((Integer) pair.proof().evidence().get("x"), 0.0)
          : Math.max(governed.getOrDefault((Integer) pair.proof().evidence().get("x"), 0.0), governed.getOrDefault((Integer) pair.proof().evidence().get("y"), 0.0))));
    scored.sort(Comparator.comparingDouble(Scored::governed).reversed());
    double clear = DECL.knob("clear.of.the.next").value();
    double alone = walkers.stream().filter(cell -> pairs.stream().noneMatch(pair -> pair.proof().evidence().get("x").equals(cell)))
        .mapToDouble(cell -> steered.getOrDefault(cell, 0.0)).max().orElse(0);
    if (scored.isEmpty() || scored.get(0).governed <= 0 || alone > scored.get(0).governed * clear)
      return unpaired(board, capture.timeline(), steered, governed, walkers);
    List<Scored> same = scored.stream().filter(other -> repeats(board, other.pair, scored.get(0).pair)).toList();
    Scored player = same.stream().min(Comparator.comparingDouble((Scored one) -> (Double) one.pair.proof().evidence().get("waited"))
        .thenComparingDouble(one -> -followed(one.pair))).orElseThrow();
    int x = byTheKeys(board, (Integer) player.pair.proof().evidence().get("x"), keysX), y = byTheKeys(board, (Integer) player.pair.proof().evidence().get("y"), keysY);
    Timeline timeline = capture.timeline();
    boolean[] redrawn = Redraws.around(board, timeline.ticks());
    boolean human = walkers.contains(x);
    Scored rival = scored.stream().filter(other -> !same.contains(other) && (other.pair.proof().holds() || !player.pair.proof().holds())
            && (!human || walkers.contains((Integer) other.pair.proof().evidence().get("x")))
            && !samePlace(timeline, board, redrawn, (Integer) other.pair.proof().evidence().get("x"), x))
        .max(Comparator.comparingDouble(Scored::governed)).orElse(null);
    double next = rival == null ? 0 : rival.governed;
    String how = String.format("governed %.2f, the next pair %.2f", player.governed, next) + (rival == null || next == 0 ? "" : " (" + rival.pair.key() + ")");
    Proof proof = !player.pair.proof().holds() ? Proof.ambiguous("the screen does not follow the pair in every change; " + how)
        : !walkers.isEmpty() && !human ? Proof.ambiguous("its column does not move as a person moves it, and another does; " + how)
        : next * clear > player.governed ? Proof.ambiguous("another pair is governed nearly as much; " + how)
        : Proof.proven("the pair the screen follows in every change and the keys govern; " + how);
    return told(board, x, y, proof.with("governed", player.governed).with("next", next));
  }

  /**
   * The column the keys walk most, of those a person walks when there are, and, of the rows the keys set
   * going or steer -those whose rests are as varied as a person's when there are: a person jumps when they
   * please, though every jump takes the same heights-, the one whose box with the column the screen changes
   * in most often: the row of the meter the keys push, drawn far from the player, does not go with him.
   * Not for sure, as no pair shows them to be one thing.
   */
  private static Result unpaired(Blackboard board, Timeline timeline, Map<Integer, Double> steered, Map<Integer, Double> governed, java.util.Set<Integer> walkers) {
    int x = best(board, "screen_column", steered, -1, walkers);
    List<Integer> rows = board.ofType("screen_row").stream().map(Fact::lo).filter(cell -> cell != x && governed.getOrDefault(cell, 0.0) > 0).toList();
    List<Integer> human = rows.stream().filter(cell -> HumanMoves.restsVaried(timeline.trail(cell))).toList();
    boolean[] redrawn = Redraws.around(board, timeline.ticks());
    int y = x < 0 ? -1 : (human.isEmpty() ? rows : human).stream()
        .max(Comparator.comparingDouble((Integer cell) -> withTheColumn(timeline, board, redrawn, x, cell)).thenComparingDouble(governed::get)).orElse(-1);
    if (x < 0 || y < 0)
      return Result.of(List.of(), Map.of(), "===== PLAYER POSITION =====\n  nothing on the screen is governed by the keys\n");
    return told(board, x, y, Proof.ambiguous(String.format("no pair the keys govern: the column they walk most, %.2f, and the row they govern most, %.2f",
        steered.get(x), governed.get(y))).with("governed", steered.get(x)).with("next", 0.0));
  }

  /** the share of the changes of the column or the row, out of redraws, the screen answers in the box they name together. */
  private static double withTheColumn(Timeline timeline, Blackboard board, boolean[] redrawn, int column, int row) {
    Line across = lineOf(board, "screen_column", column), down = lineOf(board, "screen_row", row);
    int[] xs = across.trail(timeline, column), ys = down.trail(timeline, row);
    Screen screen = Screen.of(timeline);
    int samples = 0, hits = 0;
    for (int tick = 1; tick < xs.length; tick++)
      if ((xs[tick] != xs[tick - 1] || ys[tick] != ys[tick - 1]) && !redrawn[tick] && !redrawn[tick + 1]) {
        samples++;
        hits += screen.changedIn(tick, tick + 2, across.at(xs[tick]), across.size(), down.at(ys[tick]), down.size()) ? 1 : 0;
      }
    return samples == 0 ? 0 : (double) hits / samples;
  }

  /** of the cells the screen follows along that way, among those allowed when any are, the one the keys govern most, other than the one said; -1 when none is. */
  private static int best(Blackboard board, String type, Map<Integer, Double> by, int other, java.util.Set<Integer> allowed) {
    if (!allowed.isEmpty() && allowed.stream().noneMatch(cell -> by.getOrDefault(cell, 0.0) > 0))
      allowed = java.util.Set.of();
    int best = -1;
    for (Fact line : board.ofType(type))
      if (line.lo() != other && (allowed.isEmpty() || allowed.contains(line.lo())) && by.getOrDefault(line.lo(), 0.0) > (best < 0 ? 0 : by.get(best)))
        best = line.lo();
    return best;
  }

  private static Result told(Blackboard board, int x, int y, Proof proof) {
    List<Fact> facts = new ArrayList<>();
    StringBuilder report = new StringBuilder("===== PLAYER POSITION =====\n");
    for (boolean row : new boolean[]{false, true}) {
      int cell = row ? y : x;
      Line line = lineOf(board, row ? "screen_row" : "screen_column", cell);
      facts.add(Fact.of(7, DECL.name(), row ? "player_y" : "player_x", String.format("%04X", cell), cell, cell, proof.with("read", line.said())));
      report.append(String.format("  %s %04X, %s: %s (%s)%n", row ? "Y" : "X", cell, line.said(), proof.verdict(), proof.reason()));
    }
    Map<String, Object> data = new LinkedHashMap<>();
    data.put("x", x);
    data.put("y", y);
    return Result.of(facts, data, report.toString());
  }
}
