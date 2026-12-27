package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.speccy.screen.Knob;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * What the map window's side panel says and turns, apart from any window: what the map found, how it looks for it, and the
 * knobs of what is seen over the game. The knobs are the ones of the screen's own settings -the same objects, so the screen
 * settings window and this one are always of one mind, and what is kept of them is kept where it was-, picked out as the
 * map's by their keys.
 */
final class MapSettings {
  /** The groups of the map's own knobs, in the order they are shown, and what each is called here. */
  private static final Map<String, String> GROUPS = new LinkedHashMap<>();

  static {
    GROUPS.put("Player", "Sight on the player");
    GROUPS.put("Minimap", "Minimap");
    GROUPS.put("Rooms", "Rooms");
  }

  private final Supplier<List<Knob>> screen;
  private final Supplier<MapFound> found;

  MapSettings(Supplier<List<Knob>> screen, Supplier<MapFound> found) {
    this.screen = screen;
    this.found = found;
  }

  static boolean isTheMaps(Knob knob) {
    String key = knob.key();
    return key.startsWith("player.") || key.equals("minimap") || key.startsWith("minimap.") || key.startsWith("room.");
  }

  /** The map's knobs of the screen, by the title of their section; none while there is no screen to turn. */
  Map<String, List<Knob>> knobs() {
    Map<String, List<Knob>> sections = new LinkedHashMap<>();
    GROUPS.values().forEach(title -> sections.put(title, new ArrayList<>()));
    for (Knob knob : screen.get())
      if (isTheMaps(knob) && GROUPS.containsKey(knob.group()))
        sections.get(GROUPS.get(knob.group())).add(knob);
    sections.values().removeIf(List::isEmpty);
    return sections;
  }

  /** Turns the knob with that key; whether there was one. */
  boolean turn(String key, Object value) {
    for (Knob knob : screen.get())
      if (knob.key().equals(key) && isTheMaps(knob)) {
        knob.set(value);
        return true;
      }
    return false;
  }

  /** What the map found, as label and value; "-" for what is not known yet. */
  List<String[]> found() {
    MapFound it = found.get();
    List<String[]> lines = new ArrayList<>();
    lines.add(new String[]{"Player X cell", or(it.playerX())});
    lines.add(new String[]{"Player Y cell", or(it.playerY())});
    lines.add(new String[]{"Room cell", it.roomCells().equals("[]") ? "-" : it.roomCells()});
    lines.add(new String[]{"Rooms", String.valueOf(it.rooms())});
    lines.add(new String[]{"Ways out", String.valueOf(it.exits())});
    lines.add(new String[]{"Last way out", or(it.lastWayOut())});
    int[] area = it.playArea();
    lines.add(new String[]{"Play area", area.length < 4 ? "-" : "columns " + area[0] + " to " + area[1] + ", lines " + area[2] + " to " + area[3]});
    return lines;
  }

  /** How it looks for what it found: by the screen or the keys, and what it is still doing. */
  List<String[]> how() {
    MapFound it = found.get();
    List<String[]> lines = new ArrayList<>();
    lines.add(new String[]{"Player found", it.playerKnown() ? "yes" : "looking"});
    lines.add(new String[]{"Found by", or(it.foundBy())});
    lines.add(new String[]{"Mapping again", or(it.mappingAgain())});
    lines.add(new String[]{"By the trace", or(it.deduction())});
    lines.add(new String[]{"By colour", or(it.colours())});
    if (!it.search().isEmpty())
      lines.add(new String[]{"Version 4", it.search()});
    return lines;
  }

  private static String or(String text) {
    return text == null || text.isEmpty() ? "-" : text;
  }
}
