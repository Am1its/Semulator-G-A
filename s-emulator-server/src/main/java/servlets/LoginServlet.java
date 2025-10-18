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
import java.util.Map;

/**
 * Handles user login requests for S-Emulator
 * URL mapping: /api/login
 */
public class LoginServlet extends HttpServlet {
    private UserManager userManager;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        userManager = UserManager.getInstance();
        gson = new Gson();
    }

    /**
     * Handles POST requests for user login
     * Expected JSON: {"username": "user_name"}
     * Returns: {"success": true/false, "message": "...", "user": {...}}
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Set response content type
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
            Map<String, String> requestData = gson.fromJson(sb.toString(), Map.class);
            String username = requestData != null ? requestData.get("username") : null;

            // Attempt login
            UserManager.LoginResult loginResult = userManager.loginUser(username);

            // Prepare response
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", loginResult.isSuccess());
            responseData.put("message", loginResult.getMessage());

            if (loginResult.isSuccess()) {
                // Include user data in response
                UserDTO user = userManager.getUser(username);
                responseData.put("user", user);
            }

            // Send response
            PrintWriter out = response.getWriter();
            out.print(gson.toJson(responseData));
            out.flush();

        } catch (Exception e) {
            // Handle errors
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Invalid request: " + e.getMessage());

            PrintWriter out = response.getWriter();
            out.print(gson.toJson(errorResponse));
            out.flush();
        }
    }

    /**
     * Handles GET requests - returns current login service status
     * Returns: {"totalUsers": 0, "message": "Login service is running"}
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> statusResponse = new HashMap<>();
        statusResponse.put("totalUsers", userManager.getUserCount());
        statusResponse.put("message", "Login service is running");

        PrintWriter out = response.getWriter();
        out.print(gson.toJson(statusResponse));
        out.flush();
    }
}