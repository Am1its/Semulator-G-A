package ui;

import java.util.*;

import all.logic.execution.HistoryDTO;
import all.logic.*;
import all.logic.instruction.InstructionDTO;
import all.logic.program.ProgramDTO;
import all.logic.variable.Variable;

public class consoleUi {
    private final Scanner scanner;
    private final Engine engine;

    public static void main(String[] args) {
        new consoleUi().run();
    }

    public consoleUi() {
        scanner = new Scanner(System.in);
        engine = new Engine();
    }

    public void run() {
        while (true) {
            printMenu();
            int choice = readIntWithRange("Enter your choice (1-8): ", 1, 8);
            switch (choice) {
                case 1:
                    loadData();
                    break;
                case 2:
                    showProgram();
                    break;
                case 3:
                    expandProgram();
                    break;
                case 4:
                    runProgram();
                    break;
                case 5:
                    showHistory();
                    break;
                case 6:
                    saveState();
                    break;
                case 7:
                    loadState();
                    break;
                case 8:
                    exit();
                    return;
                default:
                    // אין אפשרות להגיע לכאן: readIntWithRange שומר על הטווח
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("************ Menu *************");
        System.out.println("Please select the desired option (enter the number corresponding to your choice)");
        System.out.println("1. Load program from xml file");
        System.out.println("2. Display program");
        System.out.println("3. Expand program");
        System.out.println("4. Run program");
        System.out.println("5. Display run history/statistics");
        System.out.println("6. Save current emulator state to file");
        System.out.println("7. Load emulator state from file");
        System.out.println("8. Exit");
    }

    // 1. Load program from XML
    private void loadData() {
        System.out.println("*********** Load program ************");
        System.out.print("Please enter full XML file path: ");
        String path = scanner.nextLine().trim();
        try {
            engine.programLoad(path);
            if (engine.hasProgramLoaded()) {
                System.out.println("Program loaded successfully");
            } else {
                System.out.println("*** Error: Invalid program file or label reference. ***");
            }
        } catch (Exception e) {
            System.out.println("*** Error loading file: " + e.getMessage() + " ***");
        }
    }
    // 2. Show current program info
    private void showProgram() {
        if (!engine.hasProgramLoaded()) {
            System.out.println("*** No program loaded. ***");
            return;
        }
        ProgramDTO prog = engine.getProgram();
        System.out.println("Program name: " + prog.getProgramName());
        System.out.println("Input variables in order: " + prog.getInputVariables());
        System.out.println("Labels in order: " + prog.getLabels());
        System.out.println("Program's instructions: ");
        printInstructions(prog.getInstructionsDTO());
    }
    // 3. Expand program
    private void expandProgram() {
        if (!engine.hasProgramLoaded()) {
            System.out.println("*** No program loaded. ***");
            return;
        }
        int maxDegree = engine.getMaxDegree();
        System.out.println("*********** Expand program ************");
        System.out.println("Max Degree of Expand: " + maxDegree);

        int degree = readIntWithRange(
                String.format("Please enter desired expand degree (0 - %d): ", maxDegree),
                0, maxDegree
        );
        ProgramDTO expanded = engine.getExpandedProgram(degree);
        printInstructions(expanded.getInstructionsDTO());
    }

    // 4. Run program
    private void runProgram() {
        if (!engine.hasProgramLoaded()) {
            System.out.println("*** No program loaded. ***");
            return;
        }
        ProgramDTO prog = engine.getProgram();
        int maxDegree = engine.getMaxDegree();
        System.out.println("*********** Run program *************");
        System.out.printf("To run the program %s you need to choose degree of expand to run the program in.%n", prog.getProgramName());
        System.out.println("Max Degree of Expand: " + maxDegree);

        int degree = readIntWithRange(
                String.format("Please enter desired expand degree (0 - %d): ", maxDegree),
                0, maxDegree
        );
        // קלט למשתמש, הסבר מה להכניס בקלט
        List<String> inputVars = engine.getInputVariables();
        System.out.println("These are the inputs of the program: " + String.join(", ", inputVars));
        System.out.println("Please enter the input values as a list of non-negative integers separated by commas (,)");
        System.out.println("(You can enter less or more inputs than needed. Unused inputs will be ignored, and missing inputs will be treated as 0): ");
        List<Long> inputList = readInputValues(inputVars);
        System.out.println("Program name: " + prog.getProgramName());
        System.out.println("Input variables in order: " + String.join(", ", inputVars));
        System.out.println("Labels in order: " + prog.getLabels());
        System.out.println("Program's instructions: ");
        ProgramDTO expanded = engine.getExpandedProgram(degree);
        printInstructions(expanded.getInstructionsDTO());
        Map<Variable, Long> endValues = engine.run(degree, inputList);
        List<HistoryDTO> history = engine.getHistory();
        if (!history.isEmpty()) {
            HistoryDTO lastRun = history.get(history.size() - 1);
            System.out.println("Run result: y = " + lastRun.getResultY());
            System.out.println("Program variables after program run: ");
            List<Map.Entry<Variable, Long>> xs = new ArrayList<>();
            List<Map.Entry<Variable, Long>> zs = new ArrayList<>();
            for (Map.Entry<Variable, Long> entry : endValues.entrySet()) {
                String name = entry.getKey().getRepresentation();
                if (name.equals("y")) {
                    System.out.println("y = " + entry.getValue());
                } else if (name.startsWith("x")) {
                    xs.add(entry);
                } else if (name.startsWith("z")) {
                    zs.add(entry);
                }
            }
            xs.sort(Comparator.comparingInt(e -> Integer.parseInt(e.getKey().getRepresentation().substring(1))));
            zs.sort(Comparator.comparingInt(e -> Integer.parseInt(e.getKey().getRepresentation().substring(1))));

            xs.forEach(e -> System.out.println(e.getKey().getRepresentation() + " = " + e.getValue()));
            zs.forEach(e -> System.out.println(e.getKey().getRepresentation() + " = " + e.getValue()));
            System.out.println("Number of cycles: " + lastRun.getTotalCycles());
        } else {
            System.out.println("*** Execution failed or no runs recorded. ***");
        }
    }

    // עזר - קבלת int בטווח ובטיחות מלאה
    private int readIntWithRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            try {
                int value = Integer.parseInt(input);
                if (value < min || value > max) {
                    System.out.printf("Value must be between %d and %d.\n", min, max);
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid integer.");
            }
        }
    }

    // עזר - קריאה לקלט ל-inputים בקו אחד
    private List<Long> readInputValues(List<String> inputVars) {
        List<Long> inputList = new ArrayList<>();
        String line = scanner.nextLine();
        String[] tokens = line.trim().split("\\s*,\\s*");

        for (int i = 0; i < inputVars.size(); i++) {
            long val = 0;
            if (i < tokens.length) {
                try {
                    val = Long.parseLong(tokens[i]);
                    if (val < 0) {
                        System.out.printf("Warning: Negative value for %s was replaced by 0.%n", inputVars.get(i));
                        val = 0;
                    }
                } catch (NumberFormatException e) {
                    System.out.printf("Warning: Invalid input for %s, using 0 as default.%n", inputVars.get(i));
                }
            }
            inputList.add(val);
        }
        return inputList;
    }

    // 5. Show History
    private void showHistory() {
        if (!engine.hasProgramLoaded()) {
            System.out.println("*** No program loaded. ***");
            return;
        }
        printHistory(engine.getHistory());
    }

    // 6. Save the current emulator state to file
    private void saveState() {
        System.out.println("Save to file is not implemented yet.");
    }

    // 7. Load emulator state from the file
    private void loadState() {
        System.out.println("Load from file is not implemented yet.");
    }

    // 8. Exit
    private void exit() {
        System.out.println("Exiting...");
    }

    private void printHistory(List<HistoryDTO> history) {
        for (HistoryDTO historyDTO : history) {
            System.out.println("Run Number: " + historyDTO.getRunNum());
            System.out.println("Degree: " + historyDTO.getDegree());
            System.out.println("Input Variables:\n");
            for(String  input :historyDTO.getInputs()) {
                System.out.println(input);
            }
            System.out.println("Y value: " + historyDTO.getResultY());
            System.out.println("Total Cycles: " + historyDTO.getTotalCycles()+ "\n");
        }
    }

    private void printInstructions(List<InstructionDTO> instructions) {
        for (InstructionDTO instructionDTO : instructions) {
            String line = String.format("#%d (%c) [ %3s ] %s (%d)",
                    instructionDTO.getNumber(),
                    instructionDTO.getType(),
                    instructionDTO.getLabel().getLabelRepresentation(),
                    instructionDTO.getCommand(),
                    instructionDTO.getCycles());
            System.out.print(line);
            InstructionDTO parent = instructionDTO.getParent();
            while(parent != null ) {
                String lineParent = String.format("#%d (%c) [ %3s ] %s (%d)",
                        parent.getNumber(),
                        parent.getType(),
                        parent.getLabel().getLabelRepresentation(),
                        parent.getCommand(),
                        parent.getCycles());
                System.out.print(" <<< " + lineParent);
                parent = parent.getParent();
            }
            System.out.print("\n");
        }
    }
}
