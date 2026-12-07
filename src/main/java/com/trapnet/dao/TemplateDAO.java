package com.trapnet.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.trapnet.model.Template;
import com.trapnet.util.DBUtil;

public class TemplateDAO {

    public List<Template> listAll() throws SQLException {
        List<Template> list = new ArrayList<>();
        String sql = "SELECT id, name, html_body FROM templates ORDER BY id";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Template t = new Template();
                t.setId(rs.getInt("id"));
                t.setName(rs.getString("name"));
                t.setHtmlBody(rs.getString("html_body"));
                list.add(t);
            }
        }
        return list;
    }

    public void create(String name, String html) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO templates (name, html_body) VALUES (?, ?)")) {
            ps.setString(1, name);
            ps.setString(2, html);
            ps.executeUpdate();
        }
    }

    public void update(int id, String name, String html) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE templates SET name = ?, html_body = ? WHERE id = ?")) {
            ps.setString(1, name);
            ps.setString(2, html);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM templates WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}