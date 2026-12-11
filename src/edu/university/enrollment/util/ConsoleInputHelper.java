package edu.university.enrollment.util;

import edu.university.enrollment.model.VisaStatus;
import java.util.Scanner;

/**
 * Utility class encapsulating validated console input parsing.
 * Eliminates raw Integer.parseInt / Double.parseDouble NumberFormatException crashes.
 */
public class ConsoleInputHelper {
    private final Scanner scanner;

    public ConsoleInputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public String readNonEmptyString(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("[ERROR] Input cannot be empty. Please try again.");
        }
    }

    public int readInt(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Please enter a valid integer.");
            }
        }
    }

    public double readDouble(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            try {
                return Double.parseDouble(raw);
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Please enter a valid numeric value.");
            }
        }
    }

    public VisaStatus readVisaStatus(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            try {
                return VisaStatus.fromString(raw);
            } catch (IllegalArgumentException ex) {
                System.out.println("[ERROR] " + ex.getMessage());
            }
        }
    }

    public boolean readYesNo(String prompt) {
        String raw = readLine(prompt);
        return raw.equalsIgnoreCase("y") || raw.equalsIgnoreCase("yes");
    }
}
