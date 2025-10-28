package resources.execute;

import com.google.gson.Gson;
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
import okhttp3.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import java.io.IOException;

/**
 * Main Execute Screen Controller - Task 3
 * Manages the entire execution screen with sub-controllers
 * Adapted to work with InstructionDTO instead of InstructionData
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

    private static final int BASE_CREDIT_COST = 10;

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

    public void setProgramData(ProgramDTO program) {
        if (program == null) {
            System.err.println("ERROR: Program data is NULL!");
            return;
        }

        this.currentProgram = program;
        System.out.println("✓ ExecuteScreen: Program loaded: " + program.getProgramName());

        if (headerPaneController != null) {
            headerPaneController.setProgramName(program.getProgramName());
        }

        if (debugPaneController != null) {
            debugPaneController.setProgram(program);
        }

        loadProgramInstructions(program);
    }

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

    private void loadProgramInstructions(ProgramDTO program) {
        System.out.println("Loading instructions for: " + program.getProgramName());

        if (instructionsPaneController != null) {
            String summary = String.format(
                    "Program: %s | Instructions: %d | Max Degree: %d",
                    program.getProgramName(),
                    program.getBasicInstructions(),
                    program.getMaxDegree()
            );
            instructionsPaneController.setSummary(summary);
        }
    }

    // ==================== ARCHITECTURE MANAGEMENT ====================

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

    // ==================== CREDIT VALIDATION ====================

    public boolean validateCreditsForExecution() {
        int requiredCredits = calculateRequiredCredits();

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

        return true;
    }

    private int calculateRequiredCredits() {
        if (currentProgram == null) {
            return BASE_CREDIT_COST;
        }

        int numInstructions = currentProgram.getBasicInstructions();
        int architectureCost = selectedArchitecture;

        return BASE_CREDIT_COST + (numInstructions * architectureCost);
    }

    // ==================== NAVIGATION ====================

    public void onBackToDashboard() {
        try {
            System.out.println("Navigating back to Dashboard...");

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
            Scene scene = new Scene(dashboardRoot, 1400, 850);

            try {
                scene.getStylesheets().add(
                        getClass().getResource("/resources/dashboard/dashboard-style.css").toExternalForm()
                );
            } catch (Exception e) {
                System.err.println("Warning: Could not load CSS: " + e.getMessage());
            }

            stage.setScene(scene);
            stage.setTitle("S-Emulator - Dashboard");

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
}
