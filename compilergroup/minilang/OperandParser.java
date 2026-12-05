package com.compilergroup.minilang;

public class OperandParser {

    public Operand parse(String value) {

        if (value == null || value.isBlank()) {
            throw new CodeGenerationException(
                    "Cannot parse an empty operand."
            );
        }

        value = value.trim();

        // String constants
        if (value.length() >= 2
                && value.startsWith("\"")
                && value.endsWith("\"")) {

            return new Operand(true, value);
        }

        // Integer and decimal constants
        if (value.matches("-?(\\d+(\\.\\d+)?|\\.\\d+)")) {

            return new Operand(true, value);
        }

        // Boolean constants
        if (value.equalsIgnoreCase("true")
                || value.equalsIgnoreCase("false")) {

            return new Operand(true, value.toLowerCase());
        }

        // Variables
        if (value.matches("[A-Za-z_][A-Za-z0-9_]*")) {

            return new Operand(false, value);
        }

        throw new CodeGenerationException(
                "Invalid operand: " + value
        );
    }
}