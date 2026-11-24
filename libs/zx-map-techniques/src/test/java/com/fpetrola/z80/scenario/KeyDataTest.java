package com.fpetrola.z80.scenario;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.techniques.KeyData;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * THE BYTES THE KEYBOARD IS COMPARED WITH (PLAN-ROLES A6). The code-entry trick of $36307 reads a row
 * of keys (35775, A = in(BC)), masks it and compares it with a byte of a table (35779, cp(A, mem[IX + 0])):
 * the byte is a key code. The recording only saw the table's first entry, 34279.
 */
public class KeyDataTest {
  static TraceStub trick() {
    return new TraceStub().is(35775, "A = in(BC)").edge(35775, 35777, "VAL").is(35777, "A = and(A, 31)")
        .edge(35777, 35779, "VAL").read(35779, 34279, 34279, 12).is(35779, "cp(A, mem[IX + 0])").edge(35779, 35782, "COND");
  }

  static List<Fact> keys(TraceStub trace) {
    return new KeyData().run(trace.capture(), Blackboard.EMPTY).facts().stream().filter(f -> f.type().equals("key_data")).toList();
  }

  @Test
  void aByteComparedWithTheKeyboardIsAKeyCode() {
    List<Fact> said = keys(trick());
    assertEquals(1, said.size(), said.toString());
    assertEquals(34279, said.get(0).lo());
    assertEquals(34279, said.get(0).hi());
  }

  /** a compare with memory whose other side never came from a port: not a key */
  @Test
  void aCompareThatNoPortFeedsIsNoKey() {
    TraceStub noPort = new TraceStub().is(35775, "A = mem[34251]").edge(35775, 35779, "VAL")
        .read(35779, 34279, 34279, 12).is(35779, "cp(A, mem[IX + 0])").edge(35779, 35782, "COND");
    assertEquals(List.of(), keys(noPort));
  }

  @Test
  void withoutTheTraceItSaysSo() {
    assertEquals(true, new KeyData().run(null, Blackboard.EMPTY).noData().contains("trace"));
  }
}
