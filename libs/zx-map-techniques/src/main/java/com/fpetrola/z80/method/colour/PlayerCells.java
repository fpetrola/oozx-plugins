package com.fpetrola.z80.method.colour;

import com.fpetrola.z80.method.techniques.PixelLines;
import com.fpetrola.z80.method.techniques.PixelLines.PixelFit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * THE CELLS OF THE PLAYER, FROM ITS BOX BY COLOUR. The tag whose box moves as the keys say is the player ({@link PlayerByBoxes},
 * each of the usual controls tried, and every two keys held as left and right, the one that agrees most kept); every cell that took a few values while it was on the screen is
 * fitted by pixels to the box's left and top ({@link PixelLines}); the cells that fit about as well as the best are a tie, and the
 * {@link TieBreak} - never the fit - picks among them: the cell the keys write, then the one that changes first, then the one that
 * never stops following, and still tied the plainest line (Three Weeks in Paradise's 6CB7 over 79B3, which counts rows of eight).
 * Pure: the boxes, the keys and the memory as played are given.
 */
public final class PlayerCells {
  /** A game moves its sprite some frames after it read the keys. */
  private static final int DELAY = 2;
  /** A cell that takes fewer values than this while the box is seen has not moved with it: not worth a fit (ScreenAxis's values.minimum). */
  private static final int VALUES = 4;
  /**
   * Below this share of the box's frames the best cell does not follow the box: no answer on that axis. Asked of the best only: a
   * cell within {@link #TIE} of it is a tie even below this (Draconus over the whole RAM, where the zone of 1 KB holds part of the
   * sprite: 63BD fits 0.72 of the frames, ED80 0.69).
   */
  private static final double LEAST = 0.7;
  /**
   * Fits within this share of the frames of the best one are a tie: an original and its copy a frame behind fit the box about
   * equally - the one the box is drawn from a frame later fits a little better, Draconus's 63BD against ED80 - and which is the
   * player's is for the tie break to say, not for a few frames of fit.
   */
  private static final double TIE = 0.1;
  /**
   * Of the ties, only this many that fit best go to the tie break: it weighs every one against every other over every frame, and
   * an original and its copies are a handful; a crowd fitting about as well is copies further behind, buffers of the screen.
   */
  private static final int MOST_TIES = 8;

  private final List<ControlKeys> controls;
  /** a cell of columns tells the column, the box is anywhere in it (Saboteur 2's 96D3): lines within their step. */
  private final PixelLines lines = PixelLines.withinTheStep(), rows = PixelLines.rowsWithinTheStep();
  /** the box's jitter is the fit's tolerance: within it a cell is where the box is, and the box has not moved */
  private final TieBreak tieBreak = new TieBreak(lines.tolerance());

  /** The memory as played: the value of a cell at the end of a frame. */
  public interface Played {
    int valueAt(int cell, int frame);
  }

  /** The player's tag, the cells of x and y -or -1 for an axis no cell follows- and the cells that were a tie on each. */
  public record Answer<T>(T tag, Agreement agreement, int x, int y, List<Integer> xTies, List<Integer> yTies, String xLine, String yLine) {
    @Override
    public String toString() {
      return String.format("%s (keys %s): x %s %s ties %s, y %s %s ties %s", tag, agreement, hex(x), xLine, hexes(xTies), hex(y), yLine, hexes(yTies));
    }

    private static String hex(int cell) {
      return cell < 0 ? "-" : String.format("%04X", cell);
    }

    private static List<String> hexes(List<Integer> cells) {
      return cells.stream().map(Answer::hex).toList();
    }
  }

  public PlayerCells(List<ControlKeys> controls) {
    this.controls = List.copyOf(controls);
  }

  /**
   * @param cells      the cells that may be the player's
   * @param from       the first frame of the stretch
   * @param to         past the last one
   * @param keyWritten the cells the keys write, as KeyFlow says; none when it said nothing
   * @return nothing when no box moves as the keys say, or no cell follows the player's on either axis
   */
  public <T> Optional<Answer<T>> of(BoxesByTag<T> boxes, HeldKeys keys, Played memory, int[] cells, int from, int to, Set<Integer> keyWritten) {
    T player = null;
    Agreement agreed = null;
    List<ControlKeys> tried = new ArrayList<>(controls);
    tried.addAll(ControlKeys.sidewaysOf(keys.during(from, to)));
    for (ControlKeys control : tried) {
      PlayerByBoxes byBoxes = new PlayerByBoxes(control, DELAY);
      Optional<T> tag = byBoxes.playerOf(boxes, keys);
      if (tag.isEmpty()) continue;
      Agreement agreement = byBoxes.agreementOf(boxes.trackOf(tag.get()), keys);
      if (agreement.beats(agreed)) {
        player = tag.get();
        agreed = agreement;
      }
    }
    if (player == null) return Optional.empty();
    Track track = boxes.trackOf(player);
    List<Integer> frames = new ArrayList<>();
    List<Box> seen = new ArrayList<>();
    track.eachBox((frame, box) -> {
      if (frame >= from && frame < to) {
        frames.add(frame);
        seen.add(box);
      }
    });
    List<Integer> moving = moving(cells, frames, memory);
    Axis x = axis(moving, frames, seen, Box::left, lines, memory, track, from, to, keyWritten);
    Axis y = axis(moving, frames, seen, Box::top, rows, memory, track, from, to, keyWritten);
    if (x.cell < 0 && y.cell < 0) return Optional.empty();
    return Optional.of(new Answer<>(player, agreed, x.cell, y.cell, x.ties, y.ties, x.line, y.line));
  }

  private record Axis(int cell, List<Integer> ties, String line) {
  }

  private static List<Integer> moving(int[] cells, List<Integer> frames, Played memory) {
    List<Integer> moving = new ArrayList<>();
    for (int cell : cells) {
      Set<Integer> values = new HashSet<>();
      for (int k = 0; k < frames.size() && values.size() < VALUES; k++) values.add(memory.valueAt(cell, frames.get(k)));
      if (values.size() >= VALUES) moving.add(cell);
    }
    return moving;
  }

  private Axis axis(List<Integer> moving, List<Integer> frames, List<Box> seen, Function<Box, Integer> edge, PixelLines lines, Played memory, Track track,
                    int from, int to, Set<Integer> keyWritten) {
    int[] pixels = seen.stream().mapToInt(edge::apply).toArray();
    Map<Integer, PixelFit> fits = new LinkedHashMap<>();
    for (int cell : moving) {
      int[] values = frames.stream().mapToInt(frame -> memory.valueAt(cell, frame)).toArray();
      fits.put(cell, lines.fit(values, pixels));
    }
    int best = fits.values().stream().mapToInt(PixelFit::hits).max().orElse(0);
    if (fits.isEmpty() || best < LEAST * frames.size() || still(pixels) >= best) return new Axis(-1, List.of(), "");
    List<Integer> ties = new ArrayList<>(fits.keySet());
    ties.removeIf(cell -> fits.get(cell).hits() < best - TIE * frames.size());
    ties.sort(Comparator.comparingInt((Integer cell) -> -fits.get(cell).hits()).thenComparingInt(cell -> cell));
    if (ties.size() > MOST_TIES) ties.subList(MOST_TIES, ties.size()).clear();
    // the tie break gives a tie still standing to the first: the plainest line, as PixelLines does - not the one that fits more
    ties.sort(Comparator.comparingInt((Integer cell) -> fits.get(cell).slope()));
    Map<Integer, CellHistory> histories = new LinkedHashMap<>();
    for (int cell : ties) {
      CellHistory history = new CellHistory();
      for (int frame = from; frame < to; frame++) history.at(frame, memory.valueAt(cell, frame));
      histories.put(cell, history);
    }
    int chosen = tieBreak.choose(histories, track, keyWritten);
    return new Axis(chosen, ties, fits.get(chosen).said());
  }

  /**
   * In how many frames the box's edge is at its usual place, within the tolerance of a fit: a cell that never changes fits that many. When no line fits more,
   * the box kept still on that axis and no cell can be told from a still one (Three Weeks from frame
   * 3000: the player walks one floor, the top stays in all but three frames of 2000, and a cell that counts slowly fits it).
   */
  private int still(int[] pixels) {
    Map<Integer, Integer> seen = new HashMap<>();
    for (int pixel : pixels) seen.merge(pixel, 1, Integer::sum);
    int most = 0;
    for (int place : seen.keySet()) {
      int near = 0;
      for (int d = -lines.tolerance(); d <= lines.tolerance(); d++) near += seen.getOrDefault(place + d, 0);
      most = Math.max(most, near);
    }
    return most;
  }
}
