package main.java.servlets;

import com.google.gson.Gson;
import dto.UserData;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import main.java.managers.UserManager;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "UsersServlet", urlPatterns = {"/api/users", "/api/users/*"})
public class UsersServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            UserManager userManager = UserManager.getInstance();
            String pathInfo = request.getPathInfo(); // יהיה null כשמבקשים /api/users

            if (pathInfo == null || pathInfo.equals("/")) {
                // ✅ GET /api/users → רשימה מלאה של כל המשתמשים
                List<UserData> users = userManager.getAllUsers();
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write(gson.toJson(users));
                System.out.println("✓ Returned " + users.size() + " users");
            } else {
                // ✅ GET /api/users/{username} → משתמש ספציפי
                String username = pathInfo.substring(1); // הסר את ה-/

                // ✅ חפש את המשתמש הנכון
                UserData user = userManager.getAllUsers().stream()
                        .filter(u -> u.getUsername().equals(username))
                        .findFirst()
                        .orElse(null);

                if (user == null) {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "User not found");
                    response.getWriter().write(gson.toJson(error));
                    System.out.println("✗ User not found: " + username);
                } else {
                    response.setStatus(HttpServletResponse.SC_OK);
                    response.getWriter().write(gson.toJson(user));
                    System.out.println("✓ Returned user: " + username +
                            " | Credits: " + user.getCredits());
                }
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            response.getWriter().write(gson.toJson(error));
            System.err.println("ERROR in UsersServlet: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
