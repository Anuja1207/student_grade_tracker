import java.util.*;

/**
 * Student Grade Tracker
 * - Add students
 * - Add one or multiple grades per student (space/comma separated)
 * - Show per-student summary: average, highest, lowest, grade list
 * - Show class summary: class average, overall highest/lowest, top student(s)
 *
 * Simple console menu-based program.
 */
public class StudentGradeTracker {

    // Simple Student class
    static class Student {
        private final String name;
        private final ArrayList<Double> grades = new ArrayList<>();

        public Student(String name) {
            this.name = name.trim();
        }

        public String getName() {
            return name;
        }

        public void addGrade(double g) {
            grades.add(g);
        }

        public void addGrades(Collection<Double> g) {
            grades.addAll(g);
        }

        public List<Double> getGrades() {
            return Collections.unmodifiableList(grades);
        }

        public int getGradeCount() {
            return grades.size();
        }

        public double getAverage() {
            if (grades.isEmpty()) return Double.NaN;
            double sum = 0.0;
            for (double d : grades) sum += d;
            return sum / grades.size();
        }

        public double getHighest() {
            if (grades.isEmpty()) return Double.NaN;
            return Collections.max(grades);
        }

        public double getLowest() {
            if (grades.isEmpty()) return Double.NaN;
            return Collections.min(grades);
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static final Scanner scanner = new Scanner(System.in);
    private static final ArrayList<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("=== Student Grade Tracker ===");
        boolean exit = false;
        while (!exit) {
            printMenu();
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": addStudent(); break;
                case "2": addGradesToStudent(); break;
                case "3": viewStudentSummary(); break;
                case "4": viewAllStudentsSummary(); break;
                case "5": removeStudent(); break;
                case "6": listStudents(); break;
                case "7": exit = true; break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
            System.out.println(); // blank line for readability
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("Menu:");
        System.out.println("  1) Add new student");
        System.out.println("  2) Add grade(s) to a student (you can enter multiple grades separated by spaces or commas)");
        System.out.println("  3) View a student's summary");
        System.out.println("  4) View class summary (all students)");
        System.out.println("  5) Remove a student");
        System.out.println("  6) List student names");
        System.out.println("  7) Exit");
    }

    private static void addStudent() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        if (findStudentByName(name) != null) {
            System.out.println("A student with that name already exists.");
            return;
        }
        students.add(new Student(name));
        System.out.println("Student '" + name + "' added.");
    }

    private static void addGradesToStudent() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();
        Student s = findStudentByName(name);
        if (s == null) {
            System.out.println("Student not found. Use option 6 to list students or add a new student first.");
            return;
        }
        System.out.print("Enter grade(s) separated by space or comma (e.g. 85 90 78 or 85,90,78): ");
        String line = scanner.nextLine().trim();
        List<Double> parsed = parseGrades(line);
        if (parsed.isEmpty()) {
            System.out.println("No valid grades entered.");
            return;
        }
        s.addGrades(parsed);
        System.out.println(parsed.size() + " grade(s) added to " + s.getName() + ".");
    }

    private static void viewStudentSummary() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();
        Student s = findStudentByName(name);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        System.out.println("Summary for: " + s.getName());
        if (s.getGradeCount() == 0) {
            System.out.println("  No grades yet.");
        } else {
            System.out.println("  Grades: " + s.getGrades());
            System.out.printf("  Count: %d\n", s.getGradeCount());
            System.out.printf("  Average: %.2f\n", s.getAverage());
            System.out.printf("  Highest: %.2f\n", s.getHighest());
            System.out.printf("  Lowest: %.2f\n", s.getLowest());
        }
    }

    private static void viewAllStudentsSummary() {
        if (students.isEmpty()) {
            System.out.println("No students added yet.");
            return;
        }
        System.out.println("Class Summary:");
        double totalSum = 0.0;
        int totalGrades = 0;
        Double overallHighest = null;
        Double overallLowest = null;

        // Find top student(s) by average
        double bestAvg = -Double.MAX_VALUE;
        List<Student> bestStudents = new ArrayList<>();

        for (Student s : students) {
            if (s.getGradeCount() > 0) {
                // sum up for class average
                for (double g : s.getGrades()) {
                    totalSum += g;
                    totalGrades++;
                    if (overallHighest == null || g > overallHighest) overallHighest = g;
                    if (overallLowest == null || g < overallLowest) overallLowest = g;
                }

                double avg = s.getAverage();
                if (Double.isFinite(avg)) {
                    if (avg > bestAvg) {
                        bestAvg = avg;
                        bestStudents.clear();
                        bestStudents.add(s);
                    } else if (Math.abs(avg - bestAvg) < 1e-9) {
                        bestStudents.add(s);
                    }
                }
            }
            // Per-student line
            String avgStr = s.getGradeCount() == 0 ? "N/A" : String.format("%.2f", s.getAverage());
            System.out.printf("  %s - count: %d, avg: %s\n", s.getName(), s.getGradeCount(), avgStr);
        }

        if (totalGrades == 0) {
            System.out.println("No grades entered for any student yet.");
            return;
        }

        double classAverage = totalSum / totalGrades;
        System.out.printf("\nClass average (all grades): %.2f\n", classAverage);
        System.out.printf("Overall highest grade: %.2f\n", overallHighest);
        System.out.printf("Overall lowest grade: %.2f\n", overallLowest);

        System.out.print("Top student(s) by average: ");
        for (int i = 0; i < bestStudents.size(); i++) {
            if (i > 0) System.out.print(", ");
            System.out.print(bestStudents.get(i).getName() + " (" + String.format("%.2f", bestStudents.get(i).getAverage()) + ")");
        }
        System.out.println();
    }

    private static void removeStudent() {
        System.out.print("Enter student name to remove: ");
        String name = scanner.nextLine().trim();
        Student s = findStudentByName(name);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        students.remove(s);
        System.out.println("Removed student: " + s.getName());
    }

    private static void listStudents() {
        if (students.isEmpty()) {
            System.out.println("No students added.");
            return;
        }
        System.out.println("Students:");
        for (Student s : students) {
            System.out.println("  - " + s.getName());
        }
    }

    // Helper: find by exact name (case-insensitive)
    private static Student findStudentByName(String name) {
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name.trim())) return s;
        }
        return null;
    }

    // Parse a line of grades separated by spaces and/or commas.
    private static List<Double> parseGrades(String line) {
        ArrayList<Double> out = new ArrayList<>();
        if (line == null || line.isEmpty()) return out;
        String[] tokens = line.trim().split("[,\\s]+");
        for (String t : tokens) {
            try {
                double val = Double.parseDouble(t);
                out.add(val);
            } catch (NumberFormatException e) {
                System.out.println("Ignored invalid token: " + t);
            }
        }
        return out;
    }
}
