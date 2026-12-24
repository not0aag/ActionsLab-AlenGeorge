package com.alengeorge.calculator.expr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.alengeorge.calculator.expr.Ast.Assignment;
import com.alengeorge.calculator.expr.Ast.Binary;
import com.alengeorge.calculator.expr.Ast.Call;
import com.alengeorge.calculator.expr.Ast.Evaluation;
import com.alengeorge.calculator.expr.Ast.Factorial;
import com.alengeorge.calculator.expr.Ast.Unary;
import org.junit.jupiter.api.Test;

class ParserTest {
  @Test
  void parsesPrecedenceSoMultiplicationBindsTighter() {
    Evaluation evaluation = (Evaluation) parse("2 + 3 * 4");
    Binary plus = (Binary) evaluation.expression();
    assertThat(plus.operator().type()).isEqualTo(TokenType.PLUS);
    assertThat(plus.right()).isInstanceOf(Binary.class);
    assertThat(((Binary) plus.right()).operator().type()).isEqualTo(TokenType.STAR);
  }

  @Test
  void parsesRightAssociativePowerAndUnaryMinus() {
    Evaluation evaluation = (Evaluation) parse("-2^2");
    assertThat(evaluation.expression()).isInstanceOf(Unary.class);
    Unary unary = (Unary) evaluation.expression();
    assertThat(unary.operand()).isInstanceOf(Binary.class);
    Binary power = (Binary) unary.operand();
    assertThat(power.operator().type()).isEqualTo(TokenType.CARET);
  }

  @Test
  void parsesAssignmentsFunctionsAndFactorial() {
    Assignment assignment = (Assignment) parse("let total = max(2, 3!)");
    assertThat(assignment.name()).isEqualTo("total");
    Call call = (Call) assignment.expression();
    assertThat(call.name()).isEqualTo("max");
    assertThat(call.arguments().get(1)).isInstanceOf(Factorial.class);

    Assignment implicit = (Assignment) parse("x = 1");
    assertThat(implicit.name()).isEqualTo("x");
  }

  @Test
  void reportsMissingParenthesisAndUnexpectedTokens() {
    assertThatThrownBy(() -> parse("(2 + 3"))
        .isInstanceOf(SyntaxException.class)
        .satisfies(ex -> assertThat(((SyntaxException) ex).column()).isGreaterThan(1));
    assertThatThrownBy(() -> parse("2 +"))
        .isInstanceOf(SyntaxException.class)
        .hasMessageContaining("Unexpected end of expression");
    assertThatThrownBy(() -> parse("2 3"))
        .isInstanceOf(SyntaxException.class)
        .hasMessageContaining("Unexpected token");
    assertThatThrownBy(() -> parse(""))
        .isInstanceOf(SyntaxException.class)
        .hasMessageContaining("Empty expression");
    assertThatThrownBy(() -> parse("let = 1"))
        .isInstanceOf(SyntaxException.class)
        .hasMessageContaining("variable name");
  }

  @Test
  void parsesEmptyArgumentList() {
    Evaluation evaluation = (Evaluation) parse("pi");
    assertThat(evaluation.expression()).isNotNull();
    Call call = (Call) ((Evaluation) parse("foo()")).expression();
    assertThat(call.arguments()).isEmpty();
  }

  private static Ast.Statement parse(String expression) {
    return new Parser(expression, new Tokenizer(expression).tokenize()).parse();
  }
}
