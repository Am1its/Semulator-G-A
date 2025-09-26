package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.*;
import all.logic.variable.Variable;
import all.logic.variable.VariableImpl;
import all.logic.variable.VariableType;
import all.logic.label.LabelImpl;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;

public class Quote extends AbstractInstruction implements SyntheticInstruction {

    private final String functionName;
    private final List<Variable> functionArguments;
    private final Program program;

    public Quote(Variable variable, Label label, String functionName,
                 List<Variable> functionArguments, Instruction parent, int instructionNumber, Program program) {
        super(InstructionData.QUOTE, variable, label, parent, instructionNumber);
        this.functionName = functionName;
        this.functionArguments = functionArguments != null ? functionArguments : new ArrayList<>();
        this.program = program;
        for(Variable arg : functionArguments) {
        System.out.println(functionName +" value: "+ arg.getRepresentation());
    }}

    public Quote(Variable variable, String functionName,
                 List<Variable> functionArguments, Instruction parent, int instructionNumber, Program program) {
        super(InstructionData.QUOTE, variable, FixedLabel.EMPTY, parent, instructionNumber);
        this.functionName = functionName;
        this.functionArguments = functionArguments != null ? functionArguments : new ArrayList<>();
        this.program = program;
        for(Variable arg : functionArguments) {
            System.out.println(functionName +" value: "+ arg.getRepresentation());}
    }

