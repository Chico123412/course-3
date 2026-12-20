package com.university.dao;

import com.university.model.Teacher;
import com.university.util.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class TeacherDao {

    public Teacher create(Teacher t) throws SQLException {
        String sql = "INSERT INTO teachers (first_name, last_name, email, department) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getFirstName());
            ps.setString(2, t.getLastName());
            ps.setString(3, t.getEmail());
            ps.setString(4, t.getDepartment());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) t.setId(keys.getInt(1));
            }
        }
        return t;
    }

    public List<Teacher> findAll() throws SQLException {
        List<Teacher> list = new ArrayList<>();
        String sql = "SELECT * FROM teachers ORDER BY last_name";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Teacher findById(int id) throws SQLException {
        String sql = "SELECT * FROM teachers WHERE id = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public boolean update(Teacher t) throws SQLException {
        String sql = "UPDATE teachers SET first_name=?, last_name=?, email=?, department=? WHERE id=?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, t.getFirstName());
            ps.setString(2, t.getLastName());
            ps.setString(3, t.getEmail());
            ps.setString(4, t.getDepartment());
            ps.setInt   (5, t.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM teachers WHERE id = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Teacher> search(String keyword) throws SQLException {
        List<Teacher> list = new ArrayList<>();
        String sql = "SELECT * FROM teachers WHERE first_name LIKE ? OR last_name LIKE ? OR department LIKE ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            String p = "%" + keyword + "%";
            ps.setString(1, p); ps.setString(2, p); ps.setString(3, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Teacher mapRow(ResultSet rs) throws SQLException {
        Teacher t = new Teacher();
        t.setId        (rs.getInt   ("id"));
        t.setFirstName (rs.getString("first_name"));
        t.setLastName  (rs.getString("last_name"));
        t.setEmail     (rs.getString("email"));
        t.setDepartment(rs.getString("department"));
        return t;
    }
}
