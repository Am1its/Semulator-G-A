package resources.execute.instructions;

import all.logic.instruction.InstructionDTO;
import all.logic.program.ProgramEngineDTO;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import resources.execute.ExecuteScreenController;

import java.util.ArrayList;
import java.util.List;

/**
 * Instructions Controller - Task 3 FIXED
 * Manages Original & Expanded instruction tables
 * Works with InstructionDTO (with architecture support)
 */
public class InstructionsController {

    // ==================== FXML COMPONENTS ====================

    @FXML private TableView<InstructionDTO> instructionTable;
    @FXML private TableColumn<InstructionDTO, Integer> numberColumn;
    @FXML private TableColumn<InstructionDTO, Character> typeColumn;
    @FXML private TableColumn<InstructionDTO, String> labelColumn;
    @FXML private TableColumn<InstructionDTO, String> commandColumn;
    @FXML private TableColumn<InstructionDTO, Integer> cyclesColumn;
    @FXML private TableColumn<InstructionDTO, Integer> architectureColumn;

    @FXML private TableView<InstructionDTO> instructionTable1;
    @FXML private TableColumn<InstructionDTO, Integer> numberColumn1;
    @FXML private TableColumn<InstructionDTO, Character> typeColumn1;
    @FXML private TableColumn<InstructionDTO, String> labelColumn1;
    @FXML private TableColumn<InstructionDTO, String> commandColumn1;
    @FXML private TableColumn<InstructionDTO, Integer> cyclesColumn1;
    @FXML private TableColumn<InstructionDTO, Integer> architectureColumn1;

    @FXML private TextField summary;

    // ==================== DATA ====================

    private final ObservableList<InstructionDTO> originalInstructions = FXCollections.observableArrayList();
    private final ObservableList<InstructionDTO> expandedInstructions = FXCollections.observableArrayList();
    private final ObservableList<InstructionDTO> historyChainData = FXCollections.observableArrayList();
    private ProgramEngineDTO currentProgram;

    private int selectedArchitecture = 1;
    private int highlightedInstructionIndex = -1;
    private ExecuteScreenController parentController;

    // ==================== INITIALIZATION ====================

    public void initialize() {
        System.out.println("✓ InstructionsController initialized");
        setupTableColumns();
        setupRowFactories();
    }

    private void setupTableColumns() {
        // Original Program Table
        if (numberColumn != null) numberColumn.setCellValueFactory(new PropertyValueFactory<>("number"));
        if (typeColumn != null) typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        if (labelColumn != null) labelColumn.setCellValueFactory(new PropertyValueFactory<>("label"));
        if (commandColumn != null) commandColumn.setCellValueFactory(new PropertyValueFactory<>("command"));
        if (cyclesColumn != null) cyclesColumn.setCellValueFactory(new PropertyValueFactory<>("cycles"));
        if (architectureColumn != null) architectureColumn.setCellValueFactory(new PropertyValueFactory<>("architecture"));
        if (instructionTable != null) instructionTable.setItems(originalInstructions);

        // Expanded Program Table
        if (numberColumn1 != null) numberColumn1.setCellValueFactory(new PropertyValueFactory<>("number"));
        if (typeColumn1 != null) typeColumn1.setCellValueFactory(new PropertyValueFactory<>("type"));
        if (labelColumn1 != null) labelColumn1.setCellValueFactory(new PropertyValueFactory<>("label"));
        if (commandColumn1 != null) commandColumn1.setCellValueFactory(new PropertyValueFactory<>("command"));
        if (cyclesColumn1 != null) cyclesColumn1.setCellValueFactory(new PropertyValueFactory<>("cycles"));
        if (architectureColumn1 != null) architectureColumn1.setCellValueFactory(new PropertyValueFactory<>("architecture"));
        if (instructionTable1 != null) instructionTable1.setItems(expandedInstructions);
    }

    /**
     * Setup row highlighting for unsupported instructions
     * Color: Green for current instruction, Red for unsupported in current architecture
     */
    private void setupRowFactories() {
        // Original table row factory
        if (instructionTable != null) {
            instructionTable.setRowFactory(tv -> new TableRow<InstructionDTO>() {
                @Override
                protected void updateItem(InstructionDTO item, boolean empty) {
                    super.updateItem(item, empty);
                    if (item == null || empty) {
                        setStyle("");
                    } else {
                        // Highlight current execution instruction (green)
                        if (getIndex() == highlightedInstructionIndex) {
                            setStyle("-fx-background-color: #90EE90; -fx-text-fill: #006600;");
                        }
                        // Mark unsupported in current architecture (red)
                        else if (item.getArchitecture() > selectedArchitecture) {
                            setStyle("-fx-background-color: #FFB6C6; -fx-text-fill: #990000;");
                        }
                        else {
                            setStyle("");
                        }
                    }
                }
            });
        }

        // Expanded table row factory
        if (instructionTable1 != null) {
            instructionTable1.setRowFactory(tv -> new TableRow<InstructionDTO>() {
                @Override
                protected void updateItem(InstructionDTO item, boolean empty) {
                    super.updateItem(item, empty);
                    if (item == null || empty) {
                        setStyle("");
                    } else {
                        if (getIndex() == highlightedInstructionIndex) {
                            setStyle("-fx-background-color: #90EE90; -fx-text-fill: #006600;");
                        }
                        else if (item.getArchitecture() > selectedArchitecture) {
                            setStyle("-fx-background-color: #FFB6C6; -fx-text-fill: #990000;");
                        }
                        else {
                            setStyle("");
                        }
                    }
                }
            });
        }
    }
 //---------------------history-----------
    private void setupHistoryTable() {
        if (instructionTable1 != null) {
            // Configure column cell value factories for history table
            numberColumn1.setCellValueFactory(new PropertyValueFactory<>("number"));
            typeColumn1.setCellValueFactory(new PropertyValueFactory<>("type"));
            labelColumn1.setCellValueFactory(cellData -> {
                InstructionDTO instruction = cellData.getValue();
                String labelText = instruction.get_Label() != null ?
                        instruction.get_Label().getLabelRepresentation() : "";
                return new javafx.beans.property.SimpleStringProperty(labelText);
            });
            commandColumn1.setCellValueFactory(new PropertyValueFactory<>("command"));
            cyclesColumn1.setCellValueFactory(new PropertyValueFactory<>("cycles"));

            // Set data and configure table
            instructionTable1.setItems(historyChainData);
            instructionTable1.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        }
    }

