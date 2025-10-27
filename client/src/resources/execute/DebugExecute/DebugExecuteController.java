package resources.execute.DebugExecute;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dto.ProgramDTO;
import http.HttpClientUtil;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import resources.execute.ExecuteScreenController;

/**
 * Debug/Execution Controller - Task 3
 * Handles program execution and step-by-step debugging
 * Tracks credits spent per instruction
 */
public class DebugExecuteController {

    // ==================== FXML CONTROLS ====================

    @FXML private Button startExecution;
    @FXML private Button startDebug;
    @FXML private Button stopExecution;
    @FXML private Button resumeExecution;
    @FXML private Button stepOver;
    @FXML private Button newRun;

    @FXML private VBox inputsContainer;
    @FXML private TableView<VariableState> variablesTable;
    @FXML private TableColumn<VariableState, String> variableNameColumn;
    @FXML private TableColumn<VariableState, Integer> variableValueColumn;

    @FXML private Label cyclesLabel;
    @FXML private Label resultLabel;
    @FXML private Label creditsSpentLabel;
    @FXML private Label statusLabel;
    @FXML private Label statusIcon;

    // ==================== DATA ====================

    private String currentUsername;
    private ProgramDTO currentProgram;
    private Integer currentCredits = 0;
    private ExecuteScreenController parentController;

    private boolean isExecuting = false;
    private boolean isDebugging = false;
    private long totalCycles = 0;
    private long executionResult = 0;
    private int creditsSpent = 0;

    private final Gson gson = new Gson();
    private final ObservableList<VariableState> variables = FXCollections.observableArrayList();

    private static final String EXECUTE_URL = "http://localhost:8080/s_emulator_server_war_exploded/api/execute";
    private static final String STEP_URL = "http://localhost:8080/s_emulator_server_war_exploded/api/execute/step";

    // ==================== INITIALIZATION ====================

    public void initialize() {
        setupTableColumns();
        setupEventHandlers();
        updateStatusDisplay("READY", "🔴");
    }

    private void setupTableColumns() {
        variableNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        variableValueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        variablesTable.setItems(variables);
    }

    private void setupEventHandlers() {
        startExecution.setOnAction(e -> onExecute());
        startDebug.setOnAction(e -> onDebug());
        stopExecution.setOnAction(e -> onStop());
        resumeExecution.setOnAction(e -> onResume());
        stepOver.setOnAction(e -> onStepOver());
        newRun.setOnAction(e -> onNewRun());
    }

    // ==================== PUBLIC SETTERS ====================

    public void setParentController(ExecuteScreenController parent) {
        this.parentController = parent;
    }

    public void setUsername(String username) {
        this.currentUsername = username;
    }

    public void setProgram(ProgramDTO program) {
        this.currentProgram = program;
    }

    public void setCredits(Integer credits) {
        this.currentCredits = credits;
    }

    // ==================== EXECUTION METHODS ====================

    private void onExecute() {
        if (currentProgram == null || isExecuting) return;
        if (!validateExecution()) return;

        // Get architecture from parent
        int architecture = parentController != null ?
                parentController.getSelectedArchitecture() : 1;

        // Confirm execution
        if (!confirmExecution(architecture, false)) return;

        isExecuting = true;
        isDebugging = false;
        updateStatusDisplay("RUNNING...", "⏳");
        disableButtons(true);

        new Thread(() -> executeProgram(architecture, false)).start();
    }

    private void onDebug() {
        if (currentProgram == null || isDebugging) return;
        if (!validateExecution()) return;

        int architecture = parentController != null ?
                parentController.getSelectedArchitecture() : 1;

        if (!confirmExecution(architecture, true)) return;

        isDebugging = true;
        isExecuting = true;
        totalCycles = 0;
        creditsSpent = 0;
        variables.clear();

        updateStatusDisplay("DEBUG MODE", "🐛");
        disableButtons(true);
        stepOver.setDisable(false);
        resumeExecution.setDisable(false);
        stopExecution.setDisable(false);
    }

    /**
     * Execute program (regular or debug mode)
     */
    private void executeProgram(int architecture, boolean debug) {
        try {
            JsonObject request = new JsonObject();
            request.addProperty("username", currentUsername);
            request.addProperty("programName", currentProgram.getProgramName());
            request.addProperty("architecture", architecture);
            request.addProperty("debug", debug);

            System.out.println("Executing: " + request.toString());

            String response = HttpClientUtil.sendPost(EXECUTE_URL, request.toString());
            JsonObject result = gson.fromJson(response, JsonObject.class);

            Platform.runLater(() -> handleExecutionResult(result));

        } catch (Exception e) {
            Platform.runLater(() -> {
                showAlert("Error", "Execution error: " + e.getMessage());
                updateStatusDisplay("ERROR", "❌");
                isExecuting = false;
                disableButtons(false);
            });
            e.printStackTrace();
        }
    }

