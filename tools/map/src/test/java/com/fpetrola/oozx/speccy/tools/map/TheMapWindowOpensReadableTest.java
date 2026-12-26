package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.speccy.screen.Knob;
import com.fpetrola.oozx.speccy.windows.AttachedFrame.Dock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.prefs.AbstractPreferences;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.Preferences;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** Where the map window opens and how big, and how its side reads: no display needed. */
@ExtendWith(TheMapWindowOpensReadableTest.OnTheSwingThread.class)
class TheMapWindowOpensReadableTest {
  static {
    System.setProperty("java.awt.headless", "true");
  }

  /** In memory: the person's own preferences are neither read nor written. */
  private final Map<String, String> written = new HashMap<>(Map.of("divider", "160"));
  private final Preferences kept = new AbstractPreferences(null, "") {
    protected void putSpi(String key, String value) { written.put(key, value); }
    protected String getSpi(String key) { return written.get(key); }
    protected void removeSpi(String key) { written.remove(key); }
    protected void removeNodeSpi() { }
    protected String[] keysSpi() { return written.keySet().toArray(String[]::new); }
    protected String[] childrenNamesSpi() { return new String[0]; }
    protected AbstractPreferences childSpi(String name) { return null; }
    protected void syncSpi() { }
    protected void flushSpi() { }
  };

  private static JInternalFrame machineOn(JDesktopPane desk, int x) {
    JInternalFrame machine = new JInternalFrame();
    machine.setBounds(x, 0, 366, 305);
    desk.add(machine);
    return machine;
  }

  private MapFrame mapOn(JDesktopPane desk) {
    MapFrame map = new MapFrame(kept);
    desk.add(map);
    return map;
  }

  private static JDesktopPane desk() {
    JDesktopPane desk = new JDesktopPane();
    desk.setSize(1331, 661);
    return desk;
  }

  @Test
  void itAsksForTheRightSideAndOpensThereAsBigAsTheDeskLetsIt() {
    JDesktopPane desk = desk();
    JInternalFrame machine = machineOn(desk, 360);
    MapFrame map = mapOn(desk);
    assertEquals(Dock.RIGHT, map.dockedTo());
    map.attachTo(machine, map.dockedTo());
    assertEquals(new Dimension(605, 640), map.getSize());
    assertTrue(map.getX() >= machine.getX() + machine.getWidth() - 20, "not over the machine");
    assertTrue(map.getX() + map.getWidth() <= desk.getWidth(), "not off the desk");
  }

  @Test
  void onASmallDeskItFitsOrKeepsWhatThePanelNeeds() {
    assertEquals(new Dimension(374, 500), MapFrame.beside(new Dimension(1000, 500), new Rectangle(260, 0, 366, 305)));
    assertEquals(new Dimension(300, 300), MapFrame.beside(new Dimension(700, 250), new Rectangle(260, 0, 366, 305)));
    assertEquals(new Dimension(760, 640), MapFrame.beside(new Dimension(2500, 1300), new Rectangle(0, 0, 732, 610)));
  }

  /** As in the running desk: off it, the events still queued change the windows under the test's feet. */
  static class OnTheSwingThread implements InvocationInterceptor {
    public void interceptTestMethod(Invocation<Void> test, ReflectiveInvocationContext<Method> of, ExtensionContext in) throws Throwable {
      FutureTask<Void> run = new FutureTask<>(() -> {
        try {
          return test.proceed();
        } catch (Throwable failed) {
          throw new AssertionError(failed);
        }
      });
      SwingUtilities.invokeLater(run);
      try {
        run.get(30, TimeUnit.SECONDS);
      } catch (ExecutionException failed) {
        throw failed.getCause().getCause();
      }
    }
  }

  /** Lets what is queued be delivered, and what that queues in turn. */
  private static void settle() {
    for (int twice = 0; twice < 2; twice++) {
      SecondaryLoop queued = Toolkit.getDefaultToolkit().getSystemEventQueue().createSecondaryLoop();
      SwingUtilities.invokeLater(queued::exit);
      queued.enter();
    }
  }

