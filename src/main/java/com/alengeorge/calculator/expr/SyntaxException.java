package com.alengeorge.calculator.expr;

import com.alengeorge.calculator.CalculatorException;

/** Syntax error with a 1-based column pointing at the offending input. */
public final class SyntaxException extends CalculatorException {
  private static final long serialVersionUID = 1L;
  private final int column;
  private final String expression;

  public SyntaxException(String message, int column, String expression) {
    super(format(message, column, expression));
    this.column = column;
    this.expression = expression == null ? "" : expression;
  }

  public int column() {
    return column;
  }

  public String expression() {
    return expression;
  }

  private static String format(String message, int column, String expression) {
    String source = expression == null ? "" : expression;
    StringBuilder builder = new StringBuilder();
    builder.append(message).append(" at column ").append(column);
    if (!source.isEmpty()) {
      builder.append(System.lineSeparator()).append(source).append(System.lineSeparator());
      builder.append(" ".repeat(Math.max(0, column - 1))).append('^');
    }
    return builder.toString();
  }
}
