package com.alengeorge.calculator.cli;

import java.util.ArrayList;
import java.util.List;

/** Parsed command-line flags and the optional one-shot expression. */
public final class CliOptions {
  private final boolean help;
  private final boolean version;
  private final boolean json;
  private final boolean repl;
  private final boolean color;
  private final boolean scientific;
  private final Integer precision;
  private final String expression;
  private final String error;

  private CliOptions(
      boolean help,
      boolean version,
      boolean json,
      boolean repl,
      boolean color,
      boolean scientific,
      Integer precision,
      String expression,
      String error) {
    this.help = help;
    this.version = version;
    this.json = json;
    this.repl = repl;
    this.color = color;
    this.scientific = scientific;
    this.precision = precision;
    this.expression = expression;
    this.error = error;
  }

  public static CliOptions parse(String[] args) {
    boolean help = false;
    boolean version = false;
    boolean json = false;
    boolean repl = false;
    boolean color = true;
    boolean scientific = false;
    Integer precision = null;
    List<String> positional = new ArrayList<>();
    String[] safeArgs = args == null ? new String[0] : args;

    for (int i = 0; i < safeArgs.length; i++) {
      String arg = safeArgs[i];
      if (arg == null) {
        continue;
      }
      switch (arg) {
        case "-h", "--help" -> help = true;
        case "-v", "--version" -> version = true;
        case "--json" -> json = true;
        case "-i", "--repl", "--interactive" -> repl = true;
        case "--no-color" -> color = false;
        case "--color" -> color = true;
        case "--scientific" -> scientific = true;
        case "-p", "--precision" -> {
          if (i + 1 >= safeArgs.length) {
            return error("Missing value for " + arg);
          }
          try {
            precision = Integer.parseInt(safeArgs[++i]);
          } catch (NumberFormatException ex) {
            return error("Precision must be an integer");
          }
          if (precision < 0) {
            return error("Precision must be >= 0");
          }
        }
        default -> {
          if (arg.startsWith("-") && !looksLikeExpression(arg)) {
            return error("Unknown option: " + arg);
          }
          positional.add(arg);
        }
      }
    }

    String expression = positional.isEmpty() ? null : String.join(" ", positional);
    return new CliOptions(
        help, version, json, repl, color, scientific, precision, expression, null);
  }

  public boolean help() {
    return help;
  }

  public boolean version() {
    return version;
  }

  public boolean json() {
    return json;
  }

  public boolean repl() {
    return repl;
  }

  public boolean color() {
    return color;
  }

  public boolean scientific() {
    return scientific;
  }

  public Integer precision() {
    return precision;
  }

  public String expression() {
    return expression;
  }

  public String error() {
    return error;
  }

  public boolean hasError() {
    return error != null;
  }

  private static boolean looksLikeExpression(String arg) {
    if (arg.length() < 2) {
      return arg.equals("-");
    }
    char second = arg.charAt(1);
    return Character.isDigit(second) || second == '.' || second == '(';
  }

  private static CliOptions error(String message) {
    return new CliOptions(false, false, false, false, true, false, null, null, message);
  }
}
