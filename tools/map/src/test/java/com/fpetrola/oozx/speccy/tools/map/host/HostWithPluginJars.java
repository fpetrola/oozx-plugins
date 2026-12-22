package com.fpetrola.oozx.speccy.tools.map.host;

import com.fpetrola.oozx.speccy.devices.Equipment;
import dev.crystal.plugins.runtime.PluginService;
import dev.crystal.plugins.runtime.PluginSources;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * THE EMULATOR, AS FAR AS THE COLOURS GO: a host whose class path has the emulator and the framework but none of the
 * libraries the plugins carry, loading the plugin jars of a folder each in its own loader. It asks the role the way the
 * map does - with the map's own ColouredBoxes class - and prints who answers, one class name per line.
 */
public final class HostWithPluginJars {
  public static void main(String[] args) throws Exception {
    Path cache = Files.createTempDirectory("plugin-cache");
    PluginService service = PluginService.builder().source(PluginSources.directory(Path.of(args[0])))
        .cacheDirectory(cache).applicationImplementations(false).build();
    service.installAll();
    service.start();
    service.plugins().forEach(p -> System.out.println("plugin " + p.id() + " " + p.status() + " " + p.failure()));
    Equipment map = service.snapshot(Equipment.class).stream()
        .filter(e -> e.getClass().getName().equals("com.fpetrola.oozx.speccy.tools.map.MapEquipment")).findFirst()
        .orElseThrow(() -> new IllegalStateException("tool-map did not load: " + service.plugins()));
    Class<?> role = map.getClass().getClassLoader().loadClass("com.fpetrola.z80.method.colour.ColouredBoxes");
    service.snapshot(role).forEach(answer -> System.out.println("answers " + answer.getClass().getName()));
    System.out.println("done");
    service.close();
    System.exit(0);
  }
}
