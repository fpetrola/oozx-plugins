package com.fpetrola.oozx.speccy.devices.spec256;

import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.stmt.*;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

/**
 * Turns the flattened statements of one processor into those of eight, byte <i>k</i> of a long being processor <i>k</i>.
 * The statements become a graph of values; what every lane has alike is written once, the rest eight times, or once over
 * longs where only bytes are moved or combined bit by bit, or as an operation of the word library where that one gives
 * the same as the graph on every input.
 */
final class LaneUnroller {
  /** A long some bits of a register of the flattened code are kept in: byte <i>k</i> has them for lane <i>k</i>, shifted down. */
  record Part(String word, int shift, int bits) {
  }

  /**
   * What is particular to the processor being unrolled, as it is written in the generated code.
   *
   * @param kept    the registers each lane has its own of, by the name the flattened code gives them
   * @param machine what every register starts an instruction with in all lanes, or the bits of it that no lane keeps
   * @param answers what the calls of the flattened code give, the same in every lane
   * @param unheard whose calls made for what they do, not for what they give, are nothing to the lanes
   * @param words   the class whose static methods over longs may stand for a computation
   */
  record Processor(Map<String, List<Part>> kept, Map<String, String> machine, Map<String, String> answers,
                   Set<String> unheard, Map<String, int[]> arrays, Class<?> words) {
  }

  /** One object for each computation, so that it is told apart by itself and not by walking all it is made of. */
  record Node(String op, int value, String name, List<Node> args) {
    @Override
    public boolean equals(Object other) {
      return this == other;
    }

    @Override
    public int hashCode() {
      return System.identityHashCode(this);
    }
  }

  private record Write(Node guard, Node address, Node value) {
  }

  private static final Set<String> BOOLEAN = Set.of("==", "!=", "<", ">", "<=", ">=", "||", "&&", "!", "ask");

  private final Processor config;
  private final Map<String, Method> words = new TreeMap<>();
  private final Map<List<Object>, Node> nodes = new HashMap<>();
  private final Map<String, Node> env = new LinkedHashMap<>();
  private final List<Object> events = new ArrayList<>();
  /** What was read since the last write, by address. */
  private final Map<Node, Node> loaded = new HashMap<>();
  private final Map<Node, Node> shortcuts = new HashMap<>();
  private final Map<String, Node> searched;
  private Node guard;
  private int reads;

  /** @param searched what was searched for in other instructions, by its shape, and what was found */
  LaneUnroller(Processor config, Map<String, Node> searched) {
    this.config = config;
    this.searched = searched;
    for (Method m : config.words().getDeclaredMethods())
      if (Modifier.isStatic(m.getModifiers()) && m.getReturnType() == long.class
          && Arrays.stream(m.getParameterTypes()).allMatch(p -> p == long.class)) words.put(m.getName(), m);
    config.machine().forEach((name, written) -> env.put(name, node("same", 0xffff, written)));
    config.kept().forEach((name, parts) -> {
      int covered = parts.stream().mapToInt(p -> p.bits << p.shift).reduce(0, (x, y) -> x | y);
      Node value = config.machine().containsKey(name) ? and(env.get(name), constant(~covered & 0xffff)) : constant(0);
      for (Part part : parts) value = or(value, binary("<<", node("lane", part.bits, part.word), constant(part.shift)));
      env.put(name, value);
    });
  }

  private Node node(String op, int value, String name, Node... args) {
    List<Node> of = List.of(args);
    return nodes.computeIfAbsent(List.of(op, value, name, of), k -> new Node(op, value, name, of));
  }

  private Node constant(int value) {
    return node("const", value, "");
  }

  private Node or(Node a, Node b) {
    return binary("|", a, b);
  }

  private Node and(Node a, Node b) {
    return binary("&", a, b);
  }

