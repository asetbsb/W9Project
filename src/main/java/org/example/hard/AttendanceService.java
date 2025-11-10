package org.example.hard;

import org.example.model.Group;
import org.example.model.Student;
import org.example.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceService {

    /** Create student using normalized schema (groupId). */
    public void addStudent(String name, int groupId, boolean attended) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO students(name, group_id, attended) VALUES (?, ?, ?)")) {
            ps.setString(1, name);
            ps.setInt(2, groupId);
            ps.setBoolean(3, attended);
            ps.executeUpdate();
        }
    }

    /** List students; when groupId is null → show all. */
    public List<Student> listStudents(Integer groupId) throws SQLException {
        String base = """
            SELECT s.id, s.name, g.name AS group_name, s.attended
            FROM students s
            JOIN groups g ON g.id = s.group_id
            """;
        String order = " ORDER BY s.id DESC";

        List<Student> result = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = (groupId == null)
                     ? c.prepareStatement(base + order)
                     : c.prepareStatement(base + " WHERE s.group_id = ?" + order)) {

            if (groupId != null) ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Student(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("group_name"),
                            rs.getBoolean("attended")
                    ));
                }
            }
        }
        return result;
    }

    /** All groups for filter and add forms. */
    public List<Group> listGroups() throws SQLException {
        List<Group> groups = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id, name FROM groups ORDER BY name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                groups.add(new Group(rs.getInt("id"), rs.getString("name")));
            }
        }
        return groups;
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM students WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
