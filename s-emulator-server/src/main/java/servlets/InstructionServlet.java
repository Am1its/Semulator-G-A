package main.java.servlets;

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
            // ג… Get ProgramManager (׳׳ Engine!)
            //InstructionManager instructionManager = ServletUtils.getInstructionManager(getServletContext());
           InstructionManager instructionManager = InstructionManager.getInstance();
            // ג… ׳§׳‘׳ ׳׳× ׳›׳ ׳”׳×׳›׳ ׳™׳•׳×
            List<Program_DTO> programs =  instructionManager.getProgramDTOs();
          /*  for(ProgramEngineDTO f : programs.values().stream().toList()) {
                System.out.println("dfvg\n\n\n\n"+f.getProgramName());
            }*/

            String json = gson.toJson(programs);
            System.out.println(json);
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(json);


        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}