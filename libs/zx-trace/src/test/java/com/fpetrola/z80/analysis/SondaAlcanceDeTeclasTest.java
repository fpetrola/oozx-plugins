package com.fpetrola.z80.analysis;

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Keys;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.method.techniques.MovedByKeys;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;

/**
 * Hasta dónde llega el seguidor de teclas que ya existe (KeyFlow): de todas las escrituras que las
 * teclas alcanzaron, por celda, cuántas fueron «ella misma ± k», con qué tecla sola apretada y hacia
 * qué lado, con cuántos pasos por memoria y desde qué sitios. Para comparar con lo que se sabe que
 * cada tecla mueve en juegos de verdad conocida.
 */
@EnabledIfSystemProperty(named = "sonda.alcance", matches = ".+")
class SondaAlcanceDeTeclasTest {
  private static final class Reached {
    int writes, moves, hops = Integer.MAX_VALUE;
    final Map<Integer, int[]> byKey = new TreeMap<>();
    final TreeSet<Integer> sites = new TreeSet<>();
  }

  @AfterEach
  void forget() {
    Tracer.reset();
  }

  @Test
  @Timeout(value = 120, unit = TimeUnit.MINUTES)
  void reached() {
    List<Integer> asked = Arrays.stream(System.getProperty("sonda.celdas", "").split(",")).filter(s -> !s.isBlank()).map(s -> Integer.decode(s.trim())).toList();
    String path = System.getProperty("sonda.alcance");
    long started = System.currentTimeMillis();
    List<KeyWrite> writes = new KeyTrace(path).writes();
    Runtime runtime = Runtime.getRuntime();
    System.out.printf("SONDA %s: %d escrituras alcanzadas por teclas, %d s, %d MB%n", path.substring(path.lastIndexOf('/') + 1), writes.size(),
        (System.currentTimeMillis() - started) / 1000, (runtime.totalMemory() - runtime.freeMemory()) >> 20);
    Map<Integer, Reached> cells = new TreeMap<>();
    for (KeyWrite write : writes) {
      Reached cell = cells.computeIfAbsent(write.address(), k -> new Reached());
      cell.writes++;
      if (cell.sites.size() < 6)
        cell.sites.add(write.pc());
      if (!write.self() || write.delta() == 0)
        continue;
      cell.moves++;
      cell.hops = Math.min(cell.hops, write.hops());
      if (Long.bitCount(write.pressed()) == 1)
        cell.byKey.computeIfAbsent(Long.numberOfTrailingZeros(write.pressed()), k -> new int[2])[write.delta() > 0 ? 0 : 1]++;
    }
    List<Integer> order = new ArrayList<>(cells.keySet());
    order.sort(Comparator.comparingInt(address -> -cells.get(address).moves));
    System.out.printf("SONDA %d celdas alcanzadas; las que más se mueven «ella misma ± k» con una sola tecla apretada:%n", cells.size());
    int shown = 0;
    for (int address : order)
      if (shown++ < Integer.getInteger("sonda.mostrar", 16) || asked.contains(address))
        System.out.println("SONDA    " + told(address, cells.get(address), asked.contains(address)));
    for (int address : asked)
      if (!cells.containsKey(address))
        System.out.printf("SONDA    %04X *: las teclas no la alcanzan%n", address);
    Map<Integer, Integer> told = new TreeMap<>();
    for (KeyWrite write : writes)
      if (asked.contains(write.address()) && write.frame() > 300 && told.merge(write.address() << 16 | write.pc(), 1, Integer::sum) <= 4)
        System.out.printf("SONDA    ejemplo, cuadro %d: %04X escrita desde %04X, de %02X a %02X%s; teclas %s; apretadas %s; pasos por memoria %d; decisiones abiertas %s%n", write.frame(), write.address(), write.pc(),
            write.before(), write.after(), write.self() ? " (ella misma ± k)" : "", names(write.keys()), names(write.pressed()), write.hops(),
            write.by().stream().map(d -> String.format("%04X%s", d.pc(), d.cell() < 0 ? "" : String.format(" (mira %04X)", d.cell()))).toList());
    // de cuánto es cada paso «ella misma ± k» de una celda pedida con una sola tecla apretada: separa el paso de caminar del salto al otro borde o de un préstamo pasajero
    Map<String, Map<Integer, Integer>> deltas = new TreeMap<>();
    for (KeyWrite write : writes)
      if (asked.contains(write.address()) && write.self() && write.onlyPressedKey() >= 0)
        deltas.computeIfAbsent(String.format("%04X con %s", write.address(), Keys.name(write.onlyPressedKey())), k -> new TreeMap<>()).merge(write.delta(), 1, Integer::sum);
    deltas.forEach((which, steps) -> System.out.printf("SONDA    pasos de %s: %s%n", which, steps));
    // lo que el juego escribe cuando decide mirando una celda pedida, sin ser ella: por ahí sale, por ejemplo, la sala cuando la X llega al borde
    Map<Integer, int[]> under = new TreeMap<>();
    Map<Integer, java.util.TreeSet<Integer>> values = new TreeMap<>(), from = new TreeMap<>();
    for (KeyWrite write : writes)
      if (!asked.contains(write.address()) && write.address() >= 0x5B00 && write.by().stream().anyMatch(d -> asked.contains(d.cell()))) {
        under.computeIfAbsent(write.address(), k -> new int[1])[0]++;
        values.computeIfAbsent(write.address(), k -> new java.util.TreeSet<>()).add(write.after());
        from.computeIfAbsent(write.address(), k -> new java.util.TreeSet<>()).add(write.pc());
      }
    System.out.printf("SONDA bajo decisiones que miran una celda pedida se escriben %d celdas; las de menos escrituras:%n", under.size());
    under.entrySet().stream().sorted((x, y) -> x.getValue()[0] - y.getValue()[0]).limit(Integer.getInteger("sonda.bajo", 14)).forEach(e -> System.out.printf("SONDA    bajo %04X: %d escrituras, %d valores distintos, sitios %s%n",
        e.getKey(), e.getValue()[0], values.get(e.getKey()).size(), from.get(e.getKey()).stream().map(pc -> String.format("%04X", pc)).toList()));
    Technique.Result result = new MovedByKeys().run(Capture.onlyTrace(new KeyedTrace(new AnalysisDB(), writes, List.of())), Blackboard.EMPTY);
    System.out.printf("SONDA MovedByKeys dice %d hechos; de las celdas pedidas: %s%n", result.facts().size(),
        result.facts().stream().filter(f -> asked.contains(f.lo())).map(f -> f.type() + " " + f.key() + " " + f.proof().evidence().get("steps")).toList());
  }

  private static String names(long keys) {
    StringBuilder names = new StringBuilder();
    for (int key = 0; key < 64; key++)
      if ((keys >> key & 1) != 0)
        names.append(names.length() == 0 ? "" : "+").append(key < Keys.COUNT ? Keys.name(key) : "k" + key);
    return names.length() == 0 ? "-" : names.toString();
  }

  private static String told(int address, Reached cell, boolean asked) {
    StringBuilder keys = new StringBuilder();
    cell.byKey.forEach((key, way) -> keys.append(String.format(" %s:+%d/-%d", Keys.name(key), way[0], way[1])));
    return String.format("%04X%s: %d escrituras alcanzadas, %d «± k»%s, pasos por memoria %s, sitios %s", address, asked ? " *" : "", cell.writes, cell.moves,
        keys.length() == 0 ? "" : " (" + keys.toString().trim() + ")", cell.hops == Integer.MAX_VALUE ? "-" : String.valueOf(cell.hops),
        cell.sites.stream().map(site -> String.format("%04X", site)).toList());
  }
}
