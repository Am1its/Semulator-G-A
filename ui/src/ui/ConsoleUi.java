package ui;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;

import all.logic.execution.HistoryDTO;
import all.logic.*;
import all.logic.instruction.InstructionDTO;
import all.logic.program.ProgramDTO;
import all.logic.variable.Variable;

public class ConsoleUi {
    private final Scanner scanner;
    private final Engine engine;

    public static void main(String[] args) {
        new ConsoleUi().run();
    }

    public ConsoleUi() {
        scanner = new Scanner(System.in);
        engine = new Engine();
    }

    public void run() {
        while (true) {
            printMenu();
            int choice = readIntRange("Enter your choice (1-6): ", 1, 6);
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
                    exit();
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("************ Menu *************");
        System.out.println("Please select an option (enter the number):");
        System.out.println("1. Load program from XML file");
        System.out.println("2. Display program");
        System.out.println("3. Expand program");
        System.out.println("4. Run program");
        System.out.println("5. Display run history/statistics");
        System.out.println("6. Exit");
    }

    private void loadData() {
        System.out.println("*********** Load program ************");
        System.out.print("Please enter full XML file path: ");
        String path = scanner.nextLine().trim();

        try {
            engine.programLoad(path); // throws Exceptions on error
            if (engine.hasProgramLoaded()) {
                System.out.println("Program loaded successfully.");
            } else {
                System.out.println("Failed to load program. Please check the file and try again.");
            }
        } catch (FileNotFoundException e) {
            System.out.println("*** Error: File not found - " + e.getMessage() + " ***");
        } catch (IOException e) {
            System.out.println("*** Error: Cannot read file - " + e.getMessage() + " ***");
        } catch (Exception e) {
            System.out.println("*** Error loading program: " + e.getMessage() + " ***");
        }
    }



    private void showProgram() {
        if (!engine.hasProgramLoaded()) {
            System.out.println("*** No program loaded. ***");
            return;
        }
        ProgramDTO prog = engine.getProgram();
        System.out.println("Program name: " + prog.getProgramName());
        System.out.println("Input variables (in order): " + prog.getInputVariables());
        System.out.println("Labels (in order): " + prog.getLabels());
        System.out.println("Program instructions:");
        printInstructions(prog.getInstructionsDTO());
    }

    private void expandProgram() {
        if (!engine.hasProgramLoaded()) {
            System.out.println("*** No program loaded. ***");
            return;
        }
        int maxDegree = engine.getMaxDegree();
        System.out.println("*********** Expand program ************");
        System.out.println("Max expansion degree: " + maxDegree);
        int degree = readIntRange("Enter desired expansion degree (0 - " + maxDegree + "): ", 0, maxDegree);
        ProgramDTO expanded = engine.getExpandedProgram(degree);
        printInstructions(expanded.getInstructionsDTO());
    }

    private void runProgram() {
        if (!engine.hasProgramLoaded()) {
            System.out.println("*** No program loaded. ***");
            return;
        }
        ProgramDTO prog = engine.getProgram();
        int maxDegree = engine.getMaxDegree();
        System.out.println("*********** Run program ************");
        System.out.printf("To run program '%s' select expansion degree.%n", prog.getProgramName());
        System.out.println("Max expansion degree: " + maxDegree);
        int degree = readIntRange("Enter expansion degree (0 - " + maxDegree + "): ", 0, maxDegree);

        List<String> inputVars = engine.getInputVariables();
        System.out.println("The program requires these input variables (in order): " + String.join(", ", inputVars));
        System.out.println("Please enter non-negative integer values for each variable, separated by commas.");
        System.out.println("You may enter less or more values. Extra ones are ignored; missing ones treated as zero.");
        List<Long> inputs = readInputValues(inputVars);

        System.out.println("Program name: " + prog.getProgramName());
        System.out.println("Input variables (in order): " + String.join(", ", inputVars));
        System.out.println("Labels (in order): " + prog.getLabels());
        System.out.println("Program instructions:");
        ProgramDTO expanded = engine.getExpandedProgram(degree);
        printInstructions(expanded.getInstructionsDTO());

        Map<Variable, Long> results = engine.run(degree, inputs);
        List<HistoryDTO> history = engine.getHistory();

        if (!history.isEmpty()) {
            HistoryDTO lastRun = history.get(history.size() - 1);
            System.out.println("Run result: y = " + lastRun.getResultY());
            System.out.println("Variables after program run:");
            List<Map.Entry<Variable, Long>> xs = new ArrayList<>();
            List<Map.Entry<Variable, Long>> zs = new ArrayList<>();

            for (Map.Entry<Variable, Long> entry : results.entrySet()) {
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

            System.out.println("Total cycles: " + lastRun.getTotalCycles());
        } else {
            System.out.println("*** Execution failed or no recorded runs. ***");
        }
    }

    private void showHistory() {
        if (!engine.hasProgramLoaded()) {
            System.out.println("*** No program loaded. ***");
            return;
        }
        List<HistoryDTO> history = engine.getHistory();
        if (history.isEmpty()) {
            System.out.println("*** No runs have been executed yet. ***");
            return;
        }
        for (HistoryDTO run : history) {
            System.out.println("Run #" + run.getRunNum());
            System.out.println("Expansion degree: " + run.getDegree());
            System.out.println("Inputs:");
            for (String in : run.getInputs()) {
                System.out.println(" - " + in);
            }
            System.out.println("Result y: " + run.getResultY());
            System.out.println("Cycles executed: " + run.getTotalCycles());
            System.out.println();
        }
    }

    private int readIntRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            try {
                int val = Integer.parseInt(input);
                if (val < min || val > max) {
                    System.out.printf("Please enter a number between %d and %d.%n", min, max);
                } else {
                    return val;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private List<Long> readInputValues(List<String> inputVars) {
        List<Long> results = new ArrayList<>();
        String line = scanner.nextLine();
        String[] tokens = line.split("\\s*,\\s*");
        for (int i = 0; i < inputVars.size(); i++) {
            long val = 0L;
            if (i < tokens.length) {
                try {
                    val = Long.parseLong(tokens[i]);
                    if (val < 0) {
                        System.out.println("Negative value for " + inputVars.get(i) + " replaced by 0.");
                        val = 0L;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid value for " + inputVars.get(i) + ", using 0.");
                    val = 0L;
                }
            }
            results.add(val);
        }
        return results;
    }

    private void exit() {
        System.out.println("Exiting emulator.");
    }

    private void printInstructions(List<InstructionDTO> instructions) {
        for (InstructionDTO instr : instructions) {
            String line = String.format("#%d (%c) [ %3s ] %s (%d)",
                    instr.getNumber(), instr.getType(), instr.getLabel().getLabelRepresentation(), instr.getCommand(), instr.getCycles());
            System.out.print(line);
            InstructionDTO parent = instr.getParent();
            while (parent != null) {
                String pLine = String.format("#%d (%c) [ %3s ] %s (%d)",
                        parent.getNumber(), parent.getType(), parent.getLabel().getLabelRepresentation(), parent.getCommand(), parent.getCycles());
                System.out.print(" <<< " + pLine);
                parent = parent.getParent();
            }
            System.out.println();
        }
    }
}
