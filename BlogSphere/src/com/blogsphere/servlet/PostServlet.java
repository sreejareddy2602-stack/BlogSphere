package com.blogsphere.servlet;

import com.blogsphere.dao.PostDAO;
import com.blogsphere.model.Post;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/api/posts")
public class PostServlet extends HttpServlet {

    private PostDAO dao = new PostDAO();

    private void setHeaders(HttpServletResponse r) {
        r.setContentType("application/json;charset=UTF-8");
        r.setHeader("Access-Control-Allow-Origin",  "*");
        r.setHeader("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        r.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }

    @Override
    protected void doOptions(HttpServletRequest req,
                             HttpServletResponse res) throws IOException {
        setHeaders(res);
        res.setStatus(200);
    }

    // GET /api/posts          → all posts
    // GET /api/posts?id=5     → one post
    // GET /api/posts?search=x → search
    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse res) throws IOException {
        setHeaders(res);
        PrintWriter out = res.getWriter();
        try {
            String id   = req.getParameter("id");
            String srch = req.getParameter("search");

            if (id != null) {
                Post p = dao.getById(Integer.parseInt(id));
                out.print(p != null ? p.toJson()
                                    : "{\"error\":\"Not found\"}");
            } else if (srch != null) {
                out.print(toArr(dao.search(srch)));
            } else {
                out.print(toArr(dao.getAll()));
            }
        } catch (SQLException e) {
            res.setStatus(500);
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    // POST /api/posts → create new post
    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse res) throws IOException {
        setHeaders(res);
        PrintWriter out = res.getWriter();

        // Read JSON body
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = req.getReader()) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        String body = sb.toString();

        try {
            Post p = new Post();
            p.setUserId(Integer.parseInt(jv(body, "userId")));
            p.setCategory(jv(body, "category"));
            p.setTitle(jv(body, "title"));
            p.setExcerpt(jv(body, "excerpt"));
            p.setContent(jv(body, "content"));
            p.setImgUrl(jv(body, "imgUrl"));

            int newId = dao.create(p);
            res.setStatus(201);
            out.print("{\"success\":true,\"id\":" + newId + "}");
        } catch (SQLException e) {
            res.setStatus(500);
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    // Convert List<Post> to JSON array
    private String toArr(List<Post> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(list.get(i).toJson());
        }
        return sb.append("]").toString();
    }

    // Simple JSON field extractor
    private String jv(String json, String key) {
        String k = "\"" + key + "\":\"";
        int s = json.indexOf(k);
        if (s < 0) {
            k = "\"" + key + "\":";
            s = json.indexOf(k);
            if (s < 0) return "";
            s += k.length();
            int e  = json.indexOf(",", s);
            int e2 = json.indexOf("}", s);
            if (e < 0) e = e2;
            else if (e2 >= 0 && e2 < e) e = e2;
            return e < 0 ? json.substring(s).trim()
                         : json.substring(s, e).trim();
        }
        s += k.length();
        int e = json.indexOf("\"", s);
        return e < 0 ? "" : json.substring(s, e);
    }
}