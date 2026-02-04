package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.VariableFactory;
import all.logic.program.LabelFactory;
import all.logic.variable.Variable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Assignment extends AbstractInstruction implements SyntheticInstruction {
    private Variable assignedVariable =null;

    public Assignment(Variable variable, Label label, Variable assignedVariable,Instruction parent, int instructionNumber) {
        super(InstructionData.ASSIGNMENT, variable, label, parent, instructionNumber);
        this.assignedVariable = assignedVariable;
    }
    public Assignment(Variable variable, Variable assignedVariable, Instruction parent,int instructionNumber) {
        super(InstructionData.ASSIGNMENT, variable, FixedLabel.EMPTY, parent, instructionNumber);
        this.assignedVariable = assignedVariable;
    }

    @Override
    public Label execute(Execution context) {
        long valToAssign = context.getVariableValue(assignedVariable);
        context.updateVariable(getVariable(), valToAssign);
        return FixedLabel.EMPTY;
    }
    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels, LabelFactory labelFactory, VariableFactory variableFactory) {

        usedWorkVars.add(assignedVariable);


        List<Instruction> instructions = new ArrayList<>();


        Variable z1 = variableFactory.nextFreeWorkVariable(usedWorkVars);
        usedWorkVars.add(z1);



        if(getLabel()!=FixedLabel.EMPTY)
        {
            usedLabels.add(getLabel());
            instructions.add(new ZeroVariable(getVariable(),getLabel(),this,this.getInstructionNumber()));
        }else
            instructions.add(new ZeroVariable(getVariable(),this,this.getInstructionNumber()));


        Label label1 = labelFactory.nextFreeLabel(usedLabels);
        usedLabels.add(label1);

        Label label2 = labelFactory.nextFreeLabel(usedLabels);
        usedLabels.add(label2);


        Label label3 = labelFactory.nextFreeLabel(usedLabels);
        usedLabels.add(label3);


        // IF V' ≠ 0 GOTO L1
        // GOTO L3
        instructions.add(new JumpNotZero(assignedVariable, label1, this, INITIALIZE));
        instructions.add(new GotoLabel(getVariable(), label3, this, INITIALIZE));

        // L1: V' ← V' - 1
        // z1 ← z1 + 1
        // IF V' ≠ 0 GOTO L1
        instructions.add(new Decrease(assignedVariable, label1, this, INITIALIZE));
        instructions.add(new Increase(z1, this, INITIALIZE));
        instructions.add(new JumpNotZero(assignedVariable, label1, this, INITIALIZE));

        // L2: z1 ← z1 - 1
        // V ← V+1
        // V' ← V'+1
        // IF z1 ≠ 0 GOTO L2
        instructions.add(new Decrease(z1, label2, this, INITIALIZE));
        instructions.add(new Increase(getVariable(), this, INITIALIZE));
        instructions.add(new Increase(assignedVariable, this, INITIALIZE));
        instructions.add(new JumpNotZero(z1, label2, this, INITIALIZE));

        // L3: V ← V
        instructions.add(new Neutral(getVariable(), label3, this, INITIALIZE));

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
        return String.format ("%s <- %s",getVariable().getRepresentation(),assignedVariable.getRepresentation());
    }

    @Override
    public Label getJumpLabel() {
        return FixedLabel.EMPTY;
    }
    @Override
    public void setJumpLabel(Label label) {
        return;
    }

    public Variable getAssignedVariable() {
        return assignedVariable;
    }

    public void setAssignedVariable(Variable assignedVariable) {
        this.assignedVariable = assignedVariable;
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
