package org.example.easy;

import org.example.model.Student;
import org.example.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceService {

    // find or create a group and return its id
    private int ensureGroupId(Connection c, String groupName) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM groups WHERE name = ?")) {
            ps.setString(1, groupName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO groups(name) VALUES (?) RETURNING id")) {
            ps.setString(1, groupName);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void addStudent(String name, String groupName, boolean attended) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            int groupId = ensureGroupId(c, groupName);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO students(name, group_id, attended) VALUES (?, ?, ?)")) {
                ps.setString(1, name);
                ps.setInt(2, groupId);
                ps.setBoolean(3, attended);
                ps.executeUpdate();
            }
        }
    }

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

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM students WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
