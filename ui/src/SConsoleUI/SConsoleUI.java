package SConsoleUI;

import java.util.List;
import java.util.Scanner;

import all.logic.execution.HistoryDTO;
import all.logic.*;
import all.logic.instruction.InstructionDTO;
import all.logic.program.ProgramDTO;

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
            int choice = getIntInput("Select option:");
            switch (choice) {
                case 1: loadData(); break;
                case 2: showProgram(); break;
                case 3: expandProgram(); break;
                case 4: runProgram(); break;
                case 5: showHistory(); break;
                case 6: exit(); return;
                default: System.out.println("Invalid choice.");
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
        scanner.nextLine(); // Consume newline left-over
        String path = scanner.nextLine();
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
        System.out.print("Enter input values");
        long inputVariable;
        for(String input : engine.getInputVariables()) {
           System.out.print(" " + input + " ");
           if(scanner.hasNextLong())
               inputVariable = scanner.nextLong();
           else
               inputVariable = 0;

           engine.setInputVariable(inputVariable);
        }
        while(scanner.hasNextLong()) {
            long stam = scanner.nextLong();  //stam
        }
        ProgramDTO prog = engine.getProgram();
       engine.Run(degree);
        System.out.println("Result y = " + );
        System.out.println("Variables:");
        System.out.println(result.getAllVariablesStr());
        System.out.println("Total cycles: " + result.getCycles());
    /* ExecutionResult result = engine.execute(degree, inputs);

        System.out.println("\nExpanded Program:");
        result.getProgram().printInstructions();

        System.out.println("Result y = " + result.getYValue());
        System.out.println("Variables:");
        System.out.println(result.getAllVariablesStr());
        System.out.println("Total cycles: " + result.getCycles());
        */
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
*/
    private void printInstructions(List<InstructionDTO> instructions) {
        for (InstructionDTO instructionDTO : instructions) {
            String.format("#%d (%c) [%s.5] %s (%d)",instructionDTO.getNumber() ,instructionDTO.getType(),instructionDTO.getLabel(),
                    instructionDTO.getCommand(), instructionDTO.getCycles());
        }
    }
    private void printHistory(List<HistoryDTO> history) {
        for (HistoryDTO historyDTO : history) {
            System.out.println("Run Number: " + historyDTO.getRunNum());
            System.out.println("Degree: " + historyDTO.getDegree());
            System.out.println("Input Variables:\n"+ historyDTO.getInputs());
            System.out.println("Y value: " + historyDTO.getResultY());
            System.out.println("Total Cycles: "+historyDTO.getTotalCycles());
        }
    }
}
