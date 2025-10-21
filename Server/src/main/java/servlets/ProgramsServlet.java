package main.java.servlets;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import all.logic.Engine;
import main.java.utils.ServletUtils;
import dto.ProgramDTO;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "ProgramsServlet", urlPatterns = {"/api/programs"})
public class ProgramsServlet extends HttpServlet {

    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Engine engine = ServletUtils.getEngine(getServletContext());
           // List<ProgramDTO> programs = engine.getAllPrograms();

         //   String json = gson.toJson(programs);
            response.setStatus(HttpServletResponse.SC_OK);
           // response.getWriter().write(json);

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
