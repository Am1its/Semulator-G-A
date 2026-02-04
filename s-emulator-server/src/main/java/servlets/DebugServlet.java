package main.java.servlets;


import java.io.*;
import java.util.*;

import all.logic.Engine;
import all.logic.program.Program;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;

import dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import main.java.managers.ExecutionSessionManager;
import main.java.managers.ProgramManager;
import main.java.managers.UserManager;

import dto.*;

@WebServlet("/api/debug/*")
public class DebugServlet extends HttpServlet {

    private Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private ProgramManager programManager = ProgramManager.getInstance();
    private UserManager userManager = UserManager.getInstance();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setHeader("Access-Control-Allow-Origin", "*");

        String pathInfo = request.getPathInfo();

        if ("/start".equals(pathInfo)) {
            startDebugSession(request, response);
        } else if ("/step".equals(pathInfo)) {
            debugStep(request, response);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setHeader("Access-Control-Allow-Origin", "*");

        try {
            String sessionId = request.getParameter("sessionId");
            ExecutionSessionManager.endSession(sessionId);

            ExecutionResponse execResponse = new ExecutionResponse();
            execResponse.setSuccess(true);
            execResponse.setMessage("Debug session ended");
            response.getWriter().write(gson.toJson(execResponse));

        } catch (Exception e) {
            ExecutionResponse execResponse = new ExecutionResponse();
            execResponse.setSuccess(false);
            execResponse.setMessage("Error ending session: " + e.getMessage());
            response.getWriter().write(gson.toJson(execResponse));
        }
    }

    private void startDebugSession(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        try {
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            DebugSessionRequest debugRequest = gson.fromJson(sb.toString(), DebugSessionRequest.class);
            DebugStepResponse debugResponse = new DebugStepResponse();

            // ✅ בדיקות בסיסיות
            int architecture = debugRequest.getArchitecture();
            int architectureCost = ExecutionSessionManager.getArchitectureCost(architecture);
            int userCredits = userManager.getUserCredits(debugRequest.getUsername());

            if (userCredits < architectureCost) {
                debugResponse.setSuccess(false);
                debugResponse.setMessage("Insufficient credits for debug session. Cost: " +
                        architectureCost);
                response.getWriter().write(gson.toJson(debugResponse));
                return;
            }

            // ✅ גביית עלות ארכיטקטורה
            userManager.deductCredits(debugRequest.getUsername(), architectureCost);
            int creditsRemaining = userManager.getUserCredits(debugRequest.getUsername());

            // ✅ צור engine וsession
            Program program = programManager.getProgram(debugRequest.getProgramName());
            Engine engine = new Engine();
            engine.programLoad(program.getName());

            String sessionId = ExecutionSessionManager.createSession(
                    debugRequest.getUsername(),
                    debugRequest.getProgramName(),
                    architecture,
                    engine,
                    creditsRemaining
            );

            debugResponse.setSuccess(true);
            debugResponse.setMessage("Debug session started. Session ID: " + sessionId);
            debugResponse.setFinished(false);
            debugResponse.setCurrentInstructionIndex(0);
            debugResponse.setCreditsRemaining(creditsRemaining);

            response.getWriter().write(gson.toJson(debugResponse));

        } catch (Exception e) {
            DebugStepResponse debugResponse = new DebugStepResponse();
            debugResponse.setSuccess(false);
            debugResponse.setMessage("Error starting debug session: " + e.getMessage());
            response.getWriter().write(gson.toJson(debugResponse));
        }
    }

    private void debugStep(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        try {
            String sessionId = request.getParameter("sessionId");
            ExecutionSessionManager.DebugSession session = ExecutionSessionManager.getSession(sessionId);

            if (session == null) {
                DebugStepResponse debugResponse = new DebugStepResponse();
                debugResponse.setSuccess(false);
                debugResponse.setMessage("Session not found or expired");
                response.getWriter().write(gson.toJson(debugResponse));
                return;
            }

            // ✅ ביצוע צעד
            // TODO: Implement step-by-step execution
            // This requires updating Engine to support step-by-step debugging

            DebugStepResponse debugResponse = new DebugStepResponse();
            debugResponse.setSuccess(true);
            debugResponse.setFinished(false);
            debugResponse.setCreditsRemaining(session.creditsRemaining);

            response.getWriter().write(gson.toJson(debugResponse));

        } catch (Exception e) {
            DebugStepResponse debugResponse = new DebugStepResponse();
            debugResponse.setSuccess(false);
            debugResponse.setMessage("Error executing debug step: " + e.getMessage());
            response.getWriter().write(gson.toJson(debugResponse));
        }
    }
}
