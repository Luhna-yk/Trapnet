package com.trapnet.filter;
import com.trapnet.detect.DetectionEngine;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.trapnet.dao.DecoyDAO;
import com.trapnet.dao.HitDAO;
import com.trapnet.model.Decoy;
import com.trapnet.model.Hit;

@WebFilter("/d/*")
public class HitLoggerFilter implements Filter {
    private final DecoyDAO decoyDAO = new DecoyDAO();
    private final HitDAO hitDAO = new HitDAO();
    private final DetectionEngine engine = new DetectionEngine(hitDAO);
    private final com.trapnet.dao.BannedDAO bannedDAO = new com.trapnet.dao.BannedDAO();
    

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        try {
            if (bannedDAO.isBanned(req.getRemoteAddr())) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String info = req.getPathInfo();                       // e.g. "/3fa91c0b2d"
        String slug = (info == null) ? "" : info.replace("/", "");

        Decoy decoy = null;
        try {
            decoy = decoyDAO.findActiveBySlug(slug);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (decoy == null) {                                   // unknown or disabled decoy
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Hit hit = new Hit();
        hit.setDecoyId(decoy.getId());
        hit.setIp(req.getRemoteAddr());
        hit.setUserAgent(trim(req.getHeader("User-Agent"), 255));
        hit.setMethod(req.getMethod());
        hit.setPath(trim(req.getRequestURI(), 255));
        hit.setPayload(trim(buildPayload(req), 2000));
        engine.classify(hit);

        try {
            hitDAO.save(hit);
        } catch (SQLException e) {
            e.printStackTrace();                               // never break the decoy page
        }

        req.setAttribute("decoy", decoy);
        chain.doFilter(request, response);
    }

    private String buildPayload(HttpServletRequest req) {
        StringBuilder sb = new StringBuilder();
        if (req.getQueryString() != null) {
            sb.append("query=").append(req.getQueryString()).append(' ');
        }
        for (Map.Entry<String, String[]> e : req.getParameterMap().entrySet()) {
            sb.append(e.getKey()).append('=').append(String.join(",", e.getValue())).append(' ');
        }
        return sb.toString().trim();
    }

    private String trim(String s, int max) {
        if (s == null) return null;
        return s.length() > max ? s.substring(0, max) : s;
    }
}