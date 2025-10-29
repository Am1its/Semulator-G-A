package main.java.servlets;


import java.io.*;
import java.util.*;

import all.logic.Engine;
import all.logic.program.Program;
import all.logic.variable.Variable;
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


@WebServlet("/api/execute")
public class ExecuteServlet extends HttpServlet {

    private Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private ProgramManager programManager = ProgramManager.getInstance();
    private UserManager userManager = UserManager.getInstance();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setHeader("Access-Control-Allow-Origin", "*");

        try {
            // קרא את ה-JSON
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            ExecutionRequest execRequest = gson.fromJson(sb.toString(), ExecutionRequest.class);
            ExecutionResponse execResponse = new ExecutionResponse();

            // ✅ בדיקה 1: משתמש קיים
            if (!userManager.userExists(execRequest.getUsername())) {
                execResponse.setSuccess(false);
                execResponse.setMessage("User not found");
                sendResponse(response, execResponse);
                return;
            }

            // ✅ בדיקה 2: ארכיטקטורה תקינה
            int architecture = execRequest.getArchitecture();
            if (architecture < 1 || architecture > 4) {
                execResponse.setSuccess(false);
                execResponse.setMessage("Invalid architecture (must be 1-4)");
                sendResponse(response, execResponse);
                return;
            }

            // ✅ בדיקה 3: עלות ארכיטקטורה
            int architectureCost = ExecutionSessionManager.getArchitectureCost(architecture);
            int userCredits = userManager.getUserCredits(execRequest.getUsername());

            if (userCredits < architectureCost) {
                execResponse.setSuccess(false);
                execResponse.setMessage("Insufficient credits. Architecture cost: " +
                        architectureCost + ", Your credits: " + userCredits);
                sendResponse(response, execResponse);
                return;
            }

            // ✅ גביית עלות ארכיטקטורה
            userManager.deductCredits(execRequest.getUsername(), architectureCost);

            // ✅ הרצת התוכנית
            try {
                Program program = programManager.getProgram(execRequest.getProgramName());
                if (program == null) {
                    execResponse.setSuccess(false);
                    execResponse.setMessage("Program not found");
                    sendResponse(response, execResponse);
                    return;
                }

                Engine engine = new Engine();
                engine.programLoad(program.getName());
                Map<Variable, Long> results = engine.run(architecture, execRequest.getInputs());

                // ✅ קבל מספר cycles
                int cycleCount = program.getAddedCycles();

                // ✅ הפחת cycles כ-credits
                userCredits = userManager.getUserCredits(execRequest.getUsername());
                if (userCredits < cycleCount) {
                    // ✅ אין מספיק קרדיטים - עצור ובטל
                    execResponse.setSuccess(false);
                    execResponse.setMessage("Ran out of credits during execution. " +
                            "Used: " + cycleCount + " cycles");
                    sendResponse(response, execResponse);
                    return;
                }

                userManager.deductCredits(execRequest.getUsername(), cycleCount);

                // ✅ בנה תשובה מוצלחת
                execResponse.setSuccess(true);
                execResponse.setMessage("Execution completed successfully");
                execResponse.setCycleCount(cycleCount);
                execResponse.setArchitecture(architecture);

                // ✅ חלץ תוצאה סופית (y)
                long yResult = 0;
                for (Map.Entry<Variable, Long> entry : results.entrySet()) {
                    if (entry.getKey().getRepresentation().equals("y")) {
                        yResult = entry.getValue();
                        break;
                    }
                }
                execResponse.setResult(yResult);

                // ✅ המר variables לstring map
                Map<String, String> varStates = new HashMap<>();
                for (Map.Entry<Variable, Long> entry : results.entrySet()) {
                    varStates.put(entry.getKey().getRepresentation(),
                            String.valueOf(entry.getValue()));
                }
                execResponse.setVariableStates(varStates);

                // ✅ עדכן קרדיטים נותרים
                int creditsSpent = architectureCost + cycleCount;
                int creditsRemaining = userManager.getUserCredits(execRequest.getUsername());
                execResponse.setCreditsSpent(creditsSpent);
                execResponse.setCreditsRemaining(creditsRemaining);

                // ✅ הוסף להיסטוריה
                addToHistory(execRequest.getUsername(), execRequest.getProgramName(),
                        architecture, yResult, cycleCount, creditsSpent);

            } catch (Exception e) {
                execResponse.setSuccess(false);
                execResponse.setMessage("Execution error: " + e.getMessage());
            }

            sendResponse(response, execResponse);

        } catch (Exception e) {
            ExecutionResponse execResponse = new ExecutionResponse();
            execResponse.setSuccess(false);
            execResponse.setMessage("Server error: " + e.getMessage());
            sendResponse(response, execResponse);
        }
    }

    private void sendResponse(HttpServletResponse response, ExecutionResponse execResponse)
            throws IOException {
        response.getWriter().write(gson.toJson(execResponse));
    }

    private void addToHistory(String username, String programName, int architecture,
                              long result, int cycles, int creditsSpent) {
        // ✅ הוסף להיסטוריה של המשתמש
        // TODO: Implement if needed
    }
}
