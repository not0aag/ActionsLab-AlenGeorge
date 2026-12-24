package com.alengeorge.calculator.cli;

/** Minimal JSON encoder for CLI results. Avoids pulling in a JSON library. */
public final class JsonOutput {
  private JsonOutput() {}

  public static String success(
      String expression, double result, String formatted, String assigned) {
    StringBuilder builder = new StringBuilder();
    builder.append('{');
    field(builder, "ok", "true", false);
    builder.append(',');
    field(builder, "expression", quote(expression), false);
    builder.append(',');
    field(builder, "result", Double.toString(result), false);
    builder.append(',');
    field(builder, "formatted", quote(formatted), false);
    if (assigned != null) {
      builder.append(',');
      field(builder, "assigned", quote(assigned), false);
    }
    builder.append('}');
    return builder.toString();
  }

  public static String error(String expression, String message, Integer column) {
    StringBuilder builder = new StringBuilder();
    builder.append('{');
    field(builder, "ok", "false", false);
    builder.append(',');
    field(builder, "expression", quote(expression == null ? "" : expression), false);
    builder.append(',');
    field(builder, "error", quote(message == null ? "" : message), false);
    if (column != null) {
      builder.append(',');
      field(builder, "column", Integer.toString(column), false);
    }
    builder.append('}');
    return builder.toString();
  }

  static String quote(String value) {
    StringBuilder builder = new StringBuilder();
    builder.append('"');
    for (int i = 0; i < value.length(); i++) {
      char current = value.charAt(i);
      switch (current) {
        case '"' -> builder.append("\\\"");
        case '\\' -> builder.append("\\\\");
        case '\n' -> builder.append("\\n");
        case '\r' -> builder.append("\\r");
        case '\t' -> builder.append("\\t");
        default -> {
          if (current < 0x20) {
            builder.append(String.format("\\u%04x", (int) current));
          } else {
            builder.append(current);
          }
        }
      }
    }
    builder.append('"');
    return builder.toString();
  }

  private static void field(
      StringBuilder builder, String name, String rawValue, boolean quotedName) {
    if (quotedName) {
      builder.append(quote(name));
    } else {
      builder.append('"').append(name).append('"');
    }
    builder.append(':').append(rawValue);
  }
}