  @Test
  void aSizeBroughtBackWinsEvenWhenItIsTheOneItWasMadeWith() {
    JDesktopPane desk = desk();
    JInternalFrame machine = machineOn(desk, 360);
    MapFrame map = mapOn(desk);
    Dimension made = map.getSize();
    map.setCompact(false, made.height);
    map.setSize(made);
    map.attachTo(machine, Dock.RIGHT);
    assertEquals(made, map.getSize());
  }

  @Test
  void foldedAndUnfoldedItIsAsBigAsItWas() {
    JDesktopPane desk = desk();
    MapFrame map = mapOn(desk);
    map.attachTo(machineOn(desk, 360), Dock.RIGHT);
    map.setCompact(true);
    assertTrue(map.getHeight() < 200);
    map.setCompact(false);
    assertEquals(new Dimension(605, 640), map.getSize());
  }

  @Test
  void withAnotherWindowOnThatSideItStillGetsItsWidth() {
    JDesktopPane desk = desk();
    JInternalFrame machine = machineOn(desk, 360);
    mapOn(desk).attachTo(machine, Dock.RIGHT);
    MapFrame second = mapOn(desk);
    second.attachTo(machine, Dock.RIGHT);
    assertEquals(605, second.getWidth());
  }

  @Test
  void openedBesideAMaximisedMachineItGrowsWhenThereIsRoom() {
    JDesktopPane desk = desk();
    JInternalFrame machine = machineOn(desk, 360);
    machine.setBounds(0, 0, 1331, 661);
    MapFrame map = mapOn(desk);
    map.attachTo(machine, Dock.RIGHT);
    settle();
    assertEquals(300, map.getWidth());
    machine.setBounds(360, 0, 366, 305);
    settle();
    assertEquals(new Dimension(605, 640), map.getSize());
  }

  @Test
  void draggedFromBelowToTheRightItTakesItsSize() {
    JDesktopPane desk = desk();
    JInternalFrame machine = machineOn(desk, 360);
    MapFrame map = mapOn(desk);
    map.attachTo(machine, Dock.BOTTOM);
    map.setLocation(718, 0);
    settle();
    map.snapIfNear();
    assertEquals(Dock.RIGHT, map.dockedTo());
    assertEquals(new Dimension(605, 640), map.getSize());
  }

  @Test
  void draggedAwayFromTheMachineItIsNotPulledBack() {
    JDesktopPane desk = desk();
    MapFrame map = mapOn(desk);
    map.attachTo(machineOn(desk, 360), Dock.RIGHT);
    settle();
    map.setLocation(900, 200);
    settle();
    assertEquals(new Point(900, 200), map.getLocation());
  }

  @Test
  void whatThePersonResizesByTheBorderIsLeftAlone() {
    JDesktopPane desk = desk();
    MapFrame map = mapOn(desk);
    // the look's own resizing needs a real window on screen
    Arrays.stream(map.getMouseListeners()).filter(l -> l.getClass().getName().contains(".plaf.")).forEach(map::removeMouseListener);
    for (int id : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
      map.dispatchEvent(new MouseEvent(map, id, 0, 0, 1, 100, 1, false, MouseEvent.BUTTON1));
      if (id == MouseEvent.MOUSE_PRESSED) map.setSize(400, map.getHeight());
    }
    map.attachTo(machineOn(desk, 360), Dock.RIGHT);
    assertEquals(400, map.getWidth());
  }

  /** As the desk opens it: below with a kit that always clips below, at the right with one that asks the window. */
  @Test
  void openedAsTheDeskOpensItItIsSizedForTheSideItLandsOn() {
    JDesktopPane desk = desk();
    MapFrame map = mapOn(desk);
    int made = map.getHeight();
    map.attachTo(machineOn(desk, 360));
    assertEquals(map.dockedTo() == Dock.RIGHT ? new Dimension(605, 640) : new Dimension(366, made), map.getSize());
  }

  @Test
  void collapsedWithOneTouchItStaysSoAndIsNotKept() {
    JSplitPane split = splitOf(new MapFrame(kept), 700);
    int opened = split.getDividerLocation();
    Container divider = ((BasicSplitPaneUI) split.getUI()).getDivider();
    ((JButton) divider.getComponent(1)).doClick();
    layOut(split);
    assertNull(written.get("panel"), "collapsed is not a place for the divider");
    split.setSize(900, 500);
    layOut(split);
    assertTrue(split.getDividerLocation() > 870, "the map stays hidden, divider at " + split.getDividerLocation());
    ((JButton) divider.getComponent(0)).doClick();
    layOut(split);
    assertEquals(opened, split.getDividerLocation());
    assertNull(written.get("panel"), "reopened is where the window had put it, not the person");
  }

