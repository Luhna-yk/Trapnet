package com.trapnet.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.trapnet.util.DBUtil;

public class BannedDAO {

    public boolean isBanned(String ip) throws SQLException {
        String sql = "SELECT 1 FROM banned_ips WHERE ip = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ip);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<String[]> list() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT ip, reason, banned_at FROM banned_ips ORDER BY banned_at DESC";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[] { rs.getString(1), rs.getString(2), rs.getString(3) });
            }
        }
        return list;
    }

    public void add(String ip, String reason) throws SQLException {
        String sql = "INSERT IGNORE INTO banned_ips (ip, reason) VALUES (?, ?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ip);
            ps.setString(2, reason);
            ps.executeUpdate();
        }
    }

    public void remove(String ip) throws SQLException {
        String sql = "DELETE FROM banned_ips WHERE ip = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ip);
            ps.executeUpdate();
        }
    }
}