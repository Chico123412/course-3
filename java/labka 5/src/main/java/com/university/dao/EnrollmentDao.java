package com.university.dao;

import com.university.model.Enrollment;
import com.university.util.ConnectionManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class EnrollmentDao {

    public Enrollment create(Enrollment e) throws SQLException {
        String sql = "INSERT INTO enrollments (student_id, course_id, grade) VALUES (?, ?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getStudentId());
            ps.setInt(2, e.getCourseId());
            if (e.getGrade() != null) ps.setBigDecimal(3, e.getGrade());
            else ps.setNull(3, Types.DECIMAL);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) e.setId(keys.getInt(1));
            }
        }
        return e;
    }

    public List<Enrollment> findAll() throws SQLException {
        List<Enrollment> list = new ArrayList<>();
        String sql = "SELECT * FROM enrollments ORDER BY id";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Enrollment findById(int id) throws SQLException {
        String sql = "SELECT * FROM enrollments WHERE id = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public boolean updateGrade(int id, BigDecimal grade) throws SQLException {
        String sql = "UPDATE enrollments SET grade = ? WHERE id = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setBigDecimal(1, grade);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM enrollments WHERE id = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }


    public void printStudentCoursesWithMeta(int studentId) throws SQLException {
        String sql = """
                SELECT s.first_name, s.last_name,
                       c.title AS course_title, c.credits,
                       e.grade, e.enrolled_at
                FROM enrollments e
                JOIN students s ON s.id = e.student_id
                JOIN courses  c ON c.id = e.course_id
                WHERE e.student_id = ?
                """;
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {


                ResultSetMetaData meta = rs.getMetaData();
                int cols = meta.getColumnCount();
                System.out.println("\n── ResultSetMetaData для JOIN-запиту ──");
                for (int i = 1; i <= cols; i++) {
                    System.out.printf("  [%d] %-15s  тип: %-10s  таблиця: %s%n",
                            i,
                            meta.getColumnLabel(i),
                            meta.getColumnTypeName(i),
                            meta.getTableName(i));
                }
                System.out.println();


                System.out.printf("%-15s %-15s %-20s %-8s %-6s%n",
                        "Ім'я", "Прізвище", "Курс", "Кредити", "Оцінка");
                System.out.println("-".repeat(70));
                while (rs.next()) {
                    System.out.printf("%-15s %-15s %-20s %-8d %-6s%n",
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("course_title"),
                            rs.getInt("credits"),
                            rs.getBigDecimal("grade") != null
                                    ? rs.getBigDecimal("grade").toString() : "—");
                }
            }
        }
    }

    private Enrollment mapRow(ResultSet rs) throws SQLException {
        Enrollment e = new Enrollment();
        e.setId       (rs.getInt("id"));
        e.setStudentId(rs.getInt("student_id"));
        e.setCourseId (rs.getInt("course_id"));
        BigDecimal g = rs.getBigDecimal("grade");
        e.setGrade(g);
        Date d = rs.getDate("enrolled_at");
        if (d != null) e.setEnrolledAt(d.toLocalDate());
        return e;
    }
}
