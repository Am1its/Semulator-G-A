package main.java.servlets;


import com.google.gson.Gson;
import main.java.dto.UserDTO;
import main.java.managers.UserManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Handles users list and credit management for S-Emulator
 * URL mapping: /api/users
 */
public class UsersServlet extends HttpServlet {
    private UserManager userManager;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        userManager = UserManager.getInstance();
        gson = new Gson();
    }

    /**
     * Handles GET requests to fetch all users data
     * Returns: {"success": true, "users": [...], "totalUsers": X}
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            List<UserDTO> users = userManager.getAllUsers();

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", true);
            responseData.put("users", users);
            responseData.put("totalUsers", users.size());

            PrintWriter out = response.getWriter();
            out.print(gson.toJson(responseData));
            out.flush();

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to retrieve users: " + e.getMessage());

            PrintWriter out = response.getWriter();
            out.print(gson.toJson(errorResponse));
            out.flush();
        }
    }

    /**
     * Handles POST requests to add credits to user account
     * Expected JSON: {"username": "user_name", "credits": 500}
     * Returns: {"success": true/false, "message": "..."}
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            // Read request body
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }

            // Parse JSON request
            @SuppressWarnings("unchecked")
            Map<String, Object> requestData = gson.fromJson(sb.toString(), Map.class);
            String username = (String) requestData.get("username");
            Number creditsNumber = (Number) requestData.get("credits");

            if (username == null || creditsNumber == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Username and credits are required");

                PrintWriter out = response.getWriter();
                out.print(gson.toJson(errorResponse));
                out.flush();
                return;
            }

            int credits = creditsNumber.intValue();
            boolean success = userManager.addCredits(username, credits);

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", success);
            responseData.put("message", success ?
                    "Credits added successfully" :
                    "Failed to add credits - user not found or invalid amount");

            if (success) {
                // Return updated user data
                UserDTO updatedUser = userManager.getUser(username);
                responseData.put("user", updatedUser);
            }

            PrintWriter out = response.getWriter();
            out.print(gson.toJson(responseData));
            out.flush();

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Invalid request: " + e.getMessage());

            PrintWriter out = response.getWriter();
            out.print(gson.toJson(errorResponse));
            out.flush();
        }
    }
}