package com.alengeorge.calculator.cli;

import static org.assertj.core.api.Assertions.assertThat;

import com.alengeorge.calculator.Main;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class CalculatorCliTest {
  @Test
  void evaluatesOneShotExpression() {
    Result result = run(new String[] {"2 + 3 * (4 - 1)"}, "");
    assertThat(result.code).isEqualTo(0);
    assertThat(result.out.trim()).isEqualTo("11");
  }

  @Test
  void jsonAndPrecisionFlagsWork() {
    Result json = run(new String[] {"--json", "2+2"}, "");
    assertThat(json.code).isEqualTo(0);
    assertThat(json.out).contains("\"ok\":true").contains("\"formatted\":\"4\"");

    Result precision = run(new String[] {"--precision", "4", "1/3"}, "");
    assertThat(precision.out.trim()).isEqualTo("0.3333");

    Result scientific = run(new String[] {"--scientific", "1000"}, "");
    assertThat(scientific.out.trim()).contains("e");
  }

  @Test
  void oneShotErrorsExitNonZero() {
    Result syntax = run(new String[] {"2 +"}, "");
    assertThat(syntax.code).isEqualTo(1);
    assertThat(syntax.err).contains("column");

    Result domain = run(new String[] {"1/0"}, "");
    assertThat(domain.code).isEqualTo(1);
    assertThat(domain.err).contains("Division by zero");

    Result jsonError = run(new String[] {"--json", "2+"}, "");
    assertThat(jsonError.code).isEqualTo(1);
    assertThat(jsonError.err).contains("\"ok\":false");
  }

  @Test
  void helpVersionAndUsageErrors() {
    Result help = run(new String[] {"--help"}, "");
    assertThat(help.code).isEqualTo(0);
    assertThat(help.out).contains("Usage:");

    Result version = run(new String[] {"--version"}, "");
    assertThat(version.out).contains("calculator 1.0.0");

    Result usage = run(new String[] {"--nope"}, "");
    assertThat(usage.code).isEqualTo(2);
    assertThat(usage.err).contains("Unknown option");
  }

  @Test
  void replSupportsHistoryMemoryVariablesAndQuit() {
    String script =
        String.join(
            "\n",
            "2+2",
            "let x = ans * 5",
            "x",
            "history",
            "vars",
            "M+",
            "MR",
            "memory",
            "MS",
            "M-",
            "MC",
            "help",
            "clear",
            "history",
            "clear vars",
            "quit");
    Result result = run(new String[] {"--no-color"}, script + "\n");
    assertThat(result.code).isEqualTo(0);
    assertThat(result.out).contains("4").contains("x = 20").contains("History").contains("memory");
    assertThat(result.out).contains("Bye");
  }

  @Test
  void replReportsErrorsWithoutExiting() {
    Result result = run(new String[] {"--repl", "--no-color"}, "2+\nsqrt(-1)\nquit\n");
    assertThat(result.code).isEqualTo(0);
    assertThat(result.err).contains("error:");
  }

  @Test
  void jsonReplEmitsJsonLines() {
    Result result = run(new String[] {"--json"}, "1+1\nquit\n");
    assertThat(result.code).isEqualTo(0);
    assertThat(result.out).contains("\"formatted\":\"2\"");
  }

  @Test
  void mainHelpDoesNotAbortTheJvm() {
    Main.main(new String[] {"--help"});
  }

  private static Result run(String[] args, String stdin) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    ByteArrayOutputStream err = new ByteArrayOutputStream();
    int code =
        new CalculatorCli()
            .run(
                args,
                new ByteArrayInputStream(stdin.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
    return new Result(
        code, out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8));
  }

  private record Result(int code, String out, String err) {}
}
