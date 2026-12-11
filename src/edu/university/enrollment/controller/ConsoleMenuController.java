package edu.university.enrollment.controller;

import edu.university.enrollment.interfaces.Compensated;
import edu.university.enrollment.interfaces.GrantEligible;
import edu.university.enrollment.model.Course;
import edu.university.enrollment.model.ExternalAuditor;
import edu.university.enrollment.model.GraduateStudent;
import edu.university.enrollment.model.InternationalExchangeStudent;
import edu.university.enrollment.model.RegularUndergrad;
import edu.university.enrollment.model.TeachingAssistant;
import edu.university.enrollment.model.UniversityPerson;
import edu.university.enrollment.model.VisaStatus;
import edu.university.enrollment.service.UniversityRegistryService;
import edu.university.enrollment.util.ConsoleInputHelper;
import java.util.List;
import java.util.Optional;

/**
 * Interactive console controller for the refactored University Enrollment & Billing System.
 * Replaces massive legacy if-else chains and unsafe raw downcasts with polymorphic dispatch
 * and safe runtime capability checks.
 */
public class ConsoleMenuController {
    private final UniversityRegistryService registry;
    private final ConsoleInputHelper input;

    public ConsoleMenuController(UniversityRegistryService registry, ConsoleInputHelper input) {
        this.registry = registry;
        this.input = input;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = input.readLine("Select option: ");

            switch (choice) {
                case "1":
                    handleListAllRecords();
                    break;
                case "2":
                    handleRegisterNewPerson();
                    break;
                case "3":
                    handleEnrollCourse();
                    break;
                case "4":
                    handleDropCourse();
                    break;
                case "5":
                    handleAssessAndGrant();
                    break;
                case "6":
                    handleProcessPayment();
                    break;
                case "7":
                    handleViewRecordAndClearance();
                    break;
                case "8":
                    handleAdministrativeUpdate();
                    break;
                case "0":
                    running = false;
                    System.out.println("Shutting down University Enrollment & Billing System...");
                    break;
                default:
                    System.out.println("[ERROR] Invalid option. Please select 0-8.");
                    break;
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=========================================================");
        System.out.println("   UNIVERSITY ENROLLMENT & BILLING SYSTEM (OOP v2.0)     ");
        System.out.println("=========================================================");
        System.out.println("1. List All Registered Records");
        System.out.println("2. Register New Person");
        System.out.println("3. Enroll Course");
        System.out.println("4. Drop Course");
        System.out.println("5. Assess Tuition / Billing & Apply Grant or Stipend");
        System.out.println("6. Process Payment");
        System.out.println("7. View Official Record & Check Clearance");
        System.out.println("8. Special Administrative Update");
        System.out.println("0. Exit System");
    }

    private void handleListAllRecords() {
        List<UniversityPerson> records = registry.getAllRecords();
        if (records.isEmpty()) {
            System.out.println("[INFO] No registered records found.");
            return;
        }
        // Pure polymorphism: zero instanceof chains needed for listing!
        for (int i = 0; i < records.size(); i++) {
            System.out.println(i + ": " + records.get(i).getListSummary());
        }
    }

    private void handleRegisterNewPerson() {
        System.out.println("Type: 1=Undergrad, 2=Grad, 3=Exchange, 4=TA, 5=Auditor");
        String type = input.readLine("Select type: ");
        String id = input.readNonEmptyString("Enter ID: ");

        if (registry.findById(id).isPresent()) {
            System.out.println("[ERROR] A record with ID '" + id + "' already exists.");
            return;
        }

        String name = input.readNonEmptyString("Enter Full Name: ");
        UniversityPerson newPerson;

        try {
            switch (type) {
                case "1":
                    String program = input.readNonEmptyString("Enter Degree Program: ");
                    newPerson = new RegularUndergrad(id, name, program);
                    break;
                case "2":
                    String topic = input.readNonEmptyString("Enter Thesis Topic: ");
                    newPerson = new GraduateStudent(id, name, topic);
                    break;
                case "3":
                    String homeUni = input.readNonEmptyString("Enter Home University: ");
                    VisaStatus visa = input.readVisaStatus("Enter Visa Status (ACTIVE/EXPIRED/PENDING): ");
                    newPerson = new InternationalExchangeStudent(id, name, homeUni, visa);
                    break;
                case "4":
                    String assignedCourse = input.readNonEmptyString("Enter Assigned Course to Assist: ");
                    newPerson = new TeachingAssistant(id, name, assignedCourse);
                    break;
                case "5":
                    String organization = input.readNonEmptyString("Enter External Organization: ");
                    newPerson = new ExternalAuditor(id, name, organization);
                    break;
                default:
                    System.out.println("[ERROR] Unknown entity type.");
                    return;
            }
        } catch (IllegalArgumentException ex) {
            System.out.println("[ERROR] Registration failed: " + ex.getMessage());
            return;
        }

        registry.register(newPerson);
        System.out.println(newPerson.getRegistrationMessage());
    }

    private void handleEnrollCourse() {
        Optional<UniversityPerson> selected = selectPerson();
        if (!selected.isPresent()) return;

        UniversityPerson person = selected.get();
        String code = input.readNonEmptyString("Course Code (e.g., IT202): ");
        int units = (person instanceof ExternalAuditor)
            ? 0
            : input.readInt("Units: ");

        try {
            Course course = new Course(code, units);
            if (person.enrollCourse(course)) {
                System.out.println("[ENROLL] Added " + course + " to " + person.getFullName() + ".");
            }
        } catch (IllegalArgumentException ex) {
            System.out.println("[ERROR] " + ex.getMessage());
        }
    }

    private void handleDropCourse() {
        Optional<UniversityPerson> selected = selectPerson();
        if (!selected.isPresent()) return;

        UniversityPerson person = selected.get();
        if (person.getEnrolledCourses().isEmpty()) {
            System.out.println("[INFO] " + person.getFullName() + " has no enrolled courses.");
            return;
        }
        System.out.println("Current Courses: " + person.getEnrolledCourses());
        String code = input.readNonEmptyString("Enter Course Code to drop: ");

        if (person.dropCourse(code)) {
            System.out.println("[DROP] Dropped " + code.toUpperCase() + " for " + person.getFullName()
                + ". Updated Units: " + person.getTotalUnits());
        } else {
            System.out.println("[WARN] Course '" + code + "' not found in record.");
        }
    }

    private void handleAssessAndGrant() {
        Optional<UniversityPerson> selected = selectPerson();
        if (!selected.isPresent()) return;

        UniversityPerson person = selected.get();
        System.out.printf("[ASSESSMENT] Billing Formula: %s%n", person.getBillingStrategy().getDescription());
        System.out.printf("[ASSESSMENT] Gross Charges: PHP %.2f | Current Net Balance: PHP %.2f%n",
            person.calculateGrossAssessment(), person.calculateNetBalance());

        if (person instanceof GrantEligible) {
            GrantEligible grantEligible = (GrantEligible) person;
            if (input.readYesNo("Apply Scholarship/Grant/Discount? (y/n): ")) {
                double val = input.readDouble(grantEligible.getGrantPromptLabel());
                try {
                    grantEligible.applyGrant(val);
                    System.out.printf("[GRANT] Applied deduction of PHP %.2f. Updated Net Balance: PHP %.2f%n",
                        grantEligible.getAppliedGrantAmount(), person.calculateNetBalance());
                } catch (IllegalArgumentException ex) {
                    System.out.println("[ERROR] " + ex.getMessage());
                }
            }
        } else if (person instanceof Compensated) {
            Compensated compensated = (Compensated) person;
            System.out.printf("[PAYROLL] Current Monthly Stipend: PHP %.2f%n", compensated.getMonthlyStipend());
            if (input.readYesNo("Apply Stipend Raise? (y/n): ")) {
                double rate = input.readDouble("Enter stipend raise rate (0.0 to 1.0, e.g., 0.10 for 10%): ");
                try {
                    compensated.applyStipendRaise(rate);
                    System.out.printf("[PAYROLL] Updated Monthly Stipend: PHP %.2f | Updated Net Ledger: PHP %.2f%n",
                        compensated.getMonthlyStipend(), person.calculateNetBalance());
                } catch (IllegalArgumentException ex) {
                    System.out.println("[ERROR] " + ex.getMessage());
                }
            }
        }
    }

    private void handleProcessPayment() {
        Optional<UniversityPerson> selected = selectPerson();
        if (!selected.isPresent()) return;

        UniversityPerson person = selected.get();
        double amount = input.readDouble("Enter Payment Amount (PHP): ");
        if (person.processPayment(amount)) {
            System.out.printf("[BILLING] Payment of PHP %.2f received for %s. Remaining Balance: PHP %.2f%n",
                amount, person.getFullName(), person.calculateNetBalance());
        } else {
            System.out.println("[ERROR] Payment amount must be greater than zero.");
        }
    }

    private void handleViewRecordAndClearance() {
        Optional<UniversityPerson> selected = selectPerson();
        if (!selected.isPresent()) return;

        UniversityPerson person = selected.get();
        System.out.println(person.formatOfficialRecord());
        System.out.println(person.evaluateClearance());
    }

    private void handleAdministrativeUpdate() {
        Optional<UniversityPerson> selected = selectPerson();
        if (!selected.isPresent()) return;

        UniversityPerson target = selected.get();
        System.out.println("Selected: " + target.getListSummary());
        System.out.println("1. Update Thesis Topic (Grad Only)");
        System.out.println("2. Update Visa Status (Exchange Only)");
        System.out.println("3. Update Monthly Stipend (TA Only)");
        String sub = input.readLine("Select update action: ");

        try {
            switch (sub) {
                case "1":
                    if (target instanceof GraduateStudent) {
                        GraduateStudent grad = (GraduateStudent) target;
                        String newTopic = input.readNonEmptyString("New Thesis Topic: ");
                        grad.setThesisTopic(newTopic);
                        System.out.println("[ADMIN] Thesis topic updated successfully.");
                    } else {
                        System.out.println("[ERROR] Selected record (" + target.getRoleTag()
                            + ") is not a Graduate Student. Operation safely rejected.");
                    }
                    break;
                case "2":
                    if (target instanceof InternationalExchangeStudent) {
                        InternationalExchangeStudent ex = (InternationalExchangeStudent) target;
                        VisaStatus newStatus = input.readVisaStatus("New Visa Status (ACTIVE/EXPIRED/PENDING): ");
                        ex.setVisaStatus(newStatus);
                        System.out.println("[ADMIN] Visa status updated to " + newStatus + ".");
                    } else {
                        System.out.println("[ERROR] Selected record (" + target.getRoleTag()
                            + ") is not an International Exchange Student. Operation safely rejected.");
                    }
                    break;
                case "3":
                    if (target instanceof Compensated) {
                        Compensated comp = (Compensated) target;
                        double newStipend = input.readDouble("New Monthly Stipend (PHP): ");
                        comp.setMonthlyStipend(newStipend);
                        System.out.printf("[ADMIN] Monthly stipend updated to PHP %.2f.%n", comp.getMonthlyStipend());
                    } else {
                        System.out.println("[ERROR] Selected record (" + target.getRoleTag()
                            + ") is not a Compensated Teaching Assistant. Operation safely rejected.");
                    }
                    break;
                default:
                    System.out.println("[ERROR] Invalid administrative action.");
                    break;
            }
        } catch (IllegalArgumentException ex) {
            System.out.println("[ERROR] Update failed: " + ex.getMessage());
        }
    }

    private Optional<UniversityPerson> selectPerson() {
        int count = registry.getRecordCount();
        if (count == 0) {
            System.out.println("[INFO] Registry is empty.");
            return Optional.empty();
        }
        int idx = input.readInt("Enter Record Index (0 to " + (count - 1) + "): ");
        Optional<UniversityPerson> found = registry.findByIndex(idx);
        if (!found.isPresent()) {
            System.out.println("[ERROR] Invalid index. Must be between 0 and " + (count - 1) + ".");
        }
        return found;
    }
}
