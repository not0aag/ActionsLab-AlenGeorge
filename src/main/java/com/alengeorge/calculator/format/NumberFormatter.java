package com.alengeorge.calculator.format;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Locale;

/** Formats numeric results for CLI and JSON output. */
public final class NumberFormatter {
  private final Integer precision;
  private final boolean scientific;

  public NumberFormatter() {
    this(null, false);
  }

  public NumberFormatter(Integer precision, boolean scientific) {
    if (precision != null && precision < 0) {
      throw new IllegalArgumentException("precision must be >= 0");
    }
    this.precision = precision;
    this.scientific = scientific;
  }

  public String format(double value) {
    if (Double.isNaN(value)) {
      return "NaN";
    }
    if (Double.isInfinite(value)) {
      return value > 0 ? "Infinity" : "-Infinity";
    }
    double normalized = value == 0.0d ? 0.0d : value;
    if (scientific) {
      int digits = precision == null ? 6 : precision;
      return String.format(Locale.ROOT, "%." + digits + "e", normalized);
    }
    BigDecimal decimal = BigDecimal.valueOf(normalized);
    if (precision != null) {
      decimal = decimal.setScale(precision, RoundingMode.HALF_UP);
      return decimal.toPlainString();
    }
    decimal = decimal.round(new MathContext(12, RoundingMode.HALF_UP)).stripTrailingZeros();
    String plain = decimal.toPlainString();
    if (plain.equals("-0")) {
      return "0";
    }
    return plain;
  }
}
