package com.alengeorge.calculator.expr;

import com.alengeorge.calculator.Calculator;
import com.alengeorge.calculator.CalculatorException;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** Walks an AST and produces a numeric result using a variable environment. */
public final class Evaluator {
  private final Calculator calculator;
  private final FunctionCatalog catalog;
  private final Map<String, Double> variables;

  public Evaluator(Calculator calculator, FunctionCatalog catalog, Map<String, Double> variables) {
    this.calculator = Objects.requireNonNull(calculator, "calculator");
    this.catalog = Objects.requireNonNull(catalog, "catalog");
    this.variables = Objects.requireNonNull(variables, "variables");
  }

  public EvaluationOutcome evaluate(Statement statement) {
    if (statement instanceof Assignment assignment) {
      String name = assignment.name();
      rejectReserved(name, assignment.column());
      double value = eval(assignment.expression());
      variables.put(name, value);
      return new EvaluationOutcome(value, name);
    }
    if (statement instanceof Evaluation evaluation) {
      return new EvaluationOutcome(eval(evaluation.expression()), null);
    }
    throw new EvaluationException("Unsupported statement");
  }

  public Map<String, Double> variables() {
    return Map.copyOf(variables);
  }

  private double eval(Expr expr) {
    if (expr instanceof NumberLiteral literal) {
      return literal.value();
    }
    if (expr instanceof Variable variable) {
      return resolve(variable);
    }
    if (expr instanceof Unary unary) {
      double operand = eval(unary.operand());
      return switch (unary.operator().type()) {
        case PLUS -> operand;
        case MINUS -> calculator.multiply(operand, -1.0d);
        default -> throw new EvaluationException("Unsupported unary operator");
      };
    }
    if (expr instanceof Binary binary) {
      return evalBinary(binary);
    }
    if (expr instanceof Call call) {
      List<Double> arguments = new ArrayList<>(call.arguments().size());
      for (Expr argument : call.arguments()) {
        arguments.add(eval(argument));
      }
      try {
        return catalog.invoke(call.name(), arguments);
      } catch (CalculatorException ex) {
        throw wrap(ex);
      }
    }
    if (expr instanceof Factorial factorial) {
      try {
        return calculator.factorial(eval(factorial.operand()));
      } catch (CalculatorException ex) {
        throw wrap(ex);
      }
    }
    throw new EvaluationException("Unsupported expression node");
  }

  private double evalBinary(Binary binary) {
    double left = eval(binary.left());
    double right = eval(binary.right());
    try {
      return switch (binary.operator().type()) {
        case PLUS -> calculator.add(left, right);
        case MINUS -> calculator.subtract(left, right);
        case STAR -> calculator.multiply(left, right);
        case SLASH -> calculator.divide(left, right);
        case PERCENT -> calculator.modulo(left, right);
        case CARET -> calculator.power(left, right);
        default -> throw new EvaluationException("Unsupported binary operator");
      };
    } catch (CalculatorException ex) {
      throw wrap(ex);
    }
  }

  private double resolve(Variable variable) {
    String name = variable.name();
    if (catalog.isConstant(name)) {
      return catalog.constant(name);
    }
    Double value = variables.get(name);
    if (value == null) {
      throw new EvaluationException(
          "Unknown identifier '" + name + "' at column " + variable.column());
    }
    return value;
  }

  private void rejectReserved(String name, int column) {
    String normalized = name.toLowerCase(Locale.ROOT);
    if (catalog.isConstant(normalized)
        || catalog.isFunction(normalized)
        || "let".equals(normalized)) {
      throw new EvaluationException(
          "Cannot assign to reserved name '" + name + "' at column " + column);
    }
  }

  private static EvaluationException wrap(CalculatorException ex) {
    if (ex instanceof EvaluationException evaluationException) {
      return evaluationException;
    }
    return new EvaluationException(ex.getMessage(), ex);
  }

  /** Result of evaluating a statement, including an optional assigned variable. */
  public record EvaluationOutcome(double value, String assignedName) {}

  /** Creates a mutable environment preloaded with {@code ans = 0}. */
  public static Map<String, Double> defaultEnvironment() {
    Map<String, Double> environment = new LinkedHashMap<>();
    environment.put("ans", 0.0d);
    return environment;
  }
}
