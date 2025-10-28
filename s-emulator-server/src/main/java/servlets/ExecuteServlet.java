package main.java.servlets;

import com.google.gson.Gson;
import dto.UserData;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import all.logic.Engine;
import main.java.utils.ServletUtils;
import main.java.managers.UserManager;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "ExecuteServlet", urlPatterns = {"/api/execute"})
public class ExecuteServlet extends HttpServlet {

    private final Gson gson = new Gson();
    private static final int CREDIT_COST_PER_EXECUTION = 5;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        // request will give - execute Results (Cycles, Y Result , credits spend) and Variable state - will send with the architure option

    /*    Map<String, Object> responseData = new HashMap<>();

        try {
            // ==================== PARSE REQUEST ====================
            String requestBody = request.getReader().lines()
                    .reduce("", (accumulator, actual) -> accumulator + actual);

            @SuppressWarnings("unchecked")
            Map<String, String> requestData = gson.fromJson(requestBody, Map.class);

            String username = requestData.get("username");
            String name = requestData.get("name");
            String type = requestData.get("type"); // "PROGRAM" or "FUNCTION"

            // ==================== VALIDATION ====================
            if (username == null || name == null || type == null) {
                responseData.put("success", false);
                responseData.put("message", "Missing required parameters");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            // ==================== CHECK CREDITS ✅ ====================
            UserManager userMgr = UserManager.getInstance();
            UserData user = userMgr.getUserByUsername(username);

            if (user == null) {
                responseData.put("success", false);
                responseData.put("message", "User not found");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            // ✅ בדוק אם יש מספיק קרדיטים
            if (user.getCredits() < CREDIT_COST_PER_EXECUTION) {
                responseData.put("success", false);
                responseData.put("message", "Insufficient credits. Need " + CREDIT_COST_PER_EXECUTION +
                        ", have " + user.getCredits());
                responseData.put("creditsNeeded", CREDIT_COST_PER_EXECUTION);
                responseData.put("creditsAvailable", user.getCredits());
                response.setStatus(HttpServletResponse.SC_PAYMENT_REQUIRED); // 402
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            // ==================== GET ENGINE ====================
            Engine engine = ServletUtils.getEngine(getServletContext());

            // ==================== EXECUTE ====================
            int result = 0;
            if ("PROGRAM".equalsIgnoreCase(type)) {
                // TODO: Implement program execution
                System.out.println("Executing PROGRAM: " + name);
                result = 42; // Placeholder result
            } else if ("FUNCTION".equalsIgnoreCase(type)) {
                // TODO: Implement function execution
                System.out.println("Executing FUNCTION: " + name);
                result = 100; // Placeholder result
            } else {
                responseData.put("success", false);
                responseData.put("message", "Invalid execution type: " + type);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            // ==================== DEDUCT CREDITS ✅ ====================
            userMgr.deductCredits(username, CREDIT_COST_PER_EXECUTION);

            // ==================== GET NEW CREDITS ====================
            int newCredits = userMgr.getUserByUsername(username).getCredits();

            // ==================== SEND SUCCESS RESPONSE ====================
            responseData.put("success", true);
            responseData.put("message", "Execution completed successfully");
            responseData.put("result", result);
            responseData.put("creditSpent", CREDIT_COST_PER_EXECUTION);
            responseData.put("creditsRemaining", newCredits);

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(responseData));

        } catch (Exception e) {
            responseData.put("success", false);
            responseData.put("message", e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(responseData));
        }
    }
}
*/