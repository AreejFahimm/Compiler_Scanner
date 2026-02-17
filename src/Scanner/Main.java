package Scanner;

import java.nio.file.*;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {

        String input = Files.readString(Path.of("src/tests/test1.lang"));

        ManualScanner scanner = new ManualScanner(input);
        List<Token> tokens = scanner.scan();

        List<String> outputLines = new ArrayList<>();

        for (Token t : tokens) {
            outputLines.add(t.toString());
        }

        // always overwrite file
        Path outputPath = Path.of("src/tests/tokens.txt");
        Files.write(outputPath, outputLines);

        scanner.printStats();
    }
}
