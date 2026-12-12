package com.compilergroup.minilang;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class IROptimizer {

    public List<IRInstruction> optimize(List<IRInstruction> instructions) {

        // Make a copy so the original IR is not changed.
        List<IRInstruction> optimized =
                new ArrayList<>(instructions);

        // First pass: constant folding, propagation
        // and algebraic simplification.
        optimized = optimizeInstructions(optimized);

        // Second pass: remove unused temporary calculations.
        optimized = eliminateDeadCode(optimized);

        return optimized;
    }

    private List<IRInstruction> optimizeInstructions(
            List<IRInstruction> instructions) {

        List<IRInstruction> result = new ArrayList<>();

        // Stores variables whose values are known constants.
        Map<String, String> constants = new HashMap<>();

        for (IRInstruction instruction : instructions) {

            String opcode = instruction.opcode();

            // A label starts a new control-flow block.
            if (opcode.equals("LABEL")) {
                constants.clear();
                result.add(instruction);
                continue;
            }

            // Resolve known constants in jump conditions.
            if (opcode.equals("IF_FALSE")) {
                String condition = resolve(instruction.arg1(), constants);

                result.add(new IRInstruction(
                        "IF_FALSE", condition, null, instruction.result()
                ));

                constants.clear();
                continue;
            }

            if (opcode.equals("GOTO")) {
                result.add(instruction);
                constants.clear();
                continue;
            }

            if (opcode.equals("ASSIGN")) {

                String value = resolve(instruction.arg1(), constants);

                result.add(new IRInstruction(
                        "ASSIGN", value, null, instruction.result()
                ));

                updateConstant(instruction.result(), value, constants);
                continue;
            }

            if (opcode.equals("PRINT")) {

                String value = resolve(instruction.arg1(), constants);

                result.add(new IRInstruction(
                        "PRINT", value, null, null
                ));

                continue;
            }

            if (opcode.equals("NEG")) {

                String value = resolve(instruction.arg1(), constants);
                String folded = foldNegation(value);

                if (folded != null) {
                    result.add(new IRInstruction(
                            "ASSIGN", folded, null, instruction.result()
                    ));
                    updateConstant(instruction.result(), folded, constants);
                } else {
                    result.add(new IRInstruction(
                            "NEG", value, null, instruction.result()
                    ));
                    constants.remove(instruction.result());
                }

                continue;
            }

            // Arithmetic and comparison instructions.
            if (isBinaryOperator(opcode)) {

                String left = resolve(instruction.arg1(), constants);
                String right = resolve(instruction.arg2(), constants);

                // Constant folding.
                String folded = foldBinary(opcode, left, right);

                if (folded != null) {
                    result.add(new IRInstruction(
                            "ASSIGN", folded, null, instruction.result()
                    ));
                    updateConstant(instruction.result(), folded, constants);
                    continue;
                }

                // Algebraic simplification.
                String simplified = simplify(opcode, left, right);

                if (simplified != null) {
                    result.add(new IRInstruction(
                            "ASSIGN", simplified, null, instruction.result()
                    ));
                    updateConstant(instruction.result(), simplified, constants);
                    continue;
                }

                result.add(new IRInstruction(
                        opcode, left, right, instruction.result()
                ));

                constants.remove(instruction.result());
                continue;
            }

            // Unknown instructions are retained.
            // Clear the map to avoid unsafe assumptions.
            constants.clear();
            result.add(instruction);
        }

        return result;
    }

    private String resolve(
            String operand,
            Map<String, String> constants) {

        if (operand == null) {
            return null;
        }

        return constants.getOrDefault(operand, operand);
    }

    private void updateConstant(
            String variable,
            String value,
            Map<String, String> constants) {

        if (variable == null) {
            return;
        }

        if (isConstant(value)) {
            constants.put(variable, value);
        } else {
            constants.remove(variable);
        }
    }

    private boolean isConstant(String value) {

        if (value == null) {
            return false;
        }

        if (value.equals("true") || value.equals("false")) {
            return true;
        }

        if (value.length() >= 2
                && value.startsWith("\"")
                && value.endsWith("\"")) {
            return true;
        }

        try {
            new BigDecimal(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isNumber(String value) {

        if (value == null) {
            return false;
        }

        try {
            new BigDecimal(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isBinaryOperator(String opcode) {

        return opcode.equals("+")
                || opcode.equals("-")
                || opcode.equals("*")
                || opcode.equals("/")
                || opcode.equals("==")
                || opcode.equals("!=")
                || opcode.equals(">")
                || opcode.equals(">=")
                || opcode.equals("<")
                || opcode.equals("<=");
    }

    // CONSTANT FOLDING
    private String foldBinary(
            String operator,
            String left,
            String right) {

        if (!isNumber(left) || !isNumber(right)) {
            return null;
        }

        BigDecimal a = new BigDecimal(left);
        BigDecimal b = new BigDecimal(right);
        BigDecimal answer;

        switch (operator) {

            case "+":
                answer = a.add(b);
                break;

            case "-":
                answer = a.subtract(b);
                break;

            case "*":
                answer = a.multiply(b);
                break;

            case "/":
                if (b.compareTo(BigDecimal.ZERO) == 0) {
                    return null;
                }

                answer = a.divide(b, MathContext.DECIMAL128);
                break;

            case "==":
                return String.valueOf(a.compareTo(b) == 0);

            case "!=":
                return String.valueOf(a.compareTo(b) != 0);

            case ">":
                return String.valueOf(a.compareTo(b) > 0);

            case ">=":
                return String.valueOf(a.compareTo(b) >= 0);

            case "<":
                return String.valueOf(a.compareTo(b) < 0);

            case "<=":
                return String.valueOf(a.compareTo(b) <= 0);

            default:
                return null;
        }

        return answer.stripTrailingZeros().toPlainString();
    }

    private String foldNegation(String value) {

        if (!isNumber(value)) {
            return null;
        }

        BigDecimal number = new BigDecimal(value);

        return number.negate().stripTrailingZeros().toPlainString();
    }

    // ALGEBRAIC SIMPLIFICATION
    private String simplify(
            String operator,
            String left,
            String right) {

        if (operator.equals("+")) {

            if (isZero(right)) return left;
            if (isZero(left)) return right;
        }

        if (operator.equals("-")) {

            if (isZero(right)) return left;
        }

        if (operator.equals("*")) {

            if (isOne(right)) return left;
            if (isOne(left)) return right;
        }

        if (operator.equals("/")) {

            if (isOne(right)) return left;
        }

        return null;
    }

    private boolean isZero(String value) {

        return isNumber(value)
                && new BigDecimal(value).compareTo(BigDecimal.ZERO) == 0;
    }

    private boolean isOne(String value) {

        return isNumber(value)
                && new BigDecimal(value).compareTo(BigDecimal.ONE) == 0;
    }

    // DEAD CODE ELIMINATION
    private List<IRInstruction> eliminateDeadCode(
            List<IRInstruction> instructions) {

        List<IRInstruction> result = new ArrayList<>(instructions);

        boolean changed;

        do {
            changed = false;

            Set<String> usedOperands = new HashSet<>();

            for (IRInstruction instruction : result) {

                if (instruction.arg1() != null) {
                    usedOperands.add(instruction.arg1());
                }

                if (instruction.arg2() != null) {
                    usedOperands.add(instruction.arg2());
                }
            }

            List<IRInstruction> cleaned = new ArrayList<>();

            for (IRInstruction instruction : result) {

                String destination = instruction.result();

                boolean temporary =
                        destination != null
                        && destination.matches("t\\d+");

                boolean removable =
                        temporary
                        && isPureInstruction(instruction.opcode())
                        && !usedOperands.contains(destination);

                if (removable) {
                    changed = true;
                } else {
                    cleaned.add(instruction);
                }
            }

            result = cleaned;

        } while (changed);

        return result;
    }

    private boolean isPureInstruction(String opcode) {

        return isBinaryOperator(opcode)
                || opcode.equals("NEG")
                || opcode.equals("ASSIGN");
    }
}