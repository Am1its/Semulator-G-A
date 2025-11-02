package resources.execute;

import all.logic.instruction.Instruction;
import all.logic.instruction.InstructionDTO;
import all.logic.program.ProgramEngineDTO;
import all.logic.program.Program_DTO;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import dto.FunctionDTO;
import dto.ProgramDTO;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import resources.dashboard.DashboardController;
import resources.execute.DebugExecute.DebugExecuteController;
import resources.execute.header.EheaderController;
import resources.execute.instructions.InstructionsController;
import http.HttpClientUtil;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Main Execute Screen Controller - Task 3
 * Manages the entire execution screen with sub-controllers
 *
 * ✅ NEW: Properly handles input variables from ProgramEngineDTO
 * ✅ NEW: Fetches and displays instructions from server
 * ✅ NEW: Validates execution with proper credit calculation
 */
public class ExecuteScreenController {

    // ==================== SUB-CONTROLLERS ====================

    @FXML private EheaderController headerPaneController;
    @FXML private InstructionsController instructionsPaneController;
    @FXML private DebugExecuteController debugPaneController;

    // ==================== DATA ====================

    private final Gson gson = new Gson();
    private String currentUsername;
    private Integer currentCredits = 0;
    private ProgramDTO currentProgram;
    private FunctionDTO currentFunction;
    private int selectedArchitecture = 1; // I-IV (1-4)
    private int cost=0;
    private static final int BASE_CREDIT_COST = 10;
    private static final int CREDIT_PER_INSTRUCTION = 5;
    private static final int ARCHITECTURE_MULTIPLIER = 3;

    // ==================== INITIALIZATION ====================

    public void initialize() {
        System.out.println("✓ ExecuteScreenController initialized");

        // Link sub-controllers to parent
        if (headerPaneController != null) {
            headerPaneController.setParentController(this);
        }
        if (instructionsPaneController != null) {
            instructionsPaneController.setParentController(this);
        }
        if (debugPaneController != null) {
            debugPaneController.setParentController(this);
        }
    }

    // ==================== PUBLIC SETTERS (from Dashboard) ====================

    /**
     * Set username from Dashboard
     */
    public void setUsername(String username) {
        this.currentUsername = username;
        System.out.println("✓ ExecuteScreen: Username set to: " + username);

        if (headerPaneController != null) {
            headerPaneController.setUsername(username);
        }
        if (debugPaneController != null) {
            debugPaneController.setUsername(username);
        }
    }

    /**
     * Set available credits from Dashboard
     */
    public void setAvailableCredits(Integer credits) {
        this.currentCredits = credits != null ? credits : 0;
        System.out.println("✓ ExecuteScreen: Credits set to: " + currentCredits);

        if (headerPaneController != null) {
            headerPaneController.setCredits(currentCredits);
        }
        if (debugPaneController != null) {
            debugPaneController.setCredits(currentCredits);
        }
    }

    /**
     * Set program data when user selects a program
     * ✅ NEW: Properly initializes input variables
     */
    public void setProgramData(ProgramDTO program) {
        if (program == null) {
            System.err.println("ERROR: Program data is NULL!");
            return;
        }

        this.currentProgram = program;
        System.out.println("✓ ExecuteScreen: Program loaded: " + program.getProgramName());
        System.out.println("  - Basic Instructions: " + program.getBasicInstructions());
        System.out.println("  - Max Degree: " + program.getMaxDegree());

        // Update header
        if (headerPaneController != null) {
            headerPaneController.setProgramName(program.getProgramName());
        }

        // 🆕 Setup input variables UI in debugPaneController
        if (debugPaneController != null) {
            //debugPaneController.setProgram(program);
            System.out.println("✓ Input variables UI setup completed");
        }

        // Load and display instructions
        loadProgramInstructions(program);

        // Reset execution state
        resetExecutionState();
    }


    /**
     * Set function data when user selects a function
     */
    public void setFunctionData(FunctionDTO function) {
        this.currentFunction = function;
        if (function != null) {
            System.out.println("✓ ExecuteScreen: Function loaded: " + function.getFunctionName());

            if (headerPaneController != null) {
                headerPaneController.setProgramName("Function: " + function.getFunctionName());
            }
        }
    }

