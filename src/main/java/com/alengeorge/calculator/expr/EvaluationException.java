package com.alengeorge.calculator.expr;

import com.alengeorge.calculator.CalculatorException;

/** Raised when a parsed expression cannot be evaluated. */
public final class EvaluationException extends CalculatorException {
  private static final long serialVersionUID = 1L;

  public EvaluationException(String message) {
    super(message);
  }

  public EvaluationException(String message, Throwable cause) {
    super(message, cause);
  }
}
