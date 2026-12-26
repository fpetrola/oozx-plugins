package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.speccy.devices.spec256.tags.Spec256ColouredBoxes;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/** Measures, does not judge: the colours of a game of a list (game, x, y, path from home, keys-written cells), with the cutting. */
@Tag("games")
class MeasureColoursBisection {
  @Test
  @Timeout(value = 30, unit = TimeUnit.MINUTES)
  void measure() throws Exception {
    String list = System.getProperty("list"), only = System.getProperty("only");
    Assumptions.assumeTrue(list != null && only != null);
    int from = Integer.getInteger("from", 1500), to = Integer.getInteger("to", 2500);
    for (String line : Files.readAllLines(Path.of(list))) {
      String[] f = line.split("\t");
      if (!f[0].equals(only)) continue;
      File recording = new File(System.getenv("HOME"), f[3]);
      Set<Integer> keyWritten = new HashSet<>();
      if (Boolean.getBoolean("keys") && f.length > 4) for (String cell : f[4].split("/")) if (!cell.isBlank() && !cell.equals("-")) keyWritten.add(Integer.parseInt(cell, 16));
      ByColour colours = new ByColour(() -> List.of(new Spec256ColouredBoxes()), new ReplayedRecording());
      long start = System.nanoTime();
      var said = colours.find(recording, TheColoursAreOneMoreSourceTest.keptIn(Path.of(System.getProperty("cache")), recording.getName()), from, to, keyWritten);
      double seconds = (System.nanoTime() - start) / 1e9;
      String out = String.format("%s\t%s/%s\t%d-%d\t%.1f\t%s%n", f[0], f[1], f[2], from, to, seconds, said.map(Object::toString).orElse("ninguna"));
      System.out.print("MEASURE " + out);
      Files.writeString(Path.of(System.getProperty("out")), out, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
  }
}
