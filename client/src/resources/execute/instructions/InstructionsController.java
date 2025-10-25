package resources.execute.instructions;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import dto.ProgramDTO;

public class InstructionsController {

    @FXML private TableView<InstructionRow> originalTable;
    @FXML private TableView<InstructionRow> expandedTable;
    @FXML private TextField summaryField;

    @FXML private TableColumn<InstructionRow, Integer> origNumberCol;
    @FXML private TableColumn<InstructionRow, String> origTypeCol;
    @FXML private TableColumn<InstructionRow, String> origLabelCol;
    @FXML private TableColumn<InstructionRow, String> origCommandCol;
    @FXML private TableColumn<InstructionRow, Integer> origCyclesCol;

    @FXML private TableColumn<InstructionRow, Integer> expNumberCol;
    @FXML private TableColumn<InstructionRow, String> expTypeCol;
    @FXML private TableColumn<InstructionRow, String> expLabelCol;
    @FXML private TableColumn<InstructionRow, String> expCommandCol;
    @FXML private TableColumn<InstructionRow, Integer> expCyclesCol;

    private ObservableList<InstructionRow> originalInstructions = FXCollections.observableArrayList();
    private ObservableList<InstructionRow> expandedInstructions = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupOriginalTable();
        setupExpandedTable();
    }

    private void setupOriginalTable() {
        origNumberCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().number).asObject());
        origTypeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().type));
        origLabelCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().label));
        origCommandCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().command));
        origCyclesCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().cycles).asObject());

        originalTable.setItems(originalInstructions);
    }

    private void setupExpandedTable() {
        expNumberCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().number).asObject());
        expTypeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().type));
        expLabelCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().label));
        expCommandCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().command));
        expCyclesCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().cycles).asObject());

        expandedTable.setItems(expandedInstructions);
    }

    public void loadProgram(ProgramDTO program) {
        originalInstructions.clear();
        if (program != null && program.getInstruction() != null) {
            int index = 1;
            for (Object instr : program.getInstructions()) {
                originalInstructions.add(new InstructionRow(index++, "TYPE", "LABEL", "Command", 5));
            }
        }
        updateSummary();
    }

    private void updateSummary() {
        int totalInstructions = originalInstructions.size();
        int totalCycles = originalInstructions.stream().mapToInt(i -> i.cycles).sum();
        summaryField.setText(String.format("Total: %d instructions, %d cycles", totalInstructions, totalCycles));
    }

    // ✅ DATA CLASS
    public static class InstructionRow {
        public int number;
        public String type;
        public String label;
        public String command;
        public int cycles;

        public InstructionRow(int number, String type, String label, String command, int cycles) {
            this.number = number;
            this.type = type;
            this.label = label;
            this.command = command;
            this.cycles = cycles;
        }
    }
}
