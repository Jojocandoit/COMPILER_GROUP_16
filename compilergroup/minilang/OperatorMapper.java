package com.compilergroup.minilang;

public class OperatorMapper {

    public TargetOpcode map(String operator) {

        switch (operator) {

            case "+":
                return TargetOpcode.ADD;

            case "-":
                return TargetOpcode.SUB;

            case "*":
                return TargetOpcode.MUL;

            case "/":
                return TargetOpcode.DIV;

            case "==":
                return TargetOpcode.EQ;

            case "!=":
                return TargetOpcode.NE;

            case ">":
                return TargetOpcode.GT;

            case ">=":
                return TargetOpcode.GE;

            case "<":
                return TargetOpcode.LT;

            case "<=":
                return TargetOpcode.LE;

            default:
                throw new CodeGenerationException(
                        "Unsupported operator: " + operator
                );
        }
    }
}