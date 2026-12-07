package com.trapnet.servlet;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.trapnet.model.Decoy;

@WebServlet("/d/*")
public class PublicDecoyServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        render(req, resp, false);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        render(req, resp, true);
    }

    private void render(HttpServletRequest req, HttpServletResponse resp, boolean failed)
            throws IOException {
        Decoy decoy = (Decoy) req.getAttribute("decoy");     // set by HitLoggerFilter
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Login</title>"
                + "<style>body{font-family:Arial;background:#f1f5f9;display:flex;justify-content:center;"
                + "padding-top:80px}div{background:white;padding:30px;border-radius:8px;width:300px}"
                + "input{width:100%;padding:8px;margin:6px 0;box-sizing:border-box}"
                + "button{padding:8px 16px}.e{color:#b91c1c}</style></head><body><div>");
        if (failed) {
            out.println("<p class='e'>Invalid credentials.</p>");
        }
        out.println(decoy.getHtmlBody());
        out.println("</div></body></html>");
    }
}