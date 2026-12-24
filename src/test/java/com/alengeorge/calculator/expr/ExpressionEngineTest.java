package com.alengeorge.calculator.expr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

class ExpressionEngineTest {
  private ExpressionEngine engine;

  @BeforeEach
  void setUp() {
    engine = new ExpressionEngine();
  }

  @ParameterizedTest
  @CsvSource({
    "2 + 3 * 4, 14",
    "(2 + 3) * 4, 20",
    "2^3^2, 512",
    "-2^2, -4",
    "2^-3, 0.125",
    "10 % 3, 1",
    "5!, 120",
    "(2+3)!, 120",
    "sqrt(9) + abs(-2), 5",
    "'min(3, 8) + max(3, 8)', 11",
    "2 * pi / pi, 2",
    "ln(e), 1",
    "log(100), 2",
    "'hypot(3, 4)', 5"
  })
  void evaluatesCoreExpressions(String expression, double expected) {
    assertThat(engine.evaluate(expression)).isCloseTo(expected, within(1e-9));
  }

  @ParameterizedTest
  @CsvFileSource(resources = "/expressions.csv", numLinesToSkip = 1)
  void evaluatesCsvCatalog(String expression, double expected) {
    assertThat(engine.evaluate(expression)).isCloseTo(expected, within(1e-9));
  }

  @Test
  void supportsVariablesAssignmentsAndAns() {
    assertThat(engine.evaluate("let x = 2 + 3")).isEqualTo(5.0);
    assertThat(engine.evaluate("x * 4")).isEqualTo(20.0);
    assertThat(engine.evaluate("ans")).isEqualTo(20.0);
    assertThat(engine.evaluate("y = x + ans")).isEqualTo(25.0);
    assertThat(engine.variables()).containsEntry("x", 5.0).containsEntry("y", 25.0);
  }

  @Test
  void reportsUnknownIdentifiersAndReservedAssignments() {
    assertThatThrownBy(() -> engine.evaluate("missing + 1"))
        .isInstanceOf(EvaluationException.class)
        .hasMessageContaining("Unknown identifier");
    assertThatThrownBy(() -> engine.evaluate("let pi = 3"))
        .isInstanceOf(EvaluationException.class)
        .hasMessageContaining("reserved");
    assertThatThrownBy(() -> engine.evaluate("sqrt = 1"))
        .isInstanceOf(EvaluationException.class)
        .hasMessageContaining("reserved");
  }

  @Test
  void reportsFunctionArityAndUnknownFunctions() {
    assertThatThrownBy(() -> engine.evaluate("sqrt(1, 2)"))
        .isInstanceOf(EvaluationException.class)
        .hasMessageContaining("expects 1 argument");
    assertThatThrownBy(() -> engine.evaluate("min(1)"))
        .isInstanceOf(EvaluationException.class)
        .hasMessageContaining("expects 2 arguments");
    assertThatThrownBy(() -> engine.evaluate("nope(1)"))
        .isInstanceOf(EvaluationException.class)
        .hasMessageContaining("Unknown function");
  }

  @Test
  void wrapsDomainErrorsFromFunctions() {
    assertThatThrownBy(() -> engine.evaluate("1 / 0"))
        .isInstanceOf(EvaluationException.class)
        .hasMessageContaining("Division by zero");
    assertThatThrownBy(() -> engine.evaluate("sqrt(-4)"))
        .isInstanceOf(EvaluationException.class)
        .hasMessageContaining("negative");
    assertThatThrownBy(() -> engine.evaluate("(-3)!")).isInstanceOf(EvaluationException.class);
  }

  @Test
  void syntaxErrorsIncludeColumnPositions() {
    assertThatThrownBy(() -> engine.evaluate("2 + * 3"))
        .isInstanceOf(SyntaxException.class)
        .satisfies(ex -> assertThat(((SyntaxException) ex).column()).isEqualTo(5));
  }

  @Test
  void clearsVariablesButKeepsAnsSlot() {
    engine.evaluate("let x = 9");
    engine.clearVariables();
    assertThat(engine.variables()).containsOnlyKeys("ans");
    assertThat(engine.catalog().constantNames()).contains("pi", "e", "tau");
    assertThat(engine.catalog().functionNames()).contains("sqrt", "sin");
  }

  @Test
  void unaryPlusAndNestedPowersWork() {
    assertThat(engine.evaluate("+5")).isEqualTo(5.0);
    assertThat(engine.evaluate("2^(1+2)")).isEqualTo(8.0);
    assertThat(engine.evaluate("pow(2, 8)")).isEqualTo(256.0);
    assertThat(engine.evaluate("percent(80, 25)")).isEqualTo(20.0);
    assertThat(engine.evaluate("mod(10, 4)")).isEqualTo(2.0);
    assertThat(engine.evaluate("fact(4)")).isEqualTo(24.0);
    assertThat(engine.evaluate("deg(pi)")).isCloseTo(180.0, within(1e-9));
    assertThat(engine.evaluate("rad(180)")).isCloseTo(Math.PI, within(1e-9));
    assertThat(engine.evaluate("tau / 2")).isCloseTo(Math.PI, within(1e-9));
  }
}
