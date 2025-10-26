package resources.execute.DebugExecute;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dto.ProgramDTO;
import http.HttpClientUtil;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.util.*;

/**
 * Controller for Debug/Execution with step-by-step debugging
 * Handles variable display, cycles tracking, credit deduction per step
 */
public class DebugExecuteController {

    // ==================== FXML CONTROLS ====================

    @FXML private Button startExecution;
    @FXML private Button startDebug;
    @FXML private Button stopExecution;
    @FXML private Button resumeExecution;
    @FXML private Button stepOver;
    @FXML private Button newRun;
    @FXML private Button back;

    @FXML private VBox inputsContainer;
    @FXML private TableView<VariableState> variablesTable;
    @FXML private TableColumn<VariableState, String> variableNameColumn;
    @FXML private TableColumn<VariableState, Integer> variableValueColumn;

    @FXML private Label cyclesLabel;
    @FXML private Label resultLabel;
    @FXML private Label statusLabel;
    @FXML private ComboBox<String> generation;

    // ==================== DATA ====================

    private String currentUsername;
    private ProgramDTO currentProgram;
    private Integer currentCredits = 0;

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
        setupGenerationSelector();
        updateStatusDisplay("READY");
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
        back.setOnAction(e -> onBack());
    }

    private void setupGenerationSelector() {
        generation.setItems(FXCollections.observableArrayList("I", "II", "III", "IV"));
        generation.setValue("I");
    }

    // ==================== PUBLIC SETTERS ====================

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

        isExecuting = true;
        isDebugging = false;
        updateStatusDisplay("RUNNING...");
        disableButtons(true);

        new Thread(() -> {
            try {
                String arch = generation.getValue();
                JsonObject request = new JsonObject();
                request.addProperty("username", currentUsername);
                request.addProperty("programName", currentProgram.getProgramName());
                request.addProperty("architecture", arch);
                request.addProperty("debug", false);

                System.out.println("Executing program: " + request.toString());

                String response = HttpClientUtil.sendPost(EXECUTE_URL, request.toString());
                JsonObject result = gson.fromJson(response, JsonObject.class);

                Platform.runLater(() -> {
                    if (result.has("success") && result.get("success").getAsBoolean()) {
                        totalCycles = result.get("cycles").getAsLong();
                        executionResult = result.get("result").getAsLong();
                        creditsSpent = result.get("creditSpent").getAsInt();
                        currentCredits = result.get("creditsRemaining").getAsInt();

                        updateDisplay(totalCycles, executionResult);
                        updateStatusDisplay("COMPLETED ✅");

                        isExecuting = false;
                        disableButtons(false);
                    } else {
                        String error = result.has("message") ? result.get("message").getAsString() : "Unknown error";
                        showAlert("Execution Failed", error);
                        updateStatusDisplay("FAILED ❌");
                        isExecuting = false;
                        disableButtons(false);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert("Error", "Execution error: " + e.getMessage());
                    updateStatusDisplay("ERROR ❌");
                    isExecuting = false;
                    disableButtons(false);
                });
                e.printStackTrace();
            }
        }).start();
    }

    private void onDebug() {
        if (currentProgram == null || isDebugging) return;

        isDebugging = true;
        isExecuting = true;
        totalCycles = 0;
        creditsSpent = 0;
        variables.clear();

        updateStatusDisplay("DEBUG MODE 🐛");
        disableButtons(true);
        stepOver.setDisable(false);
        resumeExecution.setDisable(false);
        stopExecution.setDisable(false);
    }

    /**
     * Step over - execute ONE instruction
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

                Platform.runLater(() -> {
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

                        // Update display
                        cyclesLabel.setText("⏱️ Cycles: " + totalCycles);
                        resultLabel.setText("💳 Credits: " + currentCredits);

                        // Check if finished
                        if (result.get("finished").getAsBoolean()) {
                            executionResult = result.get("result").getAsLong();
                            updateStatusDisplay("DEBUG FINISHED ✅");
                            isDebugging = false;
                            disableButtons(false);
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void onResume() {
        // Resume debug - execute remaining instructions
        if (!isDebugging) return;
        onExecute();  // Re-execute from current point
    }

    private void onStop() {
        isExecuting = false;
        isDebugging = false;
        updateStatusDisplay("STOPPED ⏹");
        disableButtons(false);
    }

    private void onNewRun() {
        totalCycles = 0;
        creditsSpent = 0;
        executionResult = 0;
        variables.clear();
        updateDisplay(0, 0);
        updateStatusDisplay("READY");
        disableButtons(false);
    }

    private void onBack() {
        // Navigate back to dashboard
        System.out.println("Back to dashboard");
        // TODO: Implement navigation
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

    private void updateDisplay(long cycles, long result) {
        cyclesLabel.setText("⏱️ Cycles: " + cycles);
        resultLabel.setText("🎯 Result: " + result);
    }

    private void updateStatusDisplay(String status) {
        statusLabel.setText(status);
    }

    private void disableButtons(boolean disable) {
        startExecution.setDisable(disable);
        startDebug.setDisable(disable);
        newRun.setDisable(disable);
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

    // ==================== INNER CLASSES ====================

    public static class VariableState {
        private String name;
        private int value;

        public VariableState(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() { return name; }
        public int getValue() { return value; }
        public void setValue(int v) { this.value = v; }
    }
}
