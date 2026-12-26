package model.tests.devices;

import com.fpetrola.oozx.speccy.devices.spec256.Spec256Frame;
import org.junit.jupiter.api.Test;

import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** Clipped onto a machine the window is narrow: a set with a long name neither widens the list nor hides the buttons. */
class TheNarrowWindowTest {
  private static final String LONG = "remote: Atic Atac, recoloured by Jao Paulo (mvvproject/Spec256-Games) (brought when picked)";

  private static Stream<Component> all(Component one) {
    return Stream.concat(Stream.of(one), one instanceof Container many ? Arrays.stream(many.getComponents()).flatMap(TheNarrowWindowTest::all) : Stream.empty());
  }

  private static void layOut(Component one) {
    if (one instanceof Container many) {
      many.doLayout();
      for (Component inside : many.getComponents()) layOut(inside);
    }
  }

  @Test
  @SuppressWarnings("unchecked")
  void aLongNameNeitherWidensTheListNorHidesTheButtons() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      Spec256Frame window = new Spec256Frame();
      JComboBox<Object> sets = (JComboBox<Object>) all(window).filter(JComboBox.class::isInstance).findFirst().orElseThrow();
      int before = sets.getPreferredSize().width;

      sets.addItem(LONG);
      sets.setSelectedIndex(sets.getItemCount() - 1);
      window.setSize(340, 300);
      layOut(window);

      assertEquals(before, sets.getPreferredSize().width);
      for (String said : new String[]{"Colours file...", "Its own"}) {
        AbstractButton button = (AbstractButton) all(window).filter(one -> one instanceof AbstractButton it && said.equals(it.getText())).findFirst().orElseThrow();
        assertTrue(SwingUtilities.convertRectangle(button.getParent(), button.getBounds(), window).getMaxX() <= 340, said);
        assertTrue(button.getWidth() >= button.getPreferredSize().width && button.getHeight() > 0, said);
      }
      int line = sets.getRenderer().getListCellRendererComponent(new javax.swing.JList<>(), LONG, 0, false, false).getPreferredSize().width;
      assertTrue(sets.getSize().width >= line, "the list that drops is as wide as the line: " + sets.getSize().width + " < " + line);
      assertTrue(sets.getWidth() < 340, "" + sets.getWidth());
    });
  }
}
