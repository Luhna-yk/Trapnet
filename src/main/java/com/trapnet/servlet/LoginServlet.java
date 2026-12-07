package com.trapnet.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.mindrot.jbcrypt.BCrypt;

import com.trapnet.dao.UserDAO;
import com.trapnet.model.User;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_MILLIS = 5 * 60 * 1000;
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username") == null ? "" : req.getParameter("username").trim();
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");
        String error = "Invalid username or password.";

        try {
            User u = userDAO.findByUsername(username);
            long now = System.currentTimeMillis();

            if (u != null && u.getLockedUntil() != null && u.getLockedUntil().getTime() > now) {
                error = "Account locked. Try again in a few minutes.";
            } else if (u != null && BCrypt.checkpw(password, u.getPasswordHash())) {
                userDAO.updateFailures(u.getId(), 0, null);

                HttpSession old = req.getSession(false);
                if (old != null) old.invalidate();          
                HttpSession session = req.getSession(true);
                session.setAttribute("user", u);
                session.setMaxInactiveInterval(15 * 60);    

                resp.sendRedirect(req.getContextPath() + "/app/dashboard");
                return;
            } else if (u != null) {
                int attempts = u.getFailedAttempts() + 1;
                Timestamp lock = null;
                if (attempts >= MAX_ATTEMPTS) {
                    lock = new Timestamp(now + LOCK_MILLIS);
                    attempts = 0;
                    error = "Too many failed attempts. Account locked for 5 minutes.";
                }
                userDAO.updateFailures(u.getId(), attempts, lock);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            error = "Something went wrong. Please try again.";
        }

        req.setAttribute("error", error);
        req.setAttribute("username", username);
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }
}