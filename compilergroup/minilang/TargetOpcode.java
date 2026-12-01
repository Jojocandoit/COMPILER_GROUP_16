package com.compilergroup.minilang;

public enum TargetOpcode {

    // Data instructions
    PUSH_CONST,
    LOAD,
    STORE,

    // Arithmetic instructions
    ADD,
    SUB,
    MUL,
    DIV,
    NEG,

    // Comparison instructions
    EQ,
    NE,
    GT,
    GE,
    LT,
    LE,

    // Output instruction
    PRINT,

    // Control flow instructions
    JUMP,
    JUMP_IF_FALSE,
    LABEL
}