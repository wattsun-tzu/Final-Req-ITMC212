package edu.university.enrollment;

import edu.university.enrollment.controller.ConsoleMenuController;
import edu.university.enrollment.service.UniversityRegistryService;
import edu.university.enrollment.util.ConsoleInputHelper;
import java.util.Scanner;

/**
 * Application entry point for the refactored University Enrollment & Billing System.
 * Wires dependencies cleanly via constructor injection (Dependency Inversion Principle).
 */
public class Main {
    public static void main(String[] args) {
        UniversityRegistryService registry = new UniversityRegistryService();
        registry.seedDefaultRecords();

        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleInputHelper inputHelper = new ConsoleInputHelper(scanner);
            ConsoleMenuController controller = new ConsoleMenuController(registry, inputHelper);
            controller.run();
        }
    }
}
