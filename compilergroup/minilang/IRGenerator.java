package com.compilergroup.minilang;

import java.util.ArrayList;
import java.util.List;

public class IRGenerator {

    private final List<IRInstruction> instructions =
            new ArrayList<>();

    private int temporaryCount = 0;
    private int labelCount = 0;

    // Generate IR for the complete program
    public List<IRInstruction> generate(
            List<Ast.Stmt> statements
    ) {

        instructions.clear();
        temporaryCount = 0;
        labelCount = 0;

        for (Ast.Stmt statement : statements) {
            generateStatement(statement);
        }

        return new ArrayList<>(instructions);
    }

    // Generate IR for an individual statement
    private void generateStatement(Ast.Stmt statement) {

        if (statement instanceof Ast.Assignment assignment) {

            String value = generateExpression(assignment.value());

            instructions.add(new IRInstruction(
                    "ASSIGN",
                    value,
                    null,
                    assignment.name().getLexeme()
            ));

        } else if (statement instanceof Ast.Display display) {

            String value = generateExpression(display.expression());

            instructions.add(new IRInstruction(
                    "PRINT",
                    value,
                    null,
                    null
            ));

        } else if (statement instanceof Ast.If ifStatement) {

            generateIf(ifStatement);

        } else if (statement instanceof Ast.While whileStatement) {

            generateWhile(whileStatement);

        } else if (statement instanceof Ast.For forStatement) {

            generateFor(forStatement);
        }
    }

    // Generate IR for IF and ELSE
    private void generateIf(Ast.If statement) {

        String elseLabel = newLabel();
        String endLabel = newLabel();

        String condition = generateExpression(statement.condition());

        instructions.add(new IRInstruction(
                "IF_FALSE",
                condition,
                null,
                elseLabel
        ));

        for (Ast.Stmt child : statement.thenBranch()) {
            generateStatement(child);
        }

        instructions.add(new IRInstruction(
                "GOTO",
                null,
                null,
                endLabel
        ));

        instructions.add(new IRInstruction(
                "LABEL",
                null,
                null,
                elseLabel
        ));

        if (statement.elseBranch() != null) {

            for (Ast.Stmt child : statement.elseBranch()) {
                generateStatement(child);
            }
        }

        instructions.add(new IRInstruction(
                "LABEL",
                null,
                null,
                endLabel
        ));
    }

    // Generate IR for WHILE loops
    private void generateWhile(Ast.While statement) {

        String startLabel = newLabel();
        String endLabel = newLabel();

        instructions.add(new IRInstruction(
                "LABEL",
                null,
                null,
                startLabel
        ));

        String condition = generateExpression(statement.condition());

        instructions.add(new IRInstruction(
                "IF_FALSE",
                condition,
                null,
                endLabel
        ));

        for (Ast.Stmt child : statement.body()) {
            generateStatement(child);
        }

        instructions.add(new IRInstruction(
                "GOTO",
                null,
                null,
                startLabel
        ));

        instructions.add(new IRInstruction(
                "LABEL",
                null,
                null,
                endLabel
        ));
    }

    // Generate IR for FOR loops
    private void generateFor(Ast.For statement) {

        generateStatement(statement.initializer());

        String startLabel = newLabel();
        String endLabel = newLabel();

        instructions.add(new IRInstruction(
                "LABEL",
                null,
                null,
                startLabel
        ));

        String condition = generateExpression(statement.condition());

        instructions.add(new IRInstruction(
                "IF_FALSE",
                condition,
                null,
                endLabel
        ));

        for (Ast.Stmt child : statement.body()) {
            generateStatement(child);
        }

        generateStatement(statement.increment());

        instructions.add(new IRInstruction(
                "GOTO",
                null,
                null,
                startLabel
        ));

        instructions.add(new IRInstruction(
                "LABEL",
                null,
                null,
                endLabel
        ));
    }

    // Generate IR for expressions
    private String generateExpression(Ast.Expr expression) {

        if (expression instanceof Ast.Literal literal) {

            return String.valueOf(literal.value());
        }

        if (expression instanceof Ast.Variable variable) {

            return variable.name().getLexeme();
        }

        if (expression instanceof Ast.Grouping grouping) {

            return generateExpression(grouping.expression());
        }

        if (expression instanceof Ast.Unary unary) {

            String right = generateExpression(unary.right());

            String temp = newTemporary();

            instructions.add(new IRInstruction(
                    "NEG",
                    right,
                    null,
                    temp
            ));

            return temp;
        }

        if (expression instanceof Ast.Binary binary) {

            String left = generateExpression(binary.left());
            String right = generateExpression(binary.right());

            String temp = newTemporary();

            String operator = operatorSymbol(
                    binary.operator().getType()
            );

            instructions.add(new IRInstruction(
                    operator,
                    left,
                    right,
                    temp
            ));

            return temp;
        }

        return "UNKNOWN";
    }

    // Convert token types into operator symbols
    private String operatorSymbol(TokenType type) {

        switch (type) {

            case PLUS:
                return "+";

            case MINUS:
                return "-";

            case MULTIPLY:
                return "*";

            case DIVIDE:
                return "/";

            case EQUAL_EQUAL:
                return "==";

            case NOT_EQUAL:
                return "!=";

            case GREATER_THAN:
                return ">";

            case GREATER_EQUAL:
                return ">=";

            case LESS_THAN:
                return "<";

            case LESS_EQUAL:
                return "<=";

            default:
                return "?";
        }
    }

    // Create temporary variables
    private String newTemporary() {

        temporaryCount++;

        return "t" + temporaryCount;
    }

    // Create labels for control flow
    private String newLabel() {

        labelCount++;

        return "L" + labelCount;
    }

}
    
}
