package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.variable.Variable;

public class JumpNotZero extends AbstractInstruction {
    private Label jnzLabel;

    public JumpNotZero(Variable variable, Label jnzLabel, Instruction parent, int instructionNumber) {
       super(InstructionData.JUMP_NOT_ZERO,variable,parent,instructionNumber);
        this.jnzLabel = jnzLabel;
    }

    public JumpNotZero(Variable variable ,Label label ,Label jnzLabel, Instruction parent, int instructionNumber) {
        super(InstructionData.JUMP_NOT_ZERO, variable, label, parent, instructionNumber);
        this.jnzLabel = jnzLabel;
    }

    @Override
    public Label execute(Execution context) {
        long variableValue = context.getVariableValue(getVariable());

        if (variableValue != 0) {
            return jnzLabel;
        }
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
        String target = (jnzLabel == null ? FixedLabel.EMPTY.getLabelRepresentation() : jnzLabel.getLabelRepresentation());
        return String.format("IF %s != 0 GOTO %s", this.getVariable().getRepresentation(), target);
    }

    public Label getJumpLabel() {
        return jnzLabel;
    }
    public void setJumpLabel(Label label) {
        jnzLabel = label;
    }

    @Override
    public int getArchitecture() {
        return 1;  // Architecture I
    }
    @Override
    public int getCost(){
        return 5;
    }
}
