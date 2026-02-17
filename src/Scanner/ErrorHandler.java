package Scanner;

public class ErrorHandler {

    public void report(String type, int line, int col, String lexeme, String reason) {
        System.out.println(
            "ERROR [" + type + "] Line: " + line +
            " Col: " + col +
            " Lexeme: " + lexeme +
            " Reason: " + reason
        );
    }
}
