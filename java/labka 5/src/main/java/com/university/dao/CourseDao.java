package com.university.dao;

import com.university.model.Course;
import com.university.util.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class CourseDao {

    public Course create(Course c) throws SQLException {
        String sql = "INSERT INTO courses (title, description, credits, teacher_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getTitle());
            ps.setString(2, c.getDescription());
            ps.setInt   (3, c.getCredits());
            if (c.getTeacherId() > 0) ps.setInt(4, c.getTeacherId());
            else ps.setNull(4, Types.INTEGER);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) c.setId(keys.getInt(1));
            }
        }
        return c;
    }

    public List<Course> findAll() throws SQLException {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses ORDER BY title";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Course findById(int id) throws SQLException {
        String sql = "SELECT * FROM courses WHERE id = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public boolean update(Course c) throws SQLException {
        String sql = "UPDATE courses SET title=?, description=?, credits=?, teacher_id=? WHERE id=?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getTitle());
            ps.setString(2, c.getDescription());
            ps.setInt   (3, c.getCredits());
            if (c.getTeacherId() > 0) ps.setInt(4, c.getTeacherId());
            else ps.setNull(4, Types.INTEGER);
            ps.setInt(5, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Course> search(String keyword) throws SQLException {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses WHERE title LIKE ? OR description LIKE ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            String p = "%" + keyword + "%";
            ps.setString(1, p); ps.setString(2, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }


    public List<Course> findByTeacher(int teacherId) throws SQLException {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses WHERE teacher_id = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Course mapRow(ResultSet rs) throws SQLException {
        Course c = new Course();
        c.setId         (rs.getInt   ("id"));
        c.setTitle      (rs.getString("title"));
        c.setDescription(rs.getString("description"));
        c.setCredits    (rs.getInt   ("credits"));
        c.setTeacherId  (rs.getInt   ("teacher_id"));
        return c;
    }
}
