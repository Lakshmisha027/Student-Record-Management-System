import java.util.ArrayList;
import java.util.Comparator;
import java.util.InputMismatchException;
import java.util.Optional;
import java.util.Scanner;

/**
 * Simple CLI Student Record Management System
 * - Uses ArrayList<Student>
 * - Supports Add, View All, View by ID, Update, Delete, Sort, Exit
 *
 * Compile: javac StudentManagement.java
 * Run:     java StudentManagement
 */
public class StudentManagement {

    private static ArrayList<Student> students = new ArrayList<>();
    private static Scanner sc = new Scanner(System.in);
    // auto-increment ID generator
    private static int nextId = 1;

    public static void main(String[] args) {
        seedSampleData(); // optional: remove if you don't want sample data
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewAllStudents();
                case 3 -> viewStudentById();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> sortMenu();
                case 7 -> {
                    System.out.println("Exiting... Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
            System.out.println();
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("=== Student Record Management ===");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. View Student by ID");
        System.out.println("4. Update Student");
        System.out.println("5. Delete Student");
        System.out.println("6. Sort Students");
        System.out.println("7. Exit");
    }

    private static void addStudent() {
        System.out.println("--- Add Student ---");
        String name = readNonEmptyString("Enter name: ");
        double marks = readDouble("Enter marks (0 - 100): ", 0, 100);
        Student s = new Student(nextId++, name.trim(), marks);
        students.add(s);
        System.out.println("Added: " + s);
    }

    private static void viewAllStudents() {
        System.out.println("--- All Students ---");
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }
        System.out.printf("%-5s %-20s %-6s%n", "ID", "Name", "Marks");
        System.out.println("-------------------------------");
        for (Student s : students) {
            System.out.printf("%-5d %-20s %-6.2f%n", s.getId(), s.getName(), s.getMarks());
        }
    }

    private static void viewStudentById() {
        System.out.println("--- View Student by ID ---");
        int id = readInt("Enter student ID: ");
        Optional<Student> found = findById(id);
        if (found.isPresent()) {
            System.out.println(found.get().detailedString());
        } else {
            System.out.println("Student with ID " + id + " not found.");
        }
    }

    private static void updateStudent() {
        System.out.println("--- Update Student ---");
        int id = readInt("Enter student ID to update: ");
        Optional<Student> opt = findById(id);
        if (opt.isEmpty()) {
            System.out.println("Student with ID " + id + " not found.");
            return;
        }
        Student s = opt.get();
        System.out.println("Current: " + s.detailedString());
        System.out.println("Press Enter to keep existing value.");

        String newName = readOptionalString("New name (" + s.getName() + "): ");
        if (!newName.isBlank()) s.setName(newName.trim());

        String marksInput = readOptionalString("New marks (" + s.getMarks() + "): ");
        if (!marksInput.isBlank()) {
            try {
                double m = Double.parseDouble(marksInput);
                if (m < 0 || m > 100) {
                    System.out.println("Marks must be 0-100. Keeping previous marks.");
                } else {
                    s.setMarks(m);
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid marks input. Keeping previous marks.");
            }
        }
        System.out.println("Updated: " + s.detailedString());
    }

    private static void deleteStudent() {
        System.out.println("--- Delete Student ---");
        int id = readInt("Enter student ID to delete: ");
        Optional<Student> opt = findById(id);
        if (opt.isEmpty()) {
            System.out.println("Student with ID " + id + " not found.");
            return;
        }
        students.remove(opt.get());
        System.out.println("Deleted student with ID " + id);
    }

    private static void sortMenu() {
        System.out.println("--- Sort Students ---");
        System.out.println("1. By ID (ascending)");
        System.out.println("2. By Name (A-Z)");
        System.out.println("3. By Marks (descending)");
        int c = readInt("Choose sort: ");
        switch (c) {
            case 1 -> {
                students.sort(Comparator.comparingInt(Student::getId));
                System.out.println("Sorted by ID ascending.");
            }
            case 2 -> {
                students.sort(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
                System.out.println("Sorted by Name A-Z.");
            }
            case 3 -> {
                students.sort(Comparator.comparingDouble(Student::getMarks).reversed());
                System.out.println("Sorted by Marks descending.");
            }
            default -> System.out.println("Invalid sort option.");
        }
        viewAllStudents();
    }

    // Utilities

    private static Optional<Student> findById(int id) {
        return students.stream().filter(s -> s.getId() == id).findFirst();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = sc.nextLine();
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = sc.nextLine().trim();
                double d = Double.parseDouble(line);
                if (d < min || d > max) {
                    System.out.println("Value must be between " + min + " and " + max + ".");
                    continue;
                }
                return d;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine();
            if (s == null || s.trim().isEmpty()) {
                System.out.println("Input cannot be empty.");
            } else {
                return s;
            }
        }
    }

    private static String readOptionalString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }

    // seed data for quick testing
    private static void seedSampleData() {
        students.add(new Student(nextId++, "Asha", 78.5));
        students.add(new Student(nextId++, "Rahul", 92.0));
        students.add(new Student(nextId++, "Maya", 66.75));
    }
}

/**
 * Student class with encapsulated fields
 */
class Student {
    private final int id; // ID is final once assigned
    private String name;
    private double marks;

    public Student(int id, String name, double marks) {
        this.id = id;
        this.name = name;
        this.marks = marks;
    }

    // getters & setters
    public int getId() { return id; }
    public String getName() { return name; }
    public double getMarks() { return marks; }

    public void setName(String name) { this.name = name; }
    public void setMarks(double marks) { this.marks = marks; }

    @Override
    public String toString() {
        return "Student{" + "id=" + id + ", name='" + name + '\'' + ", marks=" + marks + '}';
    }

    public String detailedString() {
        return "ID: " + id + "\nName: " + name + "\nMarks: " + marks;
    }
}

