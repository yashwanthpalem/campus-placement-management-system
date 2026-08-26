package com.campusplacement.ui;

import com.campusplacement.model.*;
import com.campusplacement.service.PlacementService;

import java.sql.SQLException;
import java.util.*;

public class ConsoleUI {
    private final PlacementService service = new PlacementService();
    private final Scanner scanner = new Scanner(System.in);

    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";

    private static final List<String> BRANCHES = List.of("CSE", "ECE", "EEE", "IT", "MECH", "CIVIL");

    public void start() {
        while (true) {
            printMainMenu();
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1 -> studentManagement();
                case 2 -> companyManagement();
                case 3 -> placementManagement();
                case 0 -> {
                    success("Thank you for using the Campus Placement Management System.");
                    return;
                }
                default -> error("Invalid choice. Please select 1, 2, 3 or 0.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println();
        boxTitle("CAMPUS PLACEMENT MANAGEMENT SYSTEM", "Version 4.0");
        System.out.println(CYAN + "  MAIN MODULES" + RESET);
        System.out.println("  [1] Student Management");
        System.out.println("  [2] Company Management");
        System.out.println("  [3] Placement Management");
        System.out.println();
        System.out.println("  [0] Exit");
        System.out.println("=".repeat(58));
    }

    // ========================= STUDENT MANAGEMENT =========================
    private void studentManagement() {
        while (true) {
            section("STUDENT MANAGEMENT");
            System.out.println("  [1] View Students");
            System.out.println("  [2] View Student Details");
            System.out.println("  [3] Add Student");
            System.out.println("  [4] Edit Student");
            System.out.println("  [5] Delete Student");
            System.out.println("  [6] Search Student");
            System.out.println();
            System.out.println("  [0] Exit Student Management");
            System.out.println("-".repeat(58));

            int choice = readInt("Enter choice: ");
            if (choice == 0) return;

            try {
                switch (choice) {
                    case 1 -> viewStudents();
                    case 2 -> viewStudentDetails();
                    case 3 -> addStudent();
                    case 4 -> editStudent();
                    case 5 -> deleteStudent();
                    case 6 -> searchStudent();
                    default -> error("Invalid choice. Please select a Student Management option.");
                }
            } catch (SQLException | IllegalArgumentException e) {
                error(e.getMessage());
            }
        }
    }

    private void viewStudents() throws SQLException {
        section("STUDENT DIRECTORY");
        printStudents(service.getStudents());
    }

    private void viewStudentDetails() throws SQLException {
        section("STUDENT DETAILS");
        printStudents(service.getStudents());
        int id = readInt("Student ID (0 = Back): ");
        if (id == 0) return;

        Student student = service.getStudent(id);
        if (student == null) {
            error("Student not found.");
            return;
        }
        printStudentCard(student);
    }

    private void addStudent() throws SQLException {
        section("ADD STUDENT");
        System.out.println("Enter student details. Enter 0 for Name to cancel.\n");

        String name = readText("Name: ");
        if (name.equals("0")) {
            cancelled();
            return;
        }

        String email = readText("Email: ");
        String branch = selectSingleBranch();
        if (branch == null) return;

        double cgpa = readDouble("CGPA: ");
        double tenth = readDouble("10th percentage: ");
        double twelfth = readDouble("12th percentage: ");
        int backlogs = readInt("Active backlogs: ");

        service.addStudent(new Student(name, email, branch, cgpa, tenth, twelfth, backlogs));
        success("Student added successfully.");
    }

    private void editStudent() throws SQLException {
        section("EDIT STUDENT");
        List<Student> students = service.getStudents();
        printStudents(students);

        int id = readInt("Student ID (0 = Back): ");
        if (id == 0) return;

        Student old = service.getStudent(id);
        if (old == null) {
            error("Student not found.");
            return;
        }

        printStudentCard(old);

        System.out.println("\nWhat would you like to edit?");
        System.out.println("  [1] Name");
        System.out.println("  [2] Email");
        System.out.println("  [3] Branch");
        System.out.println("  [4] CGPA");
        System.out.println("  [5] 10th Percentage");
        System.out.println("  [6] 12th Percentage");
        System.out.println("  [7] Backlogs");
        System.out.println("  [0] Back");

        String raw = readText("Select fields (e.g., 2,4,6): ");
        if (raw.equals("0")) return;

        Set<Integer> fields = parseFieldSelection(raw);
        if (fields.isEmpty()) {
            error("No valid fields selected. Choose numbers from 1 to 7.");
            return;
        }

        String name = old.getName();
        String email = old.getEmail();
        String branch = old.getBranch();
        double cgpa = old.getCgpa();
        double tenth = old.getTenthPercentage();
        double twelfth = old.getTwelfthPercentage();
        int backlogs = old.getBacklogs();

        if (fields.contains(1)) name = readText("New Name: ");
        if (fields.contains(2)) email = readText("New Email: ");
        if (fields.contains(3)) {
            branch = selectSingleBranch();
            if (branch == null) return;
        }
        if (fields.contains(4)) cgpa = readDouble("New CGPA: ");
        if (fields.contains(5)) tenth = readDouble("New 10th percentage: ");
        if (fields.contains(6)) twelfth = readDouble("New 12th percentage: ");
        if (fields.contains(7)) backlogs = readInt("New active backlogs: ");

        Student updated = new Student(id, name, email, branch, cgpa, tenth, twelfth, backlogs);

        printChanges(old, updated, fields);
        if (confirm("Confirm changes? (YES/NO): ")) {
            service.updateStudent(updated);
            success("Student updated successfully.");
        } else {
            cancelled();
        }
    }

    private void deleteStudent() throws SQLException {
        section("DELETE STUDENT");
        printStudents(service.getStudents());

        int id = readInt("Student ID (0 = Back): ");
        if (id == 0) return;

        Student student = service.getStudent(id);
        if (student == null) {
            error("Student not found.");
            return;
        }

        printStudentCard(student);
        if (confirm("Are you sure you want to delete this student? (YES/NO): ")) {
            service.deleteStudent(id);
            success("Student deleted successfully.");
        } else {
            cancelled();
        }
    }

    private void searchStudent() throws SQLException {
        section("SEARCH STUDENT");
        String keyword = readText("Search by name, email or branch (0 = Back): ");
        if (keyword.equals("0")) return;

        List<Student> results = service.searchStudents(keyword);
        if (results.isEmpty()) warning("No matching students found.");
        else printStudents(results);
    }

    // ========================= COMPANY MANAGEMENT =========================
    private void companyManagement() {
        while (true) {
            section("COMPANY MANAGEMENT");
            System.out.println("  [1] View Companies");
            System.out.println("  [2] View Company Details");
            System.out.println("  [3] Add Company");
            System.out.println("  [4] Search Company");
            System.out.println();
            System.out.println("  [0] Exit Company Management");
            System.out.println("-".repeat(58));

            int choice = readInt("Enter choice: ");
            if (choice == 0) return;

            try {
                switch (choice) {
                    case 1 -> viewCompanies();
                    case 2 -> viewCompanyDetails();
                    case 3 -> addCompany();
                    case 4 -> searchCompany();
                    default -> error("Invalid choice. Please select a Company Management option.");
                }
            } catch (SQLException | IllegalArgumentException e) {
                error(e.getMessage());
            }
        }
    }

    private void viewCompanies() throws SQLException {
        section("COMPANY DIRECTORY");
        printCompanies(service.getCompanies());
    }

    private void viewCompanyDetails() throws SQLException {
        section("COMPANY DETAILS");
        printCompanies(service.getCompanies());
        int id = readInt("Company ID (0 = Back): ");
        if (id == 0) return;

        Company company = service.getCompany(id);
        if (company == null) {
            error("Company not found.");
            return;
        }
        printCompanyCard(company);
    }

    private void addCompany() throws SQLException {
        section("ADD COMPANY");
        if (!confirm("Continue adding a company? (YES/NO): ")) return;

        String name = readText("Company name: ");
        String role = readText("Role: ");
        double minCgpa = readDouble("Minimum CGPA: ");
        int maxBacklogs = readInt("Maximum allowed backlogs: ");
        double minTenth = readDouble("Minimum 10th percentage: ");
        double minTwelfth = readDouble("Minimum 12th percentage: ");
        String branches = selectMultipleBranches();
        if (branches == null) return;

        service.addCompany(new Company(name, role, minCgpa, maxBacklogs,
                minTenth, minTwelfth, branches));
        success("Company added successfully.");
    }

    private void searchCompany() throws SQLException {
        section("SEARCH COMPANY");
        String keyword = readText("Search by company name or role (0 = Back): ");
        if (keyword.equals("0")) return;

        List<Company> results = new ArrayList<>();
        String lower = keyword.toLowerCase();
        for (Company c : service.getCompanies()) {
            if (c.getCompanyName().toLowerCase().contains(lower) || c.getRole().toLowerCase().contains(lower)) {
                results.add(c);
            }
        }
        if (results.isEmpty()) warning("No matching companies found.");
        else printCompanies(results);
    }

    // ========================= PLACEMENT MANAGEMENT =========================
    private void placementManagement() {
        while (true) {
            section("PLACEMENT MANAGEMENT");
            System.out.println("  [1] Check Eligibility");
            System.out.println("  [2] Apply for Company");
            System.out.println("  [3] View Applications");
            System.out.println("  [4] Update Application Status");
            System.out.println("  [5] Placement Dashboard");
            System.out.println();
            System.out.println("  [0] Exit Placement Management");
            System.out.println("-".repeat(58));

            int choice = readInt("Enter choice: ");
            if (choice == 0) return;

            try {
                switch (choice) {
                    case 1 -> checkEligibility();
                    case 2 -> apply();
                    case 3 -> viewApplications();
                    case 4 -> updateStatus();
                    case 5 -> dashboard();
                    default -> error("Invalid choice. Please select a Placement Management option.");
                }
            } catch (SQLException | IllegalArgumentException e) {
                error(e.getMessage());
            }
        }
    }

    private void checkEligibility() throws SQLException {
        section("ELIGIBILITY CHECK");
        printStudents(service.getStudents());
        int studentId = readInt("Student ID (0 = Back): ");
        if (studentId == 0) return;

        Student student = service.getStudent(studentId);
        if (student == null) {
            error("Student not found.");
            return;
        }

        System.out.println();
        printCompanies(service.getCompanies());
        int companyId = readInt("Company ID (0 = Back): ");
        if (companyId == 0) return;

        Company company = service.getCompany(companyId);
        if (company == null) {
            error("Company not found.");
            return;
        }

        System.out.println();
        EligibilityResult result = service.checkEligibility(studentId, companyId);
        printEligibilityResult(student, company, result);
    }

    private void apply() throws SQLException {
        section("APPLY FOR COMPANY");
        printStudents(service.getStudents());
        int studentId = readInt("Student ID (0 = Back): ");
        if (studentId == 0) return;

        Student student = service.getStudent(studentId);
        if (student == null) {
            error("Student not found.");
            return;
        }

        System.out.println();
        printCompanies(service.getCompanies());
        int companyId = readInt("Company ID (0 = Back): ");
        if (companyId == 0) return;

        Company company = service.getCompany(companyId);
        if (company == null) {
            error("Company not found.");
            return;
        }

        EligibilityResult result = service.checkEligibility(studentId, companyId);
        if (!result.isEligible()) {
            printEligibilityResult(student, company, result);
            warning("Application cannot be submitted because the student is not eligible.");
            return;
        }

        printEligibilityResult(student, company, result);
        if (confirm("Submit this application? (YES/NO): ")) {
            service.apply(studentId, companyId);
            success("Application submitted successfully.");
        } else {
            cancelled();
        }
    }

    private void viewApplications() throws SQLException {
        section("APPLICATIONS");
        List<String> applications = service.getApplications();
        if (applications.isEmpty()) {
            warning("No applications found.");
            return;
        }

        System.out.println("ID  | Student            | Company      | Role                         | Status      | Applied On");
        System.out.println("-".repeat(105));
        applications.forEach(System.out::println);
    }

    private void updateStatus() throws SQLException {
        section("UPDATE APPLICATION STATUS");
        List<String> applications = service.getApplications();
        if (applications.isEmpty()) {
            warning("No applications found.");
            return;
        }

        System.out.println("ID  | Student            | Company      | Role                         | Status      | Applied On");
        System.out.println("-".repeat(105));
        applications.forEach(System.out::println);
        System.out.println();

        int id = readInt("Application ID (0 = Back): ");
        if (id == 0) return;

        String status = readText("New status (APPLIED/SHORTLISTED/SELECTED/REJECTED): ").toUpperCase();
        if (!List.of("APPLIED", "SHORTLISTED", "SELECTED", "REJECTED").contains(status)) {
            error("Invalid status. Use APPLIED, SHORTLISTED, SELECTED or REJECTED.");
            return;
        }

        if (confirm("Confirm status update? (YES/NO): ")) {
            service.updateApplicationStatus(id, status);
            success("Application status updated successfully.");
        } else {
            cancelled();
        }
    }

    private void dashboard() throws SQLException {
        section("PLACEMENT DASHBOARD");
        DashboardSummary d = service.getDashboard();

        System.out.println("+----------------------+----------------+----------------+");
        System.out.printf("| %-20s | %14d |%n", "Total Students", d.getTotalStudents());
        System.out.printf("| %-20s | %14d |%n", "Total Companies", d.getTotalCompanies());
        System.out.printf("| %-20s | %14d |%n", "Applications", d.getTotalApplications());
        System.out.printf("| %-20s | %14d |%n", "Students Selected", d.getTotalSelected());
        System.out.printf("| %-20s | %13.1f%% |%n", "Placement Rate", d.getPlacementRate());
        System.out.println("+----------------------+----------------+----------------+");

        System.out.println();
        System.out.println(CYAN + "COMPANY-WISE SUMMARY" + RESET);
        System.out.println("Company          | Applicants | Shortlisted | Selected");
        System.out.println("-".repeat(58));
        for (String row : d.getCompanyRows()) System.out.println(row);
    }

    // ========================= FORMATTING / HELPERS =========================
    private void printStudents(List<Student> students) {
        if (students.isEmpty()) {
            warning("No students found.");
            return;
        }

        System.out.println("+----+------------------+------------------------+------+--------+----------+");
        System.out.println("| ID | Name             | Email                  | Br.  |  CGPA  | Backlogs |");
        System.out.println("+----+------------------+------------------------+------+--------+----------+");
        for (Student s : students) {
            System.out.printf("| %-2d | %-16s | %-22s | %-4s | %6.2f | %8d |%n",
                    s.getStudentId(), truncate(s.getName(), 16), truncate(s.getEmail(), 22),
                    truncate(s.getBranch(), 4), s.getCgpa(), s.getBacklogs());
        }
        System.out.println("+----+------------------+------------------------+------+--------+----------+");
    }

    private void printCompanies(List<Company> companies) {
        if (companies.isEmpty()) {
            warning("No companies found.");
            return;
        }

        System.out.println("+----+--------------+--------------------------+-----+----+-------+-------+----------------+");
        System.out.println("| ID | Company      | Role                     |CGPA | BL | 10th  | 12th  | Branches       |");
        System.out.println("+----+--------------+--------------------------+-----+----+-------+-------+----------------+");
        for (Company c : companies) {
            System.out.printf("| %-2d | %-12s | %-24s |%4.2f | %-2d | %5.1f%% | %5.1f%% | %-14s |%n",
                    c.getCompanyId(), truncate(c.getCompanyName(), 12), truncate(c.getRole(), 24),
                    c.getMinCgpa(), c.getMaxBacklogs(), c.getMinTenth(), c.getMinTwelfth(),
                    truncate(c.getEligibleBranches(), 14));
        }
        System.out.println("+----+--------------+--------------------------+-----+----+-------+-------+----------------+");
        System.out.println("CGPA = minimum CGPA | BL = maximum backlogs allowed");
    }

    private void printStudentCard(Student s) {
        System.out.println();
        System.out.println("+----------------------------------------------------------+");
        System.out.println("|                    STUDENT DETAILS                       |");
        System.out.println("+----------------------------------------------------------+");
        System.out.printf("| ID         : %-42d |%n", s.getStudentId());
        System.out.printf("| Name       : %-42s |%n", truncate(s.getName(), 42));
        System.out.printf("| Email      : %-42s |%n", truncate(s.getEmail(), 42));
        System.out.printf("| Branch     : %-42s |%n", s.getBranch());
        System.out.println("|----------------------------------------------------------|");
        System.out.printf("| CGPA       : %-42.2f |%n", s.getCgpa());
        System.out.printf("| 10th       : %-41.1f%% |%n", s.getTenthPercentage());
        System.out.printf("| 12th       : %-41.1f%% |%n", s.getTwelfthPercentage());
        System.out.printf("| Backlogs   : %-42d |%n", s.getBacklogs());
        System.out.println("+----------------------------------------------------------+");
    }

    private void printCompanyCard(Company c) {
        System.out.println();
        System.out.println("+----------------------------------------------------------+");
        System.out.println("|                    COMPANY DETAILS                       |");
        System.out.println("+----------------------------------------------------------+");
        System.out.printf("| ID         : %-42d |%n", c.getCompanyId());
        System.out.printf("| Company    : %-42s |%n", truncate(c.getCompanyName(), 42));
        System.out.printf("| Role       : %-42s |%n", truncate(c.getRole(), 42));
        System.out.println("|----------------------------------------------------------|");
        System.out.printf("| Minimum CGPA       : %-32.2f |%n", c.getMinCgpa());
        System.out.printf("| Maximum Backlogs   : %-32d |%n", c.getMaxBacklogs());
        System.out.printf("| Minimum 10th       : %-31.1f%% |%n", c.getMinTenth());
        System.out.printf("| Minimum 12th       : %-31.1f%% |%n", c.getMinTwelfth());
        System.out.printf("| Eligible Branches  : %-32s |%n", truncate(c.getEligibleBranches(), 32));
        System.out.println("+----------------------------------------------------------+");
    }

    private void printEligibilityResult(Student student, Company company, EligibilityResult result) {
        System.out.println();
        System.out.println("Student : " + student.getName());
        System.out.println("Company : " + company.getCompanyName() + " - " + company.getRole());
        System.out.println();

        String label = result.isEligible() ? "[OK] ELIGIBLE" : "[ERROR] NOT ELIGIBLE";
        String color = result.isEligible() ? GREEN : RED;
        System.out.println(color + "+--------------------------------------------------+" + RESET);
        System.out.printf(color + "| %-48s |%n" + RESET, center(label, 48));
        System.out.println(color + "+--------------------------------------------------+" + RESET);

        if (!result.isEligible()) {
            System.out.println("\nReasons:");
            for (String reason : result.getReasons()) System.out.println("- " + reason);
        }
    }

    private void printChanges(Student old, Student updated, Set<Integer> fields) {
        System.out.println();
        System.out.println("+----------------------------------------------------------+");
        System.out.println("|                        CHANGES                           |");
        System.out.println("+----------------------------------------------------------+");
        if (fields.contains(1)) printChange("Name", old.getName(), updated.getName());
        if (fields.contains(2)) printChange("Email", old.getEmail(), updated.getEmail());
        if (fields.contains(3)) printChange("Branch", old.getBranch(), updated.getBranch());
        if (fields.contains(4)) printChange("CGPA", String.format("%.2f", old.getCgpa()), String.format("%.2f", updated.getCgpa()));
        if (fields.contains(5)) printChange("10th", String.format("%.1f%%", old.getTenthPercentage()), String.format("%.1f%%", updated.getTenthPercentage()));
        if (fields.contains(6)) printChange("12th", String.format("%.1f%%", old.getTwelfthPercentage()), String.format("%.1f%%", updated.getTwelfthPercentage()));
        if (fields.contains(7)) printChange("Backlogs", String.valueOf(old.getBacklogs()), String.valueOf(updated.getBacklogs()));
        System.out.println("+----------------------------------------------------------+");
    }

    private void printChange(String label, String oldValue, String newValue) {
        System.out.printf("| %-10s: %-20s -> %-20s |%n", label, truncate(oldValue, 20), truncate(newValue, 20));
    }

    private String selectSingleBranch() {
        System.out.println("\nSelect Branch");
        for (int i = 0; i < BRANCHES.size(); i++) {
            System.out.printf("  [%d] %s%n", i + 1, BRANCHES.get(i));
        }
        System.out.println("  [0] Back");

        while (true) {
            int choice = readInt("Branch choice: ");
            if (choice == 0) return null;
            if (choice >= 1 && choice <= BRANCHES.size()) return BRANCHES.get(choice - 1);
            warning("Invalid branch choice.");
        }
    }

    private String selectMultipleBranches() {
        System.out.println("\nSelect eligible branches (e.g., 1,2,4)");
        for (int i = 0; i < BRANCHES.size(); i++) {
            System.out.printf("  [%d] %s%n", i + 1, BRANCHES.get(i));
        }
        System.out.println("  [0] Back");

        while (true) {
            String raw = readText("Branch choices: ");
            if (raw.equals("0")) return null;

            Set<Integer> choices = new TreeSet<>();
            boolean invalid = false;
            for (String token : raw.split(",")) {
                try {
                    int value = Integer.parseInt(token.trim());
                    if (value < 1 || value > BRANCHES.size()) invalid = true;
                    else choices.add(value);
                } catch (NumberFormatException e) {
                    invalid = true;
                }
            }
            if (!invalid && !choices.isEmpty()) {
                List<String> selected = new ArrayList<>();
                for (int value : choices) selected.add(BRANCHES.get(value - 1));
                return String.join(",", selected);
            }
            warning("Invalid branch selection. Use values such as 1,2,4.");
        }
    }

    private Set<Integer> parseFieldSelection(String raw) {
        Set<Integer> fields = new TreeSet<>();
        for (String token : raw.split(",")) {
            try {
                int value = Integer.parseInt(token.trim());
                if (value >= 1 && value <= 7) fields.add(value);
            } catch (NumberFormatException ignored) { }
        }
        return fields;
    }

    private boolean confirm(String prompt) {
        while (true) {
            String answer = readText(prompt).toUpperCase();
            if (answer.equals("YES") || answer.equals("Y")) return true;
            if (answer.equals("NO") || answer.equals("N")) return false;
            warning("Please enter YES or NO.");
        }
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException e) {
                error("Please enter a valid whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readText(prompt));
            } catch (NumberFormatException e) {
                error("Please enter a valid number.");
            }
        }
    }

    private void section(String title) {
        System.out.println();
        System.out.println(CYAN + "+" + "=".repeat(56) + "+");
        System.out.printf("| %-54s |%n", title);
        System.out.println("+" + "=".repeat(56) + "+" + RESET);
    }

    private void boxTitle(String title, String subtitle) {
        System.out.println(CYAN + "+" + "=".repeat(56) + "+");
        System.out.printf("| %-54s |%n", title);
        System.out.printf("| %-54s |%n", center(subtitle, 54));
        System.out.println("+" + "=".repeat(56) + "+" + RESET);
    }

    private String center(String value, int width) {
        int padding = Math.max(0, width - value.length());
        int left = padding / 2;
        return " ".repeat(left) + value + " ".repeat(padding - left);
    }

    private String truncate(String value, int max) {
        if (value == null) return "";
        if (value.length() <= max) return value;
        return value.substring(0, Math.max(0, max - 3)) + "...";
    }

    private void success(String message) {
        System.out.println(GREEN + "\n[OK] SUCCESS" + RESET);
        System.out.println("  " + message);
    }

    private void error(String message) {
        System.out.println(RED + "\n[ERROR]" + RESET);
        if (message == null) message = "Unknown error.";
        for (String line : message.split("\n")) System.out.println("  " + line);
    }

    private void warning(String message) {
        System.out.println(YELLOW + "\n[WARNING] " + message + RESET);
    }

    private void cancelled() {
        System.out.println(YELLOW + "\nOperation cancelled." + RESET);
    }
}
