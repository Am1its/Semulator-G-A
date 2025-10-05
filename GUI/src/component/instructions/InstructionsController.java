package component.instructions;

import all.logic.execution.HistoryDTO;
import all.logic.instruction.InstructionDTO;
import all.logic.instruction.Quote;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.*;

import utils.AnimationManager;


/**
 * Controller for Instructions component
 * Manages display of program instructions with highlighting and history functionality
 */
public class InstructionsController {

    // ==================== FXML COMPONENTS ====================

    // Main instruction table
    @FXML
    private TableView<InstructionDTO> instructionTable;
    @FXML
    private TextField summary;

    // Main table columns
    @FXML
    private TableColumn<InstructionDTO, Integer> numberColumn;
    @FXML
    private TableColumn<InstructionDTO, Character> typeColumn;
    @FXML
    private TableColumn<InstructionDTO, String> labelColumn;
    @FXML
    private TableColumn<InstructionDTO, String> commandColumn;
    @FXML
    private TableColumn<InstructionDTO, Integer> cyclesColumn;

    // History table (bottom table for instruction chain)
    @FXML
    private TableView<InstructionDTO> instructionTable1;
    @FXML
    private TableColumn<InstructionDTO, Integer> numberColumn1;
    @FXML
    private TableColumn<InstructionDTO, Character> typeColumn1;
    @FXML
    private TableColumn<InstructionDTO, String> labelColumn1;
    @FXML
    private TableColumn<InstructionDTO, String> commandColumn1;
    @FXML
    private TableColumn<InstructionDTO, Integer> cyclesColumn1;

    // ==================== DATA COLLECTIONS ====================

    private ObservableList<InstructionDTO> instructionData = FXCollections.observableArrayList();
    private ObservableList<InstructionDTO> historyChainData = FXCollections.observableArrayList();

    // ==================== HIGHLIGHTING STATE ====================

    private String selectedHighlightOption = "None";
    private String currentHighlightTarget = null;

    // ==================== INITIALIZATION ====================

    @FXML
    public void initialize() {
        setupInstructionTable();
        setupHistoryTable();
        setupEventHandlers();
    }

