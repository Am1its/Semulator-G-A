/*

package main.java.servlets;

import com.google.gson.Gson;
import dto.UserData;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import main.java.managers.UserManager;
import main.java.utils.ServletUtils;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "UsersServlet", urlPatterns = {"/api/users", "/api/users/*"})
public class UsersServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException,IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            UserManager userManager = ServletUtils.getUserManager(getServletContext());
            String path = request.getPathInfo(); // יהיה null כשמבקשים /api/users

            if (path == null || "/".equals(path)) {
                // רשימה מלאה
                List<UserData> users = userManager.getAllUsers();
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write(gson.toJson(users));
            } else {
                // משתמש ספציפי: /api/users/{username}
                String username = path.startsWith("/") ? path.substring(1) : path;
                UserData user = userManager.getAllUsers().getFirst();

                if (user == null) {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().write("{\"error\":\"User not found\"}");
                } else {
                    response.setStatus(HttpServletResponse.SC_OK);
                    response.getWriter().write(gson.toJson(user));
                }
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}

*/
