package com.alengeorge.calculator.format;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class NumberFormatterTest {
  @Test
  void stripsTrailingZerosByDefault() {
    NumberFormatter formatter = new NumberFormatter();
    assertThat(formatter.format(4.0)).isEqualTo("4");
    assertThat(formatter.format(1.2300)).isEqualTo("1.23");
    assertThat(formatter.format(-0.0)).isEqualTo("0");
  }

  @Test
  void honorsPrecisionAndScientificNotation() {
    assertThat(new NumberFormatter(4, false).format(1.0 / 3.0)).isEqualTo("0.3333");
    assertThat(new NumberFormatter(2, true).format(12.0)).isEqualTo("1.20e+01");
    assertThat(new NumberFormatter(null, true).format(12.0)).contains("e");
  }

  @Test
  void formatsNonFiniteValuesAndRejectsNegativePrecision() {
    NumberFormatter formatter = new NumberFormatter();
    assertThat(formatter.format(Double.NaN)).isEqualTo("NaN");
    assertThat(formatter.format(Double.POSITIVE_INFINITY)).isEqualTo("Infinity");
    assertThat(formatter.format(Double.NEGATIVE_INFINITY)).isEqualTo("-Infinity");
    assertThatThrownBy(() -> new NumberFormatter(-1, false))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
