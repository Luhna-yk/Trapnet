package com.trapnet.servlet;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/app/theme")
public class ThemeServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String mode = "light".equals(req.getParameter("mode")) ? "light" : "dark";   // whitelist
        Cookie c = new Cookie("theme", mode);
        c.setHttpOnly(true);
        c.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        c.setMaxAge(60 * 60 * 24 * 30);      // 30 days
        resp.addCookie(c);
        resp.sendRedirect(req.getContextPath() + "/app/dashboard");
    }
}