package com.alengeorge.calculator.cli;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CliOptionsTest {
  @Test
  void parsesExpressionAndFlags() {
    CliOptions options = CliOptions.parse(new String[] {"--json", "--precision", "3", "2+2"});
    assertThat(options.json()).isTrue();
    assertThat(options.precision()).isEqualTo(3);
    assertThat(options.expression()).isEqualTo("2+2");
    assertThat(options.hasError()).isFalse();
  }

  @Test
  void joinsPositionalTokensAndAcceptsLeadingMinusExpressions() {
    CliOptions options = CliOptions.parse(new String[] {"2", "+", "3"});
    assertThat(options.expression()).isEqualTo("2 + 3");
    assertThat(CliOptions.parse(new String[] {"-2+5"}).expression()).isEqualTo("-2+5");
    assertThat(CliOptions.parse(new String[] {"-(1+2)"}).expression()).isEqualTo("-(1+2)");
  }

  @Test
  void reportsUsageErrors() {
    assertThat(CliOptions.parse(new String[] {"--precision"}).error()).contains("Missing value");
    assertThat(CliOptions.parse(new String[] {"--precision", "x"}).error()).contains("integer");
    assertThat(CliOptions.parse(new String[] {"--precision", "-1"}).error()).contains(">=");
    assertThat(CliOptions.parse(new String[] {"--wat"}).error()).contains("Unknown option");
  }

  @Test
  void parsesHelpVersionReplAndColorFlags() {
    CliOptions options =
        CliOptions.parse(
            new String[] {
              "--help", "--version", "--repl", "--no-color", "--scientific", "--color"
            });
    assertThat(options.help()).isTrue();
    assertThat(options.version()).isTrue();
    assertThat(options.repl()).isTrue();
    assertThat(options.scientific()).isTrue();
    assertThat(options.color()).isTrue();
    assertThat(CliOptions.parse(null).expression()).isNull();
  }
}
