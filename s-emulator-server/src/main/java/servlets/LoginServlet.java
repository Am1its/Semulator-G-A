package main.java.servlets;

import com.google.gson.Gson;
import dto.LoginResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import main.java.managers.UserManager;
import main.java.utils.ServletUtils;


import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "LoginServlet", urlPatterns = {"/api/login"})

public class LoginServlet extends HttpServlet {

    private UserManager userManager = UserManager.getInstance();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            String requestBody = request.getReader().lines()
                    .reduce("", (accumulator, actual) -> accumulator + actual);

            @SuppressWarnings("unchecked")
            Map<String, String> requestData = gson.fromJson(requestBody, Map.class);

            String username = requestData.get("username");

            if (username == null || username.trim().isEmpty()) {
                LoginResponse loginResponse = new LoginResponse(false, "Username cannot be empty",username);
                response.getWriter().write(gson.toJson(loginResponse));
                return;
            }

            userManager = ServletUtils.getUserManager(getServletContext());

            boolean success = userManager.addUser(username);
            String message = success ? "Login successful" : "Username already exists";

            LoginResponse loginResponse = new LoginResponse(success, message, username);
            response.getWriter().write(gson.toJson(loginResponse));

        } catch (Exception e) {
            LoginResponse loginResponse = new LoginResponse(false, "Server error: " + e.getMessage(),"");// check
            response.getWriter().write(gson.toJson(loginResponse));
        }
    }


    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        userManager = ServletUtils.getUserManager(getServletContext());

        Map<String, Object> statusResponse = new HashMap<>();
        statusResponse.put("total Users",userManager.getUserCount());
        statusResponse.put("message", "Login service is running");

        PrintWriter out = response.getWriter();
        out.print(gson.toJson(statusResponse));
        out.flush();
    }

}



