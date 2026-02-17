package Scanner;

import java.util.*;

public class SymbolTable {

    class SymbolEntry {
        String name;
        String type;
        int firstLine;
        int frequency;

        SymbolEntry(String name, String type, int line) {
            this.name = name;
            this.type = type;
            this.firstLine = line;
            this.frequency = 1;
        }
    }

    private Map<String, SymbolEntry> table = new HashMap<>();

    public void add(String name, String type, int line) {

        if (table.containsKey(name)) {
            table.get(name).frequency++;
        } else {
            table.put(name, new SymbolEntry(name, type, line));
        }
    }

    public void print() {
        for (SymbolEntry e : table.values()) {
            System.out.println(e.name + " | " + e.type + " | first line: " + e.firstLine + " | freq: " + e.frequency);
        }
    }
}
