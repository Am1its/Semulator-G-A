package resources.execute;

import all.logic.instruction.InstructionData;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dto.FunctionDTO;
import dto.ProgramDTO;
import http.HttpClientUtil;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import resources.dashboard.DashboardController;

import java.io.IOException;
import java.net.URL;
import java.util.*;

public class ExecuteScreenController implements Initializable {

    // ==================== FXML Controls ====================

    @FXML private Label usernameLabel;
    @FXML private Label availableCreditsLabel;
    @FXML private ComboBox<String> architectureSelector;
    @FXML private Button executeButton;
    @FXML private Button debugButton;
    @FXML private Button stopButton;
    @FXML private Button backToDashboardButton;

    // Instructions Tab
    @FXML private TableView<InstructionData> instructionsTable;
    @FXML private TableColumn<InstructionData, Integer> instNumberCol;
    @FXML private TableColumn<InstructionData, String> instTypeCol;
    @FXML private TableColumn<InstructionData, String> instCommandCol;
    @FXML private TableColumn<InstructionData, Integer> instCyclesCol;
    @FXML private TableColumn<InstructionData, String> instArchCol;

    @FXML private TextField summaryField;
    @FXML private TextArea architectureSummaryArea;

    // Execution Tab
    @FXML private TableView<VariableState> variablesTable;
    @FXML private TableColumn<VariableState, String> variableNameColumn;
    @FXML private TableColumn<VariableState, Integer> variableValueColumn;

    @FXML private Label cyclesLabel;
    @FXML private Label resultLabel;
    @FXML private Label creditsSpentLabel;
    @FXML private Label statusLabel;

    // Expanded Program Tab
    @FXML private TableView<InstructionData> expandedInstructionsTable;
    @FXML private TableColumn<InstructionData, Integer> expInstNumberCol;
    @FXML private TableColumn<InstructionData, String> expInstTypeCol;
    @FXML private TableColumn<InstructionData, String> expInstCommandCol;
    @FXML private TableColumn<InstructionData, Integer> expInstCyclesCol;
    @FXML private TableColumn<InstructionData, String> expInstArchCol;

    // ==================== Data ====================

    private String currentUsername;
    private Integer currentCredits = 0;
    private ProgramDTO currentProgram;
    private FunctionDTO currentFunction;

    private final Gson gson = new Gson();
    private final ObservableList<InstructionData> originalInstructions = FXCollections.observableArrayList();
    private final ObservableList<InstructionData> expandedInstructions = FXCollections.observableArrayList();
    private final ObservableList<VariableState> variables = FXCollections.observableArrayList();

    private final List<InstructionInfo> instructionsData = new ArrayList<>();
    private final Map<Integer, Integer> unsupportedInstructionsPerArch = new HashMap<>();

    // Constants
    private static final int CREDIT_COST_PER_EXECUTION = 10;
    private static final String EXECUTE_URL = "http://localhost:8080/s_emulator_server_war_exploded/api/execute";

