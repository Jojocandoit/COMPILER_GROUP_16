package com.compilergroup.minilang;

import java.util.List;

public class ControlFlowOptimizationTest {

    public static void main(String[] args) {

        IROptimizer optimizer = new IROptimizer();

        List<IRInstruction> instructions = List.of(
            new IRInstruction("ASSIGN", "10", null, "x"),
            new IRInstruction("LABEL", null, null, "L1"),
            new IRInstruction("+", "x", "5", "t1"),
            new IRInstruction("IF_FALSE", "t1", null, "L2"),
            new IRInstruction("GOTO", null, null, "L1"),
            new IRInstruction("LABEL", null, null, "L2")
        );

        List<IRInstruction> optimized =
                optimizer.optimize(instructions);

        System.out.println("CONTROL FLOW OPTIMIZATION TEST");

        for (IRInstruction instruction : optimized) {
            System.out.println(instruction);
        }

        boolean hasLabel1 = false;
        boolean hasLabel2 = false;
        boolean hasConditionalJump = false;
        boolean hasGoto = false;

        for (IRInstruction instruction : optimized) {

            if (instruction.opcode().equals("LABEL")
                    && "L1".equals(instruction.result())) {
                hasLabel1 = true;
            }

            if (instruction.opcode().equals("LABEL")
                    && "L2".equals(instruction.result())) {
                hasLabel2 = true;
            }

            if (instruction.opcode().equals("IF_FALSE")) {
                hasConditionalJump = true;
            }

            if (instruction.opcode().equals("GOTO")) {
                hasGoto = true;
            }
        }

        if (!hasLabel1 || !hasLabel2
                || !hasConditionalJump || !hasGoto) {

            throw new AssertionError("Control flow test failed!");
        }

        System.out.println("Control flow test passed!");
    }
}