  private static void drag(JSplitPane split, int to) {
    Component divider = ((BasicSplitPaneUI) split.getUI()).getDivider();
    for (int id : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
      divider.dispatchEvent(new MouseEvent(divider, id, 0, 0, 3, 100, 1, false, MouseEvent.BUTTON1));
      if (id == MouseEvent.MOUSE_PRESSED) split.setDividerLocation(to);
      layOut(split);
    }
  }

  @Test
  void movedAndThenGrownTheMachineLeavesItTheRoomThereIs() {
    JDesktopPane desk = desk();
    JInternalFrame machine = machineOn(desk, 360);
    MapFrame map = mapOn(desk);
    map.attachTo(machine, Dock.RIGHT);
    machine.setSize(732, 610);
    settle();
    machine.setLocation(0, 0);
    settle();
    assertEquals(599, map.getWidth(), 20);
  }

  @Test
  void theNamesColumnFollowsTheFontOfTheLook() {
    MapSettingsPanel panel = panel();
    seen(panel, 340, 400);
    JLabel name = all(panel, JLabel.class).filter(l -> l.getLabelFor() != null).findFirst().orElseThrow();
    int column = name.getWidth();
    Object font = UIManager.getFont("Label.font");
    try {
      FontUIResource bigger = new FontUIResource(name.getFont().deriveFont(24f));
      UIManager.put("Label.font", bigger);
      SwingUtilities.updateComponentTreeUI(panel);
      settle();
      seen(panel, 600, 400);
      assertTrue(name.getWidth() > column * 3 / 2, column + " then " + name.getWidth());
    } finally {
      UIManager.put("Label.font", font);
    }
  }

  private static <T> Stream<T> all(Container in, Class<T> kind) {
    return Arrays.stream(in.getComponents()).flatMap(c -> Stream.concat(Stream.of(c).filter(kind::isInstance).map(kind::cast),
        c instanceof Container x ? all(x, kind) : Stream.empty()));
  }

  /** As a window would validate it, which without one does nothing. */
  private static void layOut(Container all) {
    all.invalidate();
    all.doLayout();
    for (Component c : all.getComponents())
      if (c instanceof Container x) layOut(x);
  }

  private JSplitPane splitOf(MapFrame map, int width) {
    JSplitPane split = all(map.getContentPane(), JSplitPane.class).findFirst().orElseThrow();
    split.setSize(width, 500);
    layOut(split);
    return split;
  }

  @Test
  void theDividerIsReadableOnceAWindowFirstLaidNarrowGrows() {
    JSplitPane split = splitOf(new MapFrame(kept), 100);
    split.setSize(581, 500);
    layOut(split);
    assertTrue(split.getDividerLocation() >= 280 && split.getDividerLocation() <= 521, "divider at " + split.getDividerLocation());
  }

  @Test
  void theDividerOpensReadableAndOnlyThePersonsPlaceIsKept() {
    int readable = splitOf(new MapFrame(kept), 700).getDividerLocation();
    assertTrue(readable >= 280, "divider at " + readable);
    assertTrue(splitOf(new MapFrame(kept), 700).getMaximumDividerLocation() > 500, "the map gives its room to whoever drags");
    JSplitPane narrow = splitOf(new MapFrame(kept), 300);
    assertEquals(240, narrow.getDividerLocation(), "the panel first, the map down to a strip");
    assertNull(written.get("panel"), "what the window's width does is not the person's place");
    narrow.setSize(700, 500);
    layOut(narrow);
    assertEquals(readable, narrow.getDividerLocation(), "given back as soon as there is room");
    drag(narrow, narrow.getDividerLocation());
    assertNull(written.get("panel"), "a click on the divider moves nothing");
    narrow.updateUI();
    drag(narrow, 250);
    assertEquals("250", written.get("panel"), "also with the divider of another look");
    assertEquals(250, splitOf(new MapFrame(kept), 700).getDividerLocation());
  }