    private void showInstructionChain(InstructionDTO instruction) {
        historyChainData.clear();

        // Build chain from instruction and its parents (oldest first)
        List<InstructionDTO> chain = new ArrayList<>();
        InstructionDTO current = instruction;

        while (current != null) {
            chain.add(0, current);
            current = current.getParent();
        }

        historyChainData.addAll(chain);
        //updateSummary(instruction, chain.size());
    }
    // ==================== PUBLIC SETTERS ====================

    public void setParentController(ExecuteScreenController parent) {
        this.parentController = parent;
    }

    public void setOriginalInstructions(List<InstructionDTO> instructions) {
        System.out.println("🔍 setOriginalInstructions called with: " + (instructions == null ? "null" : instructions.size() + " items"));

        Platform.runLater(() -> {
            originalInstructions.clear();
            if (instructions != null && !instructions.isEmpty()) {
                originalInstructions.addAll(instructions);
                System.out.println("✅ Added " + instructions.size() + " instructions to observable list");
            } else {
                System.out.println("⚠️ No instructions provided");
            }

            // ✅ Refresh table automatically
            if (instructionTable != null) {
                instructionTable.refresh();
                System.out.println("✅ Table refreshed with " + originalInstructions.size() + " items");
            }
        });
    }


    public void setExpandedInstructions(List<InstructionDTO> instructions) {
        Platform.runLater(() -> {
            expandedInstructions.clear();
            if (instructions != null) {
                expandedInstructions.addAll(instructions);
            }
            if (instructionTable1 != null) {
                instructionTable1.refresh();
            }
        });
    }

    public void setSummary(String text) {
        if (summary != null) {
            Platform.runLater(() -> summary.setText(text));
        }
    }

    // ==================== ARCHITECTURE HIGHLIGHTING ====================

    public void setSelectedArchitecture(int architecture) {
        this.selectedArchitecture = architecture;
        Platform.runLater(() -> {
            if (instructionTable != null) instructionTable.refresh();
            if (instructionTable1 != null) instructionTable1.refresh();
        });
    }

    /**
     * Get count of unsupported instructions for current architecture
     */
    public int getUnsupportedInstructionCount(int architecture) {
        return (int) originalInstructions.stream()
                .filter(inst -> inst.getArchitecture() > architecture)
                .count();
    }

    public void highlightInstruction(int lineIndex) {
        this.highlightedInstructionIndex = lineIndex;
        Platform.runLater(() -> {
            if (instructionTable != null) instructionTable.refresh();
            if (instructionTable1 != null) instructionTable1.refresh();
        });
    }

    public void clearHighlight() {
        this.highlightedInstructionIndex = -1;
        Platform.runLater(() -> {
            if (instructionTable != null) instructionTable.refresh();
            if (instructionTable1 != null) instructionTable1.refresh();
        });
    }
    // ==================== INSTRUCTIONS MANAGEMENT ====================


    public void updateInstructions(List<InstructionDTO> instructionDTOs) {
        if (instructionDTOs == null || instructionDTOs.isEmpty()) {
            System.out.println("⚠️ No instructions to display");
            originalInstructions.clear();
            return;
        }

        System.out.println("✓ Loading " + instructionDTOs.size() + " instructions into table");

        // ✅ FIX: Use addAll instead of setAll, and work with InstructionDTO directly
        originalInstructions.clear();
        originalInstructions.addAll(instructionDTOs);

        System.out.println("✓ Table updated with " + originalInstructions.size() + " rows");
    }

    public void setInstructionTable(ObservableList<InstructionDTO> inst) {
        Platform.runLater(() -> {
            instructionTable.setItems(inst);
            System.out.println("✓ Programs table updated with " + inst.size() + " items");
        });
    }

    public void setProgramData(ProgramEngineDTO program) {
        this.currentProgram = program;
        System.out.println("✓ Program data set in InstructionsController");
    }


    /**
     * Get list of InstructionDTOs from program
     * Helper method to extract instructions from ProgramEngineDTO
     */
    public List<InstructionDTO> getInstructionsDTO() {
        if (currentProgram == null) {
            System.out.println("⚠️ No program loaded");
            return new ArrayList<>();
        }

        // If ProgramEngineDTO has the method, use it directly
        List<InstructionDTO> instructions = currentProgram.getInstructionsDTO();
        System.out.println("✓ Retrieved " + instructions.size() + " instructions from program");
        return instructions;
    }


    // ==================== GETTERS ====================

    public ObservableList<InstructionDTO> getOriginalInstructions() {
        return originalInstructions;
    }

    public ObservableList<InstructionDTO> getExpandedInstructions() {
        return expandedInstructions;
    }
}
