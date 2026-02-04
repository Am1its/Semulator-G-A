package main.java.servlets;


import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("")
public class IndexServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        resp.getWriter().write("""
            <html>
            <head><title>S-Emulator</title></head>
            <body>
                <h1>Welcome to S-Emulator</h1>
                <p>Server is up ✅</p>
            </body>
            </html>
        """);
    }
}


