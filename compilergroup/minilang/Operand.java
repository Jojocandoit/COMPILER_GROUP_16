package com.compilergroup.minilang;

public record Operand(
        boolean constant,
        String value
) {

    public Operand {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Operand value cannot be empty."
            );
        }
    }

    public boolean isConstant() {
        return constant;
    }

    public boolean isVariable() {
        return !constant;
    }
}