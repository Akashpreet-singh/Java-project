package com.mentorship;

public class Allocation {
    private final int id;
    private final int studentId;
    private final int mentorId;
    private final String allocationDate;
    private final String status;

    public Allocation(int id, int studentId, int mentorId, String allocationDate, String status) {
        this.id = id; this.studentId = studentId; this.mentorId = mentorId;
        this.allocationDate = allocationDate; this.status = status;
    }
    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getMentorId() { return mentorId; }
    public String getAllocationDate() { return allocationDate; }
    public String getStatus() { return status; }
    @Override public String toString() {
        return "Allocation#" + id + " | student=" + studentId + " | mentor=" + mentorId
                + " | date=" + allocationDate + " | " + status;
    }
}
