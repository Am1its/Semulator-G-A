package main.java.servlets;

import com.google.gson.Gson;

import jakarta.servlet.ServletException;

import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;

import main.java.utils.ServletUtils;

import all.logic.Engine;

import all.logic.program.ProgramImpl;

import all.logic.program.ProgramEngineDTO;

import main.java.managers.ProgramManager;

import java.io.File;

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
            String path = requestData.get("filepath");

            if (username == null || username.trim().isEmpty()) {
                responseData.put("success", false);
                responseData.put("message", "Username is required");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            if (filename == null || !filename.toLowerCase().endsWith(".xml")) {
                responseData.put("success", false);
                responseData.put("message", "File must be XML format (.xml)");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            File file = new File(path);
            if (!file.exists()) {
                responseData.put("success", false);
                responseData.put("message", "File does not exist: " + path);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseData));
                return;
            }

            // ✅ Get program name from filename (lowercase key)
            String programName = filename.replace(".xml", "");

            // ✅ Get Engine and load program
            Engine engine = ServletUtils.getEngine(getServletContext());
            engine.programLoad(username, filename, path);

            // ✅ Extract program object
            System.out.println("📥 Extracting program object for: " + programName);
            ProgramImpl programObject = engine.getProgramImpl();

            // ✅ Extract ProgramEngineDTO for Option 1!
            ProgramEngineDTO engineDTO = engine.getProgramEngineDTO();

            if (programObject != null && engineDTO != null) {
                // ✅ Save Program object with programName key
                ProgramManager.getInstance().addProgramObject(programName, programObject);

                // ✅ Save ProgramEngineDTO with SAME programName key (IMPORTANT!)
                ProgramManager.getInstance().addEngineProgram(
                        programName,  // ✅ USE programName (from filename) - NOT engineDTO.getProgramName()
                        engineDTO.getLabels(),
                        programObject.getInstructions(),
                        engineDTO.getInputVariables(),
                        engineDTO.getMaxDegree()
                );
                System.out.println("✅ Program object and DTO saved with key: " + programName);
            } else {
                System.out.println("❌ Program object or DTO is NULL!");
            }

            // ✅ Success response
            responseData.put("success", true);
            responseData.put("message", "Program uploaded successfully");
            responseData.put("programName", programName);
            responseData.put("filename", filename);

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(responseData));

        } catch (IllegalArgumentException e) {
            responseData.put("success", false);
            responseData.put("message", "Invalid XML format: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(responseData));

        } catch (Exception e) {
            responseData.put("success", false);
            responseData.put("message", "Server error: " + e.getMessage());
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(responseData));
        }
    }
}