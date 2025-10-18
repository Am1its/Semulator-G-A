// src/main/java/servlets/UploadServlet.java
package main.java.servlets;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
//import managers.ProgramManager;
import main.java.managers.UserManager;
import main.java.utils.ServletUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles XML program file uploads
 * URL mapping: /api/upload
 */
@WebServlet(name = "UploadServlet", urlPatterns = "/api/upload")
@MultipartConfig(maxFileSize = 10 * 1024 * 1024) // 10MB max
public class UploadServlet extends HttpServlet {
    private UserManager userManager;
    //private ProgramManager programManager;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        userManager = ServletUtils.getUserManager(getServletContext());
        //programManager = ServletUtils.getProgramManager(getServletContext());
        gson = new Gson();
    }

    /**
     * Handles POST requests for uploading XML program files
     * Expected: multipart/form-data with "file" and "username" fields
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            // Get username from form data
            String username = request.getParameter("username");

            if (username == null || !userManager.isUserLoggedIn(username)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                sendErrorResponse(response, "User not logged in");
                return;
            }

            // Get uploaded file
            Part filePart = request.getPart("file");
            if (filePart == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendErrorResponse(response, "No file uploaded");
                return;
            }

            // Read XML content
            StringBuilder xmlContent = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(filePart.getInputStream(), "UTF-8"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    xmlContent.append(line).append("\n");
                }
            }

            // Extract program name from filename
            String fileName = getFileName(filePart);
            String programName = fileName.replace(".xml", "");

            // Load program
            //boolean success = programManager.loadProgram(programName, xmlContent.toString(), username);

            if (false) {     //success^^^^^
                // Update user stats
                userManager.getUser(username).incrementPrograms();

                Map<String, Object> responseData = new HashMap<>();
                responseData.put("success", true);
                responseData.put("message", "Program loaded successfully");
                responseData.put("programName", programName);

                PrintWriter out = response.getWriter();
                out.print(gson.toJson(responseData));
                out.flush();
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendErrorResponse(response, "Failed to load program - invalid XML format");
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendErrorResponse(response, "Upload failed: " + e.getMessage());
        }
    }

    private String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        for (String content : contentDisposition.split(";")) {
            if (content.trim().startsWith("filename")) {
                return content.substring(content.indexOf('=') + 1).trim().replace("\"", "");
            }
        }
        return "unknown.xml";
    }

    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("message", message);

        PrintWriter out = response.getWriter();
        out.print(gson.toJson(errorResponse));
        out.flush();
    }
}
