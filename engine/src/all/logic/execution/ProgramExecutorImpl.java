package all.logic.execution;

import all.logic.instruction.Instruction;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.ProgramImpl;
import all.logic.variable.Variable;
import all.logic.variable.VariableImpl;
import all.logic.variable.VariableType;
import java.util.*;

public class ProgramExecutorImpl implements ProgramExecutor{

    private final ProgramImpl program;
    private int currIndex;
    private int totalCycles;
    private Map<Variable, Long> variableValues = new HashMap<>();
    private List<String> inputVariables = new ArrayList<>();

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
                // Handle invalid variable name format
            }
            Variable inputVar = new VariableImpl(VariableType.INPUT, varId);
            context.addInputVariable(inputVar);
            context.updateVariable(inputVar, inp);
             inputVariables.add(String.format("%s = %d", inputVar.getRepresentation(),inp));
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
                if (currIndex >= instructions.size()) break;
                currentInstruction = instructions.get(currIndex);
            } else if (nextLabel != FixedLabel.EXIT) {
                Label labelToFind = nextLabel;
                currentInstruction = instructions.stream()
                        .filter(instr -> instr.getLabel() != null && instr.getLabel().equals(labelToFind))
                        .findFirst()
                        .orElse(null);
                currIndex = instructions.indexOf(currentInstruction);

                if (currentInstruction == null) break;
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
    public List<String> getInputVariables() {
        return inputVariables;
    }
}