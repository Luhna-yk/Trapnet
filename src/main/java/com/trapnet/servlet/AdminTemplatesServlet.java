package com.trapnet.servlet;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.trapnet.dao.AuditDAO;
import com.trapnet.dao.TemplateDAO;
import com.trapnet.model.User;

@WebServlet("/admin/templates")
public class AdminTemplatesServlet extends HttpServlet {

    private final TemplateDAO templateDAO = new TemplateDAO();
    private final AuditDAO auditDAO = new AuditDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        req.setAttribute("flash", session.getAttribute("flash"));
        session.removeAttribute("flash");
        try {
            req.setAttribute("templates", templateDAO.listAll());
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("flash", "Could not load templates.");
        }
        req.getRequestDispatcher("/WEB-INF/admin-templates.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User me = (User) req.getSession().getAttribute("user");
        String action = req.getParameter("action");
        String flash = null;

        try {
            if ("create".equals(action) || "update".equals(action)) {
                String name = val(req, "name");
                String html = val(req, "html");
                if (name.isEmpty() || name.length() > 60) {
                    flash = "Name must be 1-60 characters.";
                } else if (html.isEmpty() || html.length() > 5000) {
                    flash = "HTML must be 1-5000 characters.";
                } else if ("create".equals(action)) {
                    templateDAO.create(name, html);
                    auditDAO.log(me.getId(), "Added template '" + name + "'");
                    flash = "Template added.";
                } else {
                    int id = Integer.parseInt(req.getParameter("id"));
                    templateDAO.update(id, name, html);
                    auditDAO.log(me.getId(), "Edited template #" + id);
                    flash = "Template saved.";
                }
            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                try {
                    templateDAO.delete(id);
                    auditDAO.log(me.getId(), "Deleted template #" + id);
                    flash = "Template deleted.";
                } catch (SQLException e) {
                    flash = "Cannot delete: decoys are still using this template.";
                }
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            flash = "Something went wrong.";
        }

        if (flash != null) req.getSession().setAttribute("flash", flash);
        resp.sendRedirect(req.getContextPath() + "/admin/templates");
    }

    private String val(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}