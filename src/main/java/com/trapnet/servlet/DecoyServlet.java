package com.trapnet.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.trapnet.dao.DecoyDAO;
import com.trapnet.model.User;

@WebServlet("/app/decoys")
public class DecoyServlet extends HttpServlet {

    private final DecoyDAO decoyDAO = new DecoyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        try {
            req.setAttribute("decoys", decoyDAO.listByUser(user.getId()));
            req.setAttribute("templates", decoyDAO.listTemplates());
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load decoys.");
        }
        req.setAttribute("baseUrl", req.getScheme() + "://" + req.getServerName()
                + ":" + req.getServerPort() + req.getContextPath());
        req.getRequestDispatcher("/WEB-INF/decoys.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        String action = req.getParameter("action");

        try {
            if ("create".equals(action)) {
                String label = req.getParameter("label") == null ? "" : req.getParameter("label").trim();
                int templateId = Integer.parseInt(req.getParameter("templateId"));
                if (!label.isEmpty() && label.length() <= 80) {
                    String slug = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
                    decoyDAO.create(user.getId(), templateId, slug, label);
                }
            } else if ("toggle".equals(action)) {
                decoyDAO.toggle(Integer.parseInt(req.getParameter("id")), user.getId());
            } else if ("delete".equals(action)) {
                decoyDAO.delete(Integer.parseInt(req.getParameter("id")), user.getId());
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
        }
        resp.sendRedirect(req.getContextPath() + "/app/decoys");
    }
}