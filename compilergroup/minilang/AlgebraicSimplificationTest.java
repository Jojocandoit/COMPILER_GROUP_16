package com.compilergroup.minilang;

import java.util.List;

public class AlgebraicSimplificationTest {

    public static void main(String[] args) {

        IROptimizer optimizer = new IROptimizer();

        List<IRInstruction> instructions = List.of(
            new IRInstruction("+", "x", "0", "t1"),
            new IRInstruction("*", "t1", "1", "t2"),
            new IRInstruction("-", "t2", "0", "t3"),
            new IRInstruction("PRINT", "t3", null, null)
        );

        List<IRInstruction> optimized =
                optimizer.optimize(instructions);

        System.out.println("ALGEBRAIC SIMPLIFICATION TEST");

        for (IRInstruction instruction : optimized) {
            System.out.println(instruction);
        }

        if (optimized.size() != 1
                || !optimized.get(0).opcode().equals("PRINT")
                || !"x".equals(optimized.get(0).arg1())) {

            throw new AssertionError("Algebraic simplification failed!");
        }

        System.out.println("Algebraic simplification test passed!");
    }
}