  private final AtomicReference<MapFound> found = new AtomicReference<>(MapFound.NOTHING);

  private MapSettingsPanel panel() {
    PlayerSight sight = new PlayerSight();
    List<Knob> knobs = new ArrayList<>(sight.knobs());
    knobs.addAll(new Minimap().knobs());
    return new MapSettingsPanel(new MapSettings(() -> knobs, found::get));
  }

  private static MapFound telling(String deduction) {
    return new MapFound("6CBF", "6CC0", "the screen", "[5C00]", 12, 12, 9, "Right", new int[]{2, 29, 8, 150}, true, "", deduction, "");
  }

  private static JScrollPane seen(MapSettingsPanel panel, int width, int height) {
    JScrollPane side = new JScrollPane(panel);
    side.setSize(width, height);
    for (int twice = 0; twice < 3; twice++) layOut(side);
    return side;
  }

  @Test
  void theNamesAreOneNarrowColumnAndTheValuesAnother() {
    found.set(telling("a very long account of what the trace said, ".repeat(5)));
    MapSettingsPanel panel = panel();
    seen(panel, 420, 400);
    assertEquals(420 - 3, panel.getWidth(), 20, "as wide as what is seen, whatever the values say");
    List<JLabel> names = all(panel, JLabel.class).filter(l -> l.getLabelFor() != null).toList();
    assertTrue(names.size() > 12);
    assertEquals(1, names.stream().map(JLabel::getWidth).distinct().count(), "one column");
    assertTrue(names.get(0).getWidth() <= 14 * names.get(0).getFont().getSize());
    List<MapSettingsPanel.Value> values = all(panel, MapSettingsPanel.Value.class).toList();
    assertEquals(1, values.stream().map(v -> v.getX()).distinct().count());
    MapSettingsPanel.Value longest = values.stream().filter(v -> v.getText().startsWith("a very long")).findFirst().orElseThrow();
    assertEquals(longest.getText(), longest.getToolTipText());
    assertEquals("By the trace", longest.getAccessibleContext().getAccessibleName());
    assertTrue(longest.getHeight() > 3 * longest.getFont().getSize(), "wrapped");
    assertEquals(new Insets(0, 0, 0, 0), longest.getInsets(), "level with its name");
    assertFalse(longest.isFocusable(), "the keys stay with the machine");
  }

  @Test
  void atTheWidthItOpensWithNothingIsCutAndTheSlidersCanBeDragged() {
    int opens = splitOf(new MapFrame(kept), 700).getDividerLocation();
    MapSettingsPanel panel = panel();
    assertFalse(seen(panel, opens, 300).getHorizontalScrollBar().isVisible(), "sideways scroll at " + opens);
    List<Integer> sliders = all(panel, JSlider.class).map(JSlider::getWidth).toList();
    assertTrue(!sliders.isEmpty() && sliders.stream().allMatch(width -> width >= 80), "sliders " + sliders);
  }

  @Test
  void itScrollsDownAndSidewaysWhenItDoesNotFit() {
    MapSettingsPanel panel = panel();
    JScrollPane narrow = seen(panel, 150, 200);
    assertTrue(narrow.getVerticalScrollBar().isVisible());
    assertTrue(narrow.getHorizontalScrollBar().isVisible());
    assertFalse(seen(panel(), 420, 200).getHorizontalScrollBar().isVisible());
  }

  @Test
  void aRefreshLeavesScrollAndRowsWhereTheyWere() {
    found.set(telling("short"));
    MapSettingsPanel panel = panel();
    JScrollPane side = seen(panel, 340, 200);
    side.getViewport().setViewPosition(new Point(0, 90));
    List<Component> made = all(panel, Component.class).toList();
    found.set(telling("first it is long enough to take some lines of its own in the column, then"));
    panel.refresh();
    for (int twice = 0; twice < 3; twice++) layOut(side);
    int grown = panel.getPreferredSize().height;
    found.set(telling("short"));
    panel.refresh();
    layOut(side);
    assertEquals(grown, panel.getPreferredSize().height, "a shorter text does not pull the rows up");
    assertEquals(new Point(0, 90), side.getViewport().getViewPosition());
    assertEquals(made, all(panel, Component.class).toList());
  }
}