  private Node binary(String op, Node a, Node b) {
    if (a.op.equals("const") && b.op.equals("const")) return constant(apply(op, a.value, b.value));
    if ((op.equals("<<") || op.equals(">>")) && b.op.equals("const") && b.value == 0) return a;
    if (op.equals(">>") && a.op.equals("<<") && a.args.get(1) == b && ones(a.args.get(0)) << b.value >>> b.value == ones(a.args.get(0)))
      return a.args.get(0);
    if (op.equals("&")) {
      if (a.op.equals("const") && !b.op.equals("const")) return binary(op, b, a);
      if ((ones(a) & ones(b)) == 0) return constant(0);
      if (b.op.equals("const") && (ones(a) & ~b.value) == 0) return a;
      if (b.op.equals("const") && (a.op.equals("&") || a.op.equals("|"))) {
        Node kept = demanded(a, b.value);
        if (kept != a) return binary(op, kept, b);
      }
    }
    if (op.equals("|") || op.equals("^")) {
      if (ones(a) == 0) return b;
      if (ones(b) == 0) return a;
    }
    return node(op, 0, "", a, b);
  }

  private Node choose(Node condition, Node then, Node otherwise) {
    if (condition.op.equals("const")) return condition.value != 0 ? then : otherwise;
    return then == otherwise ? then : node("?", 0, "", condition, then, otherwise);
  }

  /** The bits that can be one. */
  private int ones(Node n) {
    return switch (n.op) {
      case "const", "lane", "same" -> n.value;
      case "read" -> 0xff;
      case "&" -> ones(n.args.get(0)) & ones(n.args.get(1));
      case "|", "^" -> ones(n.args.get(0)) | ones(n.args.get(1));
      case "?" -> ones(n.args.get(1)) | ones(n.args.get(2));
      case "<<" -> n.args.get(1).op.equals("const") ? ones(n.args.get(0)) << n.args.get(1).value : -1;
      case ">>", ">>>" -> n.args.get(1).op.equals("const") ? ones(n.args.get(0)) >>> n.args.get(1).value : -1;
      case "+" -> {
        long top = Integer.toUnsignedLong(ones(n.args.get(0))) + Integer.toUnsignedLong(ones(n.args.get(1)));
        yield top > Integer.MAX_VALUE ? -1 : (Integer.highestOneBit((int) top) << 1) - 1;
      }
      case "table" -> Arrays.stream(config.arrays().get(n.name)).reduce(0, (x, y) -> x | y);
      default -> BOOLEAN.contains(n.op) ? 1 : -1;
    };
  }

  /** The same value where only the bits asked for are looked at. */
  private Node demanded(Node n, int bits) {
    if (n.op.equals("const")) return constant(n.value & bits);
    if ((ones(n) & bits) == 0) return constant(0);
    List<Node> a = n.args;
    boolean byConstant = a.size() == 2 && a.get(1).op.equals("const");
    return switch (n.op) {
      case "&" -> byConstant ? (ones(a.get(0)) & bits & ~a.get(1).value) == 0 ? demanded(a.get(0), bits)
          : and(demanded(a.get(0), bits & a.get(1).value), constant(bits & a.get(1).value)) : and(demanded(a.get(0), bits), demanded(a.get(1), bits));
      case "|", "^" -> binary(n.op, demanded(a.get(0), bits), demanded(a.get(1), bits));
      case "?" -> choose(a.get(0), demanded(a.get(1), bits), demanded(a.get(2), bits));
      case "<<" -> byConstant ? binary("<<", demanded(a.get(0), bits >>> a.get(1).value), a.get(1)) : n;
      case ">>", ">>>" -> byConstant ? binary(">>", demanded(a.get(0), bits << a.get(1).value), a.get(1)) : n;
      default -> n;
    };
  }

  /** What is kept of a value in a lane, where there is no room for more bits than asked. */
  private Node fitted(Node n, int bits) {
    Node value = demanded(n, bits);
    if ((ones(value) & ~bits) == 0) return value;
    return value.op.equals("?") ? choose(value.args.get(0), fitted(value.args.get(1), bits), fitted(value.args.get(2), bits))
        : node("&", 0, "", value, constant(bits));
  }

