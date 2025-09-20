package component.instructions;

import all.logic.execution.HistoryDTO;
import all.logic.instruction.InstructionDTO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.List;

/**
 * Controller for Instructions component
 * Manages display of program instructions and history
 */
public class InstructionsController {

    @FXML private TableView<InstructionDTO> instructionTable;
    @FXML private TableView<HistoryDTO> historyTable;
    @FXML private TextField summary;

    // Highlight options
    private String selectedHighlightOption = "None";
    private String currentHighlightTarget = null;

    // Table columns for instructions
    @FXML private TableColumn<InstructionDTO, Integer> numberColumn;
    @FXML private TableColumn<InstructionDTO, Character> typeColumn;
    @FXML private TableColumn<InstructionDTO, String> labelColumn;
    @FXML private TableColumn<InstructionDTO, String> commandColumn;
    @FXML private TableColumn<InstructionDTO, Integer> cyclesColumn;
    // Table columns for history instructions
    @FXML private TableColumn<InstructionDTO, Integer> HnumberColumn;
    @FXML private TableColumn<InstructionDTO, Character> HtypeColumn;
    @FXML private TableColumn<InstructionDTO, String> HlabelColumn;
    @FXML private TableColumn<InstructionDTO, String> HcommandColumn;
    @FXML private TableColumn<InstructionDTO, Integer> HcyclesColumn;