    /**
     * Setup the main instructions table
     */
    private void setupInstructionTable() {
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

        // Set data and configure table
        instructionTable.setItems(instructionData);
        instructionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Setup row highlighting functionality
        setupRowHighlighting();

        // Add row selection listener for history display
        instructionTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        showInstructionChain(newSelection);//this row
                    }
                }
        );
    }

    /**
     * Setup the history table (bottom table for instruction chain)
     */
    private void setupHistoryTable() {
        if (instructionTable1 != null) {
            // Configure column cell value factories for history table
            numberColumn1.setCellValueFactory(new PropertyValueFactory<>("number"));
            typeColumn1.setCellValueFactory(new PropertyValueFactory<>("type"));
            labelColumn1.setCellValueFactory(cellData -> {
                InstructionDTO instruction = cellData.getValue();
                String labelText = instruction.getLabel() != null ?
                        instruction.getLabel().getLabelRepresentation() : "";
                return new javafx.beans.property.SimpleStringProperty(labelText);
            });
            commandColumn1.setCellValueFactory(new PropertyValueFactory<>("command"));
            cyclesColumn1.setCellValueFactory(new PropertyValueFactory<>("cycles"));

            // Set data and configure table
            instructionTable1.setItems(historyChainData);
            instructionTable1.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        }
    }

    /**
     * Setup event handlers
     */
    private void setupEventHandlers() {
        // Summary field setup
        if (summary != null) {
            summary.setEditable(false);
            summary.setPromptText("Select an instruction to see details and statistics");
        }

        // Add selection listener with animation
        instructionTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                // Animate when instruction is selected
                if (AnimationManager.areAnimationsEnabled()) {
                    int rowIndex = instructionData.indexOf(newSelection);
                    AnimationManager.animateTableHighlight(instructionTable, rowIndex);
                }
                showInstructionChain(newSelection);
            }
        });
    }

    // ==================== ROW HIGHLIGHTING ====================

    /**
     * Setup row highlighting functionality with different colors for labels and variables
     */
    private void setupRowHighlighting() {
        instructionTable.setRowFactory(tv -> new TableRow<InstructionDTO>() {
            @Override
            protected void updateItem(InstructionDTO item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setStyle("");
                } else if (shouldHighlightInstruction(item)) {
                    String highlightStyle = getHighlightStyle();
                    setStyle(highlightStyle);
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
        if (currentHighlightTarget == null || "None".equals(selectedHighlightOption)) {
            return false;
        }

        return highlightByLabelOrVariable(instruction, currentHighlightTarget);
    }

    /**
     * Get appropriate highlight style based on selection type
     */
    private String getHighlightStyle() {
        if (selectedHighlightOption.startsWith("Label")) {
            // Green background for labels
            return "-fx-background-color: #a5d6a7; -fx-font-weight: bold;";
        } else if (selectedHighlightOption.startsWith("Var")) {
            // Light blue background for variables
            return "-fx-background-color: #81d4fa; -fx-font-weight: bold;";
        } else {
            // Default yellow background
            return "-fx-background-color: #ffeb3b; -fx-font-weight: bold;";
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

        // Check for label match
        if (instruction.getLabel() != null) {
            String labelText = instruction.getLabel().getLabelRepresentation();
            if (target.equals(labelText)) {
                return true;
            }
        }

        // Check for variable in command
        String command = instruction.getCommand();
        if (command != null && command.contains(target)) {
            // Use regex to match whole words only
            return command.matches(".*\\b" + target + "\\b.*");
        }

        return false;
    }

    // ==================== INSTRUCTION CHAIN DISPLAY ====================

    /**
     * Show instruction chain for selected instruction in history table
     */
    private void showInstructionChain(InstructionDTO instruction) {
        historyChainData.clear();

        // Build chain from instruction and its parents (oldest first)
        List<InstructionDTO> chain = new ArrayList<>();
        InstructionDTO current = instruction;

        while (current != null) {
            chain.add(0, current); // Add at beginning - oldest first
            current = current.getParent();
        }

        historyChainData.addAll(chain);
        updateSummary(instruction, chain.size());
    }

    /**
     * Update summary with instruction details and statistics
     */
    private void updateSummary(InstructionDTO instruction, int chainLength) {
        if (summary != null) {
            StringBuilder summaryText = new StringBuilder();

            // Current instruction details
            summaryText.append("Instruction #").append(instruction.getNumber());
            summaryText.append(" | Type: ").append(instruction.getType());
            summaryText.append(" | Command: ").append(instruction.getCommand());
            summaryText.append(" | Cycles: ").append(instruction.getCycles());

            // Chain information
            if (chainLength > 1) {
                summaryText.append(" | History chain: ").append(chainLength).append(" levels");
            }

            summary.setText(summaryText.toString());
        }
    }

    // ==================== PUBLIC INTERFACE ====================

    /**
     * Update instructions display with new instruction list
     */
    public void updateInstructions(List<InstructionDTO> instructions) {
        instructionData.clear();
        historyChainData.clear(); // Clear history chain as well

        if (instructions != null) {
            instructionData.addAll(instructions);
        }

        // Update summary with statistics
        updateInstructionStatistics();

        // Clear selection
        instructionTable.getSelectionModel().clearSelection();
    }

    /**
     * Update summary with instruction statistics
     */
    /**
     * Update summary with instruction statistics
     */
    public void updateInstructionStatistics() {
        clearInstructionHighlight();
        historyChainData.clear();
        if (summary != null) {
            int basicCount = 0;
            int syntheticCount = 0;

            for (InstructionDTO instruction : instructionData) {
                char type = instruction.getType(); // Get char directly

                if (type == 'B') {  // Compare char directly
                    basicCount++;
                } else if (type == 'S') {  // Compare char directly
                    syntheticCount++;
                }
            }

            summary.setText("Total: " + instructionData.size() +
                    " instructions | Basic: " + basicCount +
                    " | Synthetic: " + syntheticCount);
        }
    }


    // ==================== HIGHLIGHTING METHODS ====================

    /**
     * Highlight instructions by selected option from ComboBox
     */

    public void highlightByType(String selectedItem) {
        System.out.println("Highlighting: " + selectedItem);

        if (selectedItem == null || "None".equals(selectedItem) || "Highlight".equals(selectedItem)) {
            clearHighlighting();
            return;
        }

        // Animate the table when highlighting starts
        if (AnimationManager.areAnimationsEnabled()) {
            AnimationManager.animateTableHighlight(instructionTable, -1); // -1 means highlight whole table
        }

        // Determine highlight type and extract target
        if (selectedItem.startsWith("Label: ")) {
            this.selectedHighlightOption = "Label";
            this.currentHighlightTarget = selectedItem.substring(7); // Remove "Label: "
        } else if (selectedItem.startsWith("Var: ")) {
            this.selectedHighlightOption = "Var";
            this.currentHighlightTarget = selectedItem.substring(5); // Remove "Var: "
        } else {
            // Fallback for direct target
            this.selectedHighlightOption = "Target";
            this.currentHighlightTarget = selectedItem;
        }

        refreshHighlighting();
    }

    /**
     * Clear all highlighting
     */
    public void clearHighlighting() {
        this.selectedHighlightOption = "None";
        this.currentHighlightTarget = null;
        refreshHighlighting();
    }

    public Set<String> getVariables() {
        boolean variableFound = false;
        char varType=' ';
        Set<String> variables = new HashSet<>();
        for(InstructionDTO instruction : instructionData) {
            char[] chars = instruction.getCommand().toCharArray();
            for (int i = 0; i < chars.length; i++) {
                if (chars[i] == 'x' || chars[i] == 'y' || chars[i] == 'z') {
                    varType = chars[i];
                    variableFound = true;
                    continue;
                }
                if (variableFound) {
                    if (Character.isDigit(chars[i])) {
                        if(i<chars.length-1)
                        if (Character.isDigit(chars[i + 1])) {
                            String p = String.format("%c%c%c", varType, chars[i++], chars[i + 1]);
                            variables.add(p);
                            continue;
                        }
                        if (varType == 'y')
                            variables.add("y");
                        else {
                            String s = String.format("%c%c", varType, chars[i]);
                            variables.add(s);
                        }
                        variableFound = false;
                    }
                }
            }
        }
        return variables;
    }

    public List<String> getLabels() {
        List<String> usedLabels = new ArrayList<>();
        for(InstructionDTO instruction : instructionData) {
            usedLabels.add(instruction.getLabel().getLabelRepresentation());
        }
        return usedLabels;
    }
    /**
     * Refresh highlighting display
     */
    private void refreshHighlighting() {
        if (instructionTable != null) {
            instructionTable.refresh();
        }
    }

    // ==================== GETTERS ====================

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
        return FXCollections.unmodifiableObservableList(historyChainData);
    }

    /**
     * Get total number of instructions
     */
    public int getInstructionCount() {
        return instructionData.size();
    }

    /**
     * Get reference to instruction table
     */
    public TableView<InstructionDTO> getInstructionTable() {
        return instructionTable;
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Highlight specific instruction by number (for external use)
     */
    public void highlightInstruction(int index) {
        clearInstructionHighlight();
        Platform.runLater(() -> {
            try {
                // FIXED: בדיקה שהאינדקס תקין
                if (instructionTable == null ||
                        instructionTable.getItems() == null ||
                        index < 0 ||
                        index >= instructionTable.getItems().size()) {

                    System.err.println("Cannot highlight instruction at index " + index +
                            ", table size: " + (instructionTable.getItems() != null ?
                            instructionTable.getItems().size() : "null"));
                    return;
                }

                // נקה הדגשה קיימת
                clearInstructionHighlight();

                // הדגש את השורה הנוכחית
                InstructionDTO instruction = instructionTable.getItems().get(index);
                if (instruction != null) {
                    instructionTable.getSelectionModel().select(index);
                    instructionTable.scrollTo(index);
                }

            } catch (Exception e) {
                System.err.println("Error highlighting instruction: " + e.getMessage());
            }
        });
    }

    private void clearInstructionHighlight() {
        try {
            if (instructionTable != null && instructionTable.getSelectionModel() != null) {
                instructionTable.getSelectionModel().clearSelection();
            }
        } catch (Exception e) {
            System.err.println("Error clearing instruction highlight: " + e.getMessage());
        }
    }

    /**
     * Highlight specific instruction by number with animation
     */
    public void highlightInstructionWithAnimation(int instructionNumber) {
        // First animate the table highlight
        AnimationManager.animateTableHighlight(instructionTable, instructionNumber);

        // Then select and scroll to the instruction
        highlightInstruction(instructionNumber);
    }

    /**
     * Public method to trigger instruction execution animation
     * This should be called when program execution moves to next instruction
     */
    public void animateCurrentExecution(int currentInstructionNumber) {
        if (!AnimationManager.areAnimationsEnabled()) {
            return;
        }

        System.out.println("🎬 Animating current execution at instruction " + currentInstructionNumber);

        // Highlight the current instruction
        highlightInstruction(currentInstructionNumber);

        // Add execution-specific animation
        Platform.runLater(() -> {
            AnimationManager.animateTableHighlight(instructionTable, currentInstructionNumber);
        });
    }

    /**
     * Get the instructions table for external animation access
     */
    public TableView<InstructionDTO> getTableForAnimation() {
        return instructionTable;
    }

}
