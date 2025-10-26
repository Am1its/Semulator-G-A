package resources.execute.instructions;

import all.logic.instruction.InstructionData;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;
import java.util.*;

/**
 * Controller for Instructions display during execution
 * Supports expand/collapse/highlight + architecture highlighting
 */
public class InstructionsController {

    // ==================== FXML COMPONENTS ====================

    @FXML private TableView<InstructionData> instructionTable;
    @FXML private TableView<InstructionData> instructionTable1;
    @FXML private TextField summary;

    // Original Program Columns
    @FXML private TableColumn<InstructionData, Integer> numberColumn;
    @FXML private TableColumn<InstructionData, String> typeColumn;
    @FXML private TableColumn<InstructionData, String> labelColumn;
    @FXML private TableColumn<InstructionData, String> commandColumn;
    @FXML private TableColumn<InstructionData, Integer> cyclesColumn;
    @FXML private TableColumn<InstructionData, Integer> Igen;  // Architecture

    // Expanded Program Columns
    @FXML private TableColumn<InstructionData, Integer> numberColumn1;
    @FXML private TableColumn<InstructionData, String> typeColumn1;
    @FXML private TableColumn<InstructionData, String> labelColumn1;
    @FXML private TableColumn<InstructionData, String> commandColumn1;
    @FXML private TableColumn<InstructionData, Integer> cyclesColumn1;
    @FXML private TableColumn<InstructionData, Integer> Hgen;  // Architecture

    // ==================== DATA ====================

    private ObservableList<InstructionData> originalInstructions = FXCollections.observableArrayList();
    private ObservableList<InstructionData> expandedInstructions = FXCollections.observableArrayList();

    private int selectedArchitecture = 1;  // I-IV
    private int highlightedInstructionIndex = -1;

    // ==================== INITIALIZATION ====================

    public void initialize() {
        setupTableColumns();
        setupRowFactories();
    }

    private void setupTableColumns() {
        // Original Program Table
        numberColumn.setCellValueFactory(new PropertyValueFactory<>("number"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        labelColumn.setCellValueFactory(new PropertyValueFactory<>("label"));
        commandColumn.setCellValueFactory(new PropertyValueFactory<>("command"));
        cyclesColumn.setCellValueFactory(new PropertyValueFactory<>("cycles"));
        Igen.setCellValueFactory(new PropertyValueFactory<>("architecture"));

        instructionTable.setItems(originalInstructions);

        // Expanded Program Table
        numberColumn1.setCellValueFactory(new PropertyValueFactory<>("number"));
        typeColumn1.setCellValueFactory(new PropertyValueFactory<>("type"));
        labelColumn1.setCellValueFactory(new PropertyValueFactory<>("label"));
        commandColumn1.setCellValueFactory(new PropertyValueFactory<>("command"));
        cyclesColumn1.setCellValueFactory(new PropertyValueFactory<>("cycles"));
        Hgen.setCellValueFactory(new PropertyValueFactory<>("architecture"));

        instructionTable1.setItems(expandedInstructions);
    }

    private void setupRowFactories() {
        // Row highlighting for unsupported instructions
        instructionTable.setRowFactory(tv -> new TableRow<InstructionData>() {
            @Override
            protected void updateItem(InstructionData item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else {
                    // Highlight unsupported
                    if (item.getArchitecture() > selectedArchitecture) {
                        setStyle("-fx-background-color: #ffcccc;");  // Red
                    }
                    // Highlight current execution
                    else if (getIndex() == highlightedInstructionIndex) {
                        setStyle("-fx-background-color: #ccffcc;");  // Green
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        instructionTable1.setRowFactory(tv -> new TableRow<InstructionData>() {
            @Override
            protected void updateItem(InstructionData item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else {
                    if (item.getArchitecture() > selectedArchitecture) {
                        setStyle("-fx-background-color: #ffcccc;");
                    } else if (getIndex() == highlightedInstructionIndex) {
                        setStyle("-fx-background-color: #ccffcc;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });
    }

    // ==================== PUBLIC SETTERS ====================

    public void setOriginalInstructions(List<InstructionData> instructions) {
        this.originalInstructions.clear();
        if (instructions != null) {
            this.originalInstructions.addAll(instructions);
        }
        instructionTable.refresh();
    }

    public void setExpandedInstructions(List<InstructionData> instructions) {
        this.expandedInstructions.clear();
        if (instructions != null) {
            this.expandedInstructions.addAll(instructions);
        }
        instructionTable1.refresh();
    }

    public void setSummary(String text) {
        if (summary != null) {
            summary.setText(text);
        }
    }

    // ==================== ARCHITECTURE HIGHLIGHTING ====================

    /**
     * Update highlighted instructions based on selected architecture
     */
    public void setSelectedArchitecture(int architecture) {
        this.selectedArchitecture = architecture;
        instructionTable.refresh();
        instructionTable1.refresh();
    }

    /**
     * Get count of unsupported instructions for given architecture
     */
    public int getUnsupportedInstructionCount(int architecture) {
        int count = 0;
        for (InstructionData instr : originalInstructions) {
            if (instr.getArchitecture() > architecture) {
                count++;
            }
        }
        return count;
    }

    /**
     * Highlight current executing instruction
     */
    public void highlightInstruction(int lineIndex) {
        this.highlightedInstructionIndex = lineIndex;
        instructionTable.refresh();
        instructionTable1.refresh();
    }

    /**
     * Clear highlight
     */
    public void clearHighlight() {
        this.highlightedInstructionIndex = -1;
        instructionTable.refresh();
        instructionTable1.refresh();
    }

    // ==================== EXPAND/COLLAPSE ====================

    /**
     * Expand selected instruction (show related expanded instructions)
     */
    public void expandInstruction(int lineIndex) {
        if (lineIndex >= 0 && lineIndex < originalInstructions.size()) {
            InstructionData instr = originalInstructions.get(lineIndex);
            // TODO: Load expanded version from program
            System.out.println("Expanding instruction: " + instr.getCommand());
        }
    }

    /**
     * Collapse - show only original instructions
     */
    public void collapseAll() {
        // Simply show original table
        instructionTable.requestFocus();
    }

    // ==================== HELPER CLASSES ====================

    public static class InstructionData {
        private int number;
        private String type;
        private String label;
        private String command;
        private int cycles;
        private int architecture;

        public InstructionData(int number, String type, String label, String command, int cycles, int architecture) {
            this.number = number;
            this.type = type;
            this.label = label;
            this.command = command;
            this.cycles = cycles;
            this.architecture = architecture;
        }

        // Getters
        public int getNumber() { return number; }
        public String getType() { return type; }
        public String getLabel() { return label; }
        public String getCommand() { return command; }
        public int getCycles() { return cycles; }
        public int getArchitecture() { return architecture; }
    }
}
