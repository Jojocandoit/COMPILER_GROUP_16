package com.compilergroup.minilang;

import java.util.HashSet;
import java.util.Set;

public class LabelValidator {

    public void validate(TargetProgram program) {

        Set<String> labels = new HashSet<>();

        // First pass: collect labels
        for (TargetInstruction instruction :
                program.getInstructions()) {

            if (instruction.opcode() == TargetOpcode.LABEL) {

                String label = instruction.operand();

                if (label == null || label.isBlank()) {
                    throw new CodeGenerationException(
                            "Empty label declaration."
                    );
                }

                if (!labels.add(label)) {
                    throw new CodeGenerationException(
                            "Duplicate label: " + label
                    );
                }
            }
        }

        // Second pass: validate jump destinations
        for (TargetInstruction instruction :
                program.getInstructions()) {

            if (instruction.opcode() == TargetOpcode.JUMP
                    || instruction.opcode()
                    == TargetOpcode.JUMP_IF_FALSE) {

                String destination = instruction.operand();

                if (!labels.contains(destination)) {
                    throw new CodeGenerationException(
                            "Undefined jump label: " + destination
                    );
                }
            }
        }
    }
}