package com.trapnet.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.trapnet.model.Rule;
import com.trapnet.util.DBUtil;

public class RuleDAO {

    private static final String COLS = "SELECT id, name, pattern, target, attack_type, severity, enabled FROM rules ";

    private List<Rule> query(String sql) throws SQLException {
        List<Rule> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Rule r = new Rule();
                r.setId(rs.getInt("id"));
                r.setName(rs.getString("name"));
                r.setPattern(rs.getString("pattern"));
                r.setTarget(rs.getString("target"));
                r.setAttackType(rs.getString("attack_type"));
                r.setSeverity(rs.getString("severity"));
                r.setEnabled(rs.getBoolean("enabled"));
                list.add(r);
            }
        }
        return list;
    }

    public List<Rule> listAll() throws SQLException {
        return query(COLS + "ORDER BY id");
    }

    public List<Rule> listEnabled() throws SQLException {
        return query(COLS + "WHERE enabled = TRUE ORDER BY id");
    }

    public void create(Rule r) throws SQLException {
        String sql = "INSERT INTO rules (name, pattern, target, attack_type, severity) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getName());
            ps.setString(2, r.getPattern());
            ps.setString(3, r.getTarget());
            ps.setString(4, r.getAttackType());
            ps.setString(5, r.getSeverity());
            ps.executeUpdate();
        }
    }

    public void toggle(int id) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE rules SET enabled = NOT enabled WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM rules WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}