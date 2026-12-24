package com.alengeorge.calculator.expr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class TokenizerTest {
  @Test
  void tokenizesArithmeticAndColumns() {
    List<Token> tokens = new Tokenizer("2 + 3.5*(x-1)").tokenize();
    assertThat(tokens)
        .extracting(Token::type)
        .containsExactly(
            TokenType.NUMBER,
            TokenType.PLUS,
            TokenType.NUMBER,
            TokenType.STAR,
            TokenType.LPAREN,
            TokenType.IDENTIFIER,
            TokenType.MINUS,
            TokenType.NUMBER,
            TokenType.RPAREN,
            TokenType.EOF);
    assertThat(tokens.get(0).column()).isEqualTo(1);
    assertThat(tokens.get(2).lexeme()).isEqualTo("3.5");
    assertThat(tokens.get(2).column()).isEqualTo(5);
  }

  @Test
  void tokenizesScientificNotationLetAndFactorial() {
    List<Token> tokens = new Tokenizer("let n = 1.2e-3!").tokenize();
    assertThat(tokens.get(0).type()).isEqualTo(TokenType.LET);
    assertThat(tokens.get(1).lexeme()).isEqualTo("n");
    assertThat(tokens.get(3).lexeme()).isEqualTo("1.2e-3");
    assertThat(tokens.get(4).type()).isEqualTo(TokenType.BANG);
  }

  @Test
  void tokenizesLeadingDotAndUppercaseExponent() {
    List<Token> tokens = new Tokenizer(".5 + 2E+2").tokenize();
    assertThat(tokens.get(0).lexeme()).isEqualTo(".5");
    assertThat(tokens.get(2).lexeme()).isEqualTo("2E+2");
  }

  @Test
  void reportsUnexpectedCharactersWithColumn() {
    assertThatThrownBy(() -> new Tokenizer("2 @ 3").tokenize())
        .isInstanceOf(SyntaxException.class)
        .satisfies(
            ex -> {
              SyntaxException syntax = (SyntaxException) ex;
              assertThat(syntax.column()).isEqualTo(3);
              assertThat(syntax.expression()).isEqualTo("2 @ 3");
              assertThat(syntax.getMessage()).contains("column 3");
            });
  }

  @Test
  void reportsMalformedScientificNotation() {
    assertThatThrownBy(() -> new Tokenizer("1e+").tokenize())
        .isInstanceOf(SyntaxException.class)
        .hasMessageContaining("Malformed scientific notation");
  }

  @Test
  void treatsNullSourceAsEmpty() {
    List<Token> tokens = new Tokenizer(null).tokenize();
    assertThat(tokens).hasSize(1);
    assertThat(tokens.get(0).type()).isEqualTo(TokenType.EOF);
  }

  @Test
  void tokenRejectsInvalidConstruction() {
    assertThatThrownBy(() -> new Token(null, "x", 1)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Token(TokenType.PLUS, null, 1))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Token(TokenType.PLUS, "+", 0))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
