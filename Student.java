package com.mentorship;

public class Student {
    private final int id;
    private final String name;
    private final String interest;

    public Student(int id, String name, String interest) {
        this.id = id;
        this.name = name;
        this.interest = interest;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public String getInterest() { return interest; }

    @Override public String toString() {
        return "Student{id=" + id + ", name='" + name + "', interest='" + interest + "'}";
    }
}
