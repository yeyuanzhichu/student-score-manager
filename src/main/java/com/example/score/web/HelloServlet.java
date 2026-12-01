package com.example.score.web;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import java.util.logging.Logger;

/**
 * 实验一用的 Servlet：响应 /hello，演示映射、生命周期、请求参数与 UTF-8 响应。
 */
@WebServlet("/hello")
public class HelloServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(HelloServlet.class.getName());

    @Override
    public void init() {
        LOG.info("HelloServlet init");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LOG.info("HelloServlet service");
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        String name = req.getParameter("name");
        if (name == null || name.isBlank()) {
            name = "同学";
        }
        name = name.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");

        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"UTF-8\">");
        out.println("<title>Hello Servlet</title></head><body>");
        out.println("<h2>你好，" + name + "</h2>");
        out.println("<p>服务器时间：" + new Date() + "</p>");
        out.println("<p>这是 JavaEE8 Servlet 的 /hello 响应。</p>");
        out.println("</body></html>");
    }

    @Override
    public void destroy() {
        LOG.info("HelloServlet destroy");
    }
}