    // Data lists
    private ObservableList<InstructionDTO> instructionData = FXCollections.observableArrayList();
    private ObservableList<InstructionDTO> selectedInstructionChain = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupInstructionTable();
        setupHistoryTable();
        setupEventHandlers();
    }

    /**
     * Setup the instructions table
     */
    private void setupInstructionTable() {
        // Set up columns
        if (numberColumn == null) {
            // Create columns if not injected from FXML
            createTableColumns();
            setupRowHighlighting();
        }

        // Configure column cell value factories
        numberColumn.setCellValueFactory(new PropertyValueFactory<>("number"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        labelColumn.setCellValueFactory(cellData -> {
            InstructionDTO instruction = cellData.getValue();
            String labelText = instruction.getLabel() != null ?
                    instruction.getLabel().getLabelRepresentation() : "";
            return new javafx.beans.property.SimpleStringProperty(labelText);
        });
        commandColumn.setCellValueFactory(new PropertyValueFactory<>("command"));
        cyclesColumn.setCellValueFactory(new PropertyValueFactory<>("cycles"));

        // Set data
        instructionTable.setItems(instructionData);

        // Configure table properties
        instructionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Add row selection listener
        instructionTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        showInstructionChain(newSelection);
                    }
                }
        );
    }

    /**
     * Create table columns programmatically if not injected from FXML
     */
    @SuppressWarnings("unchecked")
    private void createTableColumns() {
        numberColumn = new TableColumn<>("Number");
        typeColumn = new TableColumn<>("Type");
        labelColumn = new TableColumn<>("Label");
        commandColumn = new TableColumn<>("Command");
        cyclesColumn = new TableColumn<>("Cycles");

        // Set preferred widths
        numberColumn.setPrefWidth(60);
        typeColumn.setPrefWidth(50);
        labelColumn.setPrefWidth(80);
        commandColumn.setPrefWidth(200);
        cyclesColumn.setPrefWidth(60);

        // Add columns to table
        instructionTable.getColumns().addAll(
                numberColumn, typeColumn, labelColumn, commandColumn, cyclesColumn
        );
    }

    /**
     * Setup the history table (lower table)
     */
    private void setupHistoryTable() {
        if (historyTable != null) {
            /*// Create columns for history table
            TableColumn<HistoryDTO, Integer> runColumn = new TableColumn<>("Run #");
            TableColumn<HistoryDTO, Integer> degreeColumn = new TableColumn<>("Degree");
            TableColumn<HistoryDTO, String> inputsColumn = new TableColumn<>("Inputs");
            TableColumn<HistoryDTO, Long> resultColumn = new TableColumn<>("Result");
            TableColumn<HistoryDTO, Integer> cyclesHistoryColumn = new TableColumn<>("Cycles");

            // Set cell value factories
            runColumn.setCellValueFactory(new PropertyValueFactory<>("runNum"));
            degreeColumn.setCellValueFactory(new PropertyValueFactory<>("degree"));
            inputsColumn.setCellValueFactory(cellData -> {
                String inputsStr = String.join(", ", cellData.getValue().getInputs());
                return new javafx.beans.property.SimpleStringProperty(inputsStr);
            });
            resultColumn.setCellValueFactory(new PropertyValueFactory<>("resultY"));
            cyclesHistoryColumn.setCellValueFactory(new PropertyValueFactory<>("totalCycles"));

            // Add columns
            historyTable.getColumns().addAll(
                    runColumn, degreeColumn, inputsColumn, resultColumn, cyclesHistoryColumn
            );

            historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        */}
    }

    /**
     * Setup event handlers
     */
    private void setupEventHandlers() {
        // Summary field setup
        if (summary != null) {
            summary.setEditable(false);
            summary.setPromptText("Select an instruction to see details");
        }
    }

    /**
     * Show instruction chain for selected instruction
     */
    private void showInstructionChain(InstructionDTO instruction) {
        selectedInstructionChain.clear();

        // Build chain from instruction and its parents
        InstructionDTO current = instruction;
        while (current != null) {
            selectedInstructionChain.add(0, current); // Add at beginning
            current = current.getParent();
        }

        // Update summary
        if (summary != null) {
            StringBuilder summaryText = new StringBuilder();
            summaryText.append("Instruction #").append(instruction.getNumber());
            summaryText.append(" (").append(instruction.getType()).append(") ");
            summaryText.append(instruction.getCommand());
            summaryText.append(" - ").append(instruction.getCycles()).append(" cycles");

            if (instruction.getParent() != null) {
                summaryText.append(" [Has parent chain: ").append(selectedInstructionChain.size()).append(" levels]");
            }

            summary.setText(summaryText.toString());
        }
    }

    private void setupRowHighlighting() {
        instructionTable.setRowFactory(tv -> new TableRow<InstructionDTO>() {
            @Override
            protected void updateItem(InstructionDTO item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setStyle("");
                } else if (shouldHighlightInstruction(item)) {
                    // הדגש בצבע צהוב עם טקסט מודגש
                    setStyle("-fx-background-color: #ffeb3b; -fx-font-weight: bold;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    /**
     * Check if instruction should be highlighted based on current selection
     */
    private boolean shouldHighlightInstruction(InstructionDTO instruction) {
        if ("None".equals(selectedHighlightOption) || currentHighlightTarget == null) {
            return false;
        }

        switch (selectedHighlightOption) {
            case "Synthetic":
                // הדגש רק הוראות סינתטיות
                return "synthetic".equalsIgnoreCase(instruction.getType().toString());

            case "Basic":
                // הדגש רק הוראות בסיסיות
                return "basic".equalsIgnoreCase(instruction.getType().toString());

            case "All":
                // הדגש הכל - זה לא באמת שימושי, אבל לשלמות
                return true;

            default:
                // אם זה לא אחת מהאופציות הקבועות, זה כנראה תווית או משתנה ספציפי
                return highlightByLabelOrVariable(instruction, currentHighlightTarget);
        }
    }

    /**
     * Check if instruction contains the specified label or variable
     */
    private boolean highlightByLabelOrVariable(InstructionDTO instruction, String target) {
        if (target == null || target.trim().isEmpty()) {
            return false;
        }

        target = target.trim();

        // בדיקת תווית
        if (instruction.getLabel() != null &&
                target.equals(instruction.getLabel().getLabelRepresentation())) {
            return true;
        }

        // בדיקת משתנים בפקודה
        String command = instruction.getCommand();
        if (command != null && command.contains(target)) {
            // בדיקה מדויקת יותר - מחפש את המשתנה כמילה שלמה
            return command.matches(".*\\b" + target + "\\b.*");
        }

        return false;
    }

    // ==================== PUBLIC INTERFACE ====================

    /**
     * Update instructions display
     */
    public void updateInstructions(List<InstructionDTO> instructions) {
        instructionData.clear();
        if (instructions != null) {
            instructionData.addAll(instructions);
        }

        // Update summary
        if (summary != null) {
            summary.setText("Instructions loaded: " + instructionData.size());
        }

        // Clear selection
        instructionTable.getSelectionModel().clearSelection();
        selectedInstructionChain.clear();
    }

    /**
     * Update history display (for the lower table)
     */
    public void updateHistory(List<HistoryDTO> history) {
        if (historyTable != null) {
            ObservableList<HistoryDTO> historyData = FXCollections.observableArrayList();
            if (history != null) {
                historyData.addAll(history);
            }
            historyTable.setItems(historyData);
        }
    }

    /**
     * Get currently selected instruction
     */
    public InstructionDTO getSelectedInstruction() {
        return instructionTable.getSelectionModel().getSelectedItem();
    }

    /**
     * Get instruction chain for selected instruction
     */
    public List<InstructionDTO> getSelectedInstructionChain() {
        return FXCollections.unmodifiableObservableList(selectedInstructionChain);
    }

    /**
     * Highlight specific instruction
     */
    public void highlightInstruction(int instructionNumber) {
        for (int i = 0; i < instructionData.size(); i++) {
            if (instructionData.get(i).getNumber() == instructionNumber) {
                instructionTable.getSelectionModel().select(i);
                instructionTable.scrollTo(i);
                break;
            }
        }
    }



    // ==================== GETTERS ====================

    public TableView<InstructionDTO> getInstructionTable() {
        return instructionTable;
    }

    public int getInstructionCount() {
        return instructionData.size();
    }

    // ==================== HIGHLIGHTING METHODS ====================

    /**
     * Set highlighting option and target
     */
    public void setHighlighting(String option, String target) {
        this.selectedHighlightOption = option;
        this.currentHighlightTarget = target;
        refreshHighlighting();
    }

    /**
     * Highlight instructions by type (Synthetic, Basic, All, None)
     */
    public void highlightByType(String type) {
        setHighlighting(type, null);
    }

    /**
     * Highlight instructions that use specific label
     */
    public void highlightByLabel(String label) {
        setHighlighting("Label", label);
    }

    /**
     * Highlight instructions that use specific variable
     */
    public void highlightByVariable(String variable) {
        setHighlighting("Variable", variable);
    }

    /**
     * Clear all highlighting
     */
    public void clearHighlighting() {
        setHighlighting("None", null);
    }

    /**
     * Refresh highlighting display
     */
    private void refreshHighlighting() {
        if (instructionTable != null) {
            instructionTable.refresh();
        }
    }
}