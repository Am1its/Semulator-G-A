package resources.execute;

import all.logic.program.Program;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dto.FunctionDTO;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.beans.property.ReadOnlyObjectWrapper;

import dto.ProgramDTO;
import http.HttpClientUtil;
import resources.dashboard.DashboardController;


import java.io.IOException;
import java.util.*;

public class ExecuteScreenController  {

    // ✅ HEADER ELEMENTS
    @FXML private Label usernameLabel;
    @FXML private Label availableCreditsLabel;
    @FXML private ComboBox<Integer> architectureSelector;

    // ✅ INSTRUCTION TABLE
    @FXML private TableView<InstructionInfo> instructionsTable;
    @FXML private TableColumn<InstructionInfo, Integer> instNumberCol;
    @FXML private TableColumn<InstructionInfo, String> instTypeCol;
    @FXML private TableColumn<InstructionInfo, String> instCommandCol;
    @FXML private TableColumn<InstructionInfo, Integer> instCyclesCol;
    @FXML private TableColumn<InstructionInfo, Integer> instArchCol;

    // ✅ DEBUG/EXECUTION ELEMENTS
    @FXML private VBox variablesPanel;
    @FXML private VBox cyclesPanel;
    @FXML private TableView<Variable> variablesTable;
    @FXML private TableColumn<Variable, String> variableNameColumn;
    @FXML private TableColumn<Variable, Long> variableValueColumn;

    @FXML private TextField summaryField;
    @FXML private TextArea architectureSummaryArea;

    // ✅ BUTTONS
    @FXML private Button executeButton;
    @FXML private Button debugButton;
    @FXML private Button stopButton;
    @FXML private Button backToDashboardButton;

    // ✅ STATUS LABELS
    @FXML private Label cyclesLabel;
    @FXML private Label resultLabel;
    @FXML private Label statusLabel;

    // ✅ DATA STORAGE
    private String currentUsername;
    private int currentCredits;
    private Map<Integer, Integer> unsupportedInstructionsPerArch = new HashMap<>();
    private ProgramDTO currentProgram;
    private FunctionDTO currentFunction;
    private ObservableList<InstructionInfo> instructionsData = FXCollections.observableArrayList();
    private ObservableList<Variable> variablesData = FXCollections.observableArrayList();

    private static final String EXECUTE_URL = "http://localhost:8080/server/execute";
    private Gson gson = new Gson();

    @FXML
    public void initialize() {
        setupArchitectureSelector();
        setupInstructionTableColumns();
        setupVariablesTableColumns();
        setupEventHandlers();
    }


    // ✅ Setup Architecture ComboBox (1-4)
    private void setupArchitectureSelector() {
        architectureSelector.getItems().addAll(1, 2, 3, 4);
        architectureSelector.setValue(1);
        architectureSelector.setOnAction(e -> onArchitectureChanged());
    }

    // ✅ Setup Instructions Table Columns - FIXED
    private void setupInstructionTableColumns() {
        instNumberCol.setCellValueFactory(new PropertyValueFactory<>("number"));
        instTypeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        instCommandCol.setCellValueFactory(new PropertyValueFactory<>("command"));
        instCyclesCol.setCellValueFactory(new PropertyValueFactory<>("cycles"));
        instArchCol.setCellValueFactory(new PropertyValueFactory<>("architecture"));

        instructionsTable.setItems(instructionsData);
    }



