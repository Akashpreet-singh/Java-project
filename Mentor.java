package com.mentorship;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class Mentor {
    private final int id;
    private final String name;
    private final String expertise;
    private final int capacity;
    private int assignedCount;

    public Mentor(int id, String name, String expertise, int capacity, int assignedCount) {
        this.id = id;
        this.name = name;
        this.expertise = expertise;
        this.capacity = capacity;
        this.assignedCount = assignedCount;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public String getExpertise() { return expertise; }
    public int getAvailableCapacity() { return capacity - assignedCount; }
    public int getAssignedCount() { return assignedCount; }

    public boolean hasExpertise(String subject) {
        String wanted = subject.trim().toLowerCase(Locale.ROOT);
        List<String> subjects = Arrays.stream(expertise.split(","))
                .map(s -> s.trim().toLowerCase(Locale.ROOT)).toList();
        return subjects.contains(wanted);
    }
    public void assignStudent() {
        if (getAvailableCapacity() <= 0) throw new IllegalStateException("Mentor has no available capacity.");
        assignedCount++;
    }
    public void releaseStudent() {
        if (assignedCount > 0) assignedCount--;
    }
    @Override public String toString() {
        return "Mentor{id=" + id + ", name='" + name + "', expertise='" + expertise
                + "', available=" + getAvailableCapacity() + "}";
    }
}
