package all.logic.execution;

import all.logic.instruction.Instruction;

import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.Program;
import all.logic.program.ProgramImpl;
import all.logic.variable.Variable;
import all.logic.variable.VariableImpl;
import all.logic.variable.VariableType;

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

       List<Long> inputs = new ArrayList<>();
       int index = 0;
        for(long inp : input) {

            Variable inputVar = new VariableImpl(VariableType.INPUT, Integer.parseInt(program.getInputVariables().get(index++).substring(1)));
            context.addInputVariable(inputVar);
            context.updateVariable(inputVar,inp);
        }

            Instruction currentInstruction = program.getInstructions().get(0);
            Label nextLabel;

        do {
            nextLabel = currentInstruction.execute(context);

            if (nextLabel == FixedLabel.EMPTY) {
                currIndex += 1;
               currentInstruction = program.getInstructions().get(currIndex);
            } else if (nextLabel != FixedLabel.EXIT) {
                Label currentNextLabel = nextLabel;
                currentInstruction =  program.getInstructions().stream()
                        .filter(instr -> instr.getLabel().equals(currentNextLabel))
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