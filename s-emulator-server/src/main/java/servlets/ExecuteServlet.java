package main.java.servlets;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import all.logic.Engine;
import main.java.utils.ServletUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "ExecuteServlet", urlPatterns = {"/api/execute"})
public class ExecuteServlet extends HttpServlet {

    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> responseData = new HashMap<>();

        try {
            // Parse request
            String requestBody = request.getReader().lines()
                    .reduce("", (accumulator, actual) -> accumulator + actual);

            @SuppressWarnings("unchecked")
            Map<String, String> requestData = gson.fromJson(requestBody, Map.class);

            String username = requestData.get("username");
            String name = requestData.get("name");
            String type = requestData.get("type"); // "PROGRAM" or "FUNCTION"

            // Validation
            if (username == null || name == null || type == null) {
                responseData.put("success", false);
                responseData.put("message", "Missing required parameters");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            // Get Engine
            Engine engine = ServletUtils.getEngine(getServletContext());

            // Execute
            int result;
            if ("PROGRAM".equalsIgnoreCase(type)) {
                //result = engine.executeProgram(username, name);
            } else if ("FUNCTION".equalsIgnoreCase(type)) {
                //result = engine.executeFunction(username, name);
            } else {
                responseData.put("success", false);
                responseData.put("message", "Invalid execution type: " + type);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            responseData.put("success", true);
            //responseData.put("result", result);
            responseData.put("message", "Execution completed successfully");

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
