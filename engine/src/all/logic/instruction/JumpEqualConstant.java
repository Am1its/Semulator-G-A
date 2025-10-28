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

public class JumpEqualConstant extends AbstractInstruction  implements SyntheticInstruction{

    private Label jumpLabel;
    private final long constantValue;

    public JumpEqualConstant(Variable variable, Label label, Label jumpLabel, long constantValue,Instruction parent, int instructionNumber) {
        super(InstructionData.JUMP_EQUAL_CONSTANT, variable, label, parent, instructionNumber);
        this.jumpLabel = jumpLabel;
        this.constantValue = constantValue;
    }

    public JumpEqualConstant(Variable variable, Label jumpLabel, long constantValue, Instruction parent, int instructionNumber) {
        super(InstructionData.JUMP_EQUAL_CONSTANT, variable, FixedLabel.EMPTY,parent, instructionNumber);
        this.jumpLabel = jumpLabel;
        this.constantValue = constantValue;
    }

    @Override
    public Label execute(Execution context) {
        long val = context.getVariableValue(getVariable());
        if (val == constantValue)
            return jumpLabel;
        else
            return FixedLabel.EMPTY;
    }

    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels, LabelFactory labelFactory, VariableFactory variableFactory){

        List<Instruction> instructions = new ArrayList<>();
        Variable z1 = variableFactory.nextFreeWorkVariable(usedWorkVars);
        usedWorkVars.add(z1);
        if(getLabel()!=FixedLabel.EMPTY) {
            usedLabels.add(getLabel());
            instructions.add(new Assignment(z1,getLabel(), getVariable(), this, INITIALIZE));

        }
        else instructions.add(new Assignment(z1, getVariable(), this, INITIALIZE));


        Label label1 = labelFactory.nextFreeLabel(usedLabels);
        usedLabels.add(label1);

        // z1 ← V
        for (int i = 0; i < constantValue; i++) {
            // IF z1 = 0 GOTO L1
            instructions.add(new JumpZero(z1, label1, this, INITIALIZE)); //->L1
            // z1 ← z1 - 1
            instructions.add(new Decrease(z1, this, INITIALIZE));
        }

        // IF z1 ≠ 0 GOTO L1
        instructions.add(new JumpNotZero(z1, label1, this, INITIALIZE)); //->L1
        instructions.add(new GotoLabel(getVariable(), jumpLabel, this, INITIALIZE));
        instructions.add(new Neutral(Variable.RESULT, label1, this, INITIALIZE)); //L1

        return instructions;
    }

    @Override
    public int getDegree()
    {
        return 3;
    }

    @Override
    public String toString(){
        return String.format("IF %s = %d GOTO %s", getVariable().getRepresentation(), constantValue , jumpLabel.getLabelRepresentation());

    }
    @Override
    public Label getJumpLabel() {
        return jumpLabel;
    }
    @Override
    public void setJumpLabel(Label label) {
        jumpLabel = label;
    }

    public long getConstantValue() {
        return constantValue;
    }

    @Override
    public int getArchitecture() {
        return 3;  // Architecture III
    }

    @Override
    public int getCost(){
        return 500;
    }
}
