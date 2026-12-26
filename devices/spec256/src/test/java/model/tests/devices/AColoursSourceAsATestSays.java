package model.tests.devices;

import com.fpetrola.oozx.games.GameData;
import com.fpetrola.oozx.games.GameDataSource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/** A source of colours that are somewhere else until their content is read, as a test says them. */
public class AColoursSourceAsATestSays implements GameDataSource {
  private static final List<Far> SAID = new CopyOnWriteArrayList<>();

  static final class Far implements GameData {
    private final String name;
    private final byte[] colours;
    boolean here, offline, broken;
    Set<String> companions = Set.of("gfx");
    final List<String> brought = new ArrayList<>();

    private Far(String name, byte[] colours) {
      this.name = name;
      this.colours = colours;
    }

    @Override
    public String name() {
      return name;
    }

    @Override
    public String origin() {
      return "remote";
    }

    @Override
    public boolean isHere() {
      return here;
    }

    @Override
    public byte[] content() {
      if (broken) throw new IllegalStateException("broken");
      if (!here) {
        if (offline) throw new UncheckedIOException(new IOException("nobody answers"));
        brought.add(name);
        here = true;
      }
      return colours;
    }

    @Override
    public Optional<byte[]> with(String kind) {
      return "gfx".equals(kind) ? Optional.of(content()) : Optional.empty();
    }

    @Override
    public Set<String> companions() {
      return companions;
    }
  }

  static Far say(String name, byte[] colours) {
    Far far = new Far(name, colours);
    SAID.add(far);
    return far;
  }

  private static Runnable whenAsked = () -> {
  };

  /** Done once, the next time the colours of a game are asked for. */
  static void whenAsked(Runnable what) {
    whenAsked = () -> {
      whenAsked = () -> {
      };
      what.run();
    };
  }

  static void forget() {
    whenAsked = () -> {
    };
    SAID.clear();
  }

  @Override
  public List<GameData> of(String key, String kind) {
    if (!"gfx".equals(kind)) return List.of();
    whenAsked.run();
    return List.copyOf(SAID);
  }
}
