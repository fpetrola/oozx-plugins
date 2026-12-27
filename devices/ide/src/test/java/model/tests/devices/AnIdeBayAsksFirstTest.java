package model.tests.devices;

import com.fpetrola.oozx.speccy.devices.IdeBayFrame;
import com.fpetrola.oozx.speccy.devices.ide.IdeInterface;
import com.fpetrola.oozx.speccy.devices.ide.MassStorage;
import com.fpetrola.oozx.speccy.peripherals.Peripheral;
import com.fpetrola.oozx.speccy.peripherals.Pluggable;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.EmulatorWindow;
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
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;
class AnIdeBayAsksFirstTest {

  private interface Board extends Peripheral, Pluggable, IdeInterface {
  }

  @Test
  void aHardDiskWrittenOnIsTakenOutOnlyIfThePersonDiscardsIt() throws Exception {
    Speccy speccy = Speccy.create();
    speccy.init();
    MassStorage drive = mock(MassStorage.class);
    when(drive.present()).thenReturn(true);
    when(drive.dirty()).thenReturn(true);
    when(drive.filename()).thenReturn("disk.hdf");
    when(drive.name()).thenReturn("disk.hdf");
    Board board = mock(Board.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
    when(board.units()).thenReturn(1);
    when(board.drive(0)).thenReturn(drive);
    when(board.status()).thenReturn("");
    int[] answer = {1};
    SwingUtilities.invokeAndWait(() -> {
      IdeBayFrame<Board> bay = new IdeBayFrame<>("IDE", Board.class, "disk", "hdf", "master") {
        @Override
        protected Board find(Speccy machine) {
          return board;
        }
      };
      bay.setMachineWindow(windowOf(speccy));
      try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class, call -> answer[0])) {
        click(bay, "Take the master disk out");
        speccy.loop.applyWhatWasDeferred();
        verify(board, never()).eject(0);
        answer[0] = 0;
        click(bay, "Take the master disk out");
        speccy.loop.applyWhatWasDeferred();
        verify(board).eject(0);
      }
      bay.dispose();
    });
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
