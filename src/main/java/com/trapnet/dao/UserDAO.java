package com.trapnet.dao;
import java.sql.Timestamp;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.trapnet.model.User;
import com.trapnet.util.DBUtil;

public class UserDAO {

    public boolean exists(String username, String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? OR email = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void create(User u) throws SQLException {
        String sql = "INSERT INTO users (username, email, password_hash) VALUES (?, ?, ?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPasswordHash());
            ps.executeUpdate();
        }
    }

public User findByUsername(String username) throws SQLException {
    String sql = "SELECT id, username, email, password_hash, role, failed_attempts, locked_until "
               + "FROM users WHERE username = ?";
    try (Connection c = DBUtil.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, username);
        try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) return null;
            User u = new User();
            u.setId(rs.getInt("id"));
            u.setUsername(rs.getString("username"));
            u.setEmail(rs.getString("email"));
            u.setPasswordHash(rs.getString("password_hash"));
            u.setRole(rs.getString("role"));
            u.setFailedAttempts(rs.getInt("failed_attempts"));
            u.setLockedUntil(rs.getTimestamp("locked_until"));
            return u;
        }
    }
}

public void updateFailures(int userId, int attempts, Timestamp lockedUntil) throws SQLException {
    String sql = "UPDATE users SET failed_attempts = ?, locked_until = ? WHERE id = ?";
    try (Connection c = DBUtil.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setInt(1, attempts);
        ps.setTimestamp(2, lockedUntil);
        ps.setInt(3, userId);
        ps.executeUpdate();
    }
}
public List<User> listAll() throws SQLException {
    List<User> list = new ArrayList<>();
    String sql = "SELECT id, username, email, role, failed_attempts, locked_until FROM users ORDER BY id";
    try (Connection c = DBUtil.getConnection();
         PreparedStatement ps = c.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            User u = new User();
            u.setId(rs.getInt("id"));
            u.setUsername(rs.getString("username"));
            u.setEmail(rs.getString("email"));
            u.setRole(rs.getString("role"));
            u.setFailedAttempts(rs.getInt("failed_attempts"));
            u.setLockedUntil(rs.getTimestamp("locked_until"));
            list.add(u);
        }
    }
    return list;
}

public void setRole(int id, String role) throws SQLException {
    String sql = "UPDATE users SET role = ? WHERE id = ?";
    try (Connection c = DBUtil.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, role);
        ps.setInt(2, id);
        ps.executeUpdate();
    }
}

public void delete(int id) throws SQLException {
    String sql = "DELETE FROM users WHERE id = ?";
    try (Connection c = DBUtil.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setInt(1, id);
        ps.executeUpdate();
    }
}
}