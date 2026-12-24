package com.alengeorge.calculator.expr;

import com.alengeorge.calculator.expr.Ast.Assignment;
import com.alengeorge.calculator.expr.Ast.Binary;
import com.alengeorge.calculator.expr.Ast.Call;
import com.alengeorge.calculator.expr.Ast.Evaluation;
import com.alengeorge.calculator.expr.Ast.Expr;
import com.alengeorge.calculator.expr.Ast.Factorial;
import com.alengeorge.calculator.expr.Ast.NumberLiteral;
import com.alengeorge.calculator.expr.Ast.Statement;
import com.alengeorge.calculator.expr.Ast.Unary;
import com.alengeorge.calculator.expr.Ast.Variable;
import java.util.ArrayList;
import java.util.List;

/**
 * Recursive-descent parser.
 *
 * <p>Precedence, lowest to highest: assignment, {@code + -}, {@code * / %}, unary {@code + -},
 * {@code ^} (right-associative), postfix {@code !}, then primaries.
 */
public final class Parser {
  private final String source;
  private final List<Token> tokens;
  private int index;

  public Parser(String source, List<Token> tokens) {
    this.source = source == null ? "" : source;
    this.tokens = List.copyOf(tokens);
  }

  public Statement parse() {
    if (tokens.isEmpty() || (tokens.size() == 1 && peek().type() == TokenType.EOF)) {
      throw error("Empty expression", 1);
    }
    Statement statement = parseStatement();
    if (peek().type() != TokenType.EOF) {
      throw error("Unexpected token '" + peek().lexeme() + "'", peek().column());
    }
    return statement;
  }

  private Statement parseStatement() {
    if (match(TokenType.LET)) {
      Token name = expect(TokenType.IDENTIFIER, "Expected a variable name after 'let'");
      expect(TokenType.EQUALS, "Expected '=' after variable name");
      return new Assignment(
          Tokenizer.normalizeName(name.lexeme()), parseExpression(), name.column());
    }
    if (check(TokenType.IDENTIFIER) && peekNext().type() == TokenType.EQUALS) {
      Token name = advance();
      advance();
      return new Assignment(
          Tokenizer.normalizeName(name.lexeme()), parseExpression(), name.column());
    }
    return new Evaluation(parseExpression());
  }

  private Expr parseExpression() {
    Expr left = parseTerm();
    while (match(TokenType.PLUS) || match(TokenType.MINUS)) {
      Token operator = previous();
      left = new Binary(operator, left, parseTerm());
    }
    return left;
  }

  private Expr parseTerm() {
    Expr left = parseUnary();
    while (match(TokenType.STAR) || match(TokenType.SLASH) || match(TokenType.PERCENT)) {
      Token operator = previous();
      left = new Binary(operator, left, parseUnary());
    }
    return left;
  }

  private Expr parseUnary() {
    if (match(TokenType.PLUS) || match(TokenType.MINUS)) {
      Token operator = previous();
      return new Unary(operator, parseUnary());
    }
    return parsePower();
  }

  private Expr parsePower() {
    Expr left = parsePostfix();
    if (match(TokenType.CARET)) {
      Token operator = previous();
      return new Binary(operator, left, parseUnary());
    }
    return left;
  }

  private Expr parsePostfix() {
    Expr expr = parsePrimary();
    while (match(TokenType.BANG)) {
      expr = new Factorial(expr, previous().column());
    }
    return expr;
  }

  private Expr parsePrimary() {
    if (match(TokenType.NUMBER)) {
      Token number = previous();
      return new NumberLiteral(Double.parseDouble(number.lexeme()), number.column());
    }
    if (match(TokenType.IDENTIFIER)) {
      Token name = previous();
      if (match(TokenType.LPAREN)) {
        return new Call(Tokenizer.normalizeName(name.lexeme()), parseArguments(), name.column());
      }
      return new Variable(Tokenizer.normalizeName(name.lexeme()), name.column());
    }
    if (match(TokenType.LPAREN)) {
      Expr inner = parseExpression();
      expect(TokenType.RPAREN, "Expected ')'");
      return inner;
    }
    Token token = peek();
    if (token.type() == TokenType.EOF) {
      throw error("Unexpected end of expression", token.column());
    }
    throw error("Unexpected token '" + token.lexeme() + "'", token.column());
  }

  private List<Expr> parseArguments() {
    List<Expr> arguments = new ArrayList<>();
    if (check(TokenType.RPAREN)) {
      advance();
      return arguments;
    }
    arguments.add(parseExpression());
    while (match(TokenType.COMMA)) {
      arguments.add(parseExpression());
    }
    expect(TokenType.RPAREN, "Expected ')' after function arguments");
    return arguments;
  }

  private boolean match(TokenType type) {
    if (check(type)) {
      advance();
      return true;
    }
    return false;
  }

  private Token expect(TokenType type, String message) {
    if (check(type)) {
      return advance();
    }
    throw error(message, peek().column());
  }

  private boolean check(TokenType type) {
    return peek().type() == type;
  }

  private Token advance() {
    Token token = peek();
    if (token.type() != TokenType.EOF) {
      index++;
    }
    return token;
  }

  private Token peek() {
    return tokens.get(index);
  }

  private Token peekNext() {
    if (index + 1 >= tokens.size()) {
      return tokens.get(tokens.size() - 1);
    }
    return tokens.get(index + 1);
  }

  private Token previous() {
    return tokens.get(index - 1);
  }

  private SyntaxException error(String message, int column) {
    return new SyntaxException(message, column, source);
  }
}
