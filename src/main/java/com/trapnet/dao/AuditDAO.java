package com.trapnet.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.trapnet.util.DBUtil;

public class AuditDAO {

    public void log(int userId, String action) {
        String sql = "INSERT INTO audit_log (user_id, action) VALUES (?, ?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, action.length() > 200 ? action.substring(0, 200) : action);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();     // auditing must never break the request
        }
    }

    public List<String[]> recent(int limit) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT a.ts, COALESCE(u.username, '(deleted)'), a.action "
                   + "FROM audit_log a LEFT JOIN users u ON a.user_id = u.id "
                   + "ORDER BY a.id DESC LIMIT ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[] { rs.getString(1), rs.getString(2), rs.getString(3) });
                }
            }
        }
        return list;
    }
}