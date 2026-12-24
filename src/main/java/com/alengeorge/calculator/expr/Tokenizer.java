package com.alengeorge.calculator.expr;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Converts an expression string into a stream of tokens. */
public final class Tokenizer {
  private final String source;
  private int index;

  public Tokenizer(String source) {
    this.source = source == null ? "" : source;
  }

  public List<Token> tokenize() {
    List<Token> tokens = new ArrayList<>();
    while (index < source.length()) {
      char current = source.charAt(index);
      if (Character.isWhitespace(current)) {
        index++;
        continue;
      }
      int column = index + 1;
      if (isNumberStart(current)) {
        tokens.add(readNumber(column));
        continue;
      }
      if (Character.isLetter(current) || current == '_') {
        tokens.add(readIdentifier(column));
        continue;
      }
      tokens.add(readSymbol(current, column));
    }
    tokens.add(new Token(TokenType.EOF, "", source.length() + 1));
    return tokens;
  }

  private boolean isNumberStart(char current) {
    if (Character.isDigit(current)) {
      return true;
    }
    return current == '.'
        && index + 1 < source.length()
        && Character.isDigit(source.charAt(index + 1));
  }

  private Token readNumber(int column) {
    int start = index;
    boolean seenDot = false;
    boolean seenExp = false;
    while (index < source.length()) {
      char current = source.charAt(index);
      if (Character.isDigit(current)) {
        index++;
        continue;
      }
      if (current == '.' && !seenDot && !seenExp) {
        seenDot = true;
        index++;
        continue;
      }
      if ((current == 'e' || current == 'E') && !seenExp) {
        seenExp = true;
        index++;
        if (index < source.length()
            && (source.charAt(index) == '+' || source.charAt(index) == '-')) {
          index++;
        }
        if (index >= source.length() || !Character.isDigit(source.charAt(index))) {
          throw error("Malformed scientific notation", column);
        }
        continue;
      }
      break;
    }
    String lexeme = source.substring(start, index);
    if (lexeme.equals(".") || lexeme.endsWith(".")) {
      if (lexeme.equals(".")) {
        throw error("Malformed number", column);
      }
    }
    try {
      Double.parseDouble(lexeme);
    } catch (NumberFormatException ex) {
      throw error("Malformed number '" + lexeme + "'", column);
    }
    return new Token(TokenType.NUMBER, lexeme, column);
  }

  private Token readIdentifier(int column) {
    int start = index;
    index++;
    while (index < source.length()) {
      char current = source.charAt(index);
      if (Character.isLetterOrDigit(current) || current == '_') {
        index++;
      } else {
        break;
      }
    }
    String lexeme = source.substring(start, index);
    if (lexeme.equalsIgnoreCase("let")) {
      return new Token(TokenType.LET, lexeme, column);
    }
    return new Token(TokenType.IDENTIFIER, lexeme, column);
  }

  private Token readSymbol(char current, int column) {
    index++;
    return switch (current) {
      case '+' -> new Token(TokenType.PLUS, "+", column);
      case '-' -> new Token(TokenType.MINUS, "-", column);
      case '*' -> new Token(TokenType.STAR, "*", column);
      case '/' -> new Token(TokenType.SLASH, "/", column);
      case '%' -> new Token(TokenType.PERCENT, "%", column);
      case '^' -> new Token(TokenType.CARET, "^", column);
      case '!' -> new Token(TokenType.BANG, "!", column);
      case '(' -> new Token(TokenType.LPAREN, "(", column);
      case ')' -> new Token(TokenType.RPAREN, ")", column);
      case ',' -> new Token(TokenType.COMMA, ",", column);
      case '=' -> new Token(TokenType.EQUALS, "=", column);
      default -> throw error("Unexpected character '" + current + "'", column);
    };
  }

  private SyntaxException error(String message, int column) {
    return new SyntaxException(message, column, source);
  }

  static String normalizeName(String name) {
    return name.toLowerCase(Locale.ROOT);
  }
}
