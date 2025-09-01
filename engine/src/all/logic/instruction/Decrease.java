package all.logic.instruction;


import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.variable.Variable;

public class Decrease extends AbstractInstruction {
    public Decrease(Variable variable) {
        super(InstructionData.DECREASE,variable);
    }
    public Decrease(Variable variable, Label label) {
        super(InstructionData.DECREASE, variable, label);
    }

    @Override
    public Label execute(Execution context) {
        long variableValue = context.getVariableValue(getVariable());
        variableValue = Math.max(0, variableValue - 1);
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
        return String.format ("%s <- %s - 1",getVariable().getRepresentation(),getVariable().getRepresentation());

    }

}
