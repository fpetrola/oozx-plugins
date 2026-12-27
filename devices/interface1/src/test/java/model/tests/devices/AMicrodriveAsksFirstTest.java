package model.tests.devices;

import com.fpetrola.oozx.speccy.devices.interface1.Interface1Frame;
import com.fpetrola.oozx.speccy.devices.interface1.Interface1Peripheral;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.EmulatorWindow;
import com.fpetrola.oozx.speccy.devices.MediaSlot;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;

class AMicrodriveAsksFirstTest {

  @Test
  void aCartridgeWrittenOnIsTakenOutOrCoveredOnlyIfThePersonDiscardsIt() throws Exception {
    Speccy speccy = Speccy.create();
    speccy.init();
    Interface1Peripheral interface1 = (Interface1Peripheral) speccy.peripheralRegistry.find(Interface1Peripheral.class);
    int[] answer = {1};
    int[] asked = {0};
    JInternalFrame[] bay = new JInternalFrame[1];
    SwingUtilities.invokeAndWait(() -> {
      Interface1Frame made = new Interface1Frame();
      made.setMachineWindow(windowOf(speccy));
      bay[0] = made;
    });
    MediaSlot slot = find(bay[0], MediaSlot.class);
    Runnable blank = () -> click(slot, "A blank cartridge, for the machine to format");
    Runnable eject = () -> click(slot, "Take the cartridge out");

    then(speccy, answer, asked, blank);
    assertEquals(0, asked[0], "an empty drive has nothing to lose");
    byte[] written = new byte[10 * 543 + 1];
    interface1.drive(0).insert("a cartridge a session kept", written);
    then(speccy, answer, asked, eject);
    then(speccy, answer, asked, blank);
    assertEquals(2, asked[0]);
    assertTrue(interface1.modified(0), "cancelled, so it is the same cartridge");
    answer[0] = 0;
    then(speccy, answer, asked, eject);
    assertEquals(3, asked[0]);
    assertFalse(interface1.inserted(0));
    SwingUtilities.invokeAndWait(bay[0]::dispose);
  }

  /** A click once the slot has seen what its drive holds, and what it queued for the machine done. */
  private static void then(Speccy speccy, int[] answer, int[] asked, Runnable click) throws Exception {
    Thread.sleep(400);
    SwingUtilities.invokeAndWait(() -> {
      try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class, call -> {
        asked[0]++;
        return answer[0];
      })) {
        click.run();
      }
    });
    speccy.loop.applyWhatWasDeferred();
  }

  private static <T> T find(Container in, Class<T> kind) {
    for (Component one : in.getComponents()) {
      if (kind.isInstance(one)) return kind.cast(one);
      if (one instanceof Container inside && find(inside, kind) != null) return find(inside, kind);
    }
    return null;
  }

  private static JInternalFrame windowOf(Speccy speccy) {
    class Window extends JInternalFrame implements EmulatorWindow {
      public Speccy machine() {
        return speccy;
      }

      public JComponent picture() {
        return null;
      }
    }
    return new Window();
  }

  private static void click(Container in, String tip) {
    button(in, tip).doClick();
  }

  private static AbstractButton button(Container in, String tip) {
    for (Component one : in.getComponents()) {
      if (one instanceof AbstractButton button && tip.equals(button.getToolTipText())) return button;
      if (one instanceof Container inside && button(inside, tip) != null) return button(inside, tip);
    }
    return null;
  }
}
