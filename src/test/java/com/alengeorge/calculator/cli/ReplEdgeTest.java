package com.alengeorge.calculator.cli;

import static org.assertj.core.api.Assertions.assertThat;

import com.alengeorge.calculator.format.NumberFormatter;
import com.alengeorge.calculator.session.CalculatorSession;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ReplEdgeTest {
  @Test
  void eofEndsTheSessionAndBlankLinesAreIgnored() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    ByteArrayOutputStream err = new ByteArrayOutputStream();
    Repl repl =
        new Repl(
            new CalculatorSession(),
            new NumberFormatter(),
            false,
            false,
            new StringReader("\n\n3+3\n"),
            new PrintStream(out, true, StandardCharsets.UTF_8),
            new PrintStream(err, true, StandardCharsets.UTF_8));
    assertThat(repl.run()).isEqualTo(0);
    assertThat(out.toString(StandardCharsets.UTF_8)).contains("6");
  }

  @Test
  void jsonErrorsGoToStderr() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    ByteArrayOutputStream err = new ByteArrayOutputStream();
    Repl repl =
        new Repl(
            new CalculatorSession(),
            new NumberFormatter(),
            true,
            false,
            new StringReader("1/0\nquit\n"),
            new PrintStream(out, true, StandardCharsets.UTF_8),
            new PrintStream(err, true, StandardCharsets.UTF_8));
    assertThat(repl.run()).isEqualTo(0);
    assertThat(err.toString(StandardCharsets.UTF_8)).contains("\"ok\":false");
  }

  @Test
  void assignmentPrintsNameEqualsValue() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Repl repl =
        new Repl(
            new CalculatorSession(),
            new NumberFormatter(),
            false,
            true,
            new StringReader("let z = 8\nexit\n"),
            new PrintStream(out, true, StandardCharsets.UTF_8),
            new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
    assertThat(repl.run()).isEqualTo(0);
    assertThat(out.toString(StandardCharsets.UTF_8)).contains("z = 8");
  }
}
