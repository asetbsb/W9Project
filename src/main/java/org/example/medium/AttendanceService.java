package org.example.medium;

import org.example.model.Student;
import org.example.model.Group;
import org.example.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceService {

    /** Save a student using a groupId (normalized schema) */
    public void addStudent(String name, int groupId, boolean attended) throws SQLException {
        String sql = "INSERT INTO students(name, group_id, attended) VALUES (?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, groupId);
            ps.setBoolean(3, attended);
            ps.executeUpdate();
        }
    }

    /** List students with the resolved group name */
    public List<Student> listStudents() throws SQLException {
        String sql = """
            SELECT s.id, s.name, g.name AS group_name, s.attended
            FROM students s
            JOIN groups g ON g.id = s.group_id
            ORDER BY s.id DESC
            """;

        List<Student> result = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("group_name"),
                        rs.getBoolean("attended")
                ));
            }
        }
        return result;
    }

    /** List all groups for the <select> in the form */
    public List<Group> listGroups() throws SQLException {
        String sql = "SELECT id, name FROM groups ORDER BY name";
        List<Group> groups = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                groups.add(new Group(rs.getInt("id"), rs.getString("name")));
            }
        }
        return groups;
    }

    /** Optional: keep delete as before */
    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM students WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
