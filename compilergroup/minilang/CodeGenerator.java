
package com.compilergroup.minilang;

import java.util.List;

public class CodeGenerator {

    private final OperandParser operandParser =
            new OperandParser();

    private final OperatorMapper operatorMapper =
            new OperatorMapper();

    private final LabelValidator labelValidator =
            new LabelValidator();

    private final TargetProgram program =
            new TargetProgram();

    // Generate target code from intermediate code
    public TargetProgram generate(
            List<IRInstruction> instructions
    ) {

        if (instructions == null) {
            throw new CodeGenerationException(
                    "IR instruction list cannot be null."
            );
        }

        // Reset for each compilation
        // The program is initialized for this generator instance.
        // Clear the old instructions by using a fresh generator
        // instance for each compilation.

        for (IRInstruction instruction : instructions) {

            generateInstruction(instruction);
        }

        labelValidator.validate(program);

        return program;
    }

    // Translate individual IR instructions
    private void generateInstruction(
            IRInstruction instruction
    ) {

        if (instruction == null) {
            throw new CodeGenerationException(
                    "Null IR instruction encountered."
            );
        }

        String opcode = instruction.opcode();

        if (opcode == null) {
            throw new CodeGenerationException(
                    "IR instruction has no opcode."
            );
        }

        switch (opcode) {

            case "ASSIGN":
                generateAssignment(instruction);
                break;

            case "PRINT":
                generatePrint(instruction);
                break;

            case "NEG":
                generateNegation(instruction);
                break;

            case "IF_FALSE":
                generateConditionalJump(instruction);
                break;

            case "GOTO":
                program.add(new TargetInstruction(
                        TargetOpcode.JUMP,
                        instruction.result()
                ));
                break;

            case "LABEL":
                program.add(new TargetInstruction(
                        TargetOpcode.LABEL,
                        instruction.result()
                ));
                break;

            default:
                generateBinaryOperation(instruction);
                break;
        }
    }

    // Generate assignment
    private void generateAssignment(
            IRInstruction instruction
    ) {

        loadOperand(instruction.arg1());

        program.add(new TargetInstruction(
                TargetOpcode.STORE,
                instruction.result()
        ));
    }

    // Generate display instruction
    private void generatePrint(
            IRInstruction instruction
    ) {

        loadOperand(instruction.arg1());

        program.add(new TargetInstruction(
                TargetOpcode.PRINT,
                null
        ));
    }

    // Generate unary negation
    private void generateNegation(
            IRInstruction instruction
    ) {

        loadOperand(instruction.arg1());

        program.add(new TargetInstruction(
                TargetOpcode.NEG,
                null
        ));

        program.add(new TargetInstruction(
                TargetOpcode.STORE,
                instruction.result()
        ));
    }

    // Generate conditional jump
    private void generateConditionalJump(
            IRInstruction instruction
    ) {

        loadOperand(instruction.arg1());

        program.add(new TargetInstruction(
                TargetOpcode.JUMP_IF_FALSE,
                instruction.result()
        ));
    }

    // Generate arithmetic and comparison instructions
    private void generateBinaryOperation(
            IRInstruction instruction
    ) {

        loadOperand(instruction.arg1());

        loadOperand(instruction.arg2());

        TargetOpcode targetOpcode =
                operatorMapper.map(instruction.opcode());

        program.add(new TargetInstruction(
                targetOpcode,
                null
        ));

        program.add(new TargetInstruction(
                TargetOpcode.STORE,
                instruction.result()
        ));
    }

    // Load constants or variables
    private void loadOperand(String value) {

        Operand operand = operandParser.parse(value);

        if (operand.isConstant()) {

            program.add(new TargetInstruction(
                    TargetOpcode.PUSH_CONST,
                    operand.value()
            ));

        } else {

            program.add(new TargetInstruction(
                    TargetOpcode.LOAD,
                    operand.value()
            ));
        }
    }
}
