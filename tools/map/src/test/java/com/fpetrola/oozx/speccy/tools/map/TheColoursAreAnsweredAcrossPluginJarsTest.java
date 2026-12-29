package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.speccy.tools.map.host.HostWithPluginJars;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * THE MAP FINDS SPEC256'S COLOURS WITH THE REAL JARS. In the tests everything shares one class path, so the role is one
 * class and Spec256 answers; in the emulator each plugin has its own loader, and a role carried by both in lib/ is two
 * classes that never meet ("colours: nobody answers"). This loads the installed jars (~/.m2), with the plugins they depend on, in a host without those
 * libraries, the way the emulator does, and asks with the map's ColouredBoxes. Needs `mvn install` of the plugins first.
 */
@Tag("jars")
class TheColoursAreAnsweredAcrossPluginJarsTest {
  private static final String[] PLUGINS = { "coloured-boxes", "device-spectrum128", "device-snapshots", "device-spec256", "tool-map" };
  /** What a plugin carries or is: not the emulator's, so not on the host's class path. */
  private static final List<String> NOT_THE_HOSTS = List.of("oozx-plugins", "/rzx/", "/zx-", "/formats/", "/zxinfo/",
      "/coloured-boxes/", "/device-", "/tool-", "/generated-core/");

  @Test
  void spec256AnswersTheMapsColouredBoxes() throws Exception {
    Path m2 = Path.of(System.getenv("HOME"), ".m2/repository/com/github/fpetrola/oozx");
    Path jars = Files.createTempDirectory("plugin-jars");
    java.util.Deque<String> wanted = new java.util.ArrayDeque<>(List.of(PLUGINS));
    java.util.Set<String> taken = new java.util.HashSet<>();
    while (!wanted.isEmpty()) {
      String plugin = wanted.pop();
      Path jar = m2.resolve(plugin + "/0.2.0/" + plugin + "-0.2.0.jar");
      if (!taken.add(plugin) || !Files.exists(jar)) continue;
      Files.copy(jar, jars.resolve(jar.getFileName()));
      try (java.util.jar.JarFile read = new java.util.jar.JarFile(jar.toFile())) {
        String needs = read.getManifest().getMainAttributes().getValue("Plugin-Dependencies");
        if (needs != null) for (String need : needs.split(",")) wanted.add(need.trim().split("[@?]")[0]);
      }
    }
    assumeTrue(Files.exists(jars.resolve("tool-map-0.2.0.jar")) && Files.exists(jars.resolve("device-spec256-0.2.0.jar")),
        "install the plugins first");
    String classPath = Arrays.stream(System.getProperty("java.class.path").split(File.pathSeparator))
        .filter(entry -> entry.endsWith("test-classes") || !entry.endsWith("target/classes") && NOT_THE_HOSTS.stream().noneMatch(entry::contains))
        .collect(Collectors.joining(File.pathSeparator));
    List<String> command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
        "-Xmx384m", "-cp", classPath, HostWithPluginJars.class.getName(), jars.toString()));
    Process host = new ProcessBuilder(command).redirectErrorStream(true).start();
    String said = new String(host.getInputStream().readAllBytes());
    assertTrue(host.waitFor(2, TimeUnit.MINUTES));
    assertTrue(said.contains("done"), said);
    assertTrue(said.contains("answers com.fpetrola.oozx.speccy.devices.spec256.tags.Spec256ColouredBoxes"), said);
  }
}
