
package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.*;
import all.logic.variable.Variable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class JumpEqualFunction extends AbstractInstruction implements SyntheticInstruction {

    private final Label jumpLabel;
    private final String functionName;
    private final List<Variable> functionArguments;
    private final Program program;

    public JumpEqualFunction(Variable variable, Label label, Label jumpLabel,
                             String functionName, List<Variable> functionArguments,
                             Instruction parent, int instructionNumber, Program program) {
        super(InstructionData.JUMP_EQUAL_FUNCTION, variable, label, parent, instructionNumber);
        this.jumpLabel = jumpLabel;
        this.functionName = functionName;
        this.functionArguments = functionArguments != null ? functionArguments : new ArrayList<>();
        this.program = program;
    }

    public JumpEqualFunction(Variable variable, Label jumpLabel,
                             String functionName, List<Variable> functionArguments,
                             Instruction parent, int instructionNumber, Program program) {
        super(InstructionData.JUMP_EQUAL_FUNCTION, variable, FixedLabel.EMPTY, parent, instructionNumber);
        this.jumpLabel = jumpLabel;
        this.functionName = functionName;
        this.functionArguments = functionArguments != null ? functionArguments : new ArrayList<>();
        this.program = program;
    }

    @Override
    public Label execute(Execution context) {

          for(Function f : program.getFunctions()) {
            if(f.getName().equals(functionName)) {
                //f.run;
            }
        }
        return FixedLabel.EMPTY;
    }

    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels,
                                    LabelFactory labelFactory, VariableFactory variableFactory) {
        List<Instruction> instructions = new ArrayList<>();

        // יצירת משתנה עבודה z1 לשמירת תוצאת הפונקציה
        Variable z1 = variableFactory.nextFreeWorkVariable(usedWorkVars);
        usedWorkVars.add(z1);

        // שלב 1: ביצוע ציטוט הפונקציה ושמירת התוצאה ב-z1
        if (getLabel() != FixedLabel.EMPTY) {
            usedLabels.add(getLabel());
            instructions.add(new Quote(z1, getLabel(), functionName, functionArguments, this, INITIALIZE, program));
        } else {
            instructions.add(new Quote(z1, functionName, functionArguments, this, INITIALIZE,program));
        }

        // שלב 2: השוואה בין V ל-z1 וקפיצה אם שווים
        instructions.add(new JumpEqualVariable(getVariable(), jumpLabel, z1, this, INITIALIZE));

        return instructions;
    }

    @Override
    public int getDegree() {
        return 4;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("IF ").append(getVariable().getRepresentation()).append(" = (");
        sb.append(functionName);
       if (!functionArguments.isEmpty()) {
            sb.append(",");
            for (int i = 0; i < functionArguments.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(functionArguments.get(i).getRepresentation());
            }
        }
       sb.append(") GOTO ").append(jumpLabel.getLabelRepresentation());

        return sb.toString();
    }

    // Getters
    public Label getJumpLabel() {
        return jumpLabel;
    }

    public String getFunctionName() {
        return functionName;
    }

    public List<Variable> getFunctionArguments() {
        return new ArrayList<>(functionArguments);
    }
}