   @Override
    public Label execute(Execution context) {
      /*  for(Function function : program.getFunctions()) {
            if(function.getName().equals(functionName)) {
                run(context,function,functionArguments);
            }
        }*/
        return FixedLabel.EMPTY;
    }

    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels,
                                    LabelFactory labelFactory, VariableFactory variableFactory) {
        return expandQuotedProgram(usedWorkVars, usedLabels, labelFactory, variableFactory);
    }

    /**
     * מימוש מפורט של ציטוט התוכנית
     */
    private List<Instruction> expandQuotedProgram(Set<Variable> usedWorkVars, Set<Label> usedLabels,
                                                   LabelFactory labelFactory, VariableFactory variableFactory) {
        List<Instruction> instructions = new ArrayList<>();
        List<Instruction> quotedInstructions = new ArrayList<>();
        // שלב 1: טעינת התוכנית Q (במימוש מלא יש לטעון מה-XML)
        System.out.println("check0");
        program.getFunctions().forEach(f -> {
            if (f.getName().equals(functionName)) {
                for(Instruction instruction : f.getInstructions()) {
                    quotedInstructions.add(instruction);
                }

            }});
        System.out.println("check1");
        if (quotedInstructions == null || quotedInstructions.isEmpty()) {
            // אם לא מצאנו את התוכנית - נחזיר הוראה ניטרלית
            if (getLabel() != FixedLabel.EMPTY) {
                usedLabels.add(getLabel());
                instructions.add(new Neutral(getVariable(), getLabel(), this, INITIALIZE));
            } else {
                instructions.add(new Neutral(getVariable(), this, INITIALIZE));
            }
            return instructions;
        }
        System.out.println("check2");
        // שלב 2: זיהוי משתני הקלט של Q
        List<Variable> qInputVariables = extractInputs(usedWorkVars, variableFactory);
        System.out.println("check3");

        // שלב 3: זיהוי תוויות של Q
        List<Label> qLabels = extractLabels(quotedInstructions);
        System.out.println("check4");
        // שלב 4: יצירת מיפויים לחילוף
        Map<Variable, Variable> variableMapping = createVariableMapping(qInputVariables, usedWorkVars, variableFactory);
        Map<Label, Label> labelMapping = createLabelMapping(qLabels, usedLabels, labelFactory);
        System.out.println("check5");
        // יצירת משתנה עבודה לy של Q
        Variable qYVariable = variableFactory.nextFreeWorkVariable(usedWorkVars);
        usedWorkVars.add(qYVariable);
        variableMapping.put(Variable.RESULT, qYVariable);

        // יצירת תווית סיום Lend
        Label endLabel = labelFactory.nextFreeLabel(usedLabels);
        usedLabels.add(endLabel);
        labelMapping.put(FixedLabel.EXIT, endLabel);

        // שלב 5: הוספת התווית הראשונה אם נדרשת
       if (getLabel() != FixedLabel.EMPTY) {
            usedLabels.add(getLabel());
            instructions.add(new Neutral(getVariable(), getLabel(), this, INITIALIZE));
        }


        // שלב 6: הוספת הוראות אתחול (zi <- xi)
        for (int i = 0; i < Math.min(functionArguments.size(), qInputVariables.size()); i++) {
            Variable sourceArg = functionArguments.get(i);
            Variable targetVar = variableMapping.get(qInputVariables.get(i));
            if (targetVar != null) {
                instructions.add(new Assignment(targetVar, sourceArg, this, INITIALIZE));
            }
        }

        // שלב 7: הוספת הוראות Q עם החילופים
        for (Instruction qInstruction : quotedInstructions) {
            Instruction mappedInstruction = mapInstruction(qInstruction, variableMapping, labelMapping);
            if (mappedInstruction != null) {
                instructions.add(mappedInstruction);
            }
        }

        // שלב 8: הוראה אחרונה - V <- zy
        instructions.add(new Assignment(getVariable(), endLabel, qYVariable, this, INITIALIZE));
        return instructions;
    }

    /**
     * טעינת התוכנית המצוטטת (במימוש מלא יש לטעון מה-XML)
     */
    private List<Instruction> loadQuotedProgram(String programName) {
        /*List<Instruction> tempInstructions = new ArrayList<>();
        if ("successor".equals(programName)) {
            Variable x1 = new VariableImpl(VariableType.INPUT, 1);
            Variable result = Variable.RESULT;
            tempInstructions.add(new Assignment(result, x1, null, 0));
            tempInstructions.add(new Increase(result, null, 0));
        }
        return tempInstructions;*/
        return null;
    }

    /**
     * חילוץ משתני הקלט מהתוכנית
     */
    private List<Variable> extractInputVariables(Execution context) {
        List<Variable> inputVars = new ArrayList<>();
        Map<Variable,Long> state = context.variableState();
        for(Variable var: functionArguments){
            int value = Math.toIntExact(state.get(var));
            inputVars.add(new VariableImpl(var.getType(),value));
        }
        return inputVars;

    }

    private List<Variable> extractInputs(Set<Variable> usedWorkVars, VariableFactory variableFactory) {

       List<Variable> inputVars = new ArrayList<>();
            for(String s: program.getInputVariables()) {
                Variable z1 = variableFactory.nextFreeWorkVariable(usedWorkVars);
                usedWorkVars.add(z1);
                inputVars.add(z1);
     }
        return inputVars;
    }
    /**
     * חילוץ התוויות מהתוכנית
     */

    private List<Label> extractLabels(List<Instruction> instructions) {
        List<Label> labels = new ArrayList<>();
        for (Instruction instr : instructions) {
            if (instr.getLabel() != null && instr.getLabel() != FixedLabel.EMPTY) {
                if (!labels.contains(instr.getLabel())) {
                    labels.add(instr.getLabel());
                }
            }
        }
        return labels;
    }

        /**
         * יצירת מיפוי משתנים
         */
    private Map<Variable, Variable> createVariableMapping(List<Variable> qInputVars,
                                                          Set<Variable> usedWorkVars,
                                                          VariableFactory variableFactory) {
        Map<Variable, Variable> mapping = new HashMap<>();

        for (Variable qVar : qInputVars) {
            Variable newVar = variableFactory.nextFreeWorkVariable(usedWorkVars);
            usedWorkVars.add(newVar);
            mapping.put(qVar, newVar);
        }

        return mapping;
    }

    /**
     * יצירת מיפוי תוויות
     */
    private Map<Label, Label> createLabelMapping(List<Label> qLabels,
                                                 Set<Label> usedLabels,
                                                 LabelFactory labelFactory) {
        Map<Label, Label> mapping = new HashMap<>();

        for (Label qLabel : qLabels) {
            Label newLabel = labelFactory.nextFreeLabel(usedLabels);
            usedLabels.add(newLabel);
            mapping.put(qLabel, newLabel);
        }

        return mapping;
    }

    /**
     * מיפוי הוראה עם החלפת משתנים ותוויות
     */

    private Instruction mapInstruction(Instruction original,
                                       Map<Variable, Variable> variableMapping,
                                       Map<Label, Label> labelMapping) {
        return original; // מימוש זמני
    }

        @Override
    public int getDegree() {
        return 3;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getVariable().getRepresentation()).append(" ← (");
        for (Function f : program.getFunctions()) {
            if(f.getName().equals(functionName)) {
                sb.append(f.getUserString());
            }
        }
        //sb.append(functionName); // change to user-string
        if (!functionArguments.isEmpty()) {
            sb.append(",");
            for (int i = 0; i < functionArguments.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(functionArguments.get(i).getRepresentation());
            }
        }
        sb.append(")");
        return sb.toString();
    }




    public long run(Execution context,Function function,List<Variable> functionArguments){
           List<Instruction> instructions = new ArrayList<>();
           extractInputVariables(context);

            int currIndex = 0;
            int totalCycles = 0;
            Instruction currentInstruction = instructions.get(currIndex);
            Label nextLabel;
            do {
                nextLabel = currentInstruction.execute(context);
                totalCycles += currentInstruction.cycles();
                if (nextLabel == FixedLabel.EMPTY) {
                    currIndex += 1;
                    if (currIndex >= instructions.size()) {
                        break;}

                    currentInstruction = instructions.get(currIndex);
                } else if (nextLabel != FixedLabel.EXIT) {
                    Label labelToFind = nextLabel;
                    currentInstruction = instructions.stream()
                            .filter(instr -> instr.getLabel() != null && instr.getLabel().equals(labelToFind))
                            .findFirst()
                            .orElse( null);
                    currIndex = instructions.indexOf(currentInstruction);
                    if(currentInstruction==null)
                    {break;}
                }
            } while (nextLabel != FixedLabel.EXIT);
            return context.getVariableValue(Variable.RESULT);
        }
    }
