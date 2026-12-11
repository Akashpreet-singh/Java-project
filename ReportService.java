package com.mentorship;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

public class ReportService {
    private final Database db;
    public ReportService(Database db) { this.db=db; }

    public void printReports() throws SQLException {
        List<Mentor> mentors=db.getMentors();
        System.out.println("\\n--- MENTOR WORKLOAD (sorted by name) ---");
        mentors.stream().sorted(Comparator.comparing(Mentor::getName))
                .forEach(m -> System.out.printf("%s (ID %d): %d assigned, %d places free%n",
                        m.getName(),m.getId(),m.getAssignedCount(),m.getAvailableCapacity()));
        List<MentoringSession> sessions=db.getSessions();
        long completed=sessions.stream().filter(MentoringSession::isCompleted).count();
        System.out.println("\\n--- SESSION PROGRESS ---");
        System.out.println("Total sessions: "+sessions.size());
        System.out.println("Completed: "+completed);
        System.out.println("Pending: "+(sessions.size()-completed));
        System.out.println("\\nUnmatched students: "+db.countUnmatchedStudents());
    }
}
