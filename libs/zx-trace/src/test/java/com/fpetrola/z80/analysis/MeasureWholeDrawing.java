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

import com.fpetrola.z80.method.colour.Box;
import com.fpetrola.z80.method.colour.ZoneTag;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Measures, does not judge (phase 4 of the player's full drawing): a game of the list (game, x, y, path from home) replayed from
 * the start, and in frames [from, to) the player's call searched with the colour zone given and the player's box that the colour
 * search kept in its cache; the frames joined. Writes a row to {@code out} and a picture to {@code png}: a few frames with the
 * colour box and the bytes the chosen call drew, and the parts' memory drawn as 1 bpp graphics. Also tries a shape derived from
 * the colour boxes (the player's usual size, grown by half) beside lift's.
 */
@Tag("games")
class MeasureWholeDrawing {
  private static final double SMALL = 0.25;
  private static final int SHOTS = 4;

  /** one way of searching: a name, the zone the reader must have read, the shape; what it joined and the frames it showed. */
  private static final class Variant {
    final String name;
    final ZoneTag zone;
    final PlayerDrawingSearch search;
    final ThingShape shape;
    final WholeDrawing whole = new WholeDrawing(5);
    final List<Shot> shots = new ArrayList<>();
    long nanos;

    Variant(String name, ZoneTag zone, ThingShape shape) {
      this.name = name;
      this.zone = zone;
      this.shape = shape;
      this.search = new PlayerDrawingSearch(shape, 2);
    }
  }

  @Test
  @Timeout(value = 20, unit = TimeUnit.MINUTES)
  void measure() throws Exception {
    String list = System.getProperty("list"), only = System.getProperty("only"), zoneSaid = System.getProperty("zone");
    Assumptions.assumeTrue(list != null && only != null && zoneSaid != null);
    int from = Integer.getInteger("from", 1500), to = Integer.getInteger("to", 2500);
    boolean operands = Boolean.getBoolean("operands");
    String[] f = Files.readAllLines(Path.of(list)).stream().map(l -> l.split("\t")).filter(l -> l[0].equals(only)).findFirst().orElseThrow();
    File recording = new File(System.getenv("HOME"), f[3]);
    ZoneTag zone = ZoneTag.parse(zoneSaid);
    Map<Integer, Box> boxes = boxes(Path.of(System.getProperty("cache"), recording.getName().replaceAll("[^A-Za-z0-9_-]", "_") + "-" + from + "-" + to + ".boxes"), zoneSaid);
    List<Variant> variants = List.of(
        new Variant("zone", zone, new ThingShape()),
        new Variant("zone+derived", zone, derived(boxes.values())),
        new Variant("box only", new ZoneTag(0, 0x10000, ZoneTag.AT_THE_START, false), new ThingShape()));

    System.setProperty("max.frames", String.valueOf(to));
    Z80Replay replay = new Z80Replay(recording.getPath());
    TraceListener listener = replay.listen(false);
    listener.operandsRead = operands;
    listener.stackData = Boolean.getBoolean("stack");
    String mode = (Boolean.getBoolean("stack") ? "stack" : "") + (operands ? "+operands" : "");
    String modeName = mode.isEmpty() ? "data" : mode;
    int[] maxTree = {0}, zoneFrames = {0};
    long[] raw = new long[5]; // reads of the zone as the memory hears them: opcode fetch, operand, kept out of the trace, data, any stack
    replay.state().getMemory().addMemoryReadListener((address, value, fetching) -> {
      if (address >= zone.from() && address < zone.to() && replay.frame() >= from) {
        boolean operand = address >= listener.curPc && address < listener.curPc + listener.curLen;
        raw[fetching != 0 ? 0 : operand ? 1 : listener.suppress ? 2 : 3]++;
      }
    });
    int window = (to - from) / SHOTS;
    listener.onFrameEnd((frame, calls, accesses) -> {
      Box box = boxes.get(frame);
      if (frame < from || frame >= to || box == null)
        return;
      maxTree[0] = Math.max(maxTree[0], calls.size());
      boolean[] read = {false};
      accesses.forEachRead((a, by, w) -> read[0] |= a >= zone.from() && a < zone.to());
      if (read[0])
        zoneFrames[0]++;
      int[] screen = null;
      for (Variant v : variants) {
        long t = System.nanoTime();
        PlayerDrawing drawing = v.search.in(accesses, v.zone, box);
        v.whole.add(frame, drawing, box);
        v.nanos += System.nanoTime() - t;
        int slot = (frame - from) / window;
        if (drawing.found() && slot < SHOTS && v.shots.size() == slot) {
          if (screen == null)
            screen = Arrays.copyOfRange(replay.state().getMemory().getData(), 0x4000, 0x5B00);
          v.shots.add(new Shot(frame, screen, box, drawing.drawing(), drawing.stop()));
        }
      }
    });
    long start = System.nanoTime();
    replay.run(listener);
    double seconds = (System.nanoTime() - start) / 1e9;
    int[] memory = replay.state().getMemory().getData();
    Box usual = usual(boxes.values());
    String png = System.getProperty("png");
    for (Variant v : variants) {
      WholeDrawing whole = v.whole;
      List<WholeDrawing.Part> parts = whole.parts();
      int small = (int) whole.frames().stream().filter(s -> s.found() && s.coverage() < SMALL).count();
      int bytes = parts.stream().mapToInt(p -> p.to() - p.from()).sum();
      int sure = (int) parts.stream().filter(p -> !p.doubtful()).count();
      int written = (int) parts.stream().filter(WholeDrawing.Part::writtenThisFrame).count();
      boolean hasZone = parts.stream().anyMatch(p -> p.from() < zone.to() && p.to() > zone.from());
      String top = parts.stream().sorted(Comparator.comparingInt(WholeDrawing.Part::reads).reversed()).limit(8).map(Object::toString).reduce((a, b) -> a + "; " + b).orElse("-");
      String row = String.format("%s\t%s\t%s\t%s\t%d\t%d\t%s\t%d\t%d\t%d\t%d\t%d\t%s\t%.1f\t%.3f\t%d\t%dx%d\t%dx%d\t%s%n",
          only, zone, v.name, modeName, boxes.size(), whole.found(), whole.stops(), small, parts.size(), sure, bytes, written, hasZone, seconds,
          v.nanos / 1e6 / Math.max(1, whole.frames().size()), maxTree[0], usual.right() - usual.left() + 1, usual.bottom() - usual.top() + 1,
          v.shape.maxCols(), v.shape.maxRows(), top + "\tzone read in " + zoneFrames[0] + " frames; memory heard fetch/operand/kept-out/data " + Arrays.toString(Arrays.copyOf(raw, 4)));
      System.out.print("MEASURE " + row);
      Files.writeString(Path.of(System.getProperty("out")), row, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      if (png != null && !v.name.equals("zone+derived")) {
        String name = only + "-" + v.name.replace(' ', '-') + (mode.isEmpty() ? "" : "-" + mode.replace("+", ""));
        Files.createDirectories(Path.of(png));
        ImageIO.write(picture(name, v.shots, parts, memory), "png", new File(png, name + ".png"));
        Files.writeString(Path.of(png, name + "-partes.txt"), parts.stream().map(Object::toString).reduce("", (a, b) -> a + b + "\n"));
      }
    }
  }

  private record Shot(int frame, int[] screen, Box box, ScreenPatch drawn, Climb.Stop stop) {
  }

  private static Map<Integer, Box> boxes(Path cache, String tag) throws Exception {
    Map<Integer, Box> boxes = new HashMap<>();
    for (String line : Files.readAllLines(cache)) {
      String[] s = line.split(" ");
      if (s[0].equals(tag))
        boxes.put(Integer.parseInt(s[1]), new Box(Integer.parseInt(s[2]), Integer.parseInt(s[3]), Integer.parseInt(s[4]), Integer.parseInt(s[5])));
    }
    return boxes;
  }

  /** the median colour box size, as a box at 0,0. */
  private static Box usual(java.util.Collection<Box> boxes) {
    int[] w = boxes.stream().mapToInt(b -> b.right() - b.left() + 1).sorted().toArray();
    int[] h = boxes.stream().mapToInt(b -> b.bottom() - b.top() + 1).sorted().toArray();
    return w.length == 0 ? new Box(0, 0, 0, 0) : new Box(0, 0, w[w.length / 2] - 1, h[h.length / 2] - 1);
  }

  /** lift's shape, grown to the player's usual size plus half when the player is bigger: no value of a game. */
  private static ThingShape derived(java.util.Collection<Box> boxes) {
    Box u = usual(boxes);
    int cols = (int) Math.ceil((u.right() + 1) * 1.5 / 8), rows = (int) Math.ceil((u.bottom() + 1) * 1.5);
    ThingShape lift = new ThingShape();
    return new ThingShape(Math.max(lift.maxCols(), cols), Math.max(lift.maxRows(), rows), lift.minFill());
  }

  private static final int[] INK = {0x000000, 0x0000CD, 0xCD0000, 0xCD00CD, 0x00CD00, 0x00CDCD, 0xCDCD00, 0xCDCDCD};
  private static final int[] BRIGHT = {0x000000, 0x0000FF, 0xFF0000, 0xFF00FF, 0x00FF00, 0x00FFFF, 0xFFFF00, 0xFFFFFF};

  private static BufferedImage picture(String game, List<Shot> shots, List<WholeDrawing.Part> parts, int[] memory) {
    int scale = 2, sw = 256 * scale, sh = 192 * scale, gap = 8;
    List<WholeDrawing.Part> shown = parts.stream().filter(p -> !p.doubtful()).sorted(Comparator.comparingInt(WholeDrawing.Part::reads).reversed()).limit(16)
        .sorted(Comparator.comparingInt(WholeDrawing.Part::from)).toList();
    int stripH = 40 + 3 * 270;
    int width = Math.max(SHOTS * (sw + gap), 1600);
    BufferedImage img = new BufferedImage(width, 24 + sh + 24 + stripH, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = img.createGraphics();
    g.setColor(new Color(0x303030));
    g.fillRect(0, 0, img.getWidth(), img.getHeight());
    g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
    g.setColor(Color.WHITE);
    g.drawString(game + ": colour box (green), bytes drawn by the chosen call (red)", 4, 16);
    for (int i = 0; i < shots.size(); i++) {
      Shot s = shots.get(i);
      int ox = i * (sw + gap), oy = 24;
      for (int y = 0; y < 192; y++)
        for (int c = 0; c < 32; c++) {
          int a = ((y & 0xC0) << 5) | ((y & 7) << 8) | ((y & 0x38) << 2) | c, attr = s.screen[0x1800 + (y / 8) * 32 + c], bits = s.screen[a];
          int[] pal = (attr & 0x40) != 0 ? BRIGHT : INK;
          for (int b = 0; b < 8; b++) {
            int rgb = ((bits >> (7 - b)) & 1) != 0 ? pal[attr & 7] : pal[(attr >> 3) & 7];
            img.setRGB(ox + (c * 8 + b) * scale, oy + y * scale, rgb);
            img.setRGB(ox + (c * 8 + b) * scale + 1, oy + y * scale, rgb);
            img.setRGB(ox + (c * 8 + b) * scale, oy + y * scale + 1, rgb);
            img.setRGB(ox + (c * 8 + b) * scale + 1, oy + y * scale + 1, rgb);
          }
        }
      g.setColor(new Color(255, 0, 0, 110));
      s.drawn.forEach(a -> {
        int c = a & 31, y = (((a >> 11) & 3) << 6) | (((a >> 5) & 7) << 3) | ((a >> 8) & 7);
        g.fillRect(ox + c * 8 * scale, oy + y * scale, 8 * scale, scale);
      });
      g.setColor(Color.GREEN);
      g.drawRect(ox + s.box.left() * scale, oy + s.box.top() * scale, (s.box.right() - s.box.left() + 1) * scale, (s.box.bottom() - s.box.top() + 1) * scale);
      g.setColor(Color.WHITE);
      g.drawString("frame " + s.frame + " " + s.stop, ox + 2, oy + sh + 16);
    }
    // the parts: each drawn 1 bpp at 1, 2 and 3 bytes wide, 2x
    int y0 = 24 + sh + 24;
    g.drawString("parts (seen in 5+ frames, top 16 by reads) at 1 / 2 / 3 bytes wide", 4, y0 + 12);
    int x = 4;
    for (int width3 = 1; width3 <= 3; width3++) {
      int rowY = y0 + 20 + (width3 - 1) * 270;
      x = 4;
      for (WholeDrawing.Part p : shown) {
        int len = Math.min(p.to() - p.from(), width3 * 128), rows = (len + width3 - 1) / width3, pw = width3 * 8 * 2;
        if (x + pw + 6 > img.getWidth())
          break;
        g.setColor(new Color(0x101060));
        g.fillRect(x, rowY, pw, rows * 2);
        for (int i = 0; i < len; i++) {
          int v = memory[p.from() + i], px = x + (i % width3) * 16, py = rowY + (i / width3) * 2;
          for (int b = 0; b < 8; b++)
            if (((v >> (7 - b)) & 1) != 0) {
              g.setColor(p.writtenThisFrame() ? Color.ORANGE : Color.WHITE);
              g.fillRect(px + b * 2, py, 2, 2);
            }
        }
        if (width3 == 1) {
          g.setColor(Color.LIGHT_GRAY);
          g.drawString(String.format("%04X", p.from()), x, rowY + 262);
        }
        x += Math.max(pw, 36) + 6;
      }
    }
    g.dispose();
    return img;
  }
}