    // ✅ Setup Variables Table Columns - FIXED
    private void setupVariablesTableColumns() {
        variableNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        variableValueColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getValue())
        );

        variablesTable.setItems(variablesData);
    }

    private void setupEventHandlers() {
        executeButton.setOnAction(e -> onExecute());
        debugButton.setOnAction(e -> onDebug());
        stopButton.setOnAction(e -> onStop());
        backToDashboardButton.setOnAction(e -> onBackToDashboard());
    }

    // ✅ When architecture changes
    private void onArchitectureChanged() {
        updateArchitectureSummary();
        updateExecutionButtons();
    }

    // ✅ Update summary showing unsupported instructions per architecture
    private void updateArchitectureSummary() {
        int selectedArch = architectureSelector.getValue();

        StringBuilder summary = new StringBuilder();
        for (int i = 1; i <= 4; i++) {
            int unsupported = unsupportedInstructionsPerArch.getOrDefault(i, 0);
            boolean isSelected = (i == selectedArch);
            boolean hasProblems = (unsupported > 0);

            String line = String.format("Architecture %d: %d unsupported", i, unsupported);
            if (hasProblems) {
                line = "⚠️ " + line;
            }
            if (isSelected) {
                line = "► " + line;
            }
            summary.append(line).append("\n");
        }

        architectureSummaryArea.setText(summary.toString());
    }

    // ✅ Update Execute/Debug buttons based on architecture & credits
    private void updateExecutionButtons() {
        int selectedArch = architectureSelector.getValue();
        int unsupported = unsupportedInstructionsPerArch.getOrDefault(selectedArch, 0);

        boolean canExecute = (unsupported == 0) && (currentCredits > 0);
        executeButton.setDisable(!canExecute);
        debugButton.setDisable(!canExecute);

        if (!canExecute) {
            if (unsupported > 0) {
                executeButton.setStyle("-fx-text-fill: red;");
                debugButton.setStyle("-fx-text-fill: red;");
            } else if (currentCredits <= 0) {
                executeButton.setStyle("-fx-text-fill: orange;");
                debugButton.setStyle("-fx-text-fill: orange;");
            }
        }
    }

    // ✅ Execute Program
    private void onExecute() {
        if (currentProgram == null) {
            return;
        }

        int selectedArch = architectureSelector.getValue();
        executeProgram(selectedArch, false);
    }

    // ✅ Debug Program
    private void onDebug() {
        if (currentProgram == null) {
            return;
        }

        int selectedArch = architectureSelector.getValue();
        executeProgram(selectedArch, true);
    }

    // ✅ Execute on Server
    private void executeProgram(int architecture, boolean debug) {
        new Thread(() -> {
            try {
                JsonObject request = new JsonObject();
                request.addProperty("username", currentUsername);
                request.addProperty("programName", currentProgram.getProgramName());
                request.addProperty("architecture", architecture);
                request.addProperty("debug", debug);

                String response = HttpClientUtil.sendPost(EXECUTE_URL, request.toString());
                JsonObject result = gson.fromJson(response, JsonObject.class);

                Platform.runLater(() -> {
                    if (result.has("success") && result.get("success").getAsBoolean()) {
                        long cycles = result.get("cycles").getAsLong();
                        long output = result.get("result").getAsLong();

                        updateCycles(cycles);
                        updateResult(output);
                        updateStatus("COMPLETED");

                    }
                });
            } catch (Exception e) {
            }
        }).start();
    }

    private void onStop() {
        System.out.println("✓ Stop execution");
        updateStatus("STOPPED");
    }

    private void onBackToDashboard() {
        System.out.println("✓ Returning to Dashboard");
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
            e.printStackTrace();
        }
    }

    // ✅ PUBLIC SETTERS
    public void setUsername(String username) {
        this.currentUsername = username;
        usernameLabel.setText("User: " + username);
    }

    public void setAvailableCredits(int credits) {
        this.currentCredits = credits;
        availableCreditsLabel.setText("Available Credits: " + credits);
    }

    public void setProgramData(ProgramDTO program) {
        this.currentProgram = program;
        loadInstructions(program);
        calculateUnsupportedInstructions();
        updateArchitectureSummary();
    }



    // ✅ Load instructions from ProgramDTO
    private void loadInstructions(ProgramDTO program) {
        instructionsData.clear();
        if (program != null && program.getInstructions() != null) {
            int index = 1;
            for (Object instr : program.getInstructions()) {
                InstructionInfo info = new InstructionInfo(
                        index++,
                        "INSTRUCTION",
                        "Command",
                        5,
                        1
                );
                instructionsData.add(info);
            }
        }
    }

    // ✅ Calculate unsupported instructions per architecture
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

    // ✅ Update display methods
    public void updateVariable(String name, long value) {
        for (Variable var : variablesData) {
            if (var.getName().equals(name)) {
                var.setValue(value);
                variablesTable.refresh();
                return;
            }
        }
        variablesData.add(new Variable(name, value));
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

    public void updateStatus(String status) {
        if (statusLabel != null) {
            statusLabel.setText("🔴 Status: " + status);
        }
    }


    // ✅ DATA CLASSES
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


    public static class Variable {
        private String name;
        private long value;

        public Variable(String name, long value) {
            this.name = name;
            this.value = value;
        }

        public String getName() { return name; }
        public long getValue() { return value; }
        public void setValue(long v) { this.value = v; }
    }
}
