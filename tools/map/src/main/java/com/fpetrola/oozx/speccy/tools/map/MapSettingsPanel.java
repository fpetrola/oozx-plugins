package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.speccy.screen.Knob;
import com.fpetrola.oozx.speccy.windows.KnobRows;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The map window's side: what it found, how it looks for it, and what is seen over the game, each in a section. The knobs are
 * the screen's own, drawn by the same rows as its settings window; what is found is read again each time {@link #refresh} is
 * called, on the Swing thread.
 */
final class MapSettingsPanel extends JPanel {
  private final MapSettings settings;
  private final List<KnobRows> rows = new ArrayList<>();
  private final JPanel found = section("What it found"), how = section("How it looks for it"), shown = new JPanel();
  private List<Knob> shownKnobs = List.of();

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

  private static JPanel section(String title) {
    JPanel panel = new JPanel(new GridLayout(0, 2, 6, 2));
    panel.setBorder(BorderFactory.createTitledBorder(title));
    panel.setAlignmentX(LEFT_ALIGNMENT);
    return panel;
  }

  /** What was found, read again; and the knobs, drawn again only when the screen offers others, else just read again. */
  void refresh() {
    fill(found, settings.found());
    fill(how, settings.how());
    Map<String, List<Knob>> sections = settings.knobs();
    List<Knob> now = sections.values().stream().flatMap(List::stream).toList();
    if (!now.equals(shownKnobs)) {
      shownKnobs = now;
      rows.clear();
      shown.removeAll();
      if (now.isEmpty()) {
        shown.add(new JLabel("Clip the map onto a machine to turn what is seen"));
      }
      for (Map.Entry<String, List<Knob>> section : sections.entrySet()) {
        KnobRows made = new KnobRows(null);
        JComponent body = made.of(section.getValue());
        body.setBorder(BorderFactory.createTitledBorder(section.getKey()));
        body.setAlignmentX(LEFT_ALIGNMENT);
        rows.add(made);
        shown.add(body);
      }
      shown.revalidate();
      shown.repaint();
    } else
      rows.forEach(KnobRows::refresh);
  }

  private static void fill(JPanel section, List<String[]> lines) {
    // the labels are made once and written over, so a refresh twice a second does not rebuild the section
    if (section.getComponentCount() != lines.size() * 2) {
      section.removeAll();
      for (String[] line : lines) {
        JLabel label = new JLabel(line[0]), value = new JLabel(line[1]);
        label.setLabelFor(value);
        section.add(label);
        section.add(value);
      }
      section.revalidate();
    }
    for (int line = 0; line < lines.size(); line++) {
      JLabel value = (JLabel) section.getComponent(line * 2 + 1);
      if (!value.getText().equals(lines.get(line)[1])) {
        value.setText(lines.get(line)[1]);
        value.setToolTipText(lines.get(line)[1]);
      }
    }
  }
}
