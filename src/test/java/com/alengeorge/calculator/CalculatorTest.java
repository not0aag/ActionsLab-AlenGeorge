package com.alengeorge.calculator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CalculatorTest {
  private Calculator calculator;

  @BeforeEach
  void setUp() {
    calculator = new Calculator();
  }

  @Test
  void originalIntegerOperationsArePreserved() {
    assertThat(calculator.add(5, 3)).isEqualTo(8);
    assertThat(calculator.subtract(5, 3)).isEqualTo(2);
    assertThat(calculator.multiply(5, 3)).isEqualTo(15);
  }

  @Test
  void originalIntegerOperationsStillWrapOnOverflow() {
    assertThat(calculator.add(Integer.MAX_VALUE, 1)).isEqualTo(Integer.MIN_VALUE);
    assertThat(calculator.multiply(Integer.MAX_VALUE, 2)).isEqualTo(-2);
  }

  @Test
  void exactIntegerOperationsDetectOverflow() {
    assertThat(calculator.addExact(2, 3)).isEqualTo(5);
    assertThat(calculator.subtractExact(9, 4)).isEqualTo(5);
    assertThat(calculator.multiplyExact(6, 7)).isEqualTo(42);
    assertThatThrownBy(() -> calculator.addExact(Integer.MAX_VALUE, 1))
        .isInstanceOf(OverflowException.class);
    assertThatThrownBy(() -> calculator.subtractExact(Integer.MIN_VALUE, 1))
        .isInstanceOf(OverflowException.class);
    assertThatThrownBy(() -> calculator.multiplyExact(Integer.MAX_VALUE, 2))
        .isInstanceOf(OverflowException.class);
  }

  @ParameterizedTest
  @CsvSource({"1.5, 2.5, 4.0", "-3, 8, 5", "0, 0, 0", "1.0e10, 1.0e10, 2.0e10"})
  void addsDoubles(double a, double b, double expected) {
    assertThat(calculator.add(a, b)).isEqualTo(expected);
  }

  @Test
  void subtractsMultipliesAndDivides() {
    assertThat(calculator.subtract(10.5, 0.5)).isEqualTo(10.0);
    assertThat(calculator.multiply(-4.0, 2.5)).isEqualTo(-10.0);
    assertThat(calculator.divide(9.0, 3.0)).isEqualTo(3.0);
    assertThat(calculator.modulo(10.0, 3.0)).isEqualTo(1.0);
  }

  @Test
  void rejectsDivisionAndModuloByZero() {
    assertThatThrownBy(() -> calculator.divide(1.0, 0.0))
        .isInstanceOf(DivisionByZeroException.class)
        .hasMessageContaining("Division by zero");
    assertThatThrownBy(() -> calculator.modulo(1.0, -0.0))
        .isInstanceOf(DivisionByZeroException.class)
        .hasMessageContaining("Modulo by zero");
  }

  @Test
  void rejectsNonFiniteOperands() {
    assertThatThrownBy(() -> calculator.divide(Double.NaN, 1.0))
        .isInstanceOf(DomainException.class);
    assertThatThrownBy(() -> calculator.divide(1.0, Double.POSITIVE_INFINITY))
        .isInstanceOf(DomainException.class);
    assertThatThrownBy(() -> calculator.add(Double.MAX_VALUE, Double.MAX_VALUE))
        .isInstanceOf(OverflowException.class);
  }

  @Test
  void computesPowerSqrtAndFactorial() {
    assertThat(calculator.power(2.0, 10.0)).isEqualTo(1024.0);
    assertThat(calculator.power(2.0, -3.0)).isEqualTo(0.125);
    assertThat(calculator.sqrt(9.0)).isEqualTo(3.0);
    assertThat(calculator.cbrt(-8.0)).isEqualTo(-2.0);
    assertThat(calculator.factorial(0.0)).isEqualTo(1.0);
    assertThat(calculator.factorial(5.0)).isEqualTo(120.0);
  }

  @Test
  void rejectsInvalidPowerSqrtAndFactorial() {
    assertThatThrownBy(() -> calculator.sqrt(-1.0)).isInstanceOf(DomainException.class);
    assertThatThrownBy(() -> calculator.power(0.0, -1.0))
        .isInstanceOf(DivisionByZeroException.class);
    assertThatThrownBy(() -> calculator.power(-2.0, 0.5)).isInstanceOf(DomainException.class);
    assertThatThrownBy(() -> calculator.factorial(-1.0)).isInstanceOf(DomainException.class);
    assertThatThrownBy(() -> calculator.factorial(2.5)).isInstanceOf(DomainException.class);
    assertThatThrownBy(() -> calculator.factorial(171.0)).isInstanceOf(OverflowException.class);
  }

  @Test
  void computesAbsMinMaxAndPercentage() {
    assertThat(calculator.abs(-12.5)).isEqualTo(12.5);
    assertThat(calculator.min(3.0, -1.0)).isEqualTo(-1.0);
    assertThat(calculator.max(3.0, -1.0)).isEqualTo(3.0);
    assertThat(calculator.percentage(200.0, 15.0)).isEqualTo(30.0);
  }

  @Test
  void computesTrigonometricAndHyperbolicFunctions() {
    assertThat(calculator.sin(0.0)).isEqualTo(0.0);
    assertThat(calculator.cos(0.0)).isEqualTo(1.0);
    assertThat(calculator.tan(0.0)).isEqualTo(0.0);
    assertThat(calculator.asin(0.0)).isEqualTo(0.0);
    assertThat(calculator.acos(1.0)).isEqualTo(0.0);
    assertThat(calculator.atan(0.0)).isEqualTo(0.0);
    assertThat(calculator.sinh(0.0)).isEqualTo(0.0);
    assertThat(calculator.cosh(0.0)).isEqualTo(1.0);
    assertThat(calculator.tanh(0.0)).isEqualTo(0.0);
    assertThatThrownBy(() -> calculator.tan(Math.PI / 2.0)).isInstanceOf(DomainException.class);
    assertThatThrownBy(() -> calculator.asin(1.5)).isInstanceOf(DomainException.class);
    assertThatThrownBy(() -> calculator.acos(-1.5)).isInstanceOf(DomainException.class);
  }

  @Test
  void computesLogsExpAndRounding() {
    assertThat(calculator.log(100.0)).isCloseTo(2.0, within(1e-12));
    assertThat(calculator.ln(Math.E)).isCloseTo(1.0, within(1e-12));
    assertThat(calculator.log2(8.0)).isCloseTo(3.0, within(1e-12));
    assertThat(calculator.exp(0.0)).isEqualTo(1.0);
    assertThat(calculator.floor(1.9)).isEqualTo(1.0);
    assertThat(calculator.ceil(1.1)).isEqualTo(2.0);
    assertThat(calculator.round(1.5)).isEqualTo(2.0);
    assertThat(calculator.hypot(3.0, 4.0)).isEqualTo(5.0);
    assertThat(calculator.degrees(Math.PI)).isCloseTo(180.0, within(1e-12));
    assertThat(calculator.radians(180.0)).isCloseTo(Math.PI, within(1e-12));
    assertThatThrownBy(() -> calculator.log(0.0)).isInstanceOf(DomainException.class);
    assertThatThrownBy(() -> calculator.ln(-2.0)).isInstanceOf(DomainException.class);
    assertThatThrownBy(() -> calculator.log2(-1.0)).isInstanceOf(DomainException.class);
  }

  @Test
  void exceptionTypesCarryMessages() {
    CalculatorException base = new CalculatorException("base");
    assertThat(base).hasMessage("base");
    assertThat(new CalculatorException("wrapped", base)).hasCause(base);
    assertThat(new OverflowException("overflow", base)).hasCause(base);
    assertThat(new DivisionByZeroException()).hasMessage("Division by zero");
  }
}
