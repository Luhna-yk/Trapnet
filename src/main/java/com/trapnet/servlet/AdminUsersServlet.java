
package com.trapnet.servlet;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.trapnet.dao.AuditDAO;
import com.trapnet.dao.UserDAO;
import com.trapnet.model.User;

@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final AuditDAO auditDAO = new AuditDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("users", userDAO.listAll());
            req.setAttribute("audit", auditDAO.recent(15));
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load users.");
        }
        req.getRequestDispatcher("/WEB-INF/admin-users.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User me = (User) req.getSession().getAttribute("user");
        String action = req.getParameter("action");

        try {
            int id = Integer.parseInt(req.getParameter("id"));
            boolean self = (id == me.getId());      

            if ("role".equals(action) && !self) {
                String role = "ADMIN".equals(req.getParameter("role")) ? "ADMIN" : "USER";
                userDAO.setRole(id, role);
                auditDAO.log(me.getId(), "Set user #" + id + " role to " + role);
            } else if ("unlock".equals(action)) {
                userDAO.updateFailures(id, 0, null);
                auditDAO.log(me.getId(), "Unlocked user #" + id);
            } else if ("delete".equals(action) && !self) {
                userDAO.delete(id);
                auditDAO.log(me.getId(), "Deleted user #" + id);
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
        }
        resp.sendRedirect(req.getContextPath() + "/admin/users");
    }
}