    private void handleExecutionResult(JsonObject result) {
        if (result.has("success") && result.get("success").getAsBoolean()) {
            // ✅ Success
            totalCycles = result.get("cycles").getAsLong();
            executionResult = result.get("result").getAsLong();
            creditsSpent = result.get("creditSpent").getAsInt();
            currentCredits = result.get("creditsRemaining").getAsInt();

            // Update UI
            updateCycles(totalCycles);
            updateResult(executionResult);
            updateCreditsSpent(creditsSpent);
            updateStatusDisplay("COMPLETED", "✅");

            // Update parent credits
            if (parentController != null) {
                parentController.setAvailableCredits(currentCredits);
            }

            isExecuting = false;
            disableButtons(false);

        } else {
            // ❌ Error
            String error = result.has("message") ?
                    result.get("message").getAsString() : "Unknown error";
            showAlert("Execution Failed", error);
            updateStatusDisplay("FAILED", "❌");
            isExecuting = false;
            disableButtons(false);
        }
    }

    /**
     * Step Over - execute ONE instruction (debug mode)
     */
    private void onStepOver() {
        if (!isDebugging) return;

        new Thread(() -> {
            try {
                JsonObject request = new JsonObject();
                request.addProperty("username", currentUsername);
                request.addProperty("programName", currentProgram.getProgramName());
                request.addProperty("step", true);

                String response = HttpClientUtil.sendPost(STEP_URL, request.toString());
                JsonObject result = gson.fromJson(response, JsonObject.class);

                Platform.runLater(() -> handleStepResult(result));

            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert("Error", "Step error: " + e.getMessage());
                });
                e.printStackTrace();
            }
        }).start();
    }

    private void handleStepResult(JsonObject result) {
        if (result.has("success") && result.get("success").getAsBoolean()) {
            // Update variables
            if (result.has("variables")) {
                updateVariablesFromJson(result.get("variables").getAsJsonObject());
            }

            // Update cycles & credits
            long stepCycles = result.get("cycles").getAsLong();
            int stepCredits = result.get("creditSpent").getAsInt();

            totalCycles += stepCycles;
            creditsSpent += stepCredits;
            currentCredits -= stepCredits;

            updateCycles(totalCycles);
            updateCreditsSpent(creditsSpent);

            // Update parent
            if (parentController != null) {
                parentController.setAvailableCredits(currentCredits);
            }

            // Check if finished
            if (result.get("finished").getAsBoolean()) {
                executionResult = result.get("result").getAsLong();
                updateResult(executionResult);
                updateStatusDisplay("DEBUG FINISHED", "✅");
                isDebugging = false;
                disableButtons(false);
            }
        }
    }

    private void onResume() {
        if (!isDebugging) return;
        // Resume from debug → execute remaining instructions
        int architecture = parentController != null ?
                parentController.getSelectedArchitecture() : 1;
        new Thread(() -> executeProgram(architecture, false)).start();
    }

    private void onStop() {
        isExecuting = false;
        isDebugging = false;
        updateStatusDisplay("STOPPED", "⏹");
        disableButtons(false);
    }

    private void onNewRun() {
        totalCycles = 0;
        creditsSpent = 0;
        executionResult = 0;
        variables.clear();
        updateCycles(0);
        updateResult(0);
        updateCreditsSpent(0);
        updateStatusDisplay("READY", "🔴");
        disableButtons(false);
    }

    // ==================== VALIDATION & CONFIRMATION ====================

    private boolean validateExecution() {
        if (parentController == null) return false;
        return parentController.validateCreditsForExecution();
    }

    private boolean confirmExecution(int architecture, boolean debug) {
        String archStr = toRoman(architecture);
        String mode = debug ? "Debug" : "Execute";

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm " + mode);
        confirmDialog.setHeaderText(mode + " Program?");
        confirmDialog.setContentText(
                "Program: " + currentProgram.getProgramName() + "\n" +
                        "Architecture: " + archStr + "\n" +
                        "Available Credits: " + currentCredits + "\n\n" +
                        "Continue?"
        );

        return confirmDialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    // ==================== UI UPDATE METHODS ====================

    private void updateVariablesFromJson(JsonObject varsJson) {
        variables.clear();
        for (String varName : varsJson.keySet()) {
            int value = varsJson.get(varName).getAsInt();
            variables.add(new VariableState(varName, value));
        }
        variablesTable.refresh();
    }

    public void updateCycles(long cycles) {
        if (cyclesLabel != null) {
            cyclesLabel.setText(String.valueOf(cycles));
        }
    }

    public void updateResult(long result) {
        if (resultLabel != null) {
            resultLabel.setText(String.valueOf(result));
        }
    }

    public void updateCreditsSpent(int spent) {
        if (creditsSpentLabel != null) {
            creditsSpentLabel.setText(String.valueOf(spent));
        }
    }

    private void updateStatusDisplay(String status, String icon) {
        if (statusLabel != null) {
            statusLabel.setText(status);
        }
        if (statusIcon != null) {
            statusIcon.setText(icon);
        }
    }

    private void disableButtons(boolean disable) {
        startExecution.setDisable(disable);
        startDebug.setDisable(disable);
        newRun.setDisable(disable);
        stepOver.setDisable(true);
        resumeExecution.setDisable(true);
        stopExecution.setDisable(disable);
    }

    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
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

    // ==================== INNER CLASSES ====================

    public class VariableState {
        private String name;
        private int value;

        public VariableState(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getValue() { return value; }
        public void setValue(int value) { this.value = value; }
    }
}
