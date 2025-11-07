// Main.java
import java.util.*;
import java.io.*;

// Abstract class demonstrating inheritance
abstract class Person {
    protected String name;
    protected int age;
    
    public Person(String name, int age) {
        this.name = name;
        this.age = age;
    }
    
    // Abstract method
    public abstract void displayInfo();
    
    // Concrete method
    public String getName() {
        return name;
    }
}

// Student class extending Person
class Student extends Person {
    private int studentId;
    private String course;
    private HashMap<String, Integer> grades;
    
    public Student(String name, int age, int studentId, String course) {
        super(name, age);
        this.studentId = studentId;
        this.course = course;
        this.grades = new HashMap<>();
    }
    
    @Override
    public void displayInfo() {
        System.out.println("\n--- Student Information ---");
        System.out.println("ID: " + studentId);
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
        System.out.println("Course: " + course);
        System.out.println("Grades: " + grades);
    }
    
    public void addGrade(String subject, int marks) throws InvalidGradeException {
        if (marks < 0 || marks > 100) {
            throw new InvalidGradeException("Marks must be between 0 and 100");
        }
        grades.put(subject, marks);
    }
    
    public int getStudentId() {
        return studentId;
    }
    
    public double getAverageGrade() {
        if (grades.isEmpty()) return 0.0;
        int sum = 0;
        for (int grade : grades.values()) {
            sum += grade;
        }
        return (double) sum / grades.size();
    }
    
    public String toFileString() {
        StringBuilder sb = new StringBuilder();
        sb.append(studentId).append(",")
          .append(name).append(",")
          .append(age).append(",")
          .append(course).append(",");
        
        for (Map.Entry<String, Integer> entry : grades.entrySet()) {
            sb.append(entry.getKey()).append(":").append(entry.getValue()).append(";");
        }
        return sb.toString();
    }
    
    public static Student fromFileString(String line) {
        String[] parts = line.split(",");
        int id = Integer.parseInt(parts[0]);
        String name = parts[1];
        int age = Integer.parseInt(parts[2]);
        String course = parts[3];
        
        Student student = new Student(name, age, id, course);
        
        if (parts.length > 4 && !parts[4].isEmpty()) {
            String[] gradesParts = parts[4].split(";");
            for (String gradePart : gradesParts) {
                if (!gradePart.isEmpty()) {
                    String[] subjectGrade = gradePart.split(":");
                    try {
                        student.addGrade(subjectGrade[0], Integer.parseInt(subjectGrade[1]));
                    } catch (InvalidGradeException e) {
                        System.out.println("Error loading grade: " + e.getMessage());
                    }
                }
            }
        }
        return student;
    }
}

// Custom Exception
class InvalidGradeException extends Exception {
    public InvalidGradeException(String message) {
        super(message);
    }
}

// Interface for file operations
interface FileOperations {
    void saveToFile(String filename);
    void loadFromFile(String filename);
}

// Student Management System implementing interface
class StudentManagementSystem implements FileOperations {
    private ArrayList<Student> students;
    private static final String DATA_FILE = "students.txt";
    
    public StudentManagementSystem() {
        students = new ArrayList<>();
        loadFromFile(DATA_FILE);
    }
    
    public void addStudent(Student student) {
        students.add(student);
        System.out.println("✓ Student added successfully!");
        saveToFile(DATA_FILE);
    }
    
    public void removeStudent(int studentId) {
        boolean removed = students.removeIf(s -> s.getStudentId() == studentId);
        if (removed) {
            System.out.println("✓ Student removed successfully!");
            saveToFile(DATA_FILE);
        } else {
            System.out.println("✗ Student not found!");
        }
    }
    
