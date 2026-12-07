package com.trapnet.servlet;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.mindrot.jbcrypt.BCrypt;

import com.trapnet.dao.UserDAO;
import com.trapnet.model.User;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username") == null ? "" : req.getParameter("username").trim();
        String email = req.getParameter("email") == null ? "" : req.getParameter("email").trim();
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");

        String error = null;
        if (!username.matches("^[A-Za-z0-9_]{3,30}$")) {
            error = "Username must be 3-30 letters, numbers or underscores.";
        } else if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            error = "Enter a valid email address.";
        } else if (password.length() < 8) {
            error = "Password must be at least 8 characters.";
        }

        try {
            if (error == null && userDAO.exists(username, email)) {
                error = "Username or email is already registered.";
            }
            if (error == null) {
                User u = new User();
                u.setUsername(username);
                u.setEmail(email);
                u.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt(12)));
                userDAO.create(u);
                resp.sendRedirect(req.getContextPath() + "/register?success=1");
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            error = "Something went wrong. Please try again.";
        }

        req.setAttribute("error", error);
        req.setAttribute("username", username);
        req.setAttribute("email", email);
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }
}