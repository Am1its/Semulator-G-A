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

public class JumpEqualVariable extends AbstractInstruction implements SyntheticInstruction {

    private Label jumpLabel;
    private  Variable compareVariable;

    public JumpEqualVariable(Variable variable, Label label, Label jumpLabel, Variable compareVariable,Instruction parent,int instructionNumber) {
        super(InstructionData.JUMP_EQUAL_VARIABLE, variable, label, parent, instructionNumber);
        this.jumpLabel = jumpLabel;
        this.compareVariable = compareVariable;
    }

    public JumpEqualVariable(Variable variable, Label jumpLabel, Variable compareVariable, Instruction parent, int instructionNumber) {
        super(InstructionData.JUMP_EQUAL_VARIABLE, variable, FixedLabel.EMPTY, parent, instructionNumber);
        this.jumpLabel = jumpLabel;
        this.compareVariable = compareVariable;
    }

    @Override
    public Label execute(Execution context) {
        long val1 = context.getVariableValue(getVariable());
        long val2 = context.getVariableValue(compareVariable);
        if (val1 == val2) {
            return jumpLabel;
        } else {
            return FixedLabel.EMPTY;
        }
    }
    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels, LabelFactory labelFactory, VariableFactory variableFactory){

        List<Instruction> instructions = new ArrayList<>();

        Variable z1 = variableFactory.nextFreeWorkVariable(usedWorkVars);
        usedWorkVars.add(z1);
        if(getLabel()!=FixedLabel.EMPTY) {
            usedLabels.add(getLabel());
            // L1: z1 ← V
            instructions.add(new Assignment(z1,getLabel(),getVariable(), this, INITIALIZE));
        }else
            instructions.add(new Assignment(z1,getVariable(), this, INITIALIZE));

        Variable z2 = variableFactory.nextFreeWorkVariable(usedWorkVars);
        usedWorkVars.add(z2);

        Label label1 = labelFactory.nextFreeLabel(usedLabels);
        usedLabels.add(label1);

        Label label2 = labelFactory.nextFreeLabel(usedLabels);
        usedLabels.add(label2);

        Label label3 = labelFactory.nextFreeLabel(usedLabels);
        usedLabels.add(label3);



        // z2 ← V'
        instructions.add(new Assignment(z2, compareVariable, this, INITIALIZE));

        instructions.add(new JumpZero(z1, label2, label3, this, INITIALIZE)); //L2 -> L3

        instructions.add(new JumpZero(z2, label1, this, INITIALIZE)); // ->L1

        instructions.add(new Decrease(z1,this, INITIALIZE));
        instructions.add(new Decrease(z2,this, INITIALIZE));

        instructions.add(new GotoLabel(getVariable(), label2,this, INITIALIZE));  //->L2

        instructions.add(new JumpZero(z2, label3, jumpLabel,this, INITIALIZE)); //L3 -> L

        instructions.add(new Neutral(Variable.RESULT, label1,this, INITIALIZE)); //L1

        return instructions;
    }

    @Override
    public int getDegree()
    {
        return 3;
    }

    @Override
    public String toString(){
        return String.format("IF %s = %s GOTO %s", getVariable().getRepresentation(), compareVariable.getRepresentation(), jumpLabel.getLabelRepresentation());

    }

    @Override
    public Label getJumpLabel() {
        return jumpLabel;
    }
    @Override
    public void setJumpLabel(Label label) {
        jumpLabel=label;
    }

    public Variable getAssignedVariable() {
        return compareVariable;
    }

    public void setAssignedVariable(Variable assignedVariable) {
        this.compareVariable = assignedVariable;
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