  /** {@code x == y || c ? y : x} chooses as {@code c ? y : x}, which asks nothing of each lane. */
  private Node settled(Node n) {
    if (!n.op.equals("?") || !n.args.get(0).op.equals("||")) return n;
    Node condition = n.args.get(0), equal = condition.args.get(0), y = n.args.get(1), x = n.args.get(2);
    boolean same = equal.op.equals("==") && equal.args.contains(x) && equal.args.contains(y);
    return same ? choose(condition.args.get(1), y, x) : n;
  }

  /** The bytes of a value above the first, moved down without working them out where they are only placed there. */
  private Node above(Node n, int by) {
    if ((ones(n) >>> by) == 0) return constant(0);
    return switch (n.op) {
      case "|" -> or(above(n.args.get(0), by), above(n.args.get(1), by));
      case "?" -> choose(n.args.get(0), above(n.args.get(1), by), above(n.args.get(2), by));
      case "<<" -> n.args.get(1).value == by ? n.args.get(0) : binary(">>", n, constant(by));
      default -> binary(">>", n, constant(by));
    };
  }

  private static int apply(String op, int a, int b) {
    return switch (op) {
      case "+" -> a + b;
      case "-" -> a - b;
      case "*" -> a * b;
      case "&" -> a & b;
      case "|" -> a | b;
      case "^" -> a ^ b;
      case "<<" -> a << b;
      case ">>" -> a >> b;
      case ">>>" -> a >>> b;
      case "==" -> a == b ? 1 : 0;
      case "!=" -> a != b ? 1 : 0;
      case "<" -> a < b ? 1 : 0;
      case ">" -> a > b ? 1 : 0;
      case "<=" -> a <= b ? 1 : 0;
      case ">=" -> a >= b ? 1 : 0;
      case "||" -> a | b;
      case "&&" -> a & b;
      default -> throw new UnsupportedOperationException(op);
    };
  }

  /** The body of a method that does in eight lanes what the statements do in one: empty where they change nothing kept. */
  String unroll(List<Statement> statements) {
    Map<String, Node> before = new HashMap<>(env);
    statements.forEach(this::run);
    Map<String, Node> outputs = new LinkedHashMap<>();
    config.kept().forEach((name, parts) -> parts.forEach(part -> {
      Node value = fitted(above(env.get(name), part.shift), part.bits);
      if (value != fitted(above(before.get(name), part.shift), part.bits)) outputs.put(part.word, value);
    }));
    List<Node> computed = new ArrayList<>(outputs.values());
    events.forEach(e -> {
      if (e instanceof Write w) {
        computed.add(w.value);
        computed.add(w.address);
        if (w.guard != null && varies(w.guard)) computed.add(mask(w.guard));
      }
    });
    shorten(computed);
    return new Writer(computed).write(outputs);
  }

  /** A byte per lane with all its bits where the condition holds. */
  private Node mask(Node condition) {
    return fitted(choose(condition, constant(0xff), constant(0)), 0xff);
  }

  private void run(Statement statement) {
    if (statement instanceof BlockStmt block) block.getStatements().forEach(this::run);
    else if (statement instanceof IfStmt branch) {
      Node condition = value(branch.getCondition()), outer = guard;
      if (condition.op.equals("const")) {
        if (condition.value != 0) run(branch.getThenStmt());
        else branch.getElseStmt().ifPresent(this::run);
        return;
      }
      Map<String, Node> before = new LinkedHashMap<>(env);
      guard = both(outer, condition);
      run(branch.getThenStmt());
      Map<String, Node> then = new LinkedHashMap<>(env);
      env.clear();
      env.putAll(before);
      guard = both(outer, node("!", 0, "", condition));
      branch.getElseStmt().ifPresent(this::run);
      guard = outer;
      then.forEach((name, value) -> env.merge(name, value, (otherwise, same) -> choose(condition, value, otherwise)));
    } else if (statement instanceof ExpressionStmt es) {
      Expression e = es.getExpression();
      if (e instanceof VariableDeclarationExpr declaration)
        declaration.getVariables().forEach(v -> v.getInitializer().ifPresent(i -> env.put(v.getNameAsString(), value(i))));
      else if (e instanceof MethodCallExpr call) {
        String scope = call.getScope().map(Object::toString).orElse("");
        if (scope.equals("memory") && call.getNameAsString().equals("write")) {
          events.add(new Write(guard, value(call.getArgument(0)), fitted(value(call.getArgument(1)), 0xff)));
          loaded.clear();
        } else if (!config.unheard().contains(scope)) value(e);
        else if (call.getArguments().stream().anyMatch(this::hasEffects))
          throw new UnsupportedOperationException("effects in what nobody hears: " + call);
      } else value(e);
    } else if (!(statement instanceof EmptyStmt)) throw new UnsupportedOperationException("statement " + statement);
  }

