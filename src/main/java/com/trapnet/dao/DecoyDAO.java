package com.trapnet.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.trapnet.model.Decoy;
import com.trapnet.model.Template;
import com.trapnet.util.DBUtil;

public class DecoyDAO {

    public List<Template> listTemplates() throws SQLException {
        List<Template> list = new ArrayList<>();
        String sql = "SELECT id, name FROM templates ORDER BY id";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Template t = new Template();
                t.setId(rs.getInt("id"));
                t.setName(rs.getString("name"));
                list.add(t);
            }
        }
        return list;
    }

    public List<Decoy> listByUser(int userId) throws SQLException {
        List<Decoy> list = new ArrayList<>();
        String sql = "SELECT d.id, d.user_id, d.template_id, t.name AS template_name, "
                   + "d.slug, d.label, d.active, d.created_at "
                   + "FROM decoys d JOIN templates t ON d.template_id = t.id "
                   + "WHERE d.user_id = ? ORDER BY d.created_at DESC";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Decoy d = new Decoy();
                    d.setId(rs.getInt("id"));
                    d.setUserId(rs.getInt("user_id"));
                    d.setTemplateId(rs.getInt("template_id"));
                    d.setTemplateName(rs.getString("template_name"));
                    d.setSlug(rs.getString("slug"));
                    d.setLabel(rs.getString("label"));
                    d.setActive(rs.getBoolean("active"));
                    d.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    public void create(int userId, int templateId, String slug, String label) throws SQLException {
        String sql = "INSERT INTO decoys (user_id, template_id, slug, label) VALUES (?, ?, ?, ?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, templateId);
            ps.setString(3, slug);
            ps.setString(4, label);
            ps.executeUpdate();
        }
    }

    // user_id in the WHERE clause: users can only change their own decoys
    public void toggle(int decoyId, int userId) throws SQLException {
        String sql = "UPDATE decoys SET active = NOT active WHERE id = ? AND user_id = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, decoyId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void delete(int decoyId, int userId) throws SQLException {
        String sql = "DELETE FROM decoys WHERE id = ? AND user_id = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, decoyId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
    public Decoy findActiveBySlug(String slug) throws SQLException {
        String sql = "SELECT d.id, d.user_id, d.template_id, d.slug, d.label, d.active, t.html_body "
                   + "FROM decoys d JOIN templates t ON d.template_id = t.id "
                   + "WHERE d.slug = ? AND d.active = TRUE";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, slug);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Decoy d = new Decoy();
                d.setId(rs.getInt("id"));
                d.setUserId(rs.getInt("user_id"));
                d.setTemplateId(rs.getInt("template_id"));
                d.setSlug(rs.getString("slug"));
                d.setLabel(rs.getString("label"));
                d.setActive(rs.getBoolean("active"));
                d.setHtmlBody(rs.getString("html_body"));
                return d;
            }
        }
    }
}