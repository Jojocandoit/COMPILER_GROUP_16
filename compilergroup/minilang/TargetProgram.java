package com.compilergroup.minilang;

import java.util.ArrayList;
import java.util.List;

public class TargetProgram {

    private final List<TargetInstruction> instructions =
            new ArrayList<>();

    public void add(TargetInstruction instruction) {
        instructions.add(instruction);
    }

    public List<TargetInstruction> getInstructions() {
        return List.copyOf(instructions);
    }

    public int size() {
        return instructions.size();
    }

    public boolean isEmpty() {
        return instructions.isEmpty();
    }

    @Override
    public String toString() {

        StringBuilder output = new StringBuilder();

        for (TargetInstruction instruction : instructions) {

            output.append(instruction)
                  .append(System.lineSeparator());
        }

        return output.toString();
    }
}