  private Node both(Node outer, Node condition) {
    return outer == null ? condition : binary("&&", outer, condition);
  }

  /** The value of what may not be computed: it may change nothing. */
  private Node onlyValue(Expression e) {
    Map<String, Node> before = new HashMap<>(env);
    Node value = value(e);
    if (!env.equals(before)) throw new UnsupportedOperationException("changes what may not happen: " + e);
    return value;
  }

  private boolean hasEffects(Expression e) {
    return e.findFirst(Expression.class, x -> x instanceof AssignExpr
        || x instanceof UnaryExpr u && u.getOperator().asString().length() == 2
        || x instanceof MethodCallExpr c && !called(c).equals("memory.read") && !config.answers().containsKey(called(c))).isPresent();
  }

  private static String called(MethodCallExpr call) {
    return call.getScope().map(s -> s + ".").orElse("") + call.getNameAsString();
  }

  private Node value(Expression e) {
    if (e instanceof EnclosedExpr enclosed) return value(enclosed.getInner());
    if (e instanceof IntegerLiteralExpr n) return constant(n.asNumber().intValue());
    if (e instanceof BooleanLiteralExpr b) return constant(b.getValue() ? 1 : 0);
    if (e instanceof NameExpr name) return Objects.requireNonNull(env.get(name.getNameAsString()), () -> "nothing known of " + name);
    if (e instanceof AssignExpr assign) {
      String target = assign.getTarget().asNameExpr().getNameAsString(), operator = assign.getOperator().asString();
      Node value = value(assign.getValue());
      if (operator.length() > 1) value = binary(operator.substring(0, operator.length() - 1), value(assign.getTarget()), value);
      env.put(target, value);
      return value;
    }
    if (e instanceof UnaryExpr u && u.getExpression() instanceof NameExpr name && u.getOperator().asString().length() == 2) {
      Node before = value(name), after = binary(u.getOperator().asString().substring(1), before, constant(1));
      env.put(name.getNameAsString(), after);
      return u.isPostfix() ? before : after;
    }
    if (e instanceof BinaryExpr b) {
      boolean shortCircuit = b.getOperator() == BinaryExpr.Operator.AND || b.getOperator() == BinaryExpr.Operator.OR;
      return binary(b.getOperator().asString(), value(b.getLeft()), shortCircuit ? onlyValue(b.getRight()) : value(b.getRight()));
    }
    if (e instanceof UnaryExpr u) return switch (u.getOperator()) {
      case BITWISE_COMPLEMENT -> binary("^", value(u.getExpression()), constant(-1));
      case MINUS -> binary("-", constant(0), value(u.getExpression()));
      case LOGICAL_COMPLEMENT -> node("!", 0, "", value(u.getExpression()));
      default -> throw new UnsupportedOperationException(e.toString());
    };
    if (e instanceof CastExpr cast) return switch (cast.getType().asString()) {
      case "int" -> value(cast.getExpression());
      case "byte" -> binary("-", binary("^", and(value(cast.getExpression()), constant(0xff)), constant(0x80)), constant(0x80));
      default -> throw new UnsupportedOperationException(e.toString());
    };
    if (e instanceof ConditionalExpr c) return choose(value(c.getCondition()), onlyValue(c.getThenExpr()), onlyValue(c.getElseExpr()));
    if (e instanceof ArrayAccessExpr access) return node("table", 0, access.getName().toString(), value(access.getIndex()));
    if (e instanceof MethodCallExpr call) {
      String called = called(call);
      if (called.equals("memory.read")) {
        return loaded.computeIfAbsent(value(call.getArgument(0)), address -> {
          Node read = node("read", reads++, "", address);
          events.add(read);
          return read;
        });
      }
      String written = Objects.requireNonNull(config.answers().get(called), () -> "not said what " + called + " is");
      if (Character.isDigit(written.charAt(0))) return constant(Integer.decode(written));
      if (call.getArguments().isEmpty()) return node("same", 0xffff, written);
      return node("ask", 0, written, value(call.getArgument(0)));
    }
    throw new UnsupportedOperationException("expression " + e);
  }

