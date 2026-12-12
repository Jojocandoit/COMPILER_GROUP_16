package com.compilergroup.minilang;

import java.util.List;

public class DeadCodeEliminationTest {

    public static void main(String[] args) {

        IROptimizer optimizer = new IROptimizer();

        List<IRInstruction> instructions = List.of(
            new IRInstruction("+", "x", "y", "t1"),
            new IRInstruction("*", "a", "b", "t2"),
            new IRInstruction("PRINT", "t2", null, null)
        );

        List<IRInstruction> optimized =
                optimizer.optimize(instructions);

        System.out.println("DEAD CODE ELIMINATION TEST");

        for (IRInstruction instruction : optimized) {
            System.out.println(instruction);
        }

        if (optimized.size() != 2
                || !optimized.get(0).result().equals("t2")
                || !optimized.get(1).opcode().equals("PRINT")) {

            throw new AssertionError("Dead code elimination failed!");
        }

        System.out.println("Dead code elimination test passed!");
    }
}
