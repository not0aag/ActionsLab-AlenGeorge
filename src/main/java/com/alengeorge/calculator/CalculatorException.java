package com.alengeorge.calculator;

/** Base type for calculator domain and evaluation failures. */
public class CalculatorException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  public CalculatorException(String message) {
    super(message);
  }

  public CalculatorException(String message, Throwable cause) {
    super(message, cause);
  }
}
