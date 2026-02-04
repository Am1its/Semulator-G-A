package main.code;

import all.logic.Engine;
import all.logic.execution.ExecutionContext;
import all.logic.instruction.Instruction;
import all.logic.label.FixedLabel;
import all.logic.program.ProgramEngineDTO;
import all.logic.execution.HistoryDTO;
import all.logic.variable.Variable;
import all.logic.variable.VariableImpl;
import all.logic.variable.VariableType;
import component.header.HeaderController;
import component.instructions.InstructionsController;
import component.debug_execution.DebuggerExecutionController;
import component.history.HistoryController;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.application.Platform;
import utils.AnimationManager;


import java.net.URL;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Main Application Controller - Connects GUI components to Logic Engine
 * This is the central hub that manages all interactions between UI and S-Emulator logic
 */
public class AppController implements Initializable {

    // FXML Controller References
    @FXML private HeaderController headerPaneController;
    @FXML private InstructionsController instructionsPaneController;
    @FXML private DebuggerExecutionController debugPaneController;
    @FXML private HistoryController historyPaneController;

    private final Map<Integer, List<DebuggerExecutionController.VariableRow>> historyVariable = new HashMap<>();

    // Logic Engine
    private Engine engine;
    private List<Instruction> instructions= new ArrayList<>();
    Map<Variable, Long> variableValues = new HashMap<>();
    private int currIndex=0;
    ExecutionContext context;
    private int totalCycles=0;

    // Current program state
    private String currentFilePath = "";
    private boolean isProgramLoaded = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        // Initialize the S-Emulator engine
        engine = new Engine();

        // Setup event handlers between components
        setupEventHandlers();

        // Initialize UI state
        initializeUIState();

