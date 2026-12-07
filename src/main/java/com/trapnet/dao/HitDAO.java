package com.trapnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.trapnet.model.Hit;
import com.trapnet.util.DBUtil;
import java.sql.CallableStatement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HitDAO {

    public void save(Hit h) throws SQLException {
        String sql = "INSERT INTO hits (decoy_id, ip, user_agent, method, path, payload, attack_type, severity) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, h.getDecoyId());
            ps.setString(2, h.getIp());
            ps.setString(3, h.getUserAgent());
            ps.setString(4, h.getMethod());
            ps.setString(5, h.getPath());
            ps.setString(6, h.getPayload());
            ps.setString(7, h.getAttackType());
            ps.setString(8, h.getSeverity());
            ps.executeUpdate();
        }
    }
    public int countRecentPosts(String ip, int decoyId, int seconds) throws SQLException {
        String sql = "SELECT COUNT(*) FROM hits WHERE ip = ? AND decoy_id = ? "
                   + "AND method = 'POST' AND hit_time > (NOW() - INTERVAL ? SECOND)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ip);
            ps.setInt(2, decoyId);
            ps.setInt(3, seconds);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
  
    }
    public Map<String, Integer> countByType(int userId) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT h.attack_type, COUNT(*) FROM hits h "
                   + "JOIN decoys d ON h.decoy_id = d.id "
                   + "WHERE d.user_id = ? GROUP BY h.attack_type ORDER BY COUNT(*) DESC";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), rs.getInt(2));
            }
        }
        return map;
    }

    public Map<String, Integer> hitsPerDay(int userId) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT DATE(h.hit_time) AS day, COUNT(*) FROM hits h "
                   + "JOIN decoys d ON h.decoy_id = d.id "
                   + "WHERE d.user_id = ? AND h.hit_time >= (NOW() - INTERVAL 7 DAY) "
                   + "GROUP BY DATE(h.hit_time) ORDER BY day";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), rs.getInt(2));
            }
        }
        return map;
    }

    public List<String[]> topAttackers(int userId) throws SQLException {
        List<String[]> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             CallableStatement cs = c.prepareCall("{CALL top_attackers(?)}")) {
            cs.setInt(1, userId);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[] { rs.getString("ip"), String.valueOf(rs.getInt("total")) });
                }
            }
        }
        return list;
    }

    public List<Hit> recent(int userId, String type, int limit) throws SQLException {
        List<Hit> list = new ArrayList<>();
        String sql = "SELECT h.id, h.ip, h.method, h.path, h.payload, h.attack_type, h.severity, "
                   + "h.hit_time, d.label FROM hits h JOIN decoys d ON h.decoy_id = d.id "
                   + "WHERE d.user_id = ? "
                   + (type != null ? "AND h.attack_type = ? " : "")
                   + "ORDER BY h.id DESC LIMIT ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            ps.setInt(i++, userId);
            if (type != null) ps.setString(i++, type);
            ps.setInt(i, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Hit h = new Hit();
                    h.setId(rs.getLong("id"));
                    h.setIp(rs.getString("ip"));
                    h.setMethod(rs.getString("method"));
                    h.setPath(rs.getString("path"));
                    h.setPayload(rs.getString("payload"));
                    h.setAttackType(rs.getString("attack_type"));
                    h.setSeverity(rs.getString("severity"));
                    h.setHitTime(rs.getTimestamp("hit_time"));
                    h.setDecoyLabel(rs.getString("label"));
                    list.add(h);
                }
            }
        }
        return list;
    }
}
