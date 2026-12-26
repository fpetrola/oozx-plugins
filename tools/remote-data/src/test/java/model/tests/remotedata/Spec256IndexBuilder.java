package model.tests.remotedata;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fpetrola.oozx.api.GameFingerprint;
import com.fpetrola.oozx.speccy.modules.snapshot.SnapshotFormat;
import com.fpetrola.oozx.speccy.media.SnapshotPayload;
import com.fpetrola.oozx.speccy.tools.remotedata.RemoteRepository;
import com.fpetrola.oozx.speccy.tools.remotedata.RemoteRepository.Entry;
import com.fpetrola.oozx.speccy.tools.remotedata.RemoteRepository.Filed;
import com.google.common.hash.Hashing;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Writes the index from a clone of the repository: {@code <clone> <index.json>}. What the index already says of a
 * folder's keys and colourist is kept, for that is where it is put right by hand; the rest is worked out again, and what
 * has to be looked at is listed.
 */
public class Spec256IndexBuilder {
  private static final Pattern BY = Pattern.compile("(?i)recolou?ring by:?[ \\t]*(.+)");

  public static void main(String[] args) throws IOException {
    Path clone = Path.of(args[0]), json = Path.of(args[1]);
    ObjectMapper mapper = new ObjectMapper();
    RemoteRepository.Index before = mapper.readValue(json.toFile(), RemoteRepository.Index.class);
    Map<String, Entry> byHand = before.games().stream().collect(Collectors.toMap(Entry::folder, game -> game));
    GameFingerprint.Index catalogue = GameFingerprint.Index.shipped();
    List<String> lines = new ArrayList<>();
    for (Path folder : list(clone).filter(Files::isDirectory).filter(folder -> !folder.getFileName().toString().startsWith("."))
        .toList()) {
      String name = folder.getFileName().toString();
      Path packed = one(folder, "(?i).*\\.ezx");
      Path gfx = one(folder, "(?i)(?!rom0\\.).*\\.gfx");
      Map<String, Filed> files = gfx == null ? Map.of("ezx", filed(packed)) : beside(folder, gfx);
      List<String> carries = gfx != null ? null
          : dev.plugdesk.app.Plugins.found(SnapshotFormat.class).stream()
              .flatMap(format -> format.carriedIn(packed.toFile()).keySet().stream()).sorted().toList();
      Path snapshot = gfx == null ? packed : one(folder, "(?i)" + Pattern.quote(stem(gfx)) + "\\.sna");
      GameFingerprint.Match match = catalogue.identify(GameFingerprint.of(SnapshotPayload.of(snapshot.toFile())),
          GameFingerprint.of(SnapshotPayload.inSight(snapshot.toFile())));
      String found = match != null && match.score() >= 0.2 ? match.game().id : "sha256-" + filed(snapshot).sha256();
      Entry had = byHand.get(name);
      List<String> keys = had != null ? had.keys() : List.of(found);
      String by = had != null ? had.by() : recolouredBy(folder).orElse(null);
      lines.add("{\"folder\": %s, \"keys\": %s,%s%s\n   \"files\": %s}".formatted(mapper.writeValueAsString(name),
          mapper.writeValueAsString(keys), by == null ? "" : " \"by\": " + mapper.writeValueAsString(by) + ",",
          carries == null ? "" : " \"carries\": " + mapper.writeValueAsString(carries) + ",",
          mapper.writeValueAsString(files)));
      System.out.printf("%s | %s | %s %.2f | %s%s%n", name, keys, match == null ? "-" : match.game().id + " " + match.game().title,
          match == null ? 0 : match.score(), by, keys.contains(found) ? "" : "  <- look: recognised as " + found);
    }
    Files.writeString(json, "{\"kind\": %s, \"from\": %s, \"base\": %s,\n \"games\": [\n  %s\n]}\n".formatted(
        mapper.writeValueAsString(before.kind()), mapper.writeValueAsString(before.from()),
        mapper.writeValueAsString(before.base()), String.join(",\n  ", lines)));
  }

  /**
   * The files under the colours' name, but what is another way of having the game; the ROM's colours serve as gfb. The
   * snapshot is the game itself: it goes only where nothing else says which bank the last third of the colours is.
   */
  private static Map<String, Filed> beside(Path folder, Path gfx) {
    Map<String, Filed> files = list(folder).filter(file -> stem(file).equalsIgnoreCase(stem(gfx)))
        .filter(file -> !ending(file).matches("ezx|tap|txt|png"))
        .collect(Collectors.toMap(Spec256IndexBuilder::ending, Spec256IndexBuilder::filed, (first, then) -> first, LinkedHashMap::new));
    Filed snapshot = files.get("sna");
    if (snapshot != null && !saysWhatIsMissing(folder.resolve(snapshot.name()), files)) files.remove("sna");
    Path rom = one(folder, "(?i)rom0\\.gfx");
    if (rom != null) files.putIfAbsent("gfb", filed(rom));
    return files;
  }

  /** Spec256 reads a snapshot only when it is a 128K's, for the bank at its top, which a file of that bank covers. */
  private static boolean saysWhatIsMissing(Path snapshot, Map<String, Filed> files) {
    byte[] sna = bytes(snapshot);
    return (sna.length == 131103 || sna.length == 147487) && !files.containsKey("gf" + (sna[27 + 0xc000 + 2] & 7));
  }

  private static Optional<String> recolouredBy(Path folder) {
    return list(folder).filter(file -> file.getFileName().toString().equalsIgnoreCase("readme.txt")).findFirst()
        .map(Spec256IndexBuilder::text).flatMap(text -> BY.matcher(text).results().findFirst())
        .map(by -> by.group(1).strip());
  }

  private static String text(Path file) {
    try {
      return Files.readString(file, StandardCharsets.ISO_8859_1);
    } catch (IOException unreadable) {
      throw new UncheckedIOException(unreadable);
    }
  }

  private static Filed filed(Path file) {
    return new Filed(file.getFileName().toString(), Hashing.sha256().hashBytes(bytes(file)).toString());
  }

  private static byte[] bytes(Path file) {
    try {
      return Files.readAllBytes(file);
    } catch (IOException unreadable) {
      throw new UncheckedIOException(unreadable);
    }
  }

  private static String stem(Path file) {
    return file.getFileName().toString().replaceFirst("\\.[^.]*$", "");
  }

  private static String ending(Path file) {
    return file.getFileName().toString().replaceFirst(".*\\.", "").toLowerCase();
  }

  private static Path one(Path folder, String name) {
    return list(folder).filter(file -> file.getFileName().toString().matches(name)).findFirst().orElse(null);
  }

  private static Stream<Path> list(Path folder) {
    try (Stream<Path> files = Files.list(folder)) {
      return files.sorted().toList().stream();
    } catch (IOException unreadable) {
      throw new UncheckedIOException(unreadable);
    }
  }
}
