package com.mentorship;

public class MentoringSession {
    private final int id;
    private final int allocationId;
    private final String sessionDate;
    private final String topic;
    private final boolean completed;

    public MentoringSession(int id, int allocationId, String sessionDate, String topic, boolean completed) {
        this.id = id; this.allocationId = allocationId; this.sessionDate = sessionDate;
        this.topic = topic; this.completed = completed;
    }
    public int getId() { return id; }
    public int getAllocationId() { return allocationId; }
    public String getSessionDate() { return sessionDate; }
    public String getTopic() { return topic; }
    public boolean isCompleted() { return completed; }
    @Override public String toString() {
        return "Session#" + id + " | allocation=" + allocationId + " | " + sessionDate
                + " | " + topic + " | " + (completed ? "Completed" : "Pending");
    }
}
