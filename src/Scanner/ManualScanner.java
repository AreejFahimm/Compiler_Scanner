package Scanner;

import java.util.*;

public class ManualScanner {

    private String input;
    private int pos = 0;
    private int line = 1;
    private int col = 1;

    private ErrorHandler errorHandler = new ErrorHandler();
    private SymbolTable symbolTable = new SymbolTable();

    private int totalTokens = 0;
    private int commentsRemoved = 0;
    private Map<TokenType, Integer> counts = new HashMap<>();

    private static final Set<String> keywords = Set.of(
        "start","finish","loop","condition","declare",
        "output","input","function","return","break",
        "continue","else"
    );

    public ManualScanner(String input) {
        this.input = input;
        for (TokenType t : TokenType.values()) counts.put(t, 0);
    }

    private char peek() { return pos >= input.length() ? '\0' : input.charAt(pos); }
    private char peekNext() { return pos + 1 >= input.length() ? '\0' : input.charAt(pos + 1); }
    private char advance() {
        char c = peek();
        pos++; col++;
        if (c == '\n') { line++; col = 1; }
        return c;
    }

    private boolean isDigit(char c) { return Character.isDigit(c); }
    private boolean isUpper(char c) { return c >= 'A' && c <= 'Z'; }
    private boolean isLower(char c) { return c >= 'a' && c <= 'z'; }
    private boolean isIdBody(char c) { return isLower(c) || isDigit(c) || c == '_' || c == ' '; }

    public List<Token> scan() {
        List<Token> tokens = new ArrayList<>();

        while (peek() != '\0') {
            int startLine = line;
            int startCol = col;
            char c = peek();

            // -------- WHITESPACE --------
            if (Character.isWhitespace(c)) { advance(); continue; }

            // -------- COMMENT ## --------
            if (c == '#' && peekNext() == '#') {
                while (peek() != '\n' && peek() != '\0') advance();
                commentsRemoved++;
                continue;
            }

            // -------- STRING --------
            if (c == '"') {
                StringBuilder sb = new StringBuilder();
                advance(); // skip opening quote
                while (peek() != '"' && peek() != '\0') {
                    if (peek() == '\\') { sb.append(advance()); if (peek() != '\0') sb.append(advance()); }
                    else sb.append(advance());
                }
                if (peek() == '"') advance();
                else errorHandler.report("String", startLine, startCol, sb.toString(), "Unterminated string");
                Token t = new Token(TokenType.STRING, sb.toString(), startLine, startCol);
                tokens.add(t); record(t); continue;
            }

            // -------- CHARACTER LITERAL --------
            if (c == '\'') {
                StringBuilder sb = new StringBuilder();
                advance();
                if (peek() == '\\') { sb.append(advance()); if (peek() != '\0') sb.append(advance()); }
                else if (peek() != '\'' && peek() != '\0') sb.append(advance());
                if (peek() == '\'') advance();
                else errorHandler.report("Character", startLine, startCol, sb.toString(), "Unterminated character literal");
                Token t = new Token(TokenType.CHARACTER, sb.toString(), startLine, startCol);
                tokens.add(t); record(t); continue;
            }

            // -------- KEYWORD / IDENTIFIER / BOOLEAN --------
            if (isLower(c)) { // keyword or boolean
                StringBuilder sb = new StringBuilder();
                while (isLower(peek())) sb.append(advance());
                String lex = sb.toString();
                TokenType type;
                if (keywords.contains(lex)) type = TokenType.KEYWORD;
                else if (lex.equals("true") || lex.equals("false")) type = TokenType.BOOLEAN;
                else { errorHandler.report("InvalidIdentifier", startLine, startCol, lex, "Unknown identifier"); continue; }
                Token t = new Token(type, lex, startLine, startCol);
                tokens.add(t); record(t); continue;
            } else if (isUpper(c)) { // valid identifier
                StringBuilder sb = new StringBuilder();
                sb.append(advance());
                while (isIdBody(peek())) sb.append(advance());
                String lex = sb.toString();
                if (lex.length() > 31) {
                    errorHandler.report("InvalidIdentifier", startLine, startCol, lex, "Identifier too long");
                    continue;
                }
                Token t = new Token(TokenType.IDENTIFIER, lex, startLine, startCol);
                symbolTable.add(lex, "identifier", startLine);
                tokens.add(t); record(t); continue;
            }

            // -------- NUMBER --------
            if (isDigit(c) || ((c == '+' || c == '-') && isDigit(peekNext()))) {
                StringBuilder sb = new StringBuilder();
                if (c == '+' || c == '-') sb.append(advance());
                while (isDigit(peek())) sb.append(advance());

                boolean isFloat = false;
                if (peek() == '.') {
                    if (!isDigit(peekNext())) { errorHandler.report("Float", startLine, startCol, sb.toString() + ".", "Missing digits after decimal"); advance(); continue; }
                    isFloat = true; sb.append(advance());
                    while (isDigit(peek())) sb.append(advance());
                }

                if (peek() == 'e' || peek() == 'E') {
                    isFloat = true; sb.append(advance());
                    if (peek() == '+' || peek() == '-') sb.append(advance());
                    if (!isDigit(peek())) { errorHandler.report("Float", startLine, startCol, sb.toString(), "Missing exponent digits"); }
                    while (isDigit(peek())) sb.append(advance());
                }

                TokenType type = isFloat ? TokenType.FLOAT : TokenType.INTEGER;
                Token t = new Token(type, sb.toString(), startLine, startCol);
                tokens.add(t); record(t); continue;
            }

            // -------- OPERATORS --------
            if ("+-*/%<>=!&|".indexOf(c) >= 0) {
                String op = "" + advance(); char next = peek(); TokenType type = TokenType.ARITHMETIC_OP;
                if ((op.equals("*") && next == '*')) { op += advance(); type = TokenType.ARITHMETIC_OP; }
                else if ((op.equals("+") || op.equals("-")) && next == op.charAt(0)) { op += advance(); type = TokenType.INC_DEC_OP; }
                else if ((op.equals("+") || op.equals("-") || op.equals("=") ||
                        op.equals("!") || op.equals("<") || op.equals(">")) && next == '=') {
                    op += advance();
                    if (op.equals("==") || op.equals("!=") || op.equals("<=") || op.equals(">=")) type = TokenType.RELATIONAL_OP;
                    else type = TokenType.ASSIGNMENT_OP;
                } else if ((op.equals("&") || op.equals("|")) && next == op.charAt(0)) { op += advance(); type = TokenType.LOGICAL_OP; }
                else if (op.equals("=")) type = TokenType.ASSIGNMENT_OP;
                else if (op.equals("!") || op.equals("<") || op.equals(">")) type = TokenType.RELATIONAL_OP;
                Token t = new Token(type, op, startLine, startCol);
                tokens.add(t); record(t); continue;
            }

            // -------- PUNCTUATORS --------
            if ("(){}[],;:".indexOf(c) >= 0) { String p = "" + advance(); Token t = new Token(TokenType.PUNCTUATOR, p, startLine, startCol); tokens.add(t); record(t); continue; }

            // -------- INVALID --------
            errorHandler.report("InvalidChar", line, col, "" + c, "Unknown symbol");
            advance();
        }

        return tokens;
    }

    private void record(Token t) {
        totalTokens++; counts.put(t.type, counts.get(t.type)+1);
    }

    public void printStats() {
        System.out.println("Total Tokens: " + totalTokens);
        for (var e : counts.entrySet()) System.out.println(e.getKey() + " = " + e.getValue());
        System.out.println("Lines processed: " + line);
        System.out.println("Comments removed: " + commentsRemoved);
    }
}
