package model.tests.devices;

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.spec256.Alignment;
import com.fpetrola.oozx.speccy.devices.spec256.ComparedCore;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Rules;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Core;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Peripheral;
import com.google.inject.Module;
import model.harness.MachineTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

@EnabledIfSystemProperty(named = "probe", matches = ".+")
@org.junit.jupiter.api.Timeout(value = 30, unit = java.util.concurrent.TimeUnit.MINUTES)
class SpeedProbe extends MachineTest {
  private Speccy started(String snapshot, boolean picture, Module... more) {
    Speccy speccy = AGameAsItLooks.played(snapshot, System.getProperty("keys", ""), more).speccy;
    speccy.picture.active = picture;
    return speccy;
  }

  /** The eight as eight whatever the rules say, to time them against the eight as one. */
  private static Module apart() {
    Planes planes = new Planes();
    Alignment alignment = new Alignment();
    Rules rules = new Rules();
    Spec256Core core = ComparedCore.eightApart(planes, alignment, rules);
    return binder -> {
      binder.bind(Planes.class).toInstance(planes);
      binder.bind(Alignment.class).toInstance(alignment);
      binder.bind(Rules.class).toInstance(rules);
      binder.bind(Spec256Core.class).toInstance(core);
    };
  }

  private void measure(String what, Speccy speccy) {
    runFrames(speccy, 300);
    double best = Double.MAX_VALUE;
    StringBuilder blocks = new StringBuilder();
    for (int block = 0; block < 5; block++) {
      long start = System.nanoTime();
      runFrames(speccy, 300);
      double each = (System.nanoTime() - start) / 1e6 / 300;
      best = Math.min(best, each);
      blocks.append(String.format(" %.2f", each));
    }
    System.out.printf("== %-28s %.2f ms/frame [%s ]%n", what, best, blocks);
  }

  @Test
  void probe() throws Exception {
    String game = System.getProperty("probe");
    Path alone = Files.createTempDirectory("alone").resolve(Path.of(game).getFileName());
    Files.copy(Path.of(game), alone);
    String only = System.getProperty("only", "");
    if (only.isEmpty() || only.equals("one")) measure("one core, picture", started(alone.toString(), true));
    if (only.isEmpty() || only.equals("nine-off")) measure("nine, picture off", started(game, false, apart()));
    if (only.isEmpty() || only.equals("nine-sinclair")) {
      Speccy speccy = started(game, true, apart());
      ((Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class)).inItsColours(false);
      measure("nine, sinclair picture", speccy);
    }
    if (only.isEmpty() || only.equals("nine-colours")) measure("nine, 256 colours", started(game, true, apart()));
    if (only.isEmpty() || only.equals("planes-colours")) {
      Speccy speccy = started(game, true);
      assertEquals("Spec256", speccy.processors.current(), "on the processor that carries the colours");
      measure("planes, 256 colours", speccy);
    }
  }
}