  private final Map<Node, Boolean> varies = new HashMap<>();

  private boolean varies(Node n) {
    Boolean known = varies.get(n);
    if (known == null) {
      known = n.op.equals("lane") || n.op.equals("read") || n.args.stream().anyMatch(this::varies);
      varies.put(n, known);
    }
    return known;
  }

  private boolean wordable(Node n) {
    if (shortcuts.containsKey(n) || n.op.equals("word")) return true;
    if ((ones(n) & ~0xff) != 0) return false;
    if (!varies(n) || n.op.equals("lane") || n.op.equals("read")) return true;
    return switch (n.op) {
      case "&", "|", "^" -> n.args.stream().allMatch(this::wordable);
      case "?" -> !varies(n.args.get(0)) && wordable(n.args.get(1)) && wordable(n.args.get(2));
      default -> false;
    };
  }

  private void leaves(Node n, Set<Node> found) {
    if (n.op.equals("lane") || n.op.equals("read") || n.op.equals("same") || n.op.equals("ask")) found.add(n);
    else n.args.forEach(arg -> leaves(arg, found));
  }

  /** A term over longs is a leaf of the computation, or a "word": a constant, or a method of the library over terms. */
  private long on(Node term, Map<Node, Long> words) {
    if (!term.op.equals("word")) return words.get(term);
    if (term.args.isEmpty()) return term.name.equals("0L") ? 0 : Lanes.EVERY_PLANE;
    return call(this.words.get(term.name), term.args.stream().map(t -> (Object) on(t, words)).toArray());
  }

