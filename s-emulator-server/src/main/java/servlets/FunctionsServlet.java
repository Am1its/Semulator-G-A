package main.java.servlets;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import main.java.utils.ServletUtils;
import main.java.managers.ProgramManager;
import dto.FunctionDTO;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "FunctionsServlet", urlPatterns = {"/api/functions"})
public class FunctionsServlet extends HttpServlet {

    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            // ✅ Get ProgramManager
            ProgramManager programManager = ServletUtils.getProgramManager(getServletContext());


            List<FunctionDTO> functions = programManager.getAllFunctions();

            String json = gson.toJson(functions);
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(json);

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
