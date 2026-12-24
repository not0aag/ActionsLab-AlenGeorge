package com.alengeorge.calculator.expr;

import com.alengeorge.calculator.Calculator;
import com.alengeorge.calculator.expr.Ast.Statement;
import com.alengeorge.calculator.expr.Evaluator.EvaluationOutcome;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Facade that tokenizes, parses, and evaluates a single expression or assignment. */
public final class ExpressionEngine {
  private final FunctionCatalog catalog;
  private final Map<String, Double> variables;
  private final Evaluator evaluator;

  public ExpressionEngine() {
    this(new Calculator(), Evaluator.defaultEnvironment());
  }

  public ExpressionEngine(Calculator calculator, Map<String, Double> variables) {
    Calculator resolved = Objects.requireNonNull(calculator, "calculator");
    this.variables = Objects.requireNonNull(variables, "variables");
    this.catalog = new FunctionCatalog(resolved);
    this.evaluator = new Evaluator(resolved, catalog, variables);
  }

  public double evaluate(String expression) {
    return evaluateStatement(expression).value();
  }

  public EvaluationOutcome evaluateStatement(String expression) {
    List<Token> tokens = new Tokenizer(expression).tokenize();
    Statement statement = new Parser(expression, tokens).parse();
    EvaluationOutcome outcome = evaluator.evaluate(statement);
    variables.put("ans", outcome.value());
    return outcome;
  }

  public Map<String, Double> variables() {
    return evaluator.variables();
  }

  public FunctionCatalog catalog() {
    return catalog;
  }

  public void clearVariables() {
    variables.clear();
    variables.put("ans", 0.0d);
  }
}
