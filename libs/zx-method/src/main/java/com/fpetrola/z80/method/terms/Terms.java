/*
 *
 *  * Copyright (c) 2023-2026 Fernando Damian Petrola
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *
 *  *      http://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */

package com.fpetrola.z80.method.terms;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * THE TERM ALGEBRA OF AN ADDRESS EQUATION: the reductions that turn what the provenance walk
 * emitted into ONE canonical form per shape, so that a rule about a shape can be written once.
 *
 * <p>This is Z80 semantics, not the game's: {@code hi(T)*256 + lo(T)} IS {@code T} because that
 * is what the pair registers are, {@code X ^ X} is the idiom for zero, {@code adc(0, c)} is the
 * carry, and arithmetic between constants folds because {@code inc16(34172)} IS cell 34173.
 * <b>It belongs on this side and not in the consumer</b>: a C backend would need the same
 * reductions, and re-deriving them from the emitted text is how a rule ends up matching a shape
 * it was not written for.
 *
 * <p>Measured on JSW: skipping this chain leaves 27 shapes with no rule that do have one, and
 * the whole family exists because the same address arrives written five different ways
 * depending on which caller the via chose.
 *
 * <p><b>Trap, measured.</b> {@link #tidy} strips redundant parentheses, and the guard
 * {@code (?<![\w])} is not decoration: without it {@code inc16(33009)} becomes
 * {@code inc1633009}, an identifier no rule reads. It cost 21 vias across 9 accesses.
 */
public final class Terms {
  private Terms() {
  }

  /** the halves of every pair, in the order the reductions have to be tried. */
  private static final Map<String, String[]> PAIRS = new LinkedHashMap<>();

  static {
    PAIRS.put("IX", new String[]{"IXH", "IXL"});
    PAIRS.put("IY", new String[]{"IYH", "IYL"});
    PAIRS.put("HL", new String[]{"H", "L"});
    PAIRS.put("DE", new String[]{"D", "E"});
    PAIRS.put("BC", new String[]{"B", "C"});
  }

  private static final Pattern PAREN_WORD = Pattern.compile("(?<![\\w])\\((\\w+)\\)");
  private static final Pattern PAREN_PAGE = Pattern.compile("\\((\\d+)\\)\\*256");

  /**
   * The two halves cut at the SAME site are the whole pair: that is the loop's variable, and
   * splitting it to re-glue it generated a family of unreadable equations.
   */
  public static String tidy(String expr) {
    for (Map.Entry<String, String[]> e : PAIRS.entrySet()) {
      String pair = e.getKey(), h = e.getValue()[0], l = e.getValue()[1];
      expr = expr.replaceAll("\\(\\(" + h + "@(\\d+)\\)\\*256 \\+ \\(" + l + "@\\1\\)\\)",
          pair + "@$1");
      expr = expr.replaceAll("\\(\\(" + h + "\\)\\*256 \\+ \\(" + l + "\\)\\)", pair);
    }
    expr = PAREN_WORD.matcher(expr).replaceAll("$1");   // never a call's argument
    expr = replace(expr, PAREN_PAGE, m -> String.valueOf(Integer.parseInt(m.group(1)) * 256));
    return expr;
  }

  /** the slice between the parenthesis OPENING at {@code i} and its match, plus where it ends. */
  public static Cut balanced(String expr, int i) {
    int depth = 1, j = i + 1;
    while (depth > 0 && j < expr.length()) {
      char c = expr.charAt(j);
      depth += c == '(' ? 1 : c == ')' ? -1 : 0;
      j++;
    }
    return new Cut(expr.substring(i + 1, j - 1), j);
  }

  /** what {@link #balanced} returns: the inside, and the index just past the closing paren. */
  public record Cut(String inside, int end) {
  }

  /**
   * {@code X ^ X} is the Z80 idiom for zeroing; {@code adc(0, c)} is {@code c} plus the carry
   * of the {@code rl} before it. Both operands are cut BALANCED -- a regex cannot tell which
   * closing paren belongs to the left operand.
   */
  public static String idioms(String expr) {
    for (int round = 0; round < 6; round++) {
      String before = expr;
      boolean done = false;
      Matcher m = Pattern.compile(" \\^ ").matcher(expr);
      while (m.find()) {
        int i = m.start();
        String left;
        int j;
        if (i > 0 && expr.charAt(i - 1) == ')') {
          int depth = 0;
          j = i - 1;
          while (j >= 0) {
            depth += expr.charAt(j) == ')' ? 1 : expr.charAt(j) == '(' ? -1 : 0;
            if (depth == 0) break;
            j--;
          }
          left = expr.substring(j, i);
        } else {
          j = i;
          while (j > 0 && (Character.isLetterOrDigit(expr.charAt(j - 1))
              || expr.charAt(j - 1) == '@' || expr.charAt(j - 1) == '_')) j--;
          left = expr.substring(j, i);
        }
        int k = m.end(), k2;
        String right;
        if (k < expr.length() && expr.charAt(k) == '(') {
          Cut c = balanced(expr, k);
          right = "(" + c.inside() + ")";
          k2 = c.end();
        } else {
          k2 = k;
          while (k2 < expr.length() && (Character.isLetterOrDigit(expr.charAt(k2))
              || expr.charAt(k2) == '@' || expr.charAt(k2) == '_')) k2++;
          right = expr.substring(k, k2);
        }
        if (left.equals(right)) {
          expr = expr.substring(0, j) + "0" + expr.substring(k2);
          done = true;
          break;
        }
      }
      if (done) continue;
      expr = expr.replace("adc(0, ", "(carry + ").replace("adc((0), ", "(carry + ");
      if (expr.equals(before)) break;
    }
    return expr;
  }

  private static final Pattern PAGE_OPEN = Pattern.compile("\\((\\d+)\\*256 \\+ ");
  private static final Pattern CLOSE_MINUS = Pattern.compile("\\) ?- ?(\\d+)");
  private static final Pattern PAGE_GROUP =
      Pattern.compile("\\(\\((\\d+)\\*256 \\+ (.+)\\) \\+ 1\\)$");
  private static final Pattern TAIL_MINUS = Pattern.compile("( \\+ 1)?\\) ?- ?(\\d+)");

  /**
   * {@code inc16(x)} becomes {@code (x + 1)}, and a base added then subtracted cancels:
   * {@code (33280 + y) - 33280} is {@code y}. The second half walks BACKWARDS from the
   * {@code - d} to the balanced group before it instead of guessing how many closers there are.
   */
  public static String simplify(String expr) {
    for (int round = 0; round < 8; round++) {
      String before = expr;
      // ((Y)) -> (Y), so the patterns see ONE shape
      int i = expr.indexOf("((");
      while (i >= 0) {
        Cut c = balanced(expr, i);
        if (c.inside().startsWith("(") && c.inside().endsWith(")")) {
          Cut head = balanced(c.inside(), 0);
          if (head.end() == c.inside().length()) {
            expr = expr.substring(0, i) + c.inside() + expr.substring(c.end());
            break;
          }
        }
        i = expr.indexOf("((", i + 1);
      }
      if (!expr.equals(before)) continue;
      i = expr.indexOf("inc16(");
      if (i >= 0) {
        Cut c = balanced(expr, i + 5);
        expr = expr.substring(0, i) + "(" + c.inside() + " + 1)" + expr.substring(c.end());
        continue;
      }
      Matcher m = PAGE_OPEN.matcher(expr);
      if (m.find()) {
        Cut c = balanced(expr, m.start());
        Matcher rest = TAIL_MINUS.matcher(expr.substring(c.end() - 1));
        // (c*256 + X [+1]) - c*256  ->  X [+1]
        if (rest.lookingAt()
            && Integer.parseInt(m.group(1)) * 256 == Integer.parseInt(rest.group(2))) {
          String x = c.inside().substring(m.group(0).length() - 1);
          expr = expr.substring(0, m.start()) + "(" + x + (rest.group(1) == null ? "" : rest.group(1))
              + ")" + expr.substring(c.end() - 1 + rest.end());
          continue;
        }
      }
      // the case with the step inside: ((c*256 + X) + 1) - c  ->  (X + 1)
      Matcher m2 = CLOSE_MINUS.matcher(expr);
      while (m2.find()) {
        int close = m2.start(), d = Integer.parseInt(m2.group(1));
        int depth = 0, k = close;
        while (k >= 0) {
          depth += expr.charAt(k) == ')' ? 1 : expr.charAt(k) == '(' ? -1 : 0;
          if (depth == 0) break;
          k--;
        }
        String group = expr.substring(k, close + 1);
        Matcher m3 = PAGE_GROUP.matcher(group);
        if (m3.matches() && Integer.parseInt(m3.group(1)) * 256 == d) {
          expr = expr.substring(0, k) + "(" + m3.group(2) + " + 1)" + expr.substring(m2.end());
          break;
        }
      }
      if (expr.equals(before)) break;
    }
    return expr;
  }

  private static final Pattern[] FOLD = {
      Pattern.compile("\\binc16\\(\\(?(\\d+)\\)?\\)"),
      Pattern.compile("\\bdec16\\(\\(?(\\d+)\\)?\\)"),
      Pattern.compile("\\badd16\\(\\(?(\\d+)\\)?, \\(?(\\d+)\\)?\\)"),
      Pattern.compile("\\brlc\\(\\(?(\\d+)\\)?\\)"),
      Pattern.compile("\\b(\\d+)\\*256 \\+ \\(?(\\d+)\\)?(?![\\d*])"),
      Pattern.compile("\\((\\d+)\\)\\*256 \\+ \\(?(\\d+)\\)?(?![\\d*])"),
      Pattern.compile("\\bhi\\(\\(?(\\d+)\\)?\\)"),
      Pattern.compile("\\blo\\(\\(?(\\d+)\\)?\\)"),
  };

  /**
   * {@code inc16(34172)} IS cell 34173: arithmetic between constants evaluates, and what was
   * an "operation to study" becomes a fixed cell the recipe already knows how to translate.
   */
  public static String constFold(String expr) {
    for (int round = 0; round < 10; round++) {
      String before = expr;
      expr = replace(expr, FOLD[0], m -> hex16(Integer.parseInt(m.group(1)) + 1));
      expr = replace(expr, FOLD[1], m -> hex16(Integer.parseInt(m.group(1)) - 1));
      expr = replace(expr, FOLD[2],
          m -> hex16(Integer.parseInt(m.group(1)) + Integer.parseInt(m.group(2))));
      expr = replace(expr, FOLD[3], m -> {
        int v = Integer.parseInt(m.group(1));
        return String.valueOf(((v << 1) | (v >> 7)) & 255);
      });
      expr = replace(expr, FOLD[4],
          m -> String.valueOf(Integer.parseInt(m.group(1)) * 256 + Integer.parseInt(m.group(2))));
      expr = replace(expr, FOLD[5],
          m -> String.valueOf(Integer.parseInt(m.group(1)) * 256 + Integer.parseInt(m.group(2))));
      expr = replace(expr, FOLD[6], m -> String.valueOf(Integer.parseInt(m.group(1)) >> 8));
      expr = replace(expr, FOLD[7], m -> String.valueOf(Integer.parseInt(m.group(1)) & 255));
      expr = expr.replaceAll("\\(\\((\\d+)\\)\\)", "($1)");
      expr = expr.replaceAll("\\+ \\((\\d+)\\)", "+ $1");
      if (expr.equals(before)) break;
    }
    return expr;
  }

  private static String hex16(int v) {
    return String.valueOf(v & 0xffff);
  }

  /** the whole chain, in the order the consumer applied it. */
  public static String normalize(String marked) {
    return idioms(tidy(constFold(marked)));
  }

  private static final List<String> INFIX = List.of(" | ", " ^ ", " & ", " + ");
  private static final Pattern CALL = Pattern.compile("(\\w+)\\((.*)\\)", Pattern.DOTALL);

  /**
   * THE EQUATION LANGUAGE, EVALUATED. The vocabulary is closed -- fifteen operations over
   * bytes and pairs -- so a term whose free leaves are known is a number, and that is what
   * makes it possible to ask "which addresses can this reach" instead of only "what shape is
   * it". Returns null when a leaf is not in {@code env} and cannot be folded: that is an
   * answer too, and pretending otherwise is how a rule claims what it does not know.
   *
   * <p>{@code env} binds whole SUBTERMS, not variables: the caller decides which piece is the
   * hole (a masked read, a walker) and enumerates its domain.
   */
  public static Integer eval(String e, Map<String, Integer> env) {
    e = e.trim();
    Integer bound = env.get(e);
    if (bound != null) return bound;
    while (e.startsWith("(") && balanced(e, 0).end() == e.length()) {
      e = balanced(e, 0).inside().trim();
      bound = env.get(e);
      if (bound != null) return bound;
    }
    if (e.matches("\\d+")) return Integer.parseInt(e);
    for (String op : INFIX) {
      int at = topLevel(e, op);
      if (at < 0) continue;
      Integer a = eval(e.substring(0, at), env), b = eval(e.substring(at + op.length()), env);
      if (a == null || b == null) return null;
      return switch (op) {
        case " | " -> a | b;
        case " ^ " -> a ^ b;
        case " & " -> a & b;
        default -> (a + b) & 0xffff;
      };
    }
    // the page product binds tighter than every infix above: `164*256 + (L@34825)` is a row of the
    // page at 41984. Written without spaces by the provenance walk; without it every term carrying a
    // page evaluated to null (measured 2026-09-26, building the access paths)
    int times = topLevel(e, "*");
    if (times >= 0) {
      Integer a = eval(e.substring(0, times), env), b = eval(e.substring(times + 1), env);
      return a == null || b == null ? null : (a * b) & 0xffff;
    }
    Matcher m = CALL.matcher(e);
    if (!m.matches()) return null;
    String fn = m.group(1), args = m.group(2);
    int comma = topLevelComma(args);
    if (comma < 0) {
      Integer a = eval(args, env);
      return a == null ? null : unary(fn, a);
    }
    Integer a = eval(args.substring(0, comma), env), b = eval(args.substring(comma + 1), env);
    if (a == null || b == null) return null;
    return binary(fn, a, b);
  }

  /**
   * The index of {@code op} at nesting level zero, scanned from the RIGHT so the LAST
   * occurrence binds loosest.
   *
   * <p><b>The trap, and it cost three wrong answers in a row while this was being measured:</b>
   * the depth has to count the WHOLE suffix. Starting the scan a few characters before the end
   * -- to leave room for the operator -- leaves the closing parens of the tail uncounted, and
   * then a {@code &} from INSIDE a call reads as a top-level one. The symptom is silent: the
   * term splits at the wrong place and the evaluation just returns null.
   */
  private static int topLevel(String e, String op) {
    int d = 0;
    for (int k = e.length() - 1; k >= 0; k--) {
      char c = e.charAt(k);
      if (c == ')') d++;
      else if (c == '(') d--;
      else if (d == 0 && e.startsWith(op, k)) return k;
    }
    return -1;
  }

  private static int topLevelComma(String args) {
    int d = 0;
    for (int k = 0; k < args.length(); k++) {
      char c = args.charAt(k);
      if (c == '(') d++;
      else if (c == ')') d--;
      else if (c == ',' && d == 0) return k;
    }
    return -1;
  }

  private static Integer unary(String fn, int a) {
    return switch (fn) {
      case "inc" -> (a + 1) & 255;
      case "dec" -> (a - 1) & 255;
      case "inc16" -> (a + 1) & 0xffff;
      case "dec16" -> (a - 1) & 0xffff;
      case "rlc" -> ((a << 1) | (a >> 7)) & 255;
      case "rrc" -> ((a >> 1) | (a << 7)) & 255;
      case "rl" -> (a << 1) & 255;
      case "rr" -> (a >> 1) & 255;
      case "hi" -> a >> 8;
      case "lo" -> a & 255;
      default -> null;
    };
  }

  private static Integer binary(String fn, int a, int b) {
    return switch (fn) {
      case "add" -> (a + b) & 255;
      case "sub" -> (a - b) & 255;
      case "add16" -> (a + b) & 0xffff;
      case "sbc16" -> (a - b) & 0xffff;
      case "set" -> a | (1 << b);
      case "res" -> a & ~(1 << b) & 255;
      default -> null;
    };
  }

  /**
   * THE BOUNDED HOLES of a term: every subterm {@code X & m} with {@code m} inside a byte. A
   * mask is what turns an unknown into something with a finite domain, and enumerating that
   * domain is what turns a computed page into a LIST of instances.
   */
  public static List<Hole> holes(String e) {
    List<Hole> out = new ArrayList<>();
    Matcher m = Pattern.compile("& (\\d+)\\)").matcher(e);
    while (m.find()) {
      int mask = Integer.parseInt(m.group(1));
      if (mask >= 256) continue;
      int d = 0, k = m.end() - 1;
      while (k >= 0) {
        d += (e.charAt(k) == ')' ? 1 : 0) - (e.charAt(k) == '(' ? 1 : 0);
        if (d == 0) break;
        k--;
      }
      if (k >= 0) out.add(new Hole(e.substring(k, m.end()), mask));
    }
    return out;
  }

  /** a subterm with a finite domain, and the mask that bounds it. */
  public record Hole(String term, int mask) {
    /** the values {@code X & m} can take: the submasks of m. */
    public List<Integer> domain() {
      List<Integer> out = new ArrayList<>();
      int v = mask;
      while (true) {
        out.add(v);
        if (v == 0) break;
        v = (v - 1) & mask;
      }
      out.sort(Integer::compareTo);
      return out;
    }

    /** the same hole with its redundant parentheses stripped, so eval finds it either way. */
    public List<String> spellings() {
      List<String> out = new ArrayList<>();
      String t = term;
      out.add(t);
      while (t.startsWith("(") && balanced(t, 0).end() == t.length()) {
        t = balanced(t, 0).inside().trim();
        out.add(t);
      }
      return out;
    }
  }

  /** {@code re.sub} with a function: Java needs the explicit loop. */
  public static String replace(String input, Pattern p, Function<Matcher, String> f) {
    Matcher m = p.matcher(input);
    StringBuilder out = new StringBuilder();
    int last = 0;
    while (m.find()) {
      out.append(input, last, m.start()).append(f.apply(m));
      last = m.end();
    }
    return out.append(input.substring(last)).toString();
  }

  /** how many times a literal occurs -- {@code str.count} has no one-liner in Java. */
  public static int count(String s, String needle) {
    int n = 0, i = s.indexOf(needle);
    while (i >= 0) {
      n++;
      i = s.indexOf(needle, i + needle.length());
    }
    return n;
  }
}
