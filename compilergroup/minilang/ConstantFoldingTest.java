package com.compilergroup.minilang;

import java.util.List;

public class ConstantFoldingTest {

    public static void main(String[] args) {

        IROptimizer optimizer = new IROptimizer();

        List<IRInstruction> instructions = List.of(
            new IRInstruction("+", "10", "5", "t1"),
            new IRInstruction("PRINT", "t1", null, null)
        );

        List<IRInstruction> optimized =
                optimizer.optimize(instructions);

        System.out.println("CONSTANT FOLDING TEST");

        for (IRInstruction instruction : optimized) {
            System.out.println(instruction);
        }

        if (optimized.size() != 1
                || !optimized.get(0).opcode().equals("PRINT")
                || !"15".equals(optimized.get(0).arg1())) {

            throw new AssertionError("Constant folding failed!");
        }

        System.out.println("Constant folding test passed!");
    }
}