  private static long call(Method method, Object[] given) {
    try {
      return (long) method.invoke(null, given);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  private boolean over(Node term, List<Node> in) {
    return term.op.equals("word") ? term.args.stream().allMatch(t -> over(t, in)) : in.contains(term);
  }

  /** The smallest terms first, and those already found for this instruction as if they were leaves. */
  private void shorten(Collection<Node> outputs) {
    List<Node> wanted = outputs.stream().filter(n -> (ones(n) & ~0xff) == 0 && !wordable(n)).sorted(Comparator.comparingInt(n -> {
      Set<Node> found = new HashSet<>();
      leaves(n, found);
      return found.size();
    })).toList();
    List<Node> found = new ArrayList<>();
    for (Node target : wanted) {
      Set<Node> set = new LinkedHashSet<>();
      leaves(target, set);
      List<Node> in = List.copyOf(set);
      if (in.stream().anyMatch(n -> !varies(n)) || in.stream().mapToInt(n -> Integer.bitCount(ones(n))).sum() > 17) continue;
      String asked = shape(target, in);
      if (!searched.containsKey(asked)) {
        Node term = search(target, in, found);
        searched.put(asked, term == null ? null : placed(term, in::indexOf, null));
      }
      Node term = searched.get(asked);
      if (term == null) continue;
      term = placed(term, null, in);
      found.add(term);
      shortcuts.put(target, term);
    }
  }

  /** A computation with its leaves by place, so that the same one over other registers is searched once. */
  private String shape(Node n, List<Node> in) {
    return in.contains(n) ? "#" + in.indexOf(n) + "/" + ones(n)
        : n.op + n.value + n.name + n.args.stream().map(a -> shape(a, in)).collect(Collectors.joining(",", "(", ")"));
  }

  private Node placed(Node term, ToIntFunction<Node> out, List<Node> in) {
    if (term.op.equals("word")) return node("word", 0, term.name, term.args.stream().map(a -> placed(a, out, in)).toArray(Node[]::new));
    return out != null ? node("leaf", out.applyAsInt(term), "") : in.get(term.value);
  }

  private Node search(Node target, List<Node> in, List<Node> known) {
    int inputs = in.stream().mapToInt(n -> 1 << Integer.bitCount(ones(n))).reduce(1, (x, y) -> x * y);
    List<Map<Node, Long>> samples = new ArrayList<>();
    List<Long> expected = new ArrayList<>();
    Random random = new Random(1);
    for (int i = 0; i < 24; i++) sample(target, in, lane -> random.nextInt(inputs), samples, expected);
    List<Node> ground = new ArrayList<>(known.stream().filter(t -> over(t, in)).toList());
    ground.addAll(in);
    ground.add(node("word", 0, "0L"));
    ground.add(node("word", 0, "EVERY_PLANE"));
    Map<Node, long[]> values = new HashMap<>();
    ground.forEach(t -> values.put(t, samples.stream().mapToLong(s -> on(t, s)).toArray()));
    Set<String> seen = new HashSet<>();
    List<Node> deeper = new ArrayList<>();
    for (int depth = 1; depth <= 2; depth++) {
      List<Node> nested = depth == 1 ? List.of() : List.copyOf(deeper);
      for (Method method : words.values()) {
        int arity = method.getParameterCount();
        for (int at = depth == 1 ? -1 : 0; at < (depth == 1 ? 0 : arity); at++) {
          List<List<Node>> choices = new ArrayList<>();
          for (int i = 0; i < arity; i++) choices.add(i == at ? nested : ground);
          if (choices.stream().anyMatch(List::isEmpty)) continue;
          for (int[] pick = new int[arity]; pick != null; pick = next(pick, choices)) {
            Node[] args = new Node[arity];
            for (int i = 0; i < arity; i++) args[i] = choices.get(i).get(pick[i]);
            long[] said = new long[samples.size()];
            Object[] given = new Object[arity];
            boolean same = true;
            for (int s = 0; s < said.length && (same || depth == 1); s++) {
              for (int i = 0; i < arity; i++) given[i] = values.get(args[i])[s];
              said[s] = call(method, given);
              same &= said[s] == expected.get(s);
            }
            if (same) {
              Node term = node("word", 0, method.getName(), args);
              if (onEveryInput(term, target, in, inputs)) return term;
            }
            if (depth == 1 && seen.add(Arrays.toString(said))) {
              Node term = node("word", 0, method.getName(), args);
              deeper.add(term);
              values.put(term, said);
            }
          }
        }
      }
    }
    return null;
  }

  private static int[] next(int[] pick, List<List<Node>> choices) {
    for (int i = 0; i < pick.length; i++) {
      if (++pick[i] < choices.get(i).size()) return pick;
      pick[i] = 0;
    }
    return null;
  }

  /** Every input of the computation, in every lane, with other inputs beside it. */
  private boolean onEveryInput(Node term, Node target, List<Node> in, int inputs) {
    List<Map<Node, Long>> words = new ArrayList<>();
    List<Long> expected = new ArrayList<>();
    for (int i = 0; i < inputs; i++) {
      int from = i;
      words.clear();
      expected.clear();
      sample(target, in, lane -> (from + lane * 8191) % inputs, words, expected);
      if (on(term, words.get(0)) != expected.get(0)) return false;
    }
    return true;
  }

  private void sample(Node target, List<Node> in, java.util.function.IntUnaryOperator inputOf, List<Map<Node, Long>> words, List<Long> expected) {
    Map<Node, Long> word = new HashMap<>();
    long result = 0;
    for (int lane = 0; lane < 8; lane++) {
      int input = inputOf.applyAsInt(lane);
      Map<Node, Integer> values = new HashMap<>();
      for (Node leaf : in) {
        int bits = Integer.bitCount(ones(leaf)), value = input & (1 << bits) - 1;
        input >>>= bits;
        values.put(leaf, value);
        word.merge(leaf, (long) value << 8 * lane, (x, y) -> x | y);
      }
      result |= (long) (evaluate(target, values) & 0xff) << 8 * lane;
    }
    words.add(word);
    expected.add(result);
  }

  private int evaluate(Node n, Map<Node, Integer> values) {
    Integer given = values.get(n);
    if (given != null) return given;
    return switch (n.op) {
      case "const" -> n.value;
      case "?" -> evaluate(n.args.get(evaluate(n.args.get(0), values) != 0 ? 1 : 2), values);
      case "!" -> evaluate(n.args.get(0), values) == 0 ? 1 : 0;
      case "table" -> config.arrays().get(n.name)[evaluate(n.args.get(0), values)];
      default -> apply(n.op, evaluate(n.args.get(0), values), evaluate(n.args.get(1), values));
    };
  }

  /** The lane of a loop over them all. */
  private static final int EACH = 8;

  private final class Writer {
    private final StringBuilder out = new StringBuilder();
    private Map<List<Object>, String> locals = new HashMap<>();
    private final Map<Node, String> readWords = new HashMap<>();
    private String indent = "    ";
    private int names;
    /** The last address whose lanes may differ, which the core still remembers. */
    private Node told;
    private String toldAs;
    private final Map<Node, Integer> uses = new HashMap<>();

    Writer(List<Node> computed) {
      computed.forEach(this::count);
    }

    private void count(Node n) {
      if (uses.merge(n, 1, Integer::sum) == 1) n.args.forEach(this::count);
    }

    String write(Map<String, Node> outputs) {
      for (Object event : events) {
        if (event instanceof Node read) {
          if (!uses.containsKey(read)) continue;
          String address = address(read.args.get(0));
          line("long w" + read.value + " = load(" + address + ");");
          readWords.put(read, "w" + read.value);
        } else store((Write) event);
      }
      Map<String, String> results = new LinkedHashMap<>();
      outputs.forEach((field, node) -> results.put(field, local("long", word(node))));
      results.forEach((field, result) -> line(field + " = " + result + ";"));
      return out.toString();
    }

    /** Under a condition of the machine it is asked; under one of each lane only those lanes are written. */
    private void store(Write write) {
      boolean apiece = write.guard != null && varies(write.guard);
      String mask = apiece ? word(mask(write.guard)) : "-1L";
      String value = word(write.value), address = address(write.address);
      String stored = "store(" + address + ", " + value + ", " + mask + ");";
      line(write.guard == null || apiece ? stored : "if (" + lane(write.guard, 0) + ") " + stored);
    }

    private void line(String line) {
      out.append(indent).append(line).append('\n');
    }

    private String local(String type, String expression) {
      String name = "v" + names++;
      line(type + " " + name + " = " + expression + ";");
      return name;
    }

    /** An address as one int, or -1 with each lane's own told to the core; asked once where the lanes say the same. */
    private String address(Node address) {
      if (address == told) return toldAs;
      if (!varies(address)) return local("int", lane(address, 0));
      Set<Node> in = new LinkedHashSet<>();
      leaves(address, in);
      String alike = in.stream().filter(LaneUnroller.this::varies).map(n -> {
        String word = leafWord(n);
        return word + " == inEveryPlane((int) " + word + ")";
      }).collect(Collectors.joining(" && "));
      String name = "at" + names++;
      line("int " + name + ";");
      Map<List<Object>, String> outside = locals;
      locals = new HashMap<>(outside);
      line("if (" + alike + ") {");
      indent += "  ";
      line(name + " = " + lane(address, 0) + ";");
      indent = indent.substring(2);
      locals = new HashMap<>(outside);
      line("} else {");
      indent += "  ";
      Node placed = settled(address), upper = fitted(above(placed, 8), 0xff), lower = fitted(placed, 0xff);
      if (wordable(upper) && wordable(lower)) {
        count(upper);
        count(lower);
        line(name + " = at(" + word(upper) + ", " + word(lower) + ");");
      }
      else apart(name, address);
      indent = indent.substring(2);
      locals = outside;
      line("}");
      told = address;
      return toldAs = name;
    }

    private void apart(String name, Node address) {
      hoist(address);
      String high = "high" + names, low = "low" + names++;
      line("long " + high + " = 0, " + low + " = 0;");
      line("for (int k = 0; k < 64; k += 8) {");
      indent += "  ";
      Map<List<Object>, String> outside = locals;
      locals = new HashMap<>(outside);
      String one = local("int", lane(address, EACH));
      line(high + " |= (long) (" + one + " >> 8 & 0xFF) << k;");
      line(low + " |= (long) (" + one + " & 0xFF) << k;");
      locals = outside;
      indent = indent.substring(2);
      line("}");
      line(name + " = at(" + high + ", " + low + ");");
    }

    /** What is asked of the machine is asked once for the eight. */
    private void hoist(Node n) {
      if (n.op.equals("ask") || n.op.equals("same")) locals.put(List.of(n, -1), local(n.op.equals("ask") ? "boolean" : "int", lane(n, 0)));
      else n.args.forEach(this::hoist);
    }

    private String shifted(String byteOf, int lane) {
      return lane == 0 ? "(long) (" + byteOf + ")" : "(long) (" + byteOf + ") << " + 8 * lane;
    }

    private String word(Node n) {
      Node shorter = shortcuts.get(n);
      if (shorter != null) return word(shorter);
      String known = locals.get(List.of(n, -2));
      if (known != null) return known;
      if (n.op.equals("word")) {
        String written = n.args.isEmpty() ? n.name
            : n.name + "(" + n.args.stream().map(this::word).collect(Collectors.joining(", ")) + ")";
        return n.args.isEmpty() ? written : remember(n, local("long", written));
      }
      if (n.op.equals("lane") || n.op.equals("read")) return leafWord(n);
      if (!varies(n)) return "inEveryPlane(" + lane(n, 0) + ")";
      if (wordable(n)) return switch (n.op) {
        case "?" -> "(" + lane(n.args.get(0), 0) + " ? " + word(n.args.get(1)) + " : " + word(n.args.get(2)) + ")";
        default -> "(" + word(n.args.get(0)) + " " + n.op + " " + word(n.args.get(1)) + ")";
      };
      List<String> bytes = new ArrayList<>();
      for (int lane = 0; lane < 8; lane++) bytes.add(shifted(lane(n, lane), lane));
      return remember(n, local("long", String.join("\n" + indent + "    | ", bytes)));
    }

    private String leafWord(Node n) {
      return n.op.equals("read") ? readWords.get(n) : n.name;
    }

    private String remember(Node n, String name) {
      locals.put(List.of(n, -2), name);
      return name;
    }

    private String lane(Node n, int lane) {
      if (!varies(n)) lane = -1;
      String known = locals.get(List.of(n, lane));
      if (known != null) return known;
      if (shortcuts.containsKey(n)) return byteOf(word(n), lane);
      int k = lane;
      String written = switch (n.op) {
        case "const" -> n.value > 15 ? "0x" + Integer.toHexString(n.value).toUpperCase() : "" + n.value;
        case "same" -> n.name;
        case "lane" -> byteOf(n.name, lane);
        case "read" -> byteOf(readWords.get(n), lane);
        case "ask" -> n.name + "(" + lane(n.args.get(0), k) + ")";
        case "table" -> n.name + "[" + lane(n.args.get(0), k) + "]";
        case "!" -> "!(" + lane(n.args.get(0), k) + ")";
        case "?" -> "(" + lane(n.args.get(0), k) + " ? " + lane(n.args.get(1), k) + " : " + lane(n.args.get(2), k) + ")";
        default -> "(" + lane(n.args.get(0), k) + " " + n.op + " " + lane(n.args.get(1), k) + ")";
      };
      if (uses.getOrDefault(n, 0) < 2 || n.args.isEmpty()) return written;
      String name = local(BOOLEAN.contains(n.op) ? "boolean" : "int", written);
      locals.put(List.of(n, lane), name);
      return name;
    }

    private String byteOf(String word, int lane) {
      return lane == 0 ? "((int) " + word + " & 0xFF)" : "((int) (" + word + " >>> " + (lane == EACH ? "k" : 8 * lane) + ") & 0xFF)";
    }
  }
}
