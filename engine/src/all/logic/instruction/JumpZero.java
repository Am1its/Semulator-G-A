package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.LabelFactory;
import all.logic.program.VariableFactory;
import all.logic.variable.Variable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class JumpZero extends AbstractInstruction implements SyntheticInstruction{

    private final Label jumpLabel; // JZLabel

    public JumpZero(Variable variable, Label label, Label jumpLabel) {
        super(InstructionData.JUMP_ZERO, variable, label);
        this.jumpLabel = jumpLabel;
    }

    public JumpZero(Variable variable, Label jumpLabel) {
        super(InstructionData.JUMP_ZERO, variable, FixedLabel.EMPTY);
        this.jumpLabel = jumpLabel;
    }

    @Override
    public Label execute(Execution context) {
        long val = context.getVariableValue(getVariable());
        if (val == 0)
            return jumpLabel;
        else
            return FixedLabel.EMPTY;
    }
    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Integer> usedLabels, LabelFactory labelFactory, VariableFactory variableFactory){

        List<Instruction> instructions = new ArrayList<>();

        Label label1 = labelFactory.nextFreeLabel(usedLabels);
        String label1Str = label1.getLabelRepresentation();
        if (label1Str.startsWith("L")) {
            usedLabels.add(Integer.parseInt(label1Str.substring(1)));
        }

        instructions.add(new JumpNotZero(getVariable(), label1));
        instructions.add(new GotoLabel(getVariable(), jumpLabel)); // change
        instructions.add(new Neutral(Variable.RESULT, label1));

        return instructions;
    }

    @Override
    public int getDegree()
    {
        return 2;
    }

    @Override
    public String toString()
    {
        return String.format("IF %s = 0 GOTO %s", getVariable().getRepresentation(), jumpLabel.getLabelRepresentation());

    }
}
