package com.mentorship;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class MatchService {
    private final Database db;
    public MatchService(Database db) { this.db = db; }

    public List<Mentor> findMatches(Student student) throws SQLException {
        return db.getMentors().stream()
                .filter(m -> m.hasExpertise(student.getInterest()))
                .filter(m -> m.getAvailableCapacity() > 0)
                .sorted(Comparator.comparingInt(Mentor::getAvailableCapacity).reversed()
                        .thenComparing(Mentor::getName))
                .toList();
    }

    public int allocate(int studentId, int mentorId) throws SQLException {
        Student student = db.getStudent(studentId);
        Mentor mentor = db.getMentor(mentorId);
        if (student == null) throw new SQLException("Student ID not found.");
        if (mentor == null) throw new SQLException("Mentor ID not found.");
        if (!mentor.hasExpertise(student.getInterest())) throw new SQLException("Mentor expertise does not match the student's subject.");
        if (db.hasActiveAllocation(studentId)) throw new SQLException("This student already has an active mentor.");
        return db.createAllocation(studentId, mentorId, LocalDate.now().toString());
    }
}
