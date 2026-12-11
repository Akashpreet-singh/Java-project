package com.mentorship;

import java.sql.SQLException;
import java.util.List;\nimport java.util.HashMap;\nimport java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner IN = new Scanner(System.in);
    private static Database db;
    private static MatchService matcher;
    private static ReportService reports;

    public static void main(String[] args) {
        try {
            db = new Database();
            matcher = new MatchService(db);
            reports = new ReportService(db);
            System.out.println("Database ready. Data is saved in mentorship.db");
            runMenu();
        } catch (RuntimeException e) {
            System.err.println("Startup error: " + e.getMessage());
        }
    }

    private static void runMenu() {
        while (true) {
            System.out.println("\\n===== STUDENT MENTORSHIP MATCHMAKER =====");
            System.out.println("1. Register Student");
            System.out.println("2. Register Mentor");
            System.out.println("3. Find Suitable Mentors");
            System.out.println("4. Allocate Mentor");
            System.out.println("5. Record Session");
            System.out.println("6. View Allocations");
            System.out.println("7. Generate Reports");
            System.out.println("8. View Students and Mentors");
            System.out.println("9. Exit");
            int choice=readInt("Enter choice: ");
            try {
                switch(choice) {
                    case 1 -> registerStudent();
                    case 2 -> registerMentor();
                    case 3 -> findMentors();
                    case 4 -> allocateMentor();
                    case 5 -> recordSession();
                    case 6 -> viewAllocations();
                    case 7 -> reports.printReports();
                    case 8 -> viewPeople();
                    case 9 -> { System.out.println("Goodbye!"); return; }
                    default -> System.out.println("Please enter a number from 1 to 9.");
                }
            } catch(SQLException | IllegalArgumentException e) {
                System.out.println("Error: "+e.getMessage());
            }
        }
    }

    private static void registerStudent() throws SQLException {
        int id=readInt("Student ID: ");
        String name=readText("Student name: ");
        String interest=readText("Subject needed (example: Java): ");
        db.addStudent(new Student(id,name,interest));
        System.out.println("Student registered.");
    }
    private static void registerMentor() throws SQLException {
        int id=readInt("Mentor ID: ");
        String name=readText("Mentor name: ");
        String expertise=readText("Expertise, comma-separated (example: Java, OOP): ");
        int capacity=readInt("Maximum students: ");
        if(capacity<0) throw new IllegalArgumentException("Capacity cannot be negative.");
        db.addMentor(new Mentor(id,name,expertise,capacity,0));
        System.out.println("Mentor registered.");
    }
    private static void findMentors() throws SQLException {
        Student s=db.getStudent(readInt("Student ID: "));
        if(s==null) { System.out.println("Student not found."); return; }
        if(db.hasActiveAllocation(s.getId())) { System.out.println("This student already has an active mentor."); return; }
        List<Mentor> matches=matcher.findMatches(s);
        if(matches.isEmpty()) System.out.println("No suitable mentors found.");
        else matches.forEach(System.out::println);
    }
    private static void allocateMentor() throws SQLException {
        int studentId=readInt("Student ID: ");
        Student s=db.getStudent(studentId);
        if(s==null) { System.out.println("Student not found."); return; }
        List<Mentor> matches=matcher.findMatches(s);
        if(matches.isEmpty()) { System.out.println("No suitable mentors available."); return; }
        System.out.println("Eligible mentors:");
        matches.forEach(System.out::println);
        int mentorId=readInt("Enter mentor ID to allocate: ");
        int allocationId=matcher.allocate(studentId,mentorId);
        System.out.println("Mentor allocated successfully. Allocation ID: "+allocationId);
    }
    private static void recordSession() throws SQLException {
        int allocationId=readInt("Allocation ID: ");
        boolean exists=db.getAllocations().stream().anyMatch(a -> a.getId()==allocationId && "ACTIVE".equals(a.getStatus()));
        if(!exists) { System.out.println("Active allocation not found."); return; }
        String date=readText("Session date (YYYY-MM-DD): ");
        String topic=readText("Session topic: ");
        String answer=readText("Completed? (y/n): ");
        boolean completed=answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
        db.addSession(allocationId,date,topic,completed);
        System.out.println("Session recorded.");
    }
    private static void viewAllocations() throws SQLException {
        List<Allocation> list=db.getAllocations();
        if(list.isEmpty()) System.out.println("No allocations yet.");
        else list.forEach(System.out::println);
    }
    private static void viewPeople() throws SQLException {
        System.out.println("--- STUDENTS (indexed by ID using HashMap) ---");
        Map<Integer, Student> studentIndex = new HashMap<>();
        for (Student student : db.getStudents()) {
            studentIndex.put(student.getId(), student);
        }
        studentIndex.values().forEach(System.out::println);
        System.out.println("--- MENTORS ---");
        db.getMentors().forEach(System.out::println);
    }
    private static int readInt(String prompt) {
        while(true) {
            System.out.print(prompt);
            String value=IN.nextLine().trim();
            try { return Integer.parseInt(value); }
            catch(NumberFormatException e) { System.out.println("Enter a valid whole number."); }
        }
    }
    private static String readText(String prompt) {
        while(true) {
            System.out.print(prompt);
            String value=IN.nextLine().trim();
            if(!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }
}
