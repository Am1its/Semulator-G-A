package main.java.servlets;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import main.java.utils.ServletUtils;
import all.logic.Engine;



import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "UploadServlet", urlPatterns = {"/api/upload"})
public class UploadServlet extends HttpServlet {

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
            String filename = requestData.get("filename");
            String content = requestData.get("content");

            // Validation
            if (username == null || username.isEmpty()) {
                responseData.put("success", false);
                responseData.put("message", "Username is required");
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            if (filename == null || !filename.toLowerCase().endsWith(".xml")) {
                responseData.put("success", false);
                responseData.put("message", "File must be XML format");
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            if (content == null || content.isEmpty()) {
                responseData.put("success", false);
                responseData.put("message", "File content is empty");
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            // Get Engine from ServletContext
            Engine engine = ServletUtils.getEngine(getServletContext());

            // Load program (Engine will validate XML)
           // engine.uploadProgram(username, filename, content);

            responseData.put("success", true);
            responseData.put("message", "Program uploaded successfully");
            responseData.put("programName", filename.replace(".xml", ""));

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
