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

    private static final int INITIALIZE = 0;
    private Label jumpLabel;
    private final String functionName;
    private final String functionArguments;
    private final Program program;

    public JumpEqualFunction(Variable variable, Label label, Label jumpLabel,
                             String functionName, String functionArguments,
                             Instruction parent, int instructionNumber, Program program) {
        super(InstructionData.JUMP_EQUAL_FUNCTION, variable, label, parent, instructionNumber);
        this.jumpLabel = jumpLabel;
        this.functionName = functionName;
        this.functionArguments = functionArguments;
        this.program = program;
    }

    public JumpEqualFunction(Variable variable, Label jumpLabel,
                             String functionName, String functionArguments,
                             Instruction parent, int instructionNumber, Program program) {
        super(InstructionData.JUMP_EQUAL_FUNCTION, variable, FixedLabel.EMPTY, parent, instructionNumber);
        this.jumpLabel = jumpLabel;
        this.functionName = functionName;
        this.functionArguments = functionArguments;
        this.program = program;
    }

    @Override
    public Label execute(Execution context) {
        // ביצוע הפונקציה והשוואה
        Function function = findFunction(functionName);
        if (function != null) {
            Quote tempQuote = new Quote(getVariable(), functionName, functionArguments, this, 0, program);
            long functionResult = tempQuote.RunHandler(context, tempQuote.toList());
            long variableValue = context.getVariableValue(getVariable());

            if (variableValue == functionResult) {
                return jumpLabel;
            }
        }
        return FixedLabel.EMPTY;
    }

    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels,
                                    LabelFactory labelFactory, VariableFactory variableFactory) {
        List<Instruction> instructions = new ArrayList<>();
        usedWorkVars.add(getVariable());

        // יצירת משתנה עבודה z1 לשמירת תוצאת הפונקציה
        Variable z1 = variableFactory.nextFreeWorkVariable(usedWorkVars);
        usedWorkVars.add(z1);

        // וידוא שתווית הקפיצה נמצאת בשימוש
        if (jumpLabel != FixedLabel.EMPTY && jumpLabel != FixedLabel.EXIT) {
            usedLabels.add(jumpLabel);
        }

        // שלב 1: ביצוע ציטוט הפונקציה ושמירת התוצאה ב-z1
        if (getLabel() != FixedLabel.EMPTY) {
            usedLabels.add(getLabel());
            instructions.add(new Quote(z1, getLabel(), functionName, functionArguments, this, INITIALIZE, program));
        } else {
            instructions.add(new Quote(z1, functionName, functionArguments, this, INITIALIZE, program));
        }

        // שלב 2: השוואה בין V ל-z1 וקפיצה אם שווים
        instructions.add(new JumpEqualVariable(getVariable(), jumpLabel, z1, this, INITIALIZE));

        // הגדרת הורה לכל ההוראות
        for (Instruction instruction : instructions) {
            instruction.setParent(this);
        }

        return instructions;
    }

    private Function findFunction(String functionName) {
        for (Function f : program.getFunctions()) {
            if (f.getName().equals(functionName)) {
                return f;
            }
        }
        return null;
    }

    @Override
    public int getDegree() {
        return 4; // מדרגה גבוהה יותר כי זה כולל ציטוט
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("IF ").append(getVariable().getRepresentation()).append(" = (");
        sb.append(functionName);
        if (functionArguments != null && !functionArguments.trim().isEmpty()) {
            sb.append(",").append(functionArguments);
        }
        sb.append(") GOTO ").append(jumpLabel.getLabelRepresentation());
        return sb.toString();
    }

    public String getFunctionName() {
        return functionName;
    }

    public String getFunctionArguments() {
        return functionArguments;
    }

    @Override
    public Label getJumpLabel() {
        return jumpLabel;
    }

    @Override
    public void setJumpLabel(Label label) {
        jumpLabel = label;
    }

    public Program getProgram() {
        return program;
    }
}