package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.LabelFactory;
import all.logic.variable.Variable;
import all.logic.program.VariableFactory;

import java.util.List;
import java.util.Set;
import java.util.ArrayList;

public class GotoLabel extends AbstractInstruction implements SyntheticInstruction {

    private Label goToLabelTarget;

    public GotoLabel(Variable variable, Label goToLabelTarget, Instruction parent, int instructionNumber) {
        super(InstructionData.GOTO_LABEL,variable,FixedLabel.EMPTY, parent, instructionNumber);
        this.goToLabelTarget = goToLabelTarget;
    }

    public GotoLabel(Variable variable, Label label, Label goToLabelTarget, Instruction parent, int instructionNumber) {
        super(InstructionData.GOTO_LABEL,variable, label,parent,instructionNumber);
            this.goToLabelTarget = goToLabelTarget;
    }

    @Override
    public Label execute(Execution context) {
        return goToLabelTarget;
    }

    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels, LabelFactory labelFactory, VariableFactory variableFactory){
        List<Instruction> instructions = new ArrayList<>();

        Variable z1 = variableFactory.nextFreeWorkVariable(usedWorkVars);
        usedWorkVars.add(z1);
        if(getLabel()!=FixedLabel.EMPTY) {
            usedLabels.add(getLabel());
            instructions.add(new Increase(z1, getLabel(),this, INITIALIZE));

        }else
             instructions.add(new Increase(z1 ,this, INITIALIZE));

        instructions.add(new JumpNotZero(z1, goToLabelTarget, this, INITIALIZE));
        return instructions;
    }


    @Override
    public int getDegree()
    {
        return 1;
    }

    @Override
    public String toString()
    {
      return String.format ("GOTO %s", goToLabelTarget.getLabelRepresentation());
    }

    @Override
    public Label getJumpLabel() {
        return goToLabelTarget;
    }
    @Override
    public void setJumpLabel(Label label) {
        goToLabelTarget=label;
    }

    @Override
    public int getArchitecture() {
        return 2;  // Architecture II
    }

    @Override
    public int getCost(){
        return 100;
    }

}
