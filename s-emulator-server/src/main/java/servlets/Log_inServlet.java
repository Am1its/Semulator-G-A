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

@WebServlet(name = "Log_inServlet", urlPatterns = {"/api/log_in"})

public class Log_inServlet extends HttpServlet {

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


 /* @Override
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
   }*/
