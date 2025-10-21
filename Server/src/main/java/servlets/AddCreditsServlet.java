package main.java.servlets;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import main.java.managers.UserManager;
import main.java.utils.ServletUtils;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "AddCreditsServlet", urlPatterns = {"/api/credits/add"})
public class AddCreditsServlet extends HttpServlet {

    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> responseData = new HashMap<>();

        try {
            String requestBody = request.getReader().lines()
                    .reduce("", (accumulator, actual) -> accumulator + actual);

            @SuppressWarnings("unchecked")
            Map<String, Object> requestData = gson.fromJson(requestBody, Map.class);

            String username = (String) requestData.get("username");
            Number amountNum = (Number) requestData.get("amount");

            if (username == null || amountNum == null) {
                responseData.put("success", false);
                responseData.put("message", "Missing required parameters");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            int amount = amountNum.intValue();

            if (amount <= 0) {
                responseData.put("success", false);
                responseData.put("message", "Amount must be positive");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            UserManager userManager = ServletUtils.getUserManager(getServletContext());
            userManager.addCredits(username, amount);

            responseData.put("success", true);
            responseData.put("message", "Credits added successfully");
            responseData.put("newCredits", userManager.getUserCredits(username));

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(responseData));

        } catch (Exception e) {
            responseData.put("success", false);
            responseData.put("message", e.getMessage());
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(responseData));
        }
    }
}
