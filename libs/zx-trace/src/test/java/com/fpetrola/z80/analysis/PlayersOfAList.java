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

import com.fpetrola.z80.ide.rzx.RzxParser;
import com.fpetrola.z80.method.techniques.HumanMoves;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * {@link PlayerByTrial} over a list of recordings, a line for each, to measure it and to compare what it says with what was
 * said before. Run by hand: {@code PlayersOfAList list.tsv answers.tsv [how many]}. The list has a name, a recording and the
 * frames to look at in each line and, to compare, the X, the Y and the cells that passed ("-" for none). The names already in
 * the answers are skipped, so it can be done a few at a time.
 */
final class PlayersOfAList {
  private static final String HEADER = "name\tframes\tx\ty\tsafety\tpassed\tpass\tseconds\tcompared\tnote\n";

  private PlayersOfAList() {
  }

  /** What is written of an answer, but the name, the frames and the seconds. */
  record Told(String x, String y, String safety, String passed, int pass, String note) {
    static Told of(PlayerByTrial.Answer answer) {
      return new Told(hex(answer.x()), hex(answer.y()), answer.x().isEmpty() ? "-" : answer.sure() ? "sure" : "to check" + answer.doubts().stream().sorted().map(doubt -> ", " + doubt).collect(Collectors.joining()) + (answer.way() == PlayerByTrial.Way.USUAL ? "" : ", " + answer.way()),
          answer.passed().isEmpty() ? "-" : answer.passed().stream().map(cell -> String.format("%04X", cell)).collect(Collectors.joining(" ")), answer.pass(), answer.note());
    }

    /** @param line of the list, with the X, the Y and the cells that passed from the fourth column on, or without */
    String against(String[] line) {
      if (line.length < 5)
        return "";
      String passedBefore = line.length < 6 ? passed : line[5].isBlank() ? "-" : line[5].trim();
      String differs = (x.equals(line[3]) ? "" : " X was " + line[3]) + (y.equals(line[4]) ? "" : " Y was " + line[4])
          + (passed.equals(passedBefore) ? "" : " passed were " + passedBefore);
      return differs.isEmpty() ? "same" : "DIFFERENT:" + differs;
    }

    private static String hex(OptionalInt cell) {
      return cell.isEmpty() ? "-" : String.format("%04X", cell.getAsInt());
    }
  }

  public static void main(String[] args) throws IOException {
    Path answers = Path.of(args[1]);
    int left = args.length > 2 ? Integer.parseInt(args[2]) : Integer.MAX_VALUE;
    Set<String> done = new HashSet<>();
    if (Files.exists(answers))
      Files.readAllLines(answers).forEach(line -> done.add(line.split("\t")[0]));
    else
      Files.writeString(answers, HEADER);
    for (String line : Files.readAllLines(Path.of(args[0]))) {
      String[] game = line.split("\t");
      if (game.length < 3 || done.contains(game[0]) || left-- <= 0)
        continue;
      long started = System.nanoTime();
      String told;
      try {
        Told said = Told.of(PlayerByTrial.of(new RzxParser().parseFile(game[1]), Integer.parseInt(game[2]), () -> asAPerson(game), () -> true, doing -> { }, new Written(Path.of(args[1] + ".passes"), game[0], started)).answer());
        told = String.join("\t", said.x, said.y, said.safety, said.passed, "" + said.pass, seconds(started), said.against(game), said.note);
      } catch (Exception | LinkageError | OutOfMemoryError broken) {
        told = String.join("\t", "-", "-", "FAILED", "-", "0", seconds(started), "", broken.toString());
      }
      Files.writeString(answers, String.join("\t", game[0], game[2], told) + "\n", StandardOpenOption.APPEND);
    }
    System.exit(0);
  }

  /** The cells that move as a person moves them over the whole recording, or its first frames when a seventh column says how many; as the map asks it. */
  private static Set<Integer> asAPerson(String[] game) {
    Set<Integer> people = HumanMoves.cells(Played.whole(new RzxParser().parseFile(game[1]), game.length > 6 ? Integer.parseInt(game[6]) : Integer.MAX_VALUE));
    System.out.println("PEOPLE " + game[0] + people.stream().map(cell -> String.format(" %04X", cell)).collect(Collectors.joining()));
    return people;
  }

  /** Writes what was tried and what was labelled, a line for each cell: when, in which search, and what was measured. */
  private record Written(Path file, String game, long started) implements PlayerByTrial.Watcher {
    @Override
    public void tried(PlayerByTrial.Way way, int pass, int keyed, CellTrials.Pass tried) {
      tried.cells().forEach(cell -> line(way.name(), "" + pass, "" + keyed, String.format("%04X", cell.cell()),
          PlayerChoice.passesAsX(cell) ? "X" : PlayerChoice.passesAsY(cell) ? "Y" : "-", cell.toString()));
    }

    @Override
    public void labelled(List<PlayerByTrial.Labelled> cells) {
      cells.forEach(cell -> line("LABELLED", "-", "" + cells.size(), String.format("%04X", cell.cell()), cell.upAndDown() > 0 ? "back" : "-", cell.toString()));
    }

    private void line(String... fields) {
      try {
        Files.writeString(file, game + "\t" + seconds(started) + "\t" + String.join("\t", fields) + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      } catch (IOException e) {
        throw new java.io.UncheckedIOException(e);
      }
    }
  }

  private static String seconds(long since) {
    return "" + (System.nanoTime() - since) / 1_000_000_000;
  }
}
