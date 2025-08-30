package all.logic.execution;

import all.logic.instruction.Instruction;

import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.Program;
import all.logic.program.ProgramImpl;
import all.logic.variable.Variable;

import java.util.Collections;
import java.util.*;
public class Programexe implements ProgramExecutor{

    private final ProgramImpl program;
    private int currIndex=0;
    public Programexe(ProgramImpl program) {
        this.program = program;
    }

    @Override
    public long run(Long... input) {

        ExecutionContext context = null; // create the context with inputs.

        Instruction currentInstruction = program.getInstructions().get(0);
        Label nextLabel;
        do {
            nextLabel = currentInstruction.execute(context);

            if (nextLabel == FixedLabel.EMPTY) {
                currIndex += 1;
               currentInstruction = program.getInstructions().get(currIndex);
            } else if (nextLabel != FixedLabel.EXIT) {
                currentInstruction =  program.getInstructions().stream()
                        .filter(instr -> instr.getLabel().equals(nextLabel))
                        .findFirst()
                        .orElse(null);

            }
        } while (nextLabel != FixedLabel.EXIT);

        return context.getVariableValue(Variable.RESULT);
    }

    @Override
    public Map<Variable, Long> variableState() {
        return Map.of();
    }
}