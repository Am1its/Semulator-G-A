/*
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

public class Composition extends AbstractInstruction implements SyntheticInstruction {

    private final String firstFunction;
    private final String secondFunction;
    private final List<Variable> inputVariables;

    public Composition(Variable variable, Label label, String firstFunction, String secondFunction,
                       List<Variable> inputVariables, Instruction parent, int instructionNumber) {
        super(InstructionData.COMPOSITION, variable, label, parent, instructionNumber);
        this.firstFunction = firstFunction;
        this.secondFunction = secondFunction;
        this.inputVariables = inputVariables != null ? inputVariables : new ArrayList<>();
    }

    public Composition(Variable variable, String firstFunction, String secondFunction,
                       List<Variable> inputVariables, Instruction parent, int instructionNumber) {
        super(InstructionData.COMPOSITION, variable, FixedLabel.EMPTY, parent, instructionNumber);
        this.firstFunction = firstFunction;
        this.secondFunction = secondFunction;
        this.inputVariables = inputVariables != null ? inputVariables : new ArrayList<>();
    }

    @Override
    public Label execute(Execution context) {
        // ביצוע הרכבת הפונקציות
        return FixedLabel.EMPTY;
    }

    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels,
                                    LabelFactory labelFactory, VariableFactory variableFactory) {
        List<Instruction> instructions = new ArrayList<>();

        // יצירת משתנה עזר לתוצאת הפונקציה הראשונה
        Variable intermediateResult = variableFactory.nextFreeWorkVariable(usedWorkVars);
        usedWorkVars.add(intermediateResult);

        // שלב 1: ביצוע הפונקציה הראשונה
        // תוצאתה תישמר ב-intermediateResult
        if(getLabel() != FixedLabel.EMPTY) {
            usedLabels.add(getLabel());
            instructions.add(new Quote(intermediateResult, getLabel(), firstFunction,
                    inputVariables, this, INITIALIZE));
        } else {
            instructions.add(new Quote(intermediateResult, firstFunction,
                    inputVariables, this, INITIALIZE));
        }

        // שלב 2: הכנת קלטים לפונקציה השנייה
        // הפונקציה השנייה מקבלת את התוצאה מהפונקציה הראשונה כקלט
        List<Variable> secondFunctionInputs = new ArrayList<>();
        secondFunctionInputs.add(intermediateResult);

        // שלב 3: ביצוע הפונקציה השנייה
        // תוצאתה תישמר במשתנה היעד של הפקודה
        instructions.add(new Quote(getVariable(), secondFunction,
                secondFunctionInputs, this, INITIALIZE));

        return instructions;
    }

    @Override
    public int getDegree() {
        return 3; // מורכבות גבוהה בגלל ההרכבה של שתי פונקציות
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getVariable().getRepresentation()).append(" ← ");
        sb.append(secondFunction).append("(").append(firstFunction).append("(");

        for (int i = 0; i < inputVariables.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(inputVariables.get(i).getRepresentation());
        }
        sb.append("))");

        return sb.toString();
    }

    // Getters
    public String getFirstFunction() {
        return firstFunction;
    }

    public String getSecondFunction() {
        return secondFunction;
    }

    public List<Variable> getInputVariables() {
        return new ArrayList<>(inputVariables);
    }
}
*/
