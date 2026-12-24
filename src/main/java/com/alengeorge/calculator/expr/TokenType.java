package com.alengeorge.calculator.expr;

/** Lexical categories produced by {@link Tokenizer}. */
public enum TokenType {
  NUMBER,
  IDENTIFIER,
  PLUS,
  MINUS,
  STAR,
  SLASH,
  PERCENT,
  CARET,
  BANG,
  LPAREN,
  RPAREN,
  COMMA,
  EQUALS,
  LET,
  EOF
}
