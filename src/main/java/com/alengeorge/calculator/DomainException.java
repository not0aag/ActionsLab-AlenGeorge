package com.alengeorge.calculator;

/** Thrown when an argument is outside a function's mathematical domain. */
public final class DomainException extends CalculatorException {
  private static final long serialVersionUID = 1L;

  public DomainException(String message) {
    super(message);
  }
}
