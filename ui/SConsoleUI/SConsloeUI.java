package ui;

import java.util.Scanner;
import engine.Engine;
import engine.Program;
import engine.ExecutionResult;
import engine.Statistics;

/**
 * ממשק קונסול עבור S-Emulator לפי דרישות המטלה
 */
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
                case 5: showStatistics(); break;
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
        System.out.println("5. View statistics");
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
        try {
            boolean success = engine.loadProgram(path.trim());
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
        if (!engine.hasProgramLoaded()) {
            System.out.println("No program loaded.");
            return;
        }
        Program prog = engine.getProgram();
        System.out.println("Program Name: " + prog.getName());
        System.out.println("Inputs: " + prog.getInputVariablesStr());
        System.out.println("Labels: " + prog.getLabelsStr());
        prog.printInstructions();
    }

    // 3. Expand program
    private void expandProgram() {
        if (!engine.hasProgramLoaded()) {
            System.out.println("No program loaded.");
            return;
        }
        int maxDegree = engine.getMaxExpansionDegree();
        System.out.printf("Max expansion degree: %d%n", maxDegree);
        System.out.print("Enter degree for expansion: ");
        int degree = getIntInput("");
        if (degree < 0 || degree > maxDegree) {
            System.out.println("Invalid degree. Try again.");
            return;
        }
        Program expanded = engine.getExpandedProgram(degree);
        expanded.printInstructionsWithOriginChain();
    }

    // 4. Run program
    private void runProgram() {
        if (!engine.hasProgramLoaded()) {
            System.out.println("No program loaded.");
            return;
        }
        int maxDegree = engine.getMaxExpansionDegree();
        System.out.printf("Max expansion degree: %d%n", maxDegree);
        System.out.print("Enter degree for execution: ");
        int degree = getIntInput("");
        System.out.print("Enter input values (comma-separated): ");
        scanner.nextLine(); // Consume newline
        String inputLine = scanner.nextLine();
        int[] inputs = parseInputValues(inputLine);
        ExecutionResult result = engine.execute(degree, inputs);

        System.out.println("\nExpanded Program:");
        result.getProgram().printInstructions();

        System.out.println("Result y = " + result.getYValue());
        System.out.println("Variables:");
        System.out.println(result.getAllVariablesStr());
        System.out.println("Total cycles: " + result.getCycles());

        engine.saveExecution(result); // לשמירת היסטוריית הרצות
    }

    // 5. Show statistics
    private void showStatistics() {
        if (!engine.hasProgramLoaded()) {
            System.out.println("No program loaded.");
            return;
        }
        Statistics stats = engine.getStatistics();
        stats.printAllExecutions();
    }

    // 6. Exit
    private void exit() {
        System.out.println("Exiting...");
    }

    // Utility for parsing comma-separated integer input
    private int[] parseInputValues(String line) {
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
}