        // Disable animations
        AnimationManager.setAnimationsEnabled(false);

    }

    /**
     * Setup event handlers connecting GUI components to logic
     */
    private void setupEventHandlers() {
        instructionsPaneController.updateInstructionStatistics();
        // Header Controller Events
        if (headerPaneController != null) {
            headerPaneController.setOnLoadFile(this::loadFile);
            headerPaneController.setOnExpand(this::expandProgram);
            headerPaneController.setOnCollapse(this::expandProgram);
            headerPaneController.setOnHighlight(this::handleHighlighting);
            headerPaneController.setOnSelector(this::handleSelector);

        }

        // Debug/Execution Controller Events
        if (debugPaneController != null) {
            debugPaneController.setOnExecution(this::runProgram);
            debugPaneController.setOnDebug(this::debugProgram);
            debugPaneController.setOnStop(this::stopExecution);
            debugPaneController.setOnNewRun(this::setNewRun);
            debugPaneController.setStepOver(this::stepOver);
            debugPaneController.setOnResume(this::resumeExecution);

        }

        // History Controller Events
        if (historyPaneController != null) {
            historyPaneController.setOnRerun(this::rerunFromHistory);
            historyPaneController.setOnShowDetails(this::showHistoryDetails);
        }
    }

    /**
     * Initialize UI state
     */
    private void initializeUIState() {
        updateProgramLoadedState(false);
    }

    // ==================== FILE OPERATIONS ====================

    /**
     * Load XML file containing S-Program
     */
    private void loadFile(String filePath) {
        try {
                setNewRun();
                engine = new Engine();
                historyPaneController.clearHistory();
            if (headerPaneController != null) {
                headerPaneController.clearSelector();
                headerPaneController.clearHighlight();
            }

            // Use Engine to load the program
            engine.programLoad(filePath);

            if (engine.hasProgramLoaded()) {
                // Success - update UI
                ProgramEngineDTO program = engine.getProgram();
                currentFilePath = filePath;
                isProgramLoaded = true;

                // Update Header
                if (headerPaneController != null) {
                    headerPaneController.setProgramLoaded(program.getProgramName(),
                            filePath,
                            engine.getMaxDegree());
                }

                // Update Instructions Table
                if (instructionsPaneController != null) {
                   instructionsPaneController.updateInstructions(program.getInstructionsDTO());
                }

                // Update UI state
                updateProgramLoadedState(true);

            }
            else { showError("Load Failed", "Failed to load program from file: " + filePath);}

        } catch (Exception e) {
            e.printStackTrace();
            showError("Load Error", "Failed to load program: " + e.getMessage());
        }

        if (engine.hasProgramLoaded()) {
            headerPaneController.setHighlight(engine.getUsedLabels(), instructionsPaneController.getVariables());
            headerPaneController.setSelector(engine.getProgramImpl().getName(),
                    engine.getProgramImpl().getFunctions());
            setupInputs();
        }

    }


    // ==================== PROGRAM OPERATIONS ====================

    /**
     * Expand program to specified degree
     */
    private void expandProgram(int degree) {
        engine.getProgramImpl().resetAddedCycles();
        headerPaneController.setHighlight(engine.getUsedLabels(), instructionsPaneController.getVariables());

        if (!isProgramLoaded) {
            showError("No Program", "Please load a program first");
            return;
        }


        try {

           if(degree< headerPaneController.getCurrentDegree())
               headerPaneController.clearExpand();
            ProgramEngineDTO expanded = engine.getExpandedProgram(degree);

            // Update Instructions display
            if (instructionsPaneController != null) {
                instructionsPaneController.updateInstructions(expanded.getInstructionsDTO());
            }

            // Update Header current degree
            if (headerPaneController != null) {
                headerPaneController.setCurrentDegree(degree);
            }
            headerPaneController.setHighlight(instructionsPaneController.getLabels(), instructionsPaneController.getVariables());

            setNewRun();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Expand Error", "Failed to expand program: " + e.getMessage());
        }

    }

    /**
     * Handle highlighting selection from header
     */
    private void handleHighlighting(String option) {
        if (option == null) {
            // User selected "Highlight" - clear all highlighting
            if (instructionsPaneController != null) {
                instructionsPaneController.clearHighlighting();
            }
            return;
        }
        if (instructionsPaneController != null) {
            instructionsPaneController.highlightByType(option);
        }
    }

    private void handleSelector(String option) {
        setNewRun();
        headerPaneController.setCurrentDegree(0);
        if (option == null) {
            // User selected "Program Selector"
            if (instructionsPaneController != null) {
                int currentDegree = headerPaneController.getCurrentDegree();

                ProgramEngineDTO program = engine.getExpandedProgram(currentDegree);
                if (program != null) {
                    instructionsPaneController.updateInstructions(program.getInstructionsDTO());

                    List<String> mainInputs = new ArrayList<>(engine.getProgram().getInputVariables());
                    debugPaneController.setupInputs(mainInputs);
                }
            }
            return;
        }
        AtomicBoolean func= new AtomicBoolean(false);
        engine.getFunctions().forEach(f -> {
            if (f.getName().equals(option)) {
                instructionsPaneController.updateInstructions(f.getInstructionsDTO());
                debugPaneController.setupInputs(f.getInputVariables());
                func.set(true);
            }
        });
        if(!func.get()) {
            instructionsPaneController.updateInstructions(engine.getProgram().getInstructionsDTO());
           debugPaneController.setupInputs(engine.getProgram().getInputVariables());
        }

        debugPaneController.setSelector(func.get());
    }


    // ==================== EXECUTION OPERATIONS ====================

    /**
     * Run program with specified inputs and degree
     */

    private void setupInputs() {
        List<String> Inputs = new ArrayList<>(engine.getProgram().getInputVariables());
        debugPaneController.setupInputs(Inputs);
    }

    private void setNewRun() {

        currIndex=0;
        totalCycles=0;
        debugPaneController.handleNewRun();
        instructionsPaneController.updateInstructionStatistics();
    }

    private void runProgram(List<Long> inputs, int degree) {
        engine.getProgramImpl().resetAddedCycles();
        instructionsPaneController.updateInstructionStatistics();
        if (!isProgramLoaded) {
            showError("No Program", "Please load a program first");
            return;
        }if(degree == -1)
            degree = headerPaneController.getCurrentDegree();
        try {
            // Run the program
            Map<Variable, Long> results = engine.run(degree, inputs);
            List<HistoryDTO> history = engine.getHistory();

            // Update History display
            if (historyPaneController != null) {
                historyPaneController.updateHistory(history);
            }

            // Update Variables display in debugger
            if (debugPaneController != null) {
                debugPaneController.updateVariables(results);
            }

            // Show results
            if (!history.isEmpty()) {
                HistoryDTO lastRun = history.get(history.size() - 1);
                lastRun.addCycle(engine.getProgramImpl().getAddedCycles());

                List<DebuggerExecutionController.VariableRow> snapshot = new ArrayList<>();
                for (var row : debugPaneController.getVariableData()) {
                    snapshot.add(new DebuggerExecutionController.VariableRow(row.getName(), row.getValue())); // עותק עמוק
                }
                historyVariable.put(lastRun.getRunNum(), snapshot);

                debugPaneController.updateResults(lastRun.getResultY(), lastRun.getTotalCycles());
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Execution Error", "Failed to run program: " + e.getMessage());
        }
    }

    /**
     * Start debug mode execution
     */
    private void setInputs(List<Long> input) {
        int index = 0;
        for (long inp : input) {
            String varName = engine.getProgram().getInputVariables().get(index++);
            int varId = 0;
            try {
                varId = Integer.parseInt(varName.substring(1));
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
            }
            Variable inputVar = new VariableImpl(VariableType.INPUT, varId);
            context.addInputVariable(inputVar);
            context.updateVariable(inputVar, inp);

        }
    }
   private boolean step() {
        Instruction currentInstruction = instructions.get(currIndex);
        all.logic.label.Label nextLabel;
        nextLabel = currentInstruction.execute(context);
        totalCycles += currentInstruction.cycles();
        if (nextLabel == FixedLabel.EMPTY) {
            currIndex += 1;
                if (currIndex >= instructions.size()) {
                    return true;
                }
                currentInstruction = instructions.get(currIndex);
            } else if (nextLabel != FixedLabel.EXIT) {
                all.logic.label.Label labelToFind = nextLabel;
                currentInstruction = instructions.stream()
                        .filter(instr -> instr.getLabel() != null && instr.getLabel().equals(labelToFind))
                        .findFirst()
                        .orElse(null);
                currIndex = instructions.indexOf(currentInstruction);
                if (currentInstruction == null) {
                  return true;
                }
            }
          instructionsPaneController.highlightInstruction(currIndex);
          variableValues = context.variableState();
          debugPaneController.updateVariables(variableValues);
          debugPaneController.updateResults(-1,totalCycles);
          if(nextLabel == FixedLabel.EXIT|| currIndex>=instructions.size())
              return true;
          return false;

    }



    private void debugProgram() {
        instructionsPaneController.updateInstructionStatistics();
        context = new ExecutionContext();
        if (!isProgramLoaded) {
            showError("No Program", "Please load a program first");
            return;
        }
        setInputs(debugPaneController.collectInputs());
        instructions = engine.getProgramImpl().getInstructions();
        instructionsPaneController.updateInstructionStatistics();
    }

    /**
     * Stop current execution
     */
    private void stopExecution() {
        setNewRun();
       currIndex=0;
       totalCycles=0;
       variableValues.clear();
    }

    private void stepOver(){
      if(step())
      {
          currIndex=0;
          totalCycles=0;
          debugPaneController.handleResumeExecution();
      }
    }
    private void resumeExecution() {
        currIndex=0;
        totalCycles=0;
        runProgram(debugPaneController.collectInputs(), headerPaneController.getCurrentDegree());
    }

    // ==================== HISTORY OPERATIONS ====================

    /**
     * Rerun execution from history
     */
    private void rerunFromHistory(HistoryDTO historyItem) {
        debugPaneController.handleNewRun();
        headerPaneController.setCurrentDegree(historyItem.getDegree());

            // Convert history inputs back to Long list
        List<String> inputs = new ArrayList<>();
            for (String input : historyItem.getInputs()) {
                // Parse "x1 = 5" format
                String[] parts = input.split(" = ");
                inputs.add(parts[1]);
            }

            debugPaneController.fillInputs(inputs);


    }

    /**
     * Show detailed history information
     */
    private void showHistoryDetails(HistoryDTO historyItem) {
        if (historyItem == null) return;

        StringBuilder details = new StringBuilder();
        details.append("Run #").append(historyItem.getRunNum()).append("\n");
        details.append("Degree: ").append(historyItem.getDegree()).append("\n");
        details.append("Variables result:\n");
        for(DebuggerExecutionController.VariableRow var: historyVariable.get(historyItem.getRunNum())) {
            details.append(var.getName()).append(" = ").append(var.getValue()).append("\n");
        }

        details.append("Result: y = ").append(historyItem.getResultY()).append("\n");
        details.append("Cycles: ").append(historyItem.getTotalCycles());

        showInfo("Run Details", details.toString());
    }

    // ==================== UI STATE MANAGEMENT ====================

    /**
     * Update UI state based on program loaded status
     */
    private void updateProgramLoadedState(boolean loaded) {
        isProgramLoaded = loaded;

        // Enable/disable UI components based on program loaded state
        if (headerPaneController != null) {
            headerPaneController.setProgramLoadedState(loaded);
        }

        if (debugPaneController != null) {
            debugPaneController.setProgramLoadedState(loaded);
        }
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Show information dialog
     */
    private void showInfo(String title, String message) {
       Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    /**
     * Show error dialog
     */
    private void showError(String title, String message) {
     /*   Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
        System.err.println("ERROR - " + title + ": " + message);
    */}

}