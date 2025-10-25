package resources.execute.DebugExecute;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import resources.execute.ExecuteScreenController;

public class DebugExecuteController {

    @FXML private TableView<VariableRow> variablesTable;
    @FXML private TableColumn<VariableRow, String> varNameCol;
    @FXML private TableColumn<VariableRow, Long> varValueCol;

    @FXML private Label cyclesLabel;
    @FXML private Label resultLabel;
    @FXML private Label statusLabel;

    @FXML private ComboBox<Integer> generationCombo;
    @FXML private VBox inputsContainer;

    @FXML private Button startExecutionBtn;
    @FXML private Button startDebugBtn;
    @FXML private Button stopExecutionBtn;
    @FXML private Button resumeExecutionBtn;
    @FXML private Button stepOverBtn;
    @FXML private Button newRunBtn;
    @FXML private Button backBtn;

    private ObservableList<VariableRow> variables = FXCollections.observableArrayList();

    private ExecuteScreenController parentController;

    @FXML
    public void initialize() {
        setupVariablesTable();
        setupGenerationCombo();
        setupEventHandlers();
    }

    private void setupVariablesTable() {
        varNameCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().name));
        varValueCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().value));

        variablesTable.setItems(variables);
    }

    private void setupGenerationCombo() {
        generationCombo.getItems().addAll(1, 2, 3, 4);
        generationCombo.setValue(1);
    }

    private void setupEventHandlers() {
        startExecutionBtn.setOnAction(e -> onExecute());
        startDebugBtn.setOnAction(e -> onDebug());
        stopExecutionBtn.setOnAction(e -> onStop());
        resumeExecutionBtn.setOnAction(e -> onResume());
        stepOverBtn.setOnAction(e -> onStep());
        newRunBtn.setOnAction(e -> onNewRun());
        backBtn.setOnAction(e -> onBack());
    }

    private void onExecute() {
        System.out.println("✓ Execute clicked");
        updateStatus("RUNNING");
    }

    private void onDebug() {
        System.out.println("✓ Debug clicked");
        updateStatus("DEBUG MODE");
        stopExecutionBtn.setDisable(false);
        resumeExecutionBtn.setDisable(false);
        stepOverBtn.setDisable(false);
    }

    private void onStop() {
        System.out.println("✓ Stop clicked");
        updateStatus("STOPPED");
        stopExecutionBtn.setDisable(true);
        resumeExecutionBtn.setDisable(true);
        stepOverBtn.setDisable(true);
    }

    private void onResume() {
        System.out.println("✓ Resume clicked");
        updateStatus("RUNNING");
    }

    private void onStep() {
        System.out.println("✓ Step clicked");
    }

    private void onNewRun() {
        System.out.println("✓ New Run clicked");
        variables.clear();
        updateCycles(0);
        updateResult(0);
        updateStatus("READY");
    }

    private void onBack() {
        System.out.println("✓ Back to Dashboard");
        // Trigger navigation
    }

    // ✅ UPDATE METHODS
    public void updateVariable(String name, long value) {
        for (VariableRow var : variables) {
            if (var.name.equals(name)) {
                var.value = value;
                variablesTable.refresh();
                return;
            }
        }
        variables.add(new VariableRow(name, value));
    }

    public void updateCycles(long cycles) {
        cyclesLabel.setText("⏱️ Cycles: " + cycles);
    }

    public void updateResult(long result) {
        resultLabel.setText("🎯 Result: " + result);
    }

    public void updateStatus(String status) {
        statusLabel.setText("🔴 Status: " + status);
    }

    public void setParentController(ExecuteScreenController parent) {
        this.parentController = parent;
    }

    // ✅ DATA CLASS
    public static class VariableRow {
        public String name;
        public long value;

        public VariableRow(String name, long value) {
            this.name = name;
            this.value = value;
        }
    }
}
