package main.java.servlets;

import com.google.gson.Gson;
import main.java.dto.UserDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import main.java.managers.UserManager;
import main.java.utils.ServletUtils;

import java.io.IOException;
import java.util.Map;

@WebServlet(name = "AddCreditsServlet", urlPatterns = "/api/credits")
public class AddCreditsServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        Gson gson = new Gson();
        UserManager userManager = ServletUtils.getUserManager(getServletContext());

        try {
            // קריאת הבקשה מ-Client
            Map<String, Object> requestData = gson.fromJson(request.getReader(), Map.class);
            String username = (String) requestData.get("username");
            double creditsDouble = (Double) requestData.get("credits");
            int credits = (int) creditsDouble;

            if (username == null || credits <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(Map.of(
                        "success", false,
                        "message", "Username and positive credits amount are required"
                )));
                return;
            }

            UserDTO user = userManager.getUser(username);
            if (user == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write(gson.toJson(Map.of(
                        "success", false,
                        "message", "User not found"
                )));
                return;
            }

            user.addCredits(credits);
            response.getWriter().write(gson.toJson(Map.of(
                    "success", true,
                    "username", username,
                    "totalCredits", user.getAvailableCredits()
            )));

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(Map.of(
                    "success", false,
                    "message", "Error: " + e.getMessage()
            )));
        }
    }
}
