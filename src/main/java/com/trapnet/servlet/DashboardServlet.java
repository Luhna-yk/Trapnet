package com.trapnet.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.trapnet.dao.HitDAO;
import com.trapnet.model.User;

@WebServlet("/app/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final List<String> TYPES =
        Arrays.asList("SQLI", "XSS", "SCANNER", "BRUTE_FORCE", "UNCLASSIFIED");
    private final HitDAO hitDAO = new HitDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");

        String type = req.getParameter("type");
        if (type != null && !TYPES.contains(type)) type = null;   // whitelist the filter

        try {
            Map<String, Integer> byType = hitDAO.countByType(user.getId());
            int total = 0;
            for (int n : byType.values()) total += n;

            req.setAttribute("byType", byType);
            req.setAttribute("perDay", hitDAO.hitsPerDay(user.getId()));
            req.setAttribute("topIps", hitDAO.topAttackers(user.getId()));
            req.setAttribute("recent", hitDAO.recent(user.getId(), type, 20));
            req.setAttribute("totalHits", total);
            req.setAttribute("types", TYPES);
            req.setAttribute("selectedType", type);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load dashboard data.");
        }
        req.getRequestDispatcher("/WEB-INF/dashboard.jsp").forward(req, resp);
    }
}