    // ==================== PROGRAM LOADING ====================

    /**
     * Load program instructions and display them
     */
    private void loadProgramInstructions(ProgramDTO program) {
        if (program == null) {
            return;
        }

        HttpClientUtil.sendGet("/api/instructions", (responseBody) -> {
            try {
                List<Program_DTO> programList = gson.fromJson(responseBody,
                        new TypeToken<List<Program_DTO>>(){}.getType());

                System.out.println("Loading instructions for: " + program.getProgramName());
                // בדוק שה-Map לא null ושהמפתח קיים
                if (programList != null ) {

                    //ProgramEngineDTO programEngine = programList.get(program.getProgramName());
                    Program_DTO programEngine = programList.stream().filter(p -> Objects.equals(p.getProgramName(), program.getProgramName())).findFirst().orElse(programList.get(0));
                    Platform.runLater(() -> {
                        if (instructionsPaneController != null) {
                            String summary = String.format(
                                    "Program: %s | Basic Instructions: %d | Max Degree: %d | Inputs: %s",
                                    program.getProgramName(),
                                    program.getBasicInstructions(),
                                    program.getMaxDegree(),
                                    program.getInputVariables()
                            );
                            debugPaneController.setProgram(program, programEngine);
                            //debugPaneController.setProgram(programEngine);// change from program

                            instructionsPaneController.setSummary(summary);
                            //System.out.println("Program loaded: " + programList.values().iterator().next().getMaxDegree()+"\n\n\n\n\n");
                            for(int i=0;i < programEngine.getInstructions().size();i++) {
                                System.out.println("command " + programEngine.getInstructions().get(i).getCommand());
                            }
                            instructionsPaneController.setOriginalInstructions(programEngine.getInstructions());
                            System.out.println("checking: " + programEngine.getProgramName() + " " + programEngine.getMaxDegree());
                           calculateCost(programEngine.getInstructions());
                            instructionsPaneController.setInstructionTable(instructionsPaneController.getOriginalInstructions());
                            //debugPaneController.setupInputs(programEngine.getInputVariables());
                            instructionsPaneController.setupHistoryTable();

                            System.out.println("✓ Instructions summary updated");
                        }
                    });
                } else {
                    System.err.println("Program not found in response or null response");
                }
            } catch (Exception e) {
                System.err.println("Error parsing JSON: " + e.getMessage());
                e.printStackTrace();
            }
        }, this::handleError);
    }


    /**
     * Reset execution state when new program is selected
     */
    private void resetExecutionState() {
        selectedArchitecture = 1;

        if (headerPaneController != null) {
            headerPaneController.setCurrentDegree(0);
        }

        System.out.println("✓ Execution state reset");
    }

    // ==================== ARCHITECTURE MANAGEMENT ====================

    /**
     * Called when user changes architecture selection
     */
    public void onArchitectureChanged(int architecture) {
        this.selectedArchitecture = architecture;
        System.out.println("✓ Architecture changed to: " + architecture + " (" + toRoman(architecture) + ")");

        if (instructionsPaneController != null) {
            instructionsPaneController.setSelectedArchitecture(architecture);
            int unsupportedCount = instructionsPaneController.getUnsupportedInstructionCount(architecture);

            if (headerPaneController != null) {
                String summary = buildArchitectureSummary(architecture, unsupportedCount);
                headerPaneController.setArchitectureSummary(summary);
            }

        }
    }

    private String buildArchitectureSummary(int architecture, int unsupportedCount) {
        if (unsupportedCount == 0) {
            return "✅ All instructions supported by Architecture " + toRoman(architecture);
        } else {
            return "⚠️ " + unsupportedCount + " instructions NOT supported by Architecture " + toRoman(architecture);
        }
    }

    // ==================== CREDIT CALCULATION & VALIDATION ====================

