package SConsoleUI;

import java.util.*;

import all.logic.execution.HistoryDTO;
import all.logic.*;
import all.logic.instruction.InstructionDTO;
import all.logic.program.ProgramDTO;
import all.logic.variable.Variable;

public class SConsoleUI {
    private final Scanner scanner;
    private final Engine engine;

    public static void main(String[] args) {
        new SConsoleUI().run();
    }

    public SConsoleUI() {
        scanner = new Scanner(System.in);
        engine = new Engine();
    }

    public void run() {
        while (true) {
            printMenu();
            System.out.println("Select option:");
            int choice = scanner.nextInt();
            scanner.nextLine();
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
        System.out.println("=========== S-EMULATOR MENU ===========");
        System.out.println("1. Load Program from XML");
        System.out.println("2. Show current program");
        System.out.println("3. Expand program");
        System.out.println("4. Run program");
        System.out.println("5. View history");
        System.out.println("6. Exit");
    }


    // 1. Load program from XML
    private void loadData() {
        System.out.print("Enter path to XML file: ");
        String path = scanner.nextLine().trim();

        engine.ProgramLoad(path);
        try {
            boolean success = engine.HasProgramLoaded();
            if (success) {
                System.out.println("Program loaded successfully.");
            } else {
                System.out.println("Error: Invalid program file or label reference.");
            }
        } catch (Exception e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
    }

    // 2. Show current program info
    private void showProgram() {
        if (!engine.HasProgramLoaded()) {
            System.out.println("No program loaded.");
            return;
        }
        ProgramDTO prog = engine.getProgram();
        System.out.println("Program Name: " + prog.getProgramName());
        System.out.println("Inputs: " + prog.getInputVariables());
        System.out.println("Labels: " + prog.getLabels());
        printInstructions(prog.getInstructionsDTO());
    }

    // 3. Expand program
    private void expandProgram() {
        if (!engine.HasProgramLoaded()) {
            System.out.println("No program loaded.");
            return;
        }
        ProgramDTO prog = engine.getProgram();
        int maxDegree = engine.getMaxDegree();
        System.out.printf("Max expansion degree: %d%n", maxDegree);
        System.out.print("Enter degree for expansion: ");
        int degree = scanner.nextInt();
        if (degree < 0 || degree > maxDegree) {
            System.out.println("Invalid degree. Try again.");
            return;
        }
        ProgramDTO expanded = engine.getExpandedProgram(degree);
        printInstructions(expanded.getInstructionsDTO());
    }

    private void runProgram() {
        if (!engine.HasProgramLoaded()) {
            System.out.println("No program loaded.");
            return;
        }
        ProgramDTO prog = engine.getProgram();
        int maxDegree = engine.getMaxDegree();
        System.out.printf("Max expansion degree: %d%n", maxDegree);

        System.out.print("Enter degree for execution: ");
        int degree = scanner.nextInt();
        if (degree < 0 || degree > maxDegree) {
            System.out.println("Invalid degree. Try again.");
            return;
        }

        System.out.println("Enter input values separated by commas:");
        System.out.println("Enter values for: " + String.join(",", engine.getInputVariables()));
        scanner.nextLine();
        String[] tokens = scanner.nextLine().trim().split("\\s*,\\s*");

        List<Long> inputList = new ArrayList<>();
        int varsCount = engine.getInputVariables().size();

        for (int i = 0; i < varsCount; i++) {
            if (i < tokens.length) {
                try {
                    inputList.add(Long.parseLong(tokens[i]));
                } catch (NumberFormatException e) {
                    inputList.add(0L);
                }
            } else {
                inputList.add(0L);
            }
        }
        System.out.println("Program Name: " + prog.getProgramName());
        System.out.println("Program Instructions: ");
        ProgramDTO expanded = engine.getExpandedProgram(degree);
        printInstructions(expanded.getInstructionsDTO());
        Map<Variable, Long> endValues =  engine.run(degree, inputList);
        List<HistoryDTO> history = engine.getHistory();
        if (!history.isEmpty()) {
            HistoryDTO lastRun = history.get(history.size() - 1);
            System.out.println("Run Result: y = " + lastRun.getResultY());
            System.out.println("Program Variables After Run:");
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
            System.out.println("Total cycles: " + lastRun.getTotalCycles());
        } else {
            System.out.println("Execution failed or no runs recorded.");
        }
    }

    // 4. Run program
   /* private void runProgram() {
        if (!engine.HasProgramLoaded()) {
            System.out.println("No program loaded.");
            return;
        }

        int maxDegree = engine.getMaxDegree();
        System.out.printf("Max expansion degree: %d%n", maxDegree);
        System.out.print("Enter degree for execution: ");
        int degree = scanner.nextInt();
        scanner.nextLine(); // consume newline

        if (degree < 0 || degree > maxDegree) {
            System.out.println("Invalid degree. Try again.");
            return;
        }

        System.out.println("Enter input values separated by space:");

        String line = scanner.nextLine().trim();

        String[] tokens = line.split("\\s+");
        List<Long> inputList = new ArrayList<>();

        for (String token : tokens) {
            try {
                inputList.add(Long.parseLong(token));
            } catch (NumberFormatException e) {
                inputList.add(0L);  // or handle error
            }
        }

        engine.run(degree, inputList);

        List<HistoryDTO> history = engine.getHistory();

        if (!history.isEmpty()) {
            HistoryDTO lastRun = history.get(history.size() - 1);
            System.out.println("Result y = " + lastRun.getResultY());
            System.out.println("Inputs: " + lastRun.getInputs());
            System.out.println("Total cycles: " + lastRun.getTotalCycles());
        } else {
            System.out.println("Execution failed or no runs recorded.");
        }
    }*/



    // 5. Show History
    private void showHistory() {
        if (!engine.HasProgramLoaded()) {
            System.out.println("No program loaded.");
            return;
        }
        printHistory(engine.getHistory());
    }

    // 6. Exit

    private void exit() {
        System.out.println("Exiting...");
    }



    private void printHistory(List<HistoryDTO> history) {
        for (HistoryDTO historyDTO : history) {
            System.out.println("Run Number: " + historyDTO.getRunNum());
            System.out.println("Degree: " + historyDTO.getDegree());
            System.out.println("Input Variables:\n");
            for(String  input :historyDTO.getInputs()) {
                System.out.println("-" + input);
            }
            System.out.println("Y value: " + historyDTO.getResultY());
            System.out.println("Total Cycles: " + historyDTO.getTotalCycles()+ "\n");
        }
    }

    private void printInstructions(List<InstructionDTO> instructions) {
        boolean coreInstruction = false;
        for (InstructionDTO instructionDTO : instructions) {
            String line = String.format("#%d (%c) [%3s  ] %s (%d)",
                    instructionDTO.getNumber(),
                    instructionDTO.getType(),
                    instructionDTO.getLabel().getLabelRepresentation(),
                    instructionDTO.getCommand(),
                    instructionDTO.getCycles());
            System.out.print(line);
            InstructionDTO parent = instructionDTO.getParent();
           // System.out.print("parent" + parent.getLabel().getLabelRepresentation());
            while(parent != null ) {
                String lineParent = String.format("#%d (%c) [%3s  ] %s (%d)",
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