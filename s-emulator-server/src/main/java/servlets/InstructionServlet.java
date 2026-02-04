package main.java.servlets;

import all.logic.instruction.InstructionDTO;
import all.logic.program.ProgramEngineDTO;
import all.logic.program.Program_DTO;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dto.ProgramDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import main.java.managers.InstructionManager;
import main.java.managers.ProgramManager;
import main.java.managers.UserManager;
import main.java.utils.ServletUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/instructions")
public class InstructionServlet extends HttpServlet {
    private UserManager userManager = UserManager.getInstance();
    private final Gson gson = new GsonBuilder()
            .excludeFieldsWithoutExposeAnnotation()
            .create();


    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            //InstructionManager instructionManager = ServletUtils.getInstructionManager(getServletContext());
           InstructionManager instructionManager = InstructionManager.getInstance();

            List<Program_DTO> programs =  instructionManager.getProgramDTOs();


            String json = gson.toJson(programs);
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(json);


        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            try {
                // 1️⃣ קריאת JSON מגוף הבקשה
                StringBuilder sb = new StringBuilder();
                try (BufferedReader reader = request.getReader()) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                }

                // 2️⃣ המרת JSON לאובייקט Java
                Gson gson = new Gson();
                RequestData requestData = gson.fromJson(sb.toString(), RequestData.class);

                if (requestData == null || requestData.programName == null) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    response.getWriter().write("{\"error\":\"Missing programName or degree\"}");
                    return;
                }

                // 3️⃣ קבלת Manager והרצת הלוגיקה שלך
                InstructionManager instructionManager = InstructionManager.getInstance();
                Program_DTO expandedProgram = instructionManager.getExpandedprogram(
                        requestData.degree,
                        requestData.programName
                );

                // 4️⃣ שליחת התוצאה כ־JSON חזרה ללקוח
                String json = gson.toJson(expandedProgram);
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write(json);

            } catch (Exception e) {
                e.printStackTrace();
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            }
        }

// 5️⃣ מחלקת עזר פנימית לנתוני הבקשה
        private static class RequestData {
            int degree;
            String programName;
        }





}