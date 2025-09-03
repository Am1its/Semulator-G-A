package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.variable.Variable;

public class Neutral extends AbstractInstruction {
    public Neutral(Variable variable, Instruction parent) {
        super(InstructionData.NEUTRAL, variable, parent);
    }

    public Neutral(Variable variable, Label label , Instruction parent) {
        super(InstructionData.NEUTRAL, variable, label , parent);
    }

    @Override
    public Label execute(Execution context) {
        return FixedLabel.EMPTY;

    }

    @Override
    public int getDegree()
    {
        return 0;
    }

    @Override
    public String toString()
    {
        return String.format ("%s <- %s",getVariable().getRepresentation(),getVariable().getRepresentation());

    }
}
