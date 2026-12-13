
package com.compilergroup.minilang;

public record TargetInstruction(
        TargetOpcode opcode,
        String operand
) {

    @Override
    public String toString() {

        if (operand == null || operand.isEmpty()) {
            return opcode.name();
        }

        return opcode.name() + " " + operand;
    }
}
