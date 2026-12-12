package com.compilergroup.minilang;

import java.util.ArrayList;
import java.util.List;

public class OptimizerTest {

public static void main(String[] args) {

    IROptimizer optimizer = new IROptimizer();

    List<IRInstruction> instructions = new ArrayList<>();

    instructions.add(new IRInstruction("+", "10", "5", "t1"));
    instructions.add(new IRInstruction("*", "t1", "1", "t2"));
    instructions.add(new IRInstruction("ASSIGN", "t2", null, "total"));
    instructions.add(new IRInstruction("PRINT", "total", null, null));

    List<IRInstruction> optimized =
            optimizer.optimize(instructions);

    System.out.println("ORIGINAL IR:");

    for (IRInstruction instruction : instructions) {
        System.out.println(instruction);
    }

    System.out.println("\nOPTIMIZED IR:");

    for (IRInstruction instruction : optimized) {
        System.out.println(instruction);
    }

    // Check that the optimization produced the expected result.
    if (optimized.size() != 2
            || !optimized.get(0).opcode().equals("ASSIGN")
            || !"15".equals(optimized.get(0).arg1())
            || !"total".equals(optimized.get(0).result())
            || !optimized.get(1).opcode().equals("PRINT")
            || !"15".equals(optimized.get(1).arg1())) {

        throw new AssertionError("Optimizer test failed!");
    }

    System.out.println("\nALL OPTIMIZER TESTS PASSED!");
}
}



