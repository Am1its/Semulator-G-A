package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.variable.Variable;

public class Increase extends AbstractInstruction {

    public Increase(Variable variable) {
        super(InstructionData.INCREASE, variable);
    }

    public Increase(Variable variable, Label label) {
        super(InstructionData.INCREASE, variable, label);
    }

    @Override
    public Label execute(Execution context) {

        long variableValue = context.getVariableValue(getVariable());
        variableValue++;
        context.updateVariable(getVariable(), variableValue);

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
        return String.format ("%s <- %s + 1",getVariable().getRepresentation(),getVariable().getRepresentation());

    }

}