    /**
     * Calculate credits needed for execution
     * Formula: BASE + (instructions * CREDIT_PER_INSTRUCTION) + (architecture * MULTIPLIER)
     */
   /* private int calculateRequiredCredits() {
        if (currentProgram == null) {
            return BASE_CREDIT_COST;
        }

        int numInstructions = currentProgram.getBasicInstructions();
        int architectureCost = selectedArchitecture * ARCHITECTURE_MULTIPLIER;
        int totalRequired = BASE_CREDIT_COST + (numInstructions * CREDIT_PER_INSTRUCTION) + architectureCost;

        System.out.println("Credit calculation: " + BASE_CREDIT_COST +
                " + (" + numInstructions + "*" + CREDIT_PER_INSTRUCTION + ") + " +
                architectureCost + " = " + totalRequired);

        return totalRequired;
    }*/

    /**
     * Validate that user has enough credits for execution
     */

    public void calculateCost(List<InstructionDTO> instructions) {
        int architectureCost =0;
        for(InstructionDTO instruction: instructions) {
            switch(instruction.getArchitecture()){
                case 1:
                    architectureCost+=5;
                    break;
                case 2:
                    architectureCost+=100;
                    break;
                case 3:
                    architectureCost+=500;
                    break;
                case 4:
                    architectureCost+=1000;
                    break;
                default: break;
            }
        }
        cost = architectureCost;
    }

    public boolean validateCreditsForExecution() {
        int requiredCredits = cost;

        System.out.println("Validating credits: Required=" + requiredCredits + ", Available=" + currentCredits);

        if (currentCredits < requiredCredits) {
            Platform.runLater(() -> showAlert(
                    "Insufficient Credits",
                    "⚠️ You need at least " + requiredCredits + " credits to execute this program.\n\n" +
                            "Available: " + currentCredits + " credits\n" +
                            "Required: " + requiredCredits + " credits\n\n" +
                            "Please purchase more credits from the Dashboard."
            ));
            return false;
        }

        System.out.println("✓ Credits validation passed");
        return true;
    }

    // ==================== NAVIGATION ====================

    /**
     * Navigate back to Dashboard
     */
    public void onBackToDashboard() {
        try {
            System.out.println("Navigating back to Dashboard...");
            cost=0;
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/resources/dashboard/Dashboard.fxml")
            );
            Parent dashboardRoot = loader.load();

            DashboardController dashboardController = loader.getController();
            if (dashboardController != null) {
                dashboardController.setUsername(currentUsername);
                dashboardController.setCurrentCredits(currentCredits);
            }

            Stage stage = (Stage) headerPaneController.getBackButton().getScene().getWindow();
            Scene scene = new Scene(dashboardRoot, 1100, 700);

            try {
                scene.getStylesheets().add(
                        getClass().getResource("/resources/dashboard/dashboard-style.css").toExternalForm()
                );
            } catch (Exception e) {
            }

            stage.setScene(scene);
            stage.setTitle("S-Emulator - Dashboard");
            stage.centerOnScreen();
            System.out.println("✓ Successfully returned to Dashboard");

        } catch (IOException e) {
            System.err.println("ERROR navigating to Dashboard: " + e.getMessage());
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to return to Dashboard:\n" + e.getMessage());
        }
    }

    // ==================== UTILITY METHODS ====================

    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private String toRoman(int num) {
        return switch (num) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            default -> String.valueOf(num);
        };
    }

    // ==================== GETTERS ====================

    public String getCurrentUsername() {
        return currentUsername;
    }

    public Integer getCurrentCredits() {
        return currentCredits;
    }

    public ProgramDTO getCurrentProgram() {
        return currentProgram;
    }

    public int getSelectedArchitecture() {
        return selectedArchitecture;
    }

    public DebugExecuteController getDebugController() {
        return debugPaneController;
    }

    public InstructionsController getInstructionsController() {
        return instructionsPaneController;
    }

    public EheaderController getHeaderController() {
        return headerPaneController;
    }

    private void handleError(String error) {
        Platform.runLater(() -> {
            System.err.println("Error: " + error);
            showAlert("Error", "An error occurred: " + error);
        });
    }


}
