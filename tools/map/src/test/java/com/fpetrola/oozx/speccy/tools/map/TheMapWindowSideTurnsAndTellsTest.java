package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.speccy.screen.Knob;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/** The side of the map window: its knobs are the screen's own and reach what they turn; what was found is told as it changes. No display needed. */
class TheMapWindowSideTurnsAndTellsTest {
  private final PlayerSight sight = new PlayerSight();
  private final Minimap minimap = new Minimap();
  private final RoomSlide slide = new RoomSlide();
  private final RoomSign sign = new RoomSign();
  private final AtomicReference<MapFound> found = new AtomicReference<>(MapFound.NOTHING);

  private MapSettings settings() {
    List<Knob> all = new ArrayList<>();
    // another effect's knob, which is not the map's and has to stay out
    all.add(Knob.number("tube.curve", "Curve", "x", "Tube", 0, 1, 0.1, 0, () -> 0.0, v -> {
    }));
    for (var effect : List.of(sight, minimap, slide, sign)) all.addAll(effect.knobs());
    return new MapSettings(() -> all, found::get);
  }

  @Test
  void onlyTheMapsKnobsAreOfferedInSectionsInOrder() {
    Map<String, List<Knob>> sections = settings().knobs();
    assertEquals(List.of("Sight on the player", "Minimap", "Rooms"), List.copyOf(sections.keySet()));
    assertTrue(sections.values().stream().flatMap(List::stream).noneMatch(k -> k.key().equals("tube.curve")));
    assertEquals(sight.knobs().size(), sections.get("Sight on the player").size());
  }

  @Test
  void aKnobTurnedReachesWhatItTurns() {
    MapSettings settings = settings();
    boolean was = (Boolean) sight.knobs().stream().filter(k -> k.key().equals("player.trail")).findFirst().get().value();
    assertTrue(settings.turn("player.trail", !was));
    assertEquals(!was, sight.knobs().stream().filter(k -> k.key().equals("player.trail")).findFirst().get().value());
    assertTrue(settings.turn("minimap.corner", "Top left"));
    assertEquals("Top left", minimap.knobs().stream().filter(k -> k.key().equals("minimap.corner")).findFirst().get().value());
    assertTrue(settings.turn("room.slide.frames", 40));
    assertEquals(40.0, ((Number) slide.knobs().stream().filter(k -> k.key().equals("room.slide.frames")).findFirst().get().value()).doubleValue());
    assertTrue(settings.turn("room.sign.seconds", 3));
    assertFalse(settings.turn("tube.curve", 1), "a knob that is not the map's is not turned from here");
    assertFalse(settings.turn("nothing", 1));
  }

  @Test
  void whatWasFoundIsToldAsItChangesAndDashesBeforeThat() {
    MapSettings settings = settings();
    assertEquals("-", settings.found().get(0)[1]);
    assertEquals("0", settings.found().get(3)[1]);
    found.set(new MapFound("6CBF", "6CC0", "the screen", "[5C00]", 12, 12, 9, "Right", new int[]{2, 29, 8, 150}, true, "", "", "colours: nobody answers"));
    List<String[]> lines = settings.found();
    assertEquals("6CBF", lines.get(0)[1]);
    assertEquals("6CC0", lines.get(1)[1]);
    assertEquals("[5C00]", lines.get(2)[1]);
    assertEquals("12", lines.get(3)[1]);
    assertEquals("9", lines.get(4)[1]);
    assertEquals("Right", lines.get(5)[1]);
    assertEquals("columns 2 to 29, lines 8 to 150", lines.get(6)[1]);
    assertEquals("the screen", settings.how().get(1)[1]);
    assertEquals("yes", settings.how().get(0)[1]);
    assertEquals("colours: nobody answers", settings.how().get(4)[1], "the colour search is always told");
  }

  @Test
  void withNoScreenThereAreNoKnobsAndNothingBreaks() {
    MapSettings none = new MapSettings(List::of, () -> MapFound.NOTHING);
    assertTrue(none.knobs().isEmpty());
    assertFalse(none.turn("player.trail", true));
  }

  @Test
  void thePanelIsMadeAndReadAgainWithoutADisplay() {
    System.setProperty("java.awt.headless", "true");
    MapSettings settings = settings();
    MapSettingsPanel panel = new MapSettingsPanel(settings);
    int sections = panel.getComponentCount();
    found.set(new MapFound("1", "2", "the keys", "[5C00]", 3, 3, 2, "Left", new int[]{0, 31, 0, 191}, true, "", "", "colours: nobody answers"));
    panel.refresh();
    panel.refresh();
    assertEquals(sections, panel.getComponentCount(), "a refresh writes over what is there");
  }
}
