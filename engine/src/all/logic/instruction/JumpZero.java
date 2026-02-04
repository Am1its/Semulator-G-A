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

    private  Label jumpLabel;

    public JumpZero(Variable variable, Label label, Label jumpLabel, Instruction parent, int instructionNumber) {
        super(InstructionData.JUMP_ZERO, variable, label, parent, instructionNumber);
        this.jumpLabel = jumpLabel;
    }

    public JumpZero(Variable variable, Label jumpLabel, Instruction parent, int instructionNumber) {
        super(InstructionData.JUMP_ZERO, variable, FixedLabel.EMPTY, parent, instructionNumber);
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
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels, LabelFactory labelFactory, VariableFactory variableFactory){

        List<Instruction> instructions = new ArrayList<>();

        if(getLabel()!=FixedLabel.EMPTY) {
            usedLabels.add(getLabel());}

        Label label1 = labelFactory.nextFreeLabel(usedLabels);
        usedLabels.add(label1);

        if(getLabel()!=FixedLabel.EMPTY) {
            usedLabels.add(getLabel());
        instructions.add(new JumpNotZero(getVariable(),getLabel() ,label1,this, INITIALIZE));}
        else
            instructions.add(new JumpNotZero(getVariable(), label1,this, INITIALIZE));

        instructions.add(new GotoLabel(getVariable(), jumpLabel,this, INITIALIZE));
        instructions.add(new Neutral(Variable.RESULT, label1,this, INITIALIZE)); //L1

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

    @Override
    public Label getJumpLabel() {
        return jumpLabel;
    }
    @Override
    public void setJumpLabel(Label label) {
        jumpLabel=label;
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
