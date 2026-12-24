package com.alengeorge.calculator.expr;

import java.util.List;

/** Abstract syntax tree produced by {@link Parser}. */
public final class Ast {
  private Ast() {}

  public sealed interface Statement permits Evaluation, Assignment {}

  public record Evaluation(Expr expression) implements Statement {}

  public record Assignment(String name, Expr expression, int column) implements Statement {}

  public sealed interface Expr permits NumberLiteral, Variable, Unary, Binary, Call, Factorial {}

  public record NumberLiteral(double value, int column) implements Expr {}

  public record Variable(String name, int column) implements Expr {}

  public record Unary(Token operator, Expr operand) implements Expr {}

  public record Binary(Token operator, Expr left, Expr right) implements Expr {}

  public record Call(String name, List<Expr> arguments, int column) implements Expr {
    public Call {
      arguments = List.copyOf(arguments);
    }
  }

  public record Factorial(Expr operand, int column) implements Expr {}
}
