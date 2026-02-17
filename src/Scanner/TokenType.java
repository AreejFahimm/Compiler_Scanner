package Scanner;

public enum TokenType {

    // Keywords
    KEYWORD,

    // Identifiers
    IDENTIFIER,

    // Literals
    INTEGER,
    FLOAT,
    STRING,
    CHARACTER,
    BOOLEAN,

    // Operators
    ARITHMETIC_OP,
    RELATIONAL_OP,
    LOGICAL_OP,
    ASSIGNMENT_OP,
    INC_DEC_OP,

    // Punctuators
    PUNCTUATOR,

    // Comments
    COMMENT,

    // Whitespace (usually skipped)
    WHITESPACE,

    // Errors
    ERROR
}