    // ==================== Initialization ====================

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupArchitectureSelector();
        setupEventHandlers();
    }

    private void setupTableColumns() {
        // Original Instructions Table
        instNumberCol.setCellValueFactory(new PropertyValueFactory<>("number"));
        instTypeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        instCommandCol.setCellValueFactory(new PropertyValueFactory<>("command"));
        instCyclesCol.setCellValueFactory(new PropertyValueFactory<>("cycles"));
        instArchCol.setCellValueFactory(new PropertyValueFactory<>("architecture"));
        instructionsTable.setItems(originalInstructions);

        // Expanded Instructions Table
        expInstNumberCol.setCellValueFactory(new PropertyValueFactory<>("number"));
        expInstTypeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        expInstCommandCol.setCellValueFactory(new PropertyValueFactory<>("command"));
        expInstCyclesCol.setCellValueFactory(new PropertyValueFactory<>("cycles"));
        expInstArchCol.setCellValueFactory(new PropertyValueFactory<>("architecture"));
        expandedInstructionsTable.setItems(expandedInstructions);

        // Variables Table
        variableNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        variableValueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        variablesTable.setItems(variables);
    }

    private void setupArchitectureSelector() {
        architectureSelector.setItems(FXCollections.observableArrayList("I", "II", "III", "IV"));
        architectureSelector.setValue("I");

        // ✅ Listen for architecture changes
        architectureSelector.setOnAction(e -> onArchitectureChanged());
    }

    private void setupEventHandlers() {
        executeButton.setOnAction(e -> onExecute());
        debugButton.setOnAction(e -> onDebug());
        stopButton.setOnAction(e -> onStop());
        backToDashboardButton.setOnAction(e -> onBackToDashboard());
    }

    // ==================== Public Setters ====================

    public void setUsername(String username) {
        this.currentUsername = username;
        usernameLabel.setText("User: " + (username != null ? username : "N/A"));
    }

    public void setAvailableCredits(Integer credits) {
        this.currentCredits = credits != null ? credits : 0;
        availableCreditsLabel.setText("Available Credits: " + (credits != null ? credits : 0));
        updateExecutionButtons();
    }

    public void setProgramData(ProgramDTO program) {
        this.currentProgram = program;
        loadProgramInstructions();
        calculateUnsupportedInstructions();
        updateArchitectureSummary();
        updateExecutionButtons();
    }

    public void setFunctionData(FunctionDTO function) {
        this.currentFunction = function;
    }

    // ==================== Architecture Handling ====================

    private void onArchitectureChanged() {
        updateArchitectureSummary();
        updateExecutionButtons();
    }

    private void updateArchitectureSummary() {
        String selectedArch = architectureSelector.getValue();
        int archLevel = selectedArch.equals("I") ? 1 : selectedArch.equals("II") ? 2 :
                selectedArch.equals("III") ? 3 : 4;

        StringBuilder summary = new StringBuilder();
        for (int i = 1; i <= 4; i++) {
            int unsupported = unsupportedInstructionsPerArch.getOrDefault(i, 0);
            int totalInstructions = instructionsData.size();
            int supportedInstructions = totalInstructions - unsupported;

            boolean isSelected = (i == archLevel);
            boolean hasProblems = (unsupported > 0);

            String line = String.format("Architecture %d: %d/%d supported",
                    i, supportedInstructions, totalInstructions);

            if (hasProblems) {
                line = "⚠️ " + line + " ❌";
            }
            if (isSelected) {
                line = "► " + line;
            }
            summary.append(line).append("\n");
        }

        architectureSummaryArea.setText(summary.toString());
    }

    private void updateExecutionButtons() {
        if (currentCredits == null) {
            currentCredits = 0;
        }
        String selectedArchStr = architectureSelector.getValue();
        int selectedArch = selectedArchStr.equals("I") ? 1 : selectedArchStr.equals("II") ? 2 :
                selectedArchStr.equals("III") ? 3 : 4;

        int unsupported = unsupportedInstructionsPerArch.getOrDefault(selectedArch, 0);

        // ✅ Calculate required credits
        int requiredCredits = CREDIT_COST_PER_EXECUTION + (instructionsData.size() * selectedArch);

        boolean canExecute = (unsupported == 0) && (currentCredits >= requiredCredits);
        executeButton.setDisable(!canExecute);
        debugButton.setDisable(!canExecute);

        // ✅ Show reason why disabled
        if (!canExecute) {
            String reason = "";
            if (unsupported > 0) {
                reason = "❌ " + unsupported + " unsupported instructions";
                executeButton.setStyle("-fx-text-fill: red;");
                debugButton.setStyle("-fx-text-fill: red;");
            } else if (currentCredits < requiredCredits) {
                reason = "💳 Need " + requiredCredits + " credits, have " + currentCredits;
                executeButton.setStyle("-fx-text-fill: orange;");
                debugButton.setStyle("-fx-text-fill: orange;");
            }
            summaryField.setText(reason);
        } else {
            summaryField.setText("✅ Ready to execute. Cost: " + requiredCredits + " credits");
            executeButton.setStyle("");
            debugButton.setStyle("");
        }
    }

    // ==================== Program Loading ====================

    private void loadProgramInstructions() {
        instructionsData.clear();
        originalInstructions.clear();
        expandedInstructions.clear();

        if (currentProgram != null) {
            // TODO: Parse program XML and populate instructionsData
            // For now, show basic info
            summaryField.setText("Program: " + currentProgram.getProgramName() +
                    "\nBasic Instructions: " + currentProgram.getBasicInstructions() +
                    "\nMax Degree: " + currentProgram.getMaxDegree());
        }
    }

    private void calculateUnsupportedInstructions() {
        unsupportedInstructionsPerArch.clear();
        for (int arch = 1; arch <= 4; arch++) {
            int count = 0;
            for (InstructionInfo instr : instructionsData) {
                if (instr.getArchitecture() > arch) {
                    count++;
                }
            }
            unsupportedInstructionsPerArch.put(arch, count);
        }
    }

    // ==================== Execution Methods ====================

    private void onExecute() {
        if (currentProgram == null) {
            showAlert("Error", "No program selected");
            return;
        }

        String selectedArch = architectureSelector.getValue();
        int archLevel = selectedArch.equals("I") ? 1 : selectedArch.equals("II") ? 2 :
                selectedArch.equals("III") ? 3 : 4;

        // ✅ Show confirmation dialog
        int requiredCredits = CREDIT_COST_PER_EXECUTION + (instructionsData.size() * archLevel);
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm Execution");
        confirmDialog.setHeaderText("Execute Program?");
        confirmDialog.setContentText(
                "Program: " + currentProgram.getProgramName() + "\n" +
                        "Architecture: " + selectedArch + "\n" +
                        "Cost: " + requiredCredits + " credits\n" +
                        "Remaining after: " + (currentCredits - requiredCredits)
        );

        if (confirmDialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            executeProgram(archLevel, false);
        }
    }

    private void onDebug() {
        if (currentProgram == null) {
            showAlert("Error", "No program selected");
            return;
        }

        String selectedArch = architectureSelector.getValue();
        int archLevel = selectedArch.equals("I") ? 1 : selectedArch.equals("II") ? 2 :
                selectedArch.equals("III") ? 3 : 4;

        // ✅ Show confirmation dialog
        int requiredCredits = CREDIT_COST_PER_EXECUTION + (instructionsData.size() * archLevel);
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Start Debug");
        confirmDialog.setHeaderText("Start Debug Mode?");
        confirmDialog.setContentText(
                "Program: " + currentProgram.getProgramName() + "\n" +
                        "Architecture: " + selectedArch + "\n" +
                        "Cost per step: ~" + (requiredCredits / Math.max(1, instructionsData.size())) + " credits"
        );

        if (confirmDialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            executeProgram(archLevel, true);
        }
    }

    private void executeProgram(int architecture, boolean debug) {
        new Thread(() -> {
            try {
                // ✅ קריאה ל-/api/execute
                JsonObject request = new JsonObject();
                request.addProperty("username", currentUsername);
                request.addProperty("programName", currentProgram.getProgramName());
                request.addProperty("architecture", architecture);
                request.addProperty("debug", debug);

                System.out.println("Executing: " + request.toString());

                String response = HttpClientUtil.sendPost(EXECUTE_URL, request.toString());
                JsonObject result = gson.fromJson(response, JsonObject.class);

                Platform.runLater(() -> {
                    if (result.has("success") && result.get("success").getAsBoolean()) {
                        // ✅ עדכן את UI עם התוצאות
                        long cycles = result.get("cycles").getAsLong();
                        long output = result.get("result").getAsLong();
                        int creditsSpent = result.get("creditSpent").getAsInt();
                        int creditsRemaining = result.get("creditsRemaining").getAsInt();

                        updateCycles(cycles);
                        updateResult(output);
                        updateCreditsSpent(creditsSpent);
                        updateStatus("COMPLETED");

                        currentCredits = creditsRemaining;
                        availableCreditsLabel.setText("Available Credits: " + creditsRemaining);
                        updateExecutionButtons();
                    } else {
                        String errorMsg = result.has("message") ?
                                result.get("message").getAsString() : "Unknown error";
                        showAlert("Execution Failed", errorMsg);
                        updateStatus("FAILED");
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert("Error", "Execution error: " + e.getMessage());
                    updateStatus("ERROR");
                });
                e.printStackTrace();
            }
        }).start();
    }

    private void onStop() {
        updateStatus("STOPPED");
        executeButton.setDisable(false);
        debugButton.setDisable(false);
    }

    private void onBackToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/dashboard/Dashboard.fxml"));
            Parent root = loader.load();
            DashboardController dashboardController = loader.getController();

            dashboardController.setUsername(currentUsername);
            dashboardController.setCurrentCredits(currentCredits);

            Scene scene = new Scene(root);
            Stage stage = (Stage) backToDashboardButton.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            showAlert("Error", "Failed to return to dashboard: " + e.getMessage());
        }
    }

    // ==================== UI Update Methods ====================

    public void updateVariable(String name, long value) {
        for (VariableState var : variables) {
            if (var.getName().equals(name)) {
                var.setValue((int)value);
                variablesTable.refresh();
                return;
            }
        }
        variables.add(new VariableState(name, (int)value));
    }

    public void updateCycles(long cycles) {
        if (cyclesLabel != null) {
            cyclesLabel.setText("⏱️ Cycles: " + cycles);
        }
    }

    public void updateResult(long result) {
        if (resultLabel != null) {
            resultLabel.setText("🎯 Result: " + result);
        }
    }

    public void updateCreditsSpent(int spent) {
        if (creditsSpentLabel != null) {
            creditsSpentLabel.setText("💳 Credits spent: " + spent);
        }
    }

    public void updateStatus(String status) {
        if (statusLabel != null) {
            String emoji = "🔴";
            if (status.equals("COMPLETED")) emoji = "✅";
            else if (status.equals("RUNNING...")) emoji = "⏳";
            else if (status.equals("STOPPED")) emoji = "⏹";
            else if (status.equals("FAILED")) emoji = "❌";

            statusLabel.setText(emoji + " Status: " + status);
        }
    }

    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    // ==================== Inner Classes ====================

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

    public static class InstructionInfo {
        private int number;
        private String type;
        private String command;
        private int cycles;
        private int architecture;

        public InstructionInfo(int number, String type, String command, int cycles, int architecture) {
            this.number = number;
            this.type = type;
            this.command = command;
            this.cycles = cycles;
            this.architecture = architecture;
        }

        public int getNumber() { return number; }
        public String getType() { return type; }
        public String getCommand() { return command; }
        public int getCycles() { return cycles; }
        public int getArchitecture() { return architecture; }
    }
}
