package main.java.servlets;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import all.logic.Engine;
import main.java.managers.StatisticsManager;

import main.java.utils.ServletUtils;
import dto.StatisticsDTO;


import java.io.IOException;
import java.util.List;

@WebServlet(name = "StatisticsServlet", urlPatterns = {"/api/statistics"})
public class StatisticsServlet extends HttpServlet {

    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Engine engine = ServletUtils.getEngine(getServletContext());

            StatisticsManager statisticsManager = StatisticsManager.getInstance();

            List<StatisticsDTO> statistics = statisticsManager.getStatistics();

            String json = gson.toJson(statistics);
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(json);

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
