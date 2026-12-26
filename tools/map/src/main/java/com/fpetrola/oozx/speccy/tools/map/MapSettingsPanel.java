package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.speccy.screen.Knob;
import com.fpetrola.oozx.speccy.windows.KnobRows;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.Scrollable;
import javax.swing.UIManager;
import javax.swing.text.DefaultCaret;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** The map window's side: what it found, how it looks for it, and the screen's own knobs of what is seen over the game. */
final class MapSettingsPanel extends JPanel implements Scrollable {
  private final MapSettings settings;
  private final List<KnobRows> rows = new ArrayList<>();
  private final JPanel found = titled(new JPanel(new GridBagLayout()), "What it found"),
      how = titled(new JPanel(new GridBagLayout()), "How it looks for it"), shown = new JPanel();
  private List<Knob> shownKnobs;

  MapSettingsPanel(MapSettings settings) {
    this.settings = settings;
    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    shown.setLayout(new BoxLayout(shown, BoxLayout.Y_AXIS));
    shown.setAlignmentX(LEFT_ALIGNMENT);
    add(found);
    add(how);
    add(shown);
    add(Box.createVerticalGlue());
    refresh();
  }

  private static JPanel titled(JPanel panel, String title) {
    panel.setBorder(BorderFactory.createTitledBorder(title));
    panel.setAlignmentX(LEFT_ALIGNMENT);
    return panel;
  }

  /** What was found, read again; and the knobs, drawn again only when the screen offers others, else just read again. */
  void refresh() {
    boolean rebuilt = fill(found, settings.found()) | fill(how, settings.how());
    Map<String, List<Knob>> sections = settings.knobs();
    List<Knob> now = sections.values().stream().flatMap(List::stream).toList();
    if (!now.equals(shownKnobs)) {
      shownKnobs = now;
      rows.clear();
      shown.removeAll();
      if (now.isEmpty()) {
        Value none = new Value();
        none.say("Clip the map onto a machine to turn what is seen");
        none.setAlignmentX(LEFT_ALIGNMENT);
        shown.add(none);
      }
      for (Map.Entry<String, List<Knob>> section : sections.entrySet()) {
        KnobRows made = new KnobRows(null);
        rows.add(made);
        // the knobs of a section are of one group: its rows are taken as they come, under the section's own title
        shown.add(titled((JPanel) made.of(section.getValue()).getComponent(0), section.getKey()));
      }
      rebuilt = true;
    } else
      rows.forEach(KnobRows::refresh);
    if (rebuilt) {
      align();
      repaint();
    }
  }

  private static boolean fill(JPanel section, List<String[]> lines) {
    // made once and written over, so a refresh does not rebuild the section nor take away scroll, focus or selection
    boolean rebuilt = section.getComponentCount() != lines.size() * 2;
    if (rebuilt) {
      section.removeAll();
      Insets around = new Insets(2, 6, 2, 6);
      for (int row = 0; row < lines.size(); row++) {
        JLabel name = new JLabel(lines.get(row)[0]);
        Value value = new Value();
        name.setLabelFor(value);
        value.getAccessibleContext().setAccessibleName(name.getText());
        section.add(name, new GridBagConstraints(0, row, 1, 1, 0, 0, GridBagConstraints.NORTHWEST, GridBagConstraints.NONE, around, 0, 0));
        section.add(value, new GridBagConstraints(1, row, 1, 1, 1, 0, GridBagConstraints.NORTHWEST, GridBagConstraints.HORIZONTAL, around, 0, 0));
      }
    }
    for (int line = 0; line < lines.size(); line++)
      ((Value) section.getComponent(line * 2 + 1)).say(lines.get(line)[1]);
    return rebuilt;
  }

  @Override
  public void updateUI() {
    super.updateUI();
    // later: the rows are given the new look after this returns
    if (shown != null) SwingUtilities.invokeLater(this::align);
  }

  private void align() {
    List<JLabel> names = Stream.concat(Stream.of(found, how), Arrays.stream(shown.getComponents()))
        .filter(JPanel.class::isInstance).flatMap(section -> Arrays.stream(((JPanel) section).getComponents()))
        .filter(JLabel.class::isInstance).map(JLabel.class::cast).toList();
    names.forEach(name -> name.setPreferredSize(null));
    int column = Math.min(names.stream().mapToInt(name -> name.getPreferredSize().width).max().orElse(0), 14 * textSize());
    for (JLabel name : names) {
      if (name.getPreferredSize().width > column && (name.getToolTipText() == null || !name.getToolTipText().startsWith(name.getText())))
        name.setToolTipText(name.getText() + (name.getToolTipText() == null ? "" : ": " + name.getToolTipText()));
      Dimension size = new Dimension(column, name.getPreferredSize().height);
      name.setPreferredSize(size);
      name.setMinimumSize(size);
      int next = name.getParent().getComponentZOrder(name) + 1;
      if (name.getLabelFor() == null && next < name.getParent().getComponentCount()) {
        Component control = name.getParent().getComponent(next);
        name.setLabelFor(control instanceof JPanel holder && holder.getComponentCount() > 0 ? holder.getComponent(0) : control);
        // the rows are made for a wider window: at their own widths a whole one is not seen at once
        if (control instanceof JPanel holder && holder.getComponentCount() > 0) narrow(holder.getComponent(0), 8);
        else if (control instanceof JComboBox<?> list) narrow(list, 11);
      }
    }
    revalidate();
  }

  private static void narrow(Component control, int letters) {
    Dimension size = new Dimension(letters * textSize(), control.getPreferredSize().height);
    control.setPreferredSize(size);
    control.setMinimumSize(size);
  }

  private static int textSize() {
    return UIManager.getFont("Label.font").getSize();
  }

  @Override
  public Dimension getPreferredScrollableViewportSize() {
    return getPreferredSize();
  }

  @Override
  public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
    return 2 * textSize();
  }

  @Override
  public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
    return visible.height;
  }

  @Override
  public boolean getScrollableTracksViewportWidth() {
    return getParent() instanceof JViewport view && view.getWidth() >= getMinimumSize().width;
  }

  @Override
  public boolean getScrollableTracksViewportHeight() {
    return false;
  }

  /** A label that wraps, and keeps the height it grew to so that the rows under it do not bounce. */
  static final class Value extends JTextArea {
    private int tallest, measuredAt;

    Value() {
      setEditable(false);
      setLineWrap(true);
      setWrapStyleWord(true);
      // focused, a text takes the keys away from the machine
      setFocusable(false);
    }

    @Override
    public void updateUI() {
      super.updateUI();
      tallest = 0;
      setOpaque(false);
      setFont(UIManager.getFont("Label.font"));
      setForeground(UIManager.getColor("Label.foreground"));
      ((DefaultCaret) getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
      // or what a row says sits lower than its name: a look puts its margin back over setBorder(null)
      setMargin(new Insets(0, 0, 0, 0));
    }

    void say(String text) {
      if (text.equals(getText())) return;
      if (text.equals("-")) tallest = 0;
      setText(text);
      setToolTipText(text);
      revalidate();
    }

    @Override
    public Dimension getPreferredSize() {
      if (getWidth() != measuredAt) {
        measuredAt = getWidth();
        tallest = 0;
      }
      tallest = Math.max(tallest, super.getPreferredSize().height);
      return new Dimension(10 * textSize(), tallest);
    }

    @Override
    public Dimension getMinimumSize() {
      return new Dimension(7 * textSize(), getPreferredSize().height);
    }
  }
}
