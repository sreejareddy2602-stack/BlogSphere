package com.blogsphere.servlet;

import com.blogsphere.dao.UserDAO;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.sql.SQLException;

@WebServlet("/api/auth")
public class AuthServlet extends HttpServlet {

    private UserDAO dao = new UserDAO();

    private void setHeaders(HttpServletResponse r) {
        r.setContentType("application/json;charset=UTF-8");
        r.setHeader("Access-Control-Allow-Origin",  "*");
        r.setHeader("Access-Control-Allow-Methods", "POST,OPTIONS");
        r.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }

    @Override
    protected void doOptions(HttpServletRequest req,
                             HttpServletResponse res) throws IOException {
        setHeaders(res);
        res.setStatus(200);
    }

    // POST /api/auth?action=login
    // POST /api/auth?action=register
    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse res) throws IOException {
        setHeaders(res);
        PrintWriter out = res.getWriter();
        String action = req.getParameter("action");

        // Read JSON body
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = req.getReader()) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        String body = sb.toString();

        try {
            if ("login".equals(action)) {

                String email = jv(body, "email");
                String pass  = jv(body, "password");
                String result = dao.login(email, pass);

                if (result != null) {
                    res.setStatus(200);
                    out.print(result);
                } else {
                    res.setStatus(401);
                    out.print("{\"error\":\"Wrong email or password\"}");
                }

            } else if ("register".equals(action)) {

                String name  = jv(body, "name");
                String email = jv(body, "email");
                String pass  = jv(body, "password");
                int id = dao.register(name, email, pass);

                if (id == -1) {
                    res.setStatus(409);
                    out.print("{\"error\":\"Email already registered\"}");
                } else {
                    res.setStatus(201);
                    out.print("{\"id\":" + id +
                        ",\"name\":\"" + name.replace("\"", "\\\"") +
                        "\",\"email\":\"" + email + "\"}");
                }

            } else {
                res.setStatus(400);
                out.print("{\"error\":\"Use ?action=login or ?action=register\"}");
            }

        } catch (SQLException e) {
            res.setStatus(500);
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    // Simple JSON field extractor
    private String jv(String json, String key) {
        String k = "\"" + key + "\":\"";
        int s = json.indexOf(k);
        if (s < 0) return "";
        s += k.length();
        int e = json.indexOf("\"", s);
        return e < 0 ? "" : json.substring(s, e);
    }
}