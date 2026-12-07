package com.trapnet.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.trapnet.dao.AuditDAO;
import com.trapnet.dao.RuleDAO;
import com.trapnet.model.Rule;
import com.trapnet.model.User;

@WebServlet("/admin/rules")
public class AdminRulesServlet extends HttpServlet {

    private static final List<String> TARGETS = Arrays.asList("PAYLOAD", "USER_AGENT", "PATH");
    private static final List<String> TYPES = Arrays.asList("SQLI", "XSS", "SCANNER", "BRUTE_FORCE");
    private static final List<String> SEVERITIES = Arrays.asList("LOW", "MEDIUM", "HIGH");

    private final RuleDAO ruleDAO = new RuleDAO();
    private final AuditDAO auditDAO = new AuditDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        req.setAttribute("flash", session.getAttribute("flash"));
        session.removeAttribute("flash");
        try {
            req.setAttribute("rules", ruleDAO.listAll());
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("flash", "Could not load rules.");
        }
        req.setAttribute("targets", TARGETS);
        req.setAttribute("types", TYPES);
        req.setAttribute("severities", SEVERITIES);
        req.getRequestDispatcher("/WEB-INF/admin-rules.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User me = (User) req.getSession().getAttribute("user");
        String action = req.getParameter("action");
        String flash = null;

        try {
            if ("create".equals(action)) {
                Rule r = new Rule();
                r.setName(val(req, "name"));
                r.setPattern(val(req, "pattern"));
                r.setTarget(val(req, "target"));
                r.setAttackType(val(req, "attackType"));
                r.setSeverity(val(req, "severity"));

                if (r.getName().isEmpty() || r.getName().length() > 50) {
                    flash = "Name must be 1-50 characters.";
                } else if (r.getPattern().isEmpty() || r.getPattern().length() > 255) {
                    flash = "Pattern must be 1-255 characters.";
                } else if (!TARGETS.contains(r.getTarget()) || !TYPES.contains(r.getAttackType())
                        || !SEVERITIES.contains(r.getSeverity())) {
                    flash = "Invalid option selected.";
                } else {
                    try {
                        Pattern.compile(r.getPattern());      // reject broken regex up front
                        ruleDAO.create(r);
                        auditDAO.log(me.getId(), "Added rule '" + r.getName() + "'");
                        flash = "Rule added.";
                    } catch (PatternSyntaxException e) {
                        flash = "That is not a valid regular expression.";
                    }
                }
            } else if ("toggle".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                ruleDAO.toggle(id);
                auditDAO.log(me.getId(), "Toggled rule #" + id);
            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                ruleDAO.delete(id);
                auditDAO.log(me.getId(), "Deleted rule #" + id);
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            flash = "Something went wrong.";
        }

        if (flash != null) req.getSession().setAttribute("flash", flash);
        resp.sendRedirect(req.getContextPath() + "/admin/rules");
    }

    private String val(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}