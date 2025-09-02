package SConsoleUI;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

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

    private int getIntInput(String prompt) {
        System.out.print(prompt + " ");
        while (!scanner.hasNextInt()) {
            System.out.println("Please enter a valid integer:");
            scanner.next();
        }
        return scanner.nextInt();
    }

    // 1. Load program from XML
    private void loadData() {
        System.out.print("Enter path to XML file: ");
        //scanner.nextLine(); // Consume newline left-over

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
        int maxDegree = engine.getMaxDegree();
        System.out.printf("Max expansion degree: %d%n", maxDegree);
        System.out.print("Enter degree for expansion: ");
        int degree = scanner.nextInt();
        //int degree = getIntInput("");
        if (degree < 0 || degree > maxDegree) {
            System.out.println("Invalid degree. Try again.");
            return;
        }
        ProgramDTO expanded = engine.getExpandedProgram(degree);
        printInstructions(expanded.getInstructionsDTO());
    }

    // 4. Run program
    private void runProgram() {
        if (!engine.HasProgramLoaded()) {
            System.out.println("No program loaded.");
            return;
        }
        int maxDegree = engine.getMaxDegree();
        System.out.printf("Max expansion degree: %d%n", maxDegree);
        System.out.print("Enter degree for execution: ");
        int degree = scanner.nextInt();
        if (degree < 0 || degree > maxDegree) {
            System.out.println("Invalid degree. Try again.");
            return;
        }
        System.out.println("Enter input values separated by space:");
        List<Long> inputList = new ArrayList<>();
        for(String var : engine.getInputVariables()) {
            System.out.print(var +":");
            String input = scanner.nextLine(); // consume newline
            inputList.add(Long.parseLong(input));
        }
        /*for (String input : scanner.nextLine().split("\\s+")) {
            try {
                long val = Long.parseLong(input);
                inputList.add(val);
            } catch (NumberFormatException e) {
                inputList.add(0L);
            }
        }*/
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
    }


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

    // Utility for parsing comma-separated integer input
  /*  private int[] parseInputValues(String line) {
        if (line.trim().isEmpty()) return new int;
        String[] tokens = line.split(",");
        int[] values = new int[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            try {
                values[i] = Integer.parseInt(tokens[i].trim());
            } catch (NumberFormatException e) {
                values[i] = 0;
            }
        }
        return values;
    }


    private void printInstructions(List<InstructionDTO> instructions) {
        for (InstructionDTO instructionDTO : instructions) {
            String.format("#%d (%c) [%s.5] %s (%d)",instructionDTO.getNumber() ,instructionDTO.getType(),instructionDTO.getLabel(),
                    instructionDTO.getCommand(), instructionDTO.getCycles());
        }
    }

   */



    private void printHistory(List<HistoryDTO> history) {
        for (HistoryDTO historyDTO : history) {
            System.out.println("Run Number: " + historyDTO.getRunNum());
            System.out.println("Degree: " + historyDTO.getDegree());
            System.out.println("Input Variables:\n" + historyDTO.getInputs());
            System.out.println("Y value: " + historyDTO.getResultY());
            System.out.println("Total Cycles: " + historyDTO.getTotalCycles());
        }
    }

    private void printInstructions(List<InstructionDTO> instructions) {
        for (InstructionDTO instructionDTO : instructions) {
            String line = String.format("#%d (%c) [%3s  ] %s (%d)",
                    instructionDTO.getNumber(),
                    instructionDTO.getType(),
                    instructionDTO.getLabel().getLabelRepresentation(),
                    instructionDTO.getCommand(),
                    instructionDTO.getCycles());
            System.out.println(line);
        }
    }
}