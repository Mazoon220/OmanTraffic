package violationmenu;

import java.util.*;

public class ViolationMenu {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            menu(sc);
        }
    }

    private static void menu(Scanner sc) {
        // The key is a violation code. The value is its description.
        Map<String, String> violations = new LinkedHashMap<>();

        System.out.println("1 Add   2 Search   3 Remove   4 Display all   0 Exit");
        while (true) {
            System.out.print("Choice: ");
            if (!sc.hasNextLine()) break;
            String choice = sc.nextLine().trim();

            if (choice.equals("0")) break;
            if (choice.equals("4")) {
                // Each entry is displayed in the order it was added.
                display(violations);
                continue;
            }

            if (!choice.matches("[123]")) {
                System.out.println("Select a number from 0 to 4.");
                continue;
            }
            System.out.print("Violation code: ");
            if (!sc.hasNextLine()) break;
            String code = sc.nextLine().trim().toUpperCase();
            if (!code.matches("V[0-9]{2}")) {
                System.out.println("Invalid code. Example: V01.");
                continue;
            }

            update(sc, violations, choice, code);
        }
    }

    private static void update(Scanner sc, Map<String, String> violations,
            String choice, String code) {
        switch (choice) {
            case "1":
                // Prevent a duplicate code from replacing its description.
                if (violations.containsKey(code)) {
                    System.out.println("Code already exists.");
                    return;
                }
                System.out.print("Description: ");
                if (!sc.hasNextLine()) return;
                String description = sc.nextLine().trim();
                if (description.isEmpty() || description.length() > 80) {
                    System.out.println("Enter 1 to 80 characters.");
                    return;
                }
                violations.put(code, description);
                System.out.println("Added " + code + " - " + description);
                break;
            case "2":
                // Look up one key without changing the map.
                System.out.println(violations.getOrDefault(code, "Not found."));
                break;
            case "3":
                // remove returns null if the key is absent.
                if (violations.remove(code) == null)
                    System.out.println("Not found.");
                else
                    System.out.println("Removed " + code);
                break;
        }
    }

    private static void display(Map<String, String> violations) {
        if (violations.isEmpty()) System.out.println("No violations.");
        // Visit each code and its description once in insertion order.
        for (Map.Entry<String, String> item : violations.entrySet()) {
            System.out.println(item.getKey() + " - " + item.getValue());
        }
    }
}
