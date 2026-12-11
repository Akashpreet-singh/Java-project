package com.mentorship;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** SQLite JDBC persistence layer. The database file is created automatically. */
public class Database {
    private static final String URL = "jdbc:sqlite:mentorship.db";

    public Database() {
        try (Connection con = connect(); Statement st = con.createStatement()) {
            st.executeUpdate("PRAGMA foreign_keys = ON");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS students (" +
                    "id INTEGER PRIMARY KEY, name TEXT NOT NULL, interest TEXT NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS mentors (" +
                    "id INTEGER PRIMARY KEY, name TEXT NOT NULL, expertise TEXT NOT NULL," +
                    "capacity INTEGER NOT NULL CHECK(capacity >= 0)," +
                    "assigned_count INTEGER NOT NULL DEFAULT 0 CHECK(assigned_count >= 0 AND assigned_count <= capacity))");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS allocations (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, student_id INTEGER NOT NULL REFERENCES students(id)," +
                    "mentor_id INTEGER NOT NULL REFERENCES mentors(id), allocation_date TEXT NOT NULL," +
                    "status TEXT NOT NULL DEFAULT 'ACTIVE')");
            st.executeUpdate("CREATE UNIQUE INDEX IF NOT EXISTS one_active_allocation_per_student " +
                    "ON allocations(student_id) WHERE status = 'ACTIVE'");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS sessions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, allocation_id INTEGER NOT NULL REFERENCES allocations(id)," +
                    "session_date TEXT NOT NULL, topic TEXT NOT NULL, completed INTEGER NOT NULL DEFAULT 0)");
        } catch (SQLException e) {
            throw new RuntimeException("Could not initialize database: " + e.getMessage(), e);
        }
    }

    private Connection connect() throws SQLException {
        Connection con = DriverManager.getConnection(URL);
        try (Statement st = con.createStatement()) { st.execute("PRAGMA foreign_keys = ON"); }
        return con;
    }

    public void addStudent(Student s) throws SQLException {
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO students(id,name,interest) VALUES(?,?,?)")) {
            p.setInt(1,s.getId()); p.setString(2,s.getName()); p.setString(3,s.getInterest()); p.executeUpdate();
        }
    }
    public void addMentor(Mentor m) throws SQLException {
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO mentors(id,name,expertise,capacity,assigned_count) VALUES(?,?,?,?,0)")) {
            p.setInt(1,m.getId()); p.setString(2,m.getName()); p.setString(3,m.getExpertise());
            p.setInt(4,m.getAvailableCapacity()); p.executeUpdate();
        }
    }
    public Student getStudent(int id) throws SQLException {
        try (Connection c=connect(); PreparedStatement p=c.prepareStatement("SELECT * FROM students WHERE id=?")) {
            p.setInt(1,id); try(ResultSet r=p.executeQuery()) {
                return r.next() ? new Student(r.getInt("id"),r.getString("name"),r.getString("interest")) : null;
            }
        }
    }
    public Mentor getMentor(int id) throws SQLException {
        try (Connection c=connect(); PreparedStatement p=c.prepareStatement("SELECT * FROM mentors WHERE id=?")) {
            p.setInt(1,id); try(ResultSet r=p.executeQuery()) {
                return r.next() ? new Mentor(r.getInt("id"),r.getString("name"),r.getString("expertise"),
                        r.getInt("capacity"),r.getInt("assigned_count")) : null;
            }
        }
    }
    public List<Student> getStudents() throws SQLException {
        List<Student> out=new ArrayList<>();
        try(Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT * FROM students ORDER BY name")) {
            while(r.next()) out.add(new Student(r.getInt("id"),r.getString("name"),r.getString("interest")));
        } return out;
    }
    public List<Mentor> getMentors() throws SQLException {
        List<Mentor> out=new ArrayList<>();
        try(Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT * FROM mentors ORDER BY name")) {
            while(r.next()) out.add(new Mentor(r.getInt("id"),r.getString("name"),r.getString("expertise"),
                    r.getInt("capacity"),r.getInt("assigned_count")));
        } return out;
    }
    public List<Allocation> getAllocations() throws SQLException {
        List<Allocation> out=new ArrayList<>();
        try(Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT * FROM allocations ORDER BY id DESC")) {
            while(r.next()) out.add(new Allocation(r.getInt("id"),r.getInt("student_id"),r.getInt("mentor_id"),
                    r.getString("allocation_date"),r.getString("status")));
        } return out;
    }
    public boolean hasActiveAllocation(int studentId) throws SQLException {
        try(Connection c=connect(); PreparedStatement p=c.prepareStatement(
                "SELECT 1 FROM allocations WHERE student_id=? AND status='ACTIVE'")) {
            p.setInt(1,studentId); try(ResultSet r=p.executeQuery()){return r.next();}
        }
    }
    public int createAllocation(int studentId, int mentorId, String date) throws SQLException {
        String sql="INSERT INTO allocations(student_id,mentor_id,allocation_date,status) VALUES(?,?,?,'ACTIVE')";
        try(Connection c=connect()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement check=c.prepareStatement("SELECT capacity,assigned_count FROM mentors WHERE id=?")) {
                    check.setInt(1,mentorId);
                    try(ResultSet r=check.executeQuery()) {
                        if(!r.next()) throw new SQLException("Mentor not found.");
                        if(r.getInt("assigned_count") >= r.getInt("capacity")) throw new SQLException("Mentor has no available capacity.");
                    }
                }
                try(PreparedStatement update=c.prepareStatement("UPDATE mentors SET assigned_count=assigned_count+1 WHERE id=?")) {
                    update.setInt(1,mentorId); update.executeUpdate();
                }
                int allocationId;
                try(PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
                    p.setInt(1,studentId); p.setInt(2,mentorId); p.setString(3,date); p.executeUpdate();
                    try(ResultSet keys=p.getGeneratedKeys()) {
                        if(keys.next()) allocationId=keys.getInt(1);
                        else try(Statement st=c.createStatement(); ResultSet rs=st.executeQuery("SELECT last_insert_rowid()")) {
                            rs.next(); allocationId=rs.getInt(1);
                        }
                    }
                }
                c.commit(); return allocationId;
            } catch(Exception e) { c.rollback(); if(e instanceof SQLException se) throw se; throw new SQLException(e); }
        }
    }
    public void addSession(int allocationId,String date,String topic,boolean completed) throws SQLException {
        try(Connection c=connect(); PreparedStatement p=c.prepareStatement(
                "INSERT INTO sessions(allocation_id,session_date,topic,completed) VALUES(?,?,?,?)")) {
            p.setInt(1,allocationId); p.setString(2,date); p.setString(3,topic); p.setInt(4,completed?1:0); p.executeUpdate();
        }
    }
    public List<MentoringSession> getSessions() throws SQLException {
        List<MentoringSession> out=new ArrayList<>();
        try(Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT * FROM sessions ORDER BY id DESC")) {
            while(r.next()) out.add(new MentoringSession(r.getInt("id"),r.getInt("allocation_id"),
                    r.getString("session_date"),r.getString("topic"),r.getInt("completed")==1));
        } return out;
    }
    public int countUnmatchedStudents() throws SQLException {
        try(Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery(
                "SELECT COUNT(*) FROM students s WHERE NOT EXISTS " +
                "(SELECT 1 FROM allocations a WHERE a.student_id=s.id AND a.status='ACTIVE')")) {
            r.next(); return r.getInt(1);
        }
    }
}