    public Student findStudent(int studentId) {
        for (Student student : students) {
            if (student.getStudentId() == studentId) {
                return student;
            }
        }
        return null;
    }
    
    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("\nNo students in the system.");
            return;
        }
        
        System.out.println("\n========== ALL STUDENTS ==========");
        for (Student student : students) {
            student.displayInfo();
        }
    }
    
    public void displayTopStudents() {
        if (students.isEmpty()) {
            System.out.println("\nNo students to display.");
            return;
        }
        
        // Using TreeMap to sort by average grade
        TreeMap<Double, ArrayList<Student>> sortedStudents = new TreeMap<>(Collections.reverseOrder());
        
        for (Student student : students) {
            double avg = student.getAverageGrade();
            sortedStudents.putIfAbsent(avg, new ArrayList<>());
            sortedStudents.get(avg).add(student);
        }
        
        System.out.println("\n========== TOP STUDENTS ==========");
        int rank = 1;
        for (Map.Entry<Double, ArrayList<Student>> entry : sortedStudents.entrySet()) {
            for (Student student : entry.getValue()) {
                System.out.println("\nRank " + rank + " - Average: " + String.format("%.2f", entry.getKey()));
                student.displayInfo();
                rank++;
            }
        }
    }
    
    @Override
    public void saveToFile(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Student student : students) {
                writer.write(student.toFileString());
                writer.newLine();
            }
            System.out.println("✓ Data saved to file.");
        } catch (IOException e) {
            System.out.println("✗ Error saving to file: " + e.getMessage());
        }
    }
    
    @Override
    public void loadFromFile(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                students.add(Student.fromFileString(line));
            }
            System.out.println("✓ Data loaded from file.");
        } catch (FileNotFoundException e) {
            System.out.println("→ No existing data file. Starting fresh.");
        } catch (IOException e) {
            System.out.println("✗ Error loading from file: " + e.getMessage());
        }
    }
}

// Main class with menu
public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static StudentManagementSystem sms = new StudentManagementSystem();
    
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║   STUDENT MANAGEMENT SYSTEM v1.0       ║");
        System.out.println("╚════════════════════════════════════════╝");
        
        while (true) {
            displayMenu();
            int choice = getIntInput("\nEnter your choice: ");
            
            try {
                switch (choice) {
                    case 1:
                        addNewStudent();
                        break;
                    case 2:
                        removeStudentById();
                        break;
                    case 3:
                        searchStudent();
                        break;
                    case 4:
                        addGradeToStudent();
                        break;
                    case 5:
                        sms.displayAllStudents();
                        break;
                    case 6:
                        sms.displayTopStudents();
                        break;
                    case 7:
                        System.out.println("\n✓ Thank you for using SMS. Goodbye!");
                        System.exit(0);
                    default:
                        System.out.println("\n✗ Invalid choice! Please try again.");
                }
            } catch (Exception e) {
                System.out.println("\n✗ Error: " + e.getMessage());
            }
            
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }
    
    private static void displayMenu() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║             MAIN MENU                  ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.println("║  1. Add New Student                    ║");
        System.out.println("║  2. Remove Student                     ║");
        System.out.println("║  3. Search Student                     ║");
        System.out.println("║  4. Add Grade to Student               ║");
        System.out.println("║  5. Display All Students               ║");
        System.out.println("║  6. Display Top Students               ║");
        System.out.println("║  7. Exit                               ║");
        System.out.println("╚════════════════════════════════════════╝");
    }
    
    private static void addNewStudent() {
        System.out.println("\n--- Add New Student ---");
        
        int id = getIntInput("Enter Student ID: ");
        
        if (sms.findStudent(id) != null) {
            System.out.println("✗ Student ID already exists!");
            return;
        }
        
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        
        int age = getIntInput("Enter Age: ");
        
        System.out.print("Enter Course: ");
        String course = scanner.nextLine();
        
        Student student = new Student(name, age, id, course);
        sms.addStudent(student);
    }
    
    private static void removeStudentById() {
        int id = getIntInput("\nEnter Student ID to remove: ");
        sms.removeStudent(id);
    }
    
    private static void searchStudent() {
        int id = getIntInput("\nEnter Student ID to search: ");
        Student student = sms.findStudent(id);
        
        if (student != null) {
            student.displayInfo();
            System.out.println("Average Grade: " + String.format("%.2f", student.getAverageGrade()));
        } else {
            System.out.println("✗ Student not found!");
        }
    }
    
    private static void addGradeToStudent() {
        int id = getIntInput("\nEnter Student ID: ");
        Student student = sms.findStudent(id);
        
        if (student == null) {
            System.out.println("✗ Student not found!");
            return;
        }
        
        System.out.print("Enter Subject: ");
        String subject = scanner.nextLine();
        
        int marks = getIntInput("Enter Marks (0-100): ");
        
        try {
            student.addGrade(subject, marks);
            System.out.println("✓ Grade added successfully!");
            sms.saveToFile("students.txt");
        } catch (InvalidGradeException e) {
            System.out.println("✗ " + e.getMessage());
        }
    }
    
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = Integer.parseInt(scanner.nextLine());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("✗ Please enter a valid number!");
            }
        }
    }
}