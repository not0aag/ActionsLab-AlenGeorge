package com.alengeorge.calculator.expr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.alengeorge.calculator.Calculator;
import java.util.List;
import org.junit.jupiter.api.Test;

class FunctionCatalogTest {
  private final FunctionCatalog catalog = new FunctionCatalog(new Calculator());

  @Test
  void looksUpConstantsAndFunctionsCaseInsensitively() {
    assertThat(catalog.isConstant("PI")).isTrue();
    assertThat(catalog.constant("E")).isEqualTo(Math.E);
    assertThat(catalog.invoke("SQRT", List.of(16.0))).isEqualTo(4.0);
    assertThat(catalog.constants()).containsKeys("pi", "e", "tau");
  }

  @Test
  void rejectsUnknownNames() {
    assertThatThrownBy(() -> catalog.constant("nope")).isInstanceOf(EvaluationException.class);
    assertThat(catalog.isFunction("missing")).isFalse();
  }
}
