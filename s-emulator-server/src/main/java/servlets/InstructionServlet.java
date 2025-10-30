package main.java.servlets;

import all.logic.program.ProgramEngineDTO;
import com.google.gson.Gson;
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
import java.util.List;
import java.util.Map;

@WebServlet("/api/instructions")
public class InstructionServlet extends HttpServlet {
    private UserManager userManager = UserManager.getInstance();
    private final Gson gson = new Gson();
    // Post request will give - Instructions,  instructions Amount , Basic instruction , Instruction parents - with the request degree
    // will give as List of Instruction DTO

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            // ג… Get ProgramManager (׳׳ Engine!)
            InstructionManager instructionManager = ServletUtils.getInstructionManager(getServletContext());

            // ג… ׳§׳‘׳ ׳׳× ׳›׳ ׳”׳×׳›׳ ׳™׳•׳×
            Map<String,ProgramEngineDTO> programs = instructionManager.getProgramDTOs();
            for(ProgramEngineDTO f : programs.values().stream().toList()) {
                System.out.println(f.getProgramName());
            }

            String json = gson.toJson(programs);
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(json);

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}