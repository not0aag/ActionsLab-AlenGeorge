package com.alengeorge.calculator;

/** Thrown when a divisor or modulus is zero. */
public final class DivisionByZeroException extends CalculatorException {
  private static final long serialVersionUID = 1L;

  public DivisionByZeroException() {
    this("Division by zero");
  }

  public DivisionByZeroException(String message) {
    super(message);
  }
}
