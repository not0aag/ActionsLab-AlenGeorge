package com.alengeorge.calculator.expr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.alengeorge.calculator.Calculator;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.DoubleRange;
import net.jqwik.api.constraints.IntRange;

class ExpressionPropertyTest {
  private final Calculator calculator = new Calculator();
  private final ExpressionEngine engine = new ExpressionEngine();

  @Property
  void additionIsCommutative(
      @ForAll @DoubleRange(min = -1_000_000, max = 1_000_000) double a,
      @ForAll @DoubleRange(min = -1_000_000, max = 1_000_000) double b) {
    assertThat(calculator.add(a, b)).isEqualTo(calculator.add(b, a));
  }

  @Property
  void additionThenSubtractionRoundTrips(
      @ForAll @DoubleRange(min = -10_000, max = 10_000) double a,
      @ForAll @DoubleRange(min = -10_000, max = 10_000) double b) {
    assertThat(calculator.subtract(calculator.add(a, b), b)).isCloseTo(a, within(1e-6));
  }

  @Property
  void multiplicationIsCommutative(
      @ForAll @DoubleRange(min = -1_000, max = 1_000) double a,
      @ForAll @DoubleRange(min = -1_000, max = 1_000) double b) {
    assertThat(calculator.multiply(a, b)).isEqualTo(calculator.multiply(b, a));
  }

  @Property
  void integerAddMatchesExpressionEngine(
      @ForAll @IntRange(min = -10_000, max = 10_000) int a,
      @ForAll @IntRange(min = -10_000, max = 10_000) int b) {
    assertThat(engine.evaluate(a + " + " + b)).isEqualTo((double) calculator.add(a, b));
  }

  @Property
  void parenthesesPreserveAddition(
      @ForAll @IntRange(min = -100, max = 100) int a,
      @ForAll @IntRange(min = -100, max = 100) int b,
      @ForAll @IntRange(min = -100, max = 100) int c) {
    double without = engine.evaluate(a + " + " + b + " + " + c);
    double withParens = engine.evaluate("(" + a + " + " + b + ") + " + c);
    assertThat(without).isEqualTo(withParens);
  }
}
