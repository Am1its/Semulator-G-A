package main.java.servlets; // ← שנה את ה-package

import com.google.gson.Gson;
import dto.*;
import main.java.managers.UserManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;  // ← הוסף את זה!
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "LoginServlet", urlPatterns = "/api/login") // ← הוסף את זה!
public class LoginServlet extends HttpServlet {

    private UserManager userManager;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        userManager = UserManager.getInstance();
        gson = new Gson();
    }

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
                UserData user = userManager.getUser(username);
                responseData.put("user", user);
            }

            // Send response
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
