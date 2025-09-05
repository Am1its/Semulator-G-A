package all.logic.execution;

import all.logic.instruction.Instruction;
import all.logic.label.*;
import all.logic.program.ProgramImpl;
import all.logic.variable.*;
import java.util.*;

public class ProgramExecutorImpl implements ProgramExecutor {

    private final ProgramImpl program;
    private int currIndex;
    private int totalCycles;
    private Map<Variable, Long> variableValues = new HashMap<>();
    private final List<String> inputVariables = new ArrayList<>();

    public ProgramExecutorImpl(ProgramImpl program) {
        this.program = program;
        currIndex = 0;

    }

    @Override
    public long run(Long... input) {
        ExecutionContext context = new ExecutionContext();

        totalCycles = 0;

        int index = 0;
        for (long inp : input) {
            if (index >= program.getInputVariables().size()) break;
            String varName = program.getInputVariables().get(index++);
            int varId = 0;
            try {
                varId = Integer.parseInt(varName.substring(1));
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
            }
            Variable inputVar = new VariableImpl(VariableType.INPUT, varId);
            context.addInputVariable(inputVar);
            context.updateVariable(inputVar, inp);
            inputVariables.add(String.format("%s = %d", inputVar.getRepresentation(), inp));
        }

        List<Instruction> instructions = program.getInstructions();
        if (instructions.isEmpty()) return 0L;

        currIndex = 0;
        Instruction currentInstruction = instructions.get(currIndex);
        Label nextLabel;
        do {
            nextLabel = currentInstruction.execute(context);
            totalCycles += currentInstruction.cycles();
            if (nextLabel == FixedLabel.EMPTY) {
                currIndex += 1;
                if (currIndex >= instructions.size()) {
                    break;}

                    currentInstruction = instructions.get(currIndex);
            } else if (nextLabel != FixedLabel.EXIT) {
                Label labelToFind = nextLabel;
               currentInstruction = instructions.stream()
                        .filter(instr -> instr.getLabel() != null && instr.getLabel().equals(labelToFind))
                        .findFirst()
                        .orElse( null);
                currIndex = instructions.indexOf(currentInstruction);
                if(currentInstruction==null)
                {break;}
                System.out.println(currentInstruction.getLabel().getLabelRepresentation());
                if (totalCycles>=282) {break;}
            }
        } while (nextLabel != FixedLabel.EXIT);
        variableValues = context.variableState();
        return context.getVariableValue(Variable.RESULT);
    }

    public int getTotalCycles() {
        return totalCycles;
    }

    @Override
    public Map<Variable, Long> getVariableValues() {
        return variableValues;
    }

    @Override
    public List<String> getInputVariables() {
        return inputVariables;
    }
}

    /*
    @Override
    public long run(Long... input) {
        ExecutionContext context = new ExecutionContext();

        totalCycles = 0;

        int index = 0;
        for (long inp : input) {
            if (index >= program.getInputVariables().size()) break;
            String varName = program.getInputVariables().get(index++);
            int varId = 0;
            try {
                varId = Integer.parseInt(varName.substring(1));
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
            }
            Variable inputVar = new VariableImpl(VariableType.INPUT, varId);
            context.addInputVariable(inputVar);
            context.updateVariable(inputVar, inp);
            inputVariables.add(String.format("%s = %d", inputVar.getRepresentation(), inp));
        }

        List<Instruction> instructions = program.getInstructions();
        if (instructions.isEmpty()) return 0L;

        currIndex = 0;
        Instruction currentInstruction = instructions.get(currIndex);
        Label nextLabel;

        do {
            System.out.printf("Executing instruction #%d: %s (cycles so far: %d)\n", currIndex, currentInstruction.toString(), totalCycles);
            nextLabel = currentInstruction.execute(context);
            totalCycles += currentInstruction.cycles();
            System.out.printf("Next label: %s\n", nextLabel.getLabelRepresentation());

            if (nextLabel == FixedLabel.EMPTY) {
                currIndex += 1;
                if (currIndex >= instructions.size()) {
                    System.out.println("Reached end of instructions, stopping execution.");
                    break;
                }
                currentInstruction = instructions.get(currIndex);
            } else if (nextLabel != FixedLabel.EXIT) {
                Label labelToFind = nextLabel;
                currentInstruction = instructions.stream()
                        .filter(instr -> instr.getLabel() != null && instr.getLabel().equals(labelToFind))
                        .findFirst()
                        .orElse(instructions.get(++currIndex));


                if (currentInstruction == null) {
                    System.out.printf("Label %s not found! Ending run early.\n", labelToFind.getLabelRepresentation());
                    break;
                }

                currIndex = instructions.indexOf(currentInstruction);
                System.out.printf("Jumping to instruction #%d with label %s\n", currIndex, labelToFind.getLabelRepresentation());
            }
        } while (nextLabel != FixedLabel.EXIT);

        variableValues = context.variableState();
        System.out.printf("Execution finished. Total cycles: %d\n", totalCycles);
        return context.getVariableValue(Variable.RESULT);
    }
}

*/