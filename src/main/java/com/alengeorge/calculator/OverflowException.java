package com.alengeorge.calculator;

/** Thrown when an exact integer operation overflows. */
public final class OverflowException extends CalculatorException {
  private static final long serialVersionUID = 1L;

  public OverflowException(String message) {
    super(message);
  }

  public OverflowException(String message, Throwable cause) {
    super(message, cause);
  }
}
