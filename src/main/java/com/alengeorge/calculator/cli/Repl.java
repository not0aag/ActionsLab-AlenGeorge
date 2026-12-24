package com.alengeorge.calculator.cli;

import com.alengeorge.calculator.CalculatorException;
import com.alengeorge.calculator.expr.Evaluator.EvaluationOutcome;
import com.alengeorge.calculator.expr.SyntaxException;
import com.alengeorge.calculator.format.NumberFormatter;
import com.alengeorge.calculator.session.CalculatorSession;
import com.alengeorge.calculator.session.HistoryEntry;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** Interactive read-eval-print loop with history, memory, and variable commands. */
public final class Repl {
  private final CalculatorSession session;
  private final NumberFormatter formatter;
  private final boolean json;
  private final boolean color;
  private final BufferedReader reader;
  private final PrintStream out;
  private final PrintStream err;

  public Repl(
      CalculatorSession session,
      NumberFormatter formatter,
      boolean json,
      boolean color,
      Reader reader,
      PrintStream out,
      PrintStream err) {
    this.session = Objects.requireNonNull(session, "session");
    this.formatter = Objects.requireNonNull(formatter, "formatter");
    this.json = json;
    this.color = color;
    this.reader = new BufferedReader(Objects.requireNonNull(reader, "reader"));
    this.out = Objects.requireNonNull(out, "out");
    this.err = Objects.requireNonNull(err, "err");
  }

  public int run() {
    if (!json) {
      out.println(
          paint("Alen George Calculator", "1;36") + "  —  type help for commands, quit to exit");
    }
    while (true) {
      if (!json) {
        out.print(paint("calc>", "1;32") + " ");
        out.flush();
      }
      String line;
      try {
        line = reader.readLine();
      } catch (IOException ex) {
        err.println("Failed to read input: " + ex.getMessage());
        return 1;
      }
      if (line == null) {
        if (!json) {
          out.println();
        }
        return 0;
      }
      String trimmed = line.trim();
      if (trimmed.isEmpty()) {
        continue;
      }
      if (handleCommand(trimmed)) {
        if (isQuit(trimmed)) {
          return 0;
        }
        continue;
      }
      evaluateLine(trimmed);
    }
  }

  private boolean handleCommand(String line) {
    String command = line.toLowerCase(Locale.ROOT);
    return switch (command) {
      case "help", "?" -> {
        printHelp();
        yield true;
      }
      case "history" -> {
        printHistory();
        yield true;
      }
      case "clear", "clear history" -> {
        session.clearHistory();
        println("History cleared");
        yield true;
      }
      case "vars", "variables" -> {
        printVariables();
        yield true;
      }
      case "clear vars", "clear variables" -> {
        session.clearVariables();
        println("Variables cleared");
        yield true;
      }
      case "quit", "exit", "q" -> {
        println("Bye");
        yield true;
      }
      case "m+", "mplus" -> {
        println("memory = " + formatter.format(session.memoryAdd(session.lastAnswer())));
        yield true;
      }
      case "m-", "mminus" -> {
        println("memory = " + formatter.format(session.memorySubtract(session.lastAnswer())));
        yield true;
      }
      case "mr", "mrecall" -> {
        println(formatter.format(session.memoryRecall()));
        yield true;
      }
      case "mc", "mclear" -> {
        session.memoryClear();
        println("memory = 0");
        yield true;
      }
      case "ms", "mstore" -> {
        println("memory = " + formatter.format(session.memoryStore(session.lastAnswer())));
        yield true;
      }
      case "memory" -> {
        println("memory = " + formatter.format(session.memory()));
        yield true;
      }
      default -> false;
    };
  }

  private void evaluateLine(String expression) {
    try {
      EvaluationOutcome outcome = session.evaluate(expression);
      String formatted = formatter.format(outcome.value());
      if (json) {
        out.println(
            JsonOutput.success(expression, outcome.value(), formatted, outcome.assignedName()));
      } else if (outcome.assignedName() != null) {
        out.println(outcome.assignedName() + " = " + formatted);
      } else {
        out.println(formatted);
      }
    } catch (SyntaxException ex) {
      printError(expression, firstLine(ex.getMessage()), ex.column());
    } catch (CalculatorException ex) {
      printError(expression, firstLine(ex.getMessage()), null);
    }
  }

  private void printHelp() {
    println(
        """
        Commands:
          help, ?              Show this help
          history              List calculation history
          clear                Clear history
          vars                 Show variables, constants, and ans
          clear vars           Reset user variables
          M+, M-, MR, MC, MS   Memory add, subtract, recall, clear, store
          memory               Show the memory register
          quit, exit           Leave the REPL

        Expressions support + - * / % ^, parentheses, unary minus, factorial (!),
        functions (sqrt, sin, cos, log, abs, min, max, ...), constants (pi, e, tau),
        variables, and assignments such as let x = 2 + 3.
        """
            .stripTrailing());
  }

  private void printHistory() {
    if (session.history().isEmpty()) {
      println("History is empty");
      return;
    }
    for (HistoryEntry entry : session.history()) {
      println(entry.index() + ": " + entry.expression() + " = " + formatter.format(entry.result()));
    }
  }

  private void printVariables() {
    Map<String, Double> variables = session.variables();
    if (variables.isEmpty()) {
      println("No variables");
      return;
    }
    for (Map.Entry<String, Double> entry : variables.entrySet()) {
      println(entry.getKey() + " = " + formatter.format(entry.getValue()));
    }
    println("pi = " + formatter.format(Math.PI));
    println("e = " + formatter.format(Math.E));
    println("tau = " + formatter.format(Math.PI * 2.0d));
  }

  private void printError(String expression, String message, Integer column) {
    if (json) {
      err.println(JsonOutput.error(expression, message, column));
    } else {
      err.println(paint("error:", "1;31") + " " + message);
    }
  }

  private void println(String message) {
    if (json) {
      out.println(JsonOutput.success(message, 0.0d, message, null));
    } else {
      out.println(message);
    }
  }

  private String paint(String text, String code) {
    if (!color || json) {
      return text;
    }
    return "\u001B[" + code + "m" + text + "\u001B[0m";
  }

  private static boolean isQuit(String line) {
    String command = line.toLowerCase(Locale.ROOT);
    return command.equals("quit") || command.equals("exit") || command.equals("q");
  }

  private static String firstLine(String message) {
    if (message == null) {
      return "";
    }
    int newline = message.indexOf('\n');
    return newline < 0 ? message : message.substring(0, newline);
  }
}
