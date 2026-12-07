package com.trapnet.servlet;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.trapnet.dao.AuditDAO;
import com.trapnet.dao.BannedDAO;
import com.trapnet.model.User;

@WebServlet("/admin/bans")
public class AdminBansServlet extends HttpServlet {

    private final BannedDAO bannedDAO = new BannedDAO();
    private final AuditDAO auditDAO = new AuditDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("bans", bannedDAO.list());
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load banned IPs.");
        }
        req.getRequestDispatcher("/WEB-INF/admin-bans.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User me = (User) req.getSession().getAttribute("user");
        String action = req.getParameter("action");
        String ip = req.getParameter("ip") == null ? "" : req.getParameter("ip").trim();

        try {
            if (ip.matches("^[0-9a-fA-F:.]{3,45}$")) {
                if ("add".equals(action)) {
                    String reason = req.getParameter("reason") == null ? "" : req.getParameter("reason").trim();
                    if (reason.length() > 100) reason = reason.substring(0, 100);
                    bannedDAO.add(ip, reason);
                    auditDAO.log(me.getId(), "Banned IP " + ip);
                } else if ("remove".equals(action)) {
                    bannedDAO.remove(ip);
                    auditDAO.log(me.getId(), "Unbanned IP " + ip);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        resp.sendRedirect(req.getContextPath() + "/admin/bans");
    }
}