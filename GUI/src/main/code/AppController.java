package main.code;

import all.logic.Engine;
import all.logic.execution.ExecutionContext;
import all.logic.instruction.Instruction;
import all.logic.label.FixedLabel;
import all.logic.program.ProgramDTO;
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
import javafx.scene.control.Button;
import javafx.stage.FileChooser;
import javafx.application.Platform;
import utils.AnimationManager;


import java.net.URL;
import java.util.*;

/**
 * Main Application Controller - Connects GUI components to Logic Engine
 * This is the central hub that manages all interactions between UI and S-Emulator logic
 */
public class AppController implements Initializable {

    // FXML Controller References
    @FXML
    private HeaderController headerPaneController;
    @FXML
    private InstructionsController instructionsPaneController;
    @FXML
    private DebuggerExecutionController debugPaneController;
    @FXML
    private HistoryController historyPaneController;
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
        System.out.println("AppController initializing...");

        // Initialize the S-Emulator engine
        engine = new Engine();

        // Setup event handlers between components
        setupEventHandlers();

        // Initialize UI state
        initializeUIState();

        // Disable animations
        AnimationManager.setAnimationsEnabled(false);

        System.out.println("AppController initialized successfully!");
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

            //debugPaneController.setOnDebug(this::debugProgram);
            //debugPaneController.setupInputs(this::setUpInputs);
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
            // 🆕 נקה את ה-UI לפני טעינת קובץ חדש
            if (headerPaneController != null) {
                headerPaneController.clearSelector();
                headerPaneController.clearHighlight();
            }
            //System.out.println("Loading file: " + filePath);

            // Use Engine to load the program
            engine.programLoad(filePath);

            if (engine.hasProgramLoaded()) {
                // Success - update UI
                ProgramDTO program = engine.getProgram();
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

              /*  showInfo("File Loaded",
                        "Program '" + program.getProgramName() + "' loaded successfully!\n" +
                                "Instructions: " + program.getInstructionsDTO().size() + "\n" +
                                "Max Degree: " + engine.getMaxDegree());*/

            } else {
                showError("Load Failed", "Failed to load program from file: " + filePath);
            }

        } catch (Exception e) {
            System.err.println("Error loading file: " + e.getMessage());
            e.printStackTrace();
            showError("Load Error", "Failed to load program: " + e.getMessage());
        }

        // 🆕 עדכן ComboBoxes רק אחרי טעינה מוצלחת
        if (engine.hasProgramLoaded()) {
            headerPaneController.setHighlight(engine.getUsedLabels(), instructionsPaneController.getVariables());
            headerPaneController.setSelector(engine.getProgramImpl().getName(),
                    engine.getProgramImpl().getFunctions());
            setupInputs();
        }
        //runProgram(debugPaneController.collectInputs(),0);

    }

    /**
     * Open file chooser and load selected XML file
     */
    public void chooseAndLoadFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select S-Program XML File");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("XML Files", "*.xml")
        );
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
            System.out.println("Expanding program to degree: " + degree);

           if(degree< headerPaneController.getCurrentDegree())
               headerPaneController.clearExpand();
            ProgramDTO expanded = engine.getExpandedProgram(degree);

            // Update Instructions display
            if (instructionsPaneController != null) {
                instructionsPaneController.updateInstructions(expanded.getInstructionsDTO());
            }

            // Update Header current degree
            if (headerPaneController != null) {
                headerPaneController.setCurrentDegree(degree);
            }

          /*  showInfo("Program Expanded",
                    "Program expanded to degree " + degree + "\n" +
                            "Total instructions: " + expanded.getInstructionsDTO().size());*/

            headerPaneController.setHighlight(instructionsPaneController.getLabels(), instructionsPaneController.getVariables());

            setNewRun();

        } catch (Exception e) {
            System.err.println("Error expanding program: " + e.getMessage());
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
        if (option == null) {
            // User selected "Program Selector" - show full program but KEEP current degree
            if (instructionsPaneController != null) {
                int currentDegree = headerPaneController.getCurrentDegree();

                // חזור לתצוגה המלאה עם הרחבה הנוכחית
                ProgramDTO program = engine.getExpandedProgram(currentDegree);
                if (program != null) {
                    instructionsPaneController.updateInstructions(program.getInstructionsDTO());

                    // עדכן את הInputs לתוכנית המלאה
                    List<String> mainInputs = new ArrayList<>(engine.getProgram().getInputVariables());
                    debugPaneController.setupInputs(mainInputs);
                }
            }
            return;
        }

        // טיפול בבחירת פונקציה ספציפית - שומר על הרחבה הנוכחית
        engine.getFunctions().forEach(f -> {
            if (f.getName().equals(option)) {
                instructionsPaneController.updateInstructions(f.getInstructionsDTO());
                debugPaneController.setupInputs(f.getInputVariables());
            }
        });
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
            System.out.println("Running program with inputs: " + inputs + ", degree: " + degree);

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

             /*   showInfo("Execution Complete",
                        "Program executed successfully!\n" +
                                "Result: y = " + lastRun.getResultY() + "\n" +
                                "Total cycles: " + lastRun.getTotalCycles());*/
                debugPaneController.updateResults(lastRun.getResultY(), lastRun.getTotalCycles());
            }

        } catch (Exception e) {
            System.err.println("Error running program: " + e.getMessage());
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
            // if (index >= program.getInputVariables().size()) break;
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
       //debugPaneController.updateVariables(context.variableState());
    }
   private boolean step() {
       //debugPaneController.updateVariables(variableValues);
        Instruction currentInstruction = instructions.get(currIndex);
        all.logic.label.Label nextLabel;
        nextLabel = currentInstruction.execute(context);
        totalCycles += currentInstruction.cycles();
        if (nextLabel == FixedLabel.EMPTY) {
            currIndex += 1;
                if (currIndex >= instructions.size()) {
                    //instructionsPaneController.highlightInstruction(currIndex);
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
                    //instructionsPaneController.highlightInstruction(currIndex);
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
          //headerPaneController.setHighlight();

    }



    private void debugProgram() {
        instructionsPaneController.updateInstructionStatistics();
        context = new ExecutionContext();
        if (!isProgramLoaded) {
            showError("No Program", "Please load a program first");
            return;
        }
        //setupInputs();
        setInputs(debugPaneController.collectInputs());
        instructions = engine.getProgramImpl().getInstructions();
        instructionsPaneController.updateInstructionStatistics();
        //debugPaneController.createTableColumns();
        //instructionDTOs=engine.getProgram().getInstructionsDTO();
        //showInfo("Debug Mode", "Debug mode not yet implemented");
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

      //  if (historyItem == null) return;
            // Convert history inputs back to Long list
        List<String> inputs = new ArrayList<>();
            for (String input : historyItem.getInputs()) {
                // Parse "x1 = 5" format
                String[] parts = input.split(" = ");
                //if (parts.length == 2) {
                inputs.add(parts[1]);
                //showInfo("Dscs","asc"+parts[1]);
                //}
            }

           // System.exit(0);
            //debugPaneController.Inputs(inputs);
            debugPaneController.fillInputs(inputs);
            //runProgram(inputs, historyItem.getDegree());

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
       /* for (String input : historyItem.getInputs()) {
            details.append("  ").append(input).append("\n");
        }*/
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

    private void animateButtonPress(Button button) {
        AnimationManager.animateButtonPress(button);
    }


    // ==================== GETTERS ====================

    public Engine getEngine() {
        return engine;
    }

    public boolean isProgramLoaded() {
        return isProgramLoaded;
    }

    public String getCurrentFilePath() {
        return currentFilePath;
    }
}