package com.alengeorge.calculator.cli;

import com.alengeorge.calculator.CalculatorException;
import com.alengeorge.calculator.expr.Evaluator.EvaluationOutcome;
import com.alengeorge.calculator.expr.SyntaxException;
import com.alengeorge.calculator.format.NumberFormatter;
import com.alengeorge.calculator.session.CalculatorSession;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/** Command-line front end supporting one-shot evaluation and an interactive REPL. */
public final class CalculatorCli {
  public static final String VERSION = "1.0.0";

  public int run(String[] args, InputStream in, PrintStream out, PrintStream err) {
    Objects.requireNonNull(in, "in");
    Objects.requireNonNull(out, "out");
    Objects.requireNonNull(err, "err");

    CliOptions options = CliOptions.parse(args);
    if (options.hasError()) {
      err.println(options.error());
      err.println("Try --help for usage.");
      return 2;
    }
    if (options.help()) {
      out.print(helpText());
      return 0;
    }
    if (options.version()) {
      out.println("calculator " + VERSION);
      return 0;
    }

    NumberFormatter formatter = new NumberFormatter(options.precision(), options.scientific());
    CalculatorSession session = new CalculatorSession();
    boolean color = options.color() && !options.json() && System.getenv("NO_COLOR") == null;

    if (options.expression() != null && !options.repl()) {
      return evaluateOnce(options.expression(), session, formatter, options.json(), out, err);
    }

    Repl repl =
        new Repl(
            session,
            formatter,
            options.json(),
            color,
            new InputStreamReader(in, StandardCharsets.UTF_8),
            out,
            err);
    return repl.run();
  }

  private int evaluateOnce(
      String expression,
      CalculatorSession session,
      NumberFormatter formatter,
      boolean json,
      PrintStream out,
      PrintStream err) {
    try {
      EvaluationOutcome outcome = session.evaluate(expression);
      String formatted = formatter.format(outcome.value());
      if (json) {
        out.println(
            JsonOutput.success(expression, outcome.value(), formatted, outcome.assignedName()));
      } else {
        out.println(formatted);
      }
      return 0;
    } catch (SyntaxException ex) {
      String message = firstLine(ex.getMessage());
      if (json) {
        err.println(JsonOutput.error(expression, message, ex.column()));
      } else {
        err.println(ex.getMessage());
      }
      return 1;
    } catch (CalculatorException ex) {
      String message = firstLine(ex.getMessage());
      if (json) {
        err.println(JsonOutput.error(expression, message, null));
      } else {
        err.println(message);
      }
      return 1;
    }
  }

  static String helpText() {
    return """
        Usage:
          calculator [options] [expression]
          calculator --repl [options]

        Evaluate a mathematical expression, or start an interactive session when no
        expression is given.

        Options:
          -h, --help           Show this help
          -v, --version        Show version
          -i, --repl           Force interactive mode
          --json               Emit machine-readable JSON
          -p, --precision N    Format with N digits after the decimal point
          --scientific         Format using scientific notation
          --color / --no-color Toggle ANSI colors in the REPL

        Examples:
          calculator "2 + 3 * (4 - 1)"
          calculator --json "sqrt(2)"
          calculator --precision 4 "1 / 3"
        """;
  }

  private static String firstLine(String message) {
    if (message == null) {
      return "";
    }
    int newline = message.indexOf('\n');
    return newline < 0 ? message : message.substring(0, newline);
  }
}
