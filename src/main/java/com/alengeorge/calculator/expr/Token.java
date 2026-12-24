package com.alengeorge.calculator.expr;

/** A single token with its source lexeme and 1-based column. */
public record Token(TokenType type, String lexeme, int column) {
  public Token {
    if (type == null) {
      throw new IllegalArgumentException("type is required");
    }
    if (lexeme == null) {
      throw new IllegalArgumentException("lexeme is required");
    }
    if (column < 1) {
      throw new IllegalArgumentException("column must be 1-based");
    }
  }
}
