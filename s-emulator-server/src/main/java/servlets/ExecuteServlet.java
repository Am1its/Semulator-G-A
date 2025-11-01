package main.java.servlets;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;
import all.logic.Engine;
import all.logic.program.Program;
import all.logic.program.ProgramEngineDTO;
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
import main.java.utils.ServletUtils;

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
            System.out.println("=== ExecuteServlet: doPost START ===");

            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            String requestBody = sb.toString();
            System.out.println("📥 Request body: " + requestBody);

            ExecutionRequest execRequest = gson.fromJson(requestBody, ExecutionRequest.class);
            ExecutionResponse execResponse = new ExecutionResponse();

            // ✅ בדיקה 1: משתמש קיים
            if (!userManager.userExists(execRequest.getUsername())) {
                System.out.println("🔍 Checking if user exists: " + execRequest.getUsername());
                execResponse.setSuccess(false);
                execResponse.setMessage("User not found");
                sendResponse(response, execResponse);
                return;
            }

            System.out.println("✅ User exists");

            // ✅ בדיקה 2: ארכיטקטורה תקינה
            int architecture = execRequest.getArchitecture();
            System.out.println("🔍 Architecture: " + architecture);
            if (architecture < 1 || architecture > 4) {
                execResponse.setSuccess(false);
                execResponse.setMessage("Invalid architecture (must be 1-4)");
                sendResponse(response, execResponse);
                return;
            }

            // ✅ בדיקה 3: עלות ארכיטקטורה
            int architectureCost = ExecutionSessionManager.getArchitectureCost(architecture);
            int userCredits = userManager.getUserCredits(execRequest.getUsername());
            System.out.println("💰 Architecture cost: " + architectureCost + ", User credits: " + userCredits);

            if (userCredits < architectureCost) {
                execResponse.setSuccess(false);
                execResponse.setMessage("Insufficient credits. Architecture cost: " +
                        architectureCost + ", Your credits: " + userCredits);
                sendResponse(response, execResponse);
                return;
            }

            // ✅ גביית עלות ארכיטקטורה
            userManager.deductCredits(execRequest.getUsername(), architectureCost);
            System.out.println("✅ Deducted architecture cost: " + architectureCost);

            try {
                System.out.println("🔍 Getting program: " + execRequest.getProgramName());
                System.out.println("📋 Available programs: " + programManager.getAllPrograms().stream()
                        .map(ProgramDTO::getProgramName).collect(Collectors.toList()));

                Program program = programManager.getProgram(execRequest.getProgramName());
                System.out.println("🔍 Program object retrieved: " + (program != null ? program.getName() : "NULL"));

                if (program == null) {
                    System.out.println("❌ Program not found!");
                    execResponse.setSuccess(false);
                    execResponse.setMessage("Program not found");
                    sendResponse(response, execResponse);
                    return;
                }

                System.out.println("✅ Program found: " + program.getName());

                // ✅ קבל את ה-ProgramEngineDTO
                ProgramEngineDTO engineDTO = programManager.getProgramEngineDTO(execRequest.getProgramName());
                if (engineDTO == null) {
                    System.out.println("❌ Program DTO not found!");
                    execResponse.setSuccess(false);
                    execResponse.setMessage("Program execution data not available");
                    sendResponse(response, execResponse);
                    return;
                }

                System.out.println("🚀 Running program with architecture " + architecture + " and inputs: " + execRequest.getInputs());

                // ✅ FIXED: שתמש ב-Engine מ-ServletUtils שיש לו את הנתונים הטעונים!
                Engine engine = ServletUtils.getEngine(getServletContext());

                // ✅ אם התוכנית לא טעונה בעוד Engine, טעון אותה עכשיו
                // אבל זה יוכל להיות מהGetEngine כי הוא שמור ב-context

                Map<Variable, Long> results = engine.run(architecture, execRequest.getInputs());
                System.out.println("✅ Program execution completed. Results: " + results);

                // ✅ קבל מספר cycles
                int cycleCount = program.getAddedCycles();
                System.out.println("📊 Cycle count: " + cycleCount);

                // ✅ בדוק קרדיטים עבור cycles
                userCredits = userManager.getUserCredits(execRequest.getUsername());
                if (userCredits < cycleCount) {
                    execResponse.setSuccess(false);
                    execResponse.setMessage("Ran out of credits during execution. Used: " + cycleCount + " cycles");
                    sendResponse(response, execResponse);
                    return;
                }

                userManager.deductCredits(execRequest.getUsername(), cycleCount);
                System.out.println("✅ Deducted cycles: " + cycleCount);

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
                System.out.println("📝 Result (y): " + yResult);

                // ✅ המר variables לstring map
                Map<String, String> varStates = new HashMap<>();
                for (Map.Entry<Variable, Long> entry : results.entrySet()) {
                    varStates.put(entry.getKey().getRepresentation(), String.valueOf(entry.getValue()));
                }
                execResponse.setVariableStates(varStates);

                // ✅ עדכן קרדיטים נותרים
                int creditsSpent = architectureCost + cycleCount;
                int creditsRemaining = userManager.getUserCredits(execRequest.getUsername());
                execResponse.setCreditsSpent(creditsSpent);
                execResponse.setCreditsRemaining(creditsRemaining);
                System.out.println("💳 Credits spent: " + creditsSpent + ", Remaining: " + creditsRemaining);

                // ✅ הוסף להיסטוריה
                addToHistory(execRequest.getUsername(), execRequest.getProgramName(),
                        architecture, yResult, cycleCount, creditsSpent);

            } catch (Exception e) {
                System.out.println("❌ Execution error: " + e.getMessage());
                e.printStackTrace();
                execResponse.setSuccess(false);
                execResponse.setMessage("Execution error: " + e.getMessage());
            }

            System.out.println("📤 Sending response: " + gson.toJson(execResponse));
            sendResponse(response, execResponse);
            System.out.println("=== ExecuteServlet: doPost END ===");

        } catch (Exception e) {
            System.out.println("❌ Server error: " + e.getMessage());
            e.printStackTrace();
            ExecutionResponse execResponse = new ExecutionResponse();
            execResponse.setSuccess(false);
            execResponse.setMessage("Server error: " + e.getMessage());
            try {
                sendResponse(response, execResponse);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void sendResponse(HttpServletResponse response, ExecutionResponse execResponse)
            throws IOException {
        response.getWriter().write(gson.toJson(execResponse));
    }

    private void addToHistory(String username, String programName, int architecture,
                              long result, int cycles, int creditsSpent) {
        // TODO: Implement if needed
    }
}