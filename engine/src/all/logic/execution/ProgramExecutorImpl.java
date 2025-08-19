package all.logic.execution;

import all.logic.instruction.Instruction;

import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.Program;
import all.logic.variable.Variable;

import java.util.Collections;
import java.util.Map;

public class ProgramExecutorImpl implements ProgramExecutor {

    private final Program program;
    private ExecutionContext context;


    public ProgramExecutorImpl(Program program) {
        this.program = program;
    }

    @Override
    public long run(Long... input) {
        context = new ExecutionContext();
        context.initializeInputs(input);

        int currentIndex = 0;
        Label nextLabel = FixedLabel.EMPTY;

        while (true) {
            Instruction currentInstruction = program.getInstructions().get(currentIndex);
            System.out.println("Executing instruction #" + (currentIndex + 1) + ": " + currentInstruction.getName() +
                    " [Label: " + currentInstruction.getLabel().getLabelRepresentation() + "]");

            nextLabel = currentInstruction.execute(context);

            System.out.println("Variable states: ");
            context.variableState().forEach((var, val) ->
                    System.out.println(var.getRepresentation() + " = " + val));
            System.out.println("--------------------------");

            if (nextLabel == FixedLabel.EXIT) {
                break;
            } else if (nextLabel == FixedLabel.EMPTY) {
                currentIndex++;
                if (currentIndex >= program.getInstructions().size()) {
                    break;
                }
            } else {
                int jumpIndex = findInstructionIndexByLabel(nextLabel);
                if (jumpIndex == -1) {
                    throw new RuntimeException("Label not found: " + nextLabel.getLabelRepresentation());
                }
                currentIndex = jumpIndex;
            }
        }

        return context.getVariableValue(Variable.RESULT);
    }

    @Override
    public Map<Variable, Long> variableState() {
        if (context != null) {
            return context.variableState();
        }
        return Collections.emptyMap();
    }


    private int findInstructionIndexByLabel(Label label) {
        for (int i = 0; i < program.getInstructions().size(); i++) {
            Label instrLabel = program.getInstructions().get(i).getLabel();
            if (instrLabel != null && instrLabel.getLabelRepresentation().equals(label.getLabelRepresentation())) {
                return i;
            }
        }
        return -1;
    }
}






