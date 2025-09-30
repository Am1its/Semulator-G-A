package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.execution.ExecutionContext;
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

import static all.logic.filemanagement.InstructionParser.parseVariable;

public class Quote extends AbstractInstruction implements SyntheticInstruction {

    private final String functionName;
    private String functionArguments;
    private final Program program;

    public Quote(Variable variable, Label label, String functionName,
                 String functionArguments, Instruction parent, int instructionNumber, Program program) {
        super(InstructionData.QUOTE, variable, label, parent, instructionNumber);
        this.functionName = functionName;
        this.functionArguments = functionArguments;
        this.program = program;
        //for(Variable arg : functionArguments) {
        //System.out.println(functionName +" value: "+ arg.getRepresentation());
    }

    public Quote(Variable variable, String functionName,
                String functionArguments, Instruction parent, int instructionNumber, Program program) {
        super(InstructionData.QUOTE, variable, FixedLabel.EMPTY, parent, instructionNumber);
        this.functionName = functionName;
        this.functionArguments = functionArguments;
        this.program = program;
      //  for(Variable arg : functionArguments) {
        //    System.out.println(functionName +" value: "+ arg.getRepresentation());}
    }

   @Override
    public Label execute(Execution context) {
       System.out.print(functionName+ " : " );
       System.out.println(program.getName());
       for(Function function : program.getFunctions()) {
           //System.out.println(function.getName() + " ");
            if(function.getName().equals(functionName)) {
              // context.updateVariable(getVariable(), run(function,functionArguments));
                System.out.print(functionName+ " : " );
                System.out.println(functionArguments);
                manageRun(context,toList());
                break;
            }
        }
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
        //usedWorkVars.add(getVariable());
        //usedLabels.add(getLabel());
        List<Instruction> instructions = new ArrayList<>();
        List<Instruction> quotedInstructions = new ArrayList<>();
        // שלב 1: טעינת התוכנית Q (במימוש מלא יש לטעון מה-XML)

        program.getFunctions().forEach(f -> {
            if (f.getName().equals(functionName)) {
                for(Instruction instruction : f.getInstructions()) {
                    quotedInstructions.add(instruction);
                }
            }});
        for(Instruction qInstruction : quotedInstructions) {
            System.out.println(qInstruction.getName()+" "+qInstruction.getLabel().getLabelRepresentation()+ " " +qInstruction.toString());
        }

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

        // שלב 2: זיהוי משתני הקלט של Q

       List<Variable> qInputVariables = extractInputs(quotedInstructions);

        // שלב 3: זיהוי תוויות של Q
        List<Label> qLabels = extractLabels(quotedInstructions);

        // שלב 4: יצירת מיפויים לחילוף
        Map<Variable, Variable> variableMapping = createVariableMapping(qInputVariables, usedWorkVars, variableFactory);

        Map<Label, Label> labelMapping =createLabelMapping(qLabels, usedLabels, labelFactory);
        Variable zy=null;
       // Variable zy = variableFactory.nextFreeWorkVariable(usedWorkVars);
       // usedWorkVars.add(zy);

        zy = variableMapping.get(qInputVariables.get(0));
        usedWorkVars.add(zy);

         //   variableMapping.put(, zy);

        // יצירת משתנה עבודה לy של Q
       // Variable qYVariable = variableFactory.nextFreeWorkVariable(usedWorkVars);
        //usedWorkVars.add(qYVariable);

        //System.out.println(getVariable().getRepresentation());

        //Variable qYVariable = variableMapping.get(getVariable());

        //usedWorkVars.add(qYVariable);
        //System.out.println("\n\nerfs" + qYVariable.getRepresentation());
        if(labelMapping.get(FixedLabel.EMPTY) != null) {}
        {
            //System.exit(0);
            Label endLabel = labelMapping.get(FixedLabel.EXIT);
            //System.out.println("\n\nerfs" + endLabel.getLabelRepresentation());
        }


        // יצירת תווית סיום Lend
       // Label endLabel = labelFactory.nextFreeLabel(usedLabels);
        //usedLabels.add(endLabel);


        // שלב 5: הוספת התווית הראשונה אם נדרשת
       if (getLabel() != FixedLabel.EMPTY) {
            usedLabels.add(getLabel());
            instructions.add(new Neutral(getVariable(), getLabel(), this, INITIALIZE));
        }


        // שלב 6: הוספת הוראות אתחול (zi <- xi)
       /* for (int i = 0; i < Math.min(functionArguments.size(), qInputVariables.size()); i++) {
            Variable sourceArg = functionArguments.get(i);
            Variable targetVar = variableMapping.get(qInputVariables.get(i));
            if (targetVar != null) {
                instructions.add(new Assignment(sourceArg,targetVar, this, INITIALIZE));
            }
        }*/

        // שלב 7: הוספת הוראות Q עם החילופים
        for (Instruction qInstruction : quotedInstructions) {
            Instruction mappedInstruction = mapInstruction(qInstruction, variableMapping, labelMapping);
            if (mappedInstruction != null) {
                instructions.add(mappedInstruction);
            }
        }
        //

        // שלב 8: הוראה אחרונה - V <- zy
        instructions.add(new Assignment( getVariable(),zy ,this, INITIALIZE));

        for(Instruction i : instructions) {
            System.out.println(i.getName()+" "+i.getLabel().getLabelRepresentation()+ " " +i.toString());
            i.setParent(this);
        }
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

        return inputVars;

    }

    private List<Variable> extractInputs(List <Instruction> qInstructions) {

      /* List<Variable> inputVars = new ArrayList<>();
            for(String s: program.getInputVariables()) {
                Variable z1 = variableFactory.nextFreeWorkVariable(usedWorkVars);
                usedWorkVars.add(z1);
                inputVars.add(z1);
     }
        return inputVars;*/
     /*   List<Variable> inputVars = new ArrayList<>();
        for(int i=0;i< functionArguments.size();i++){
            Variable z1 = variableFactory.nextFreeWorkVariable(usedWorkVars);
             usedWorkVars.add(z1);
            inputVars.add(z1);
        }
        return inputVars;*/
        List<Variable> inputVars = new ArrayList<>();
        for (Instruction instruction : qInstructions) {
              inputVars.add(instruction.getVariable());
            if(instruction instanceof Assignment) {
                inputVars.add(((Assignment) instruction).getAssignedVariable());
            }
            if(instruction instanceof JumpEqualVariable){
                inputVars.add(((JumpEqualVariable) instruction).getAssignedVariable());
            }
        }
        return inputVars;
       /* Map<Variable, Variable> changeVariable = createVariableMapping(inputVars, usedWorkVars, variableFactory);
        for(Instruction instr : qInstructions) {
             instr.setVariable(changeVariable.get(instr.getVariable()));
             if(instr instanceof Assignment){
                 ((Assignment) instr).setAssignedVariable(changeVariable.get(((Assignment) instr).getAssignedVariable()));
             }
             if(instr instanceof JumpEqualVariable){
                 ((JumpEqualVariable)instr).setAssignedVariable(changeVariable.get(((JumpEqualVariable) instr).getAssignedVariable()));
             }
        }*/

    }
    /**
     * חילוץ התוויות מהתוכנית
     */

    private List<Label> extractLabels(List<Instruction> instructions) {

        List<Label> labels = new ArrayList<>();

        for (Instruction instr : instructions) {
            if (instr.getLabel() != null && instr.getLabel() != FixedLabel.EMPTY) {
                labels.add(instr.getLabel());
            }
            if(instr instanceof SyntheticInstruction)
                if(((SyntheticInstruction) instr).getJumpLabel() != FixedLabel.EMPTY)
                   labels.add(((SyntheticInstruction) instr).getJumpLabel());
            if(instr instanceof JumpNotZero)
                labels.add(((JumpNotZero) instr).getJumpLabel());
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

            original.setVariable(variableMapping.get(original.getVariable()));
            if(original instanceof Assignment){
                ((Assignment) original).setAssignedVariable(variableMapping.get(((Assignment) original).getAssignedVariable()));
            }
            if(original instanceof JumpEqualVariable){
                ((JumpEqualVariable)original).setAssignedVariable(variableMapping.get(((JumpEqualVariable) original).getAssignedVariable()));
            }

            if (original.getLabel() != null && original.getLabel() != FixedLabel.EMPTY) {
                original.setLabel(labelMapping.get(original.getLabel()));
            }
            if(original instanceof SyntheticInstruction)
                if(((SyntheticInstruction) original).getJumpLabel() != FixedLabel.EMPTY)
                    ((SyntheticInstruction) original).setJumpLabel(labelMapping.get(((SyntheticInstruction) original).getJumpLabel()));
                if(original instanceof JumpNotZero)
                    ((JumpNotZero)original).setJumpLabel(labelMapping.get(((JumpNotZero) original).getJumpLabel()));
           return original;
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
       /* if (!functionArguments.isEmpty()) {
            sb.append(",");
            for (int i = 0; i < functionArguments.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(functionArguments.get(i).getRepresentation());
            }
        }*/
        sb.append(")");
        return sb.toString();
    }




    public long run(Execution progCon, Function function,List<Variable> inputs){

        ExecutionContext context = new ExecutionContext();
       // System.out.println(functionName+ " dsss");
        List<Instruction> instructions = new ArrayList<>();
        program.getFunctions().forEach(f -> {
            if (f.getName().equals(functionName)) {
                for(Instruction instruction : f.getInstructions()) {
                    instructions.add(instruction);
                    //System.out.println(instruction.getName()+ " "+ instruction.getVariable());
                }
            }});
        if(function.getInputVariables()!=null)
           for(int i=0;i<inputs.size();i++) {
               context.addInputVariable(inputs.get(i));
            //   context.updateVariable(parseVariable(function.getInputVariables().get(i)),progCon.getVariableValue(inputs.get(i)));
           }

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
                System.out.println(currentInstruction.getName());
            } while (nextLabel != FixedLabel.EXIT);
       // InstructionData.QUOTE.setCycles(totalCycles);
            System.out.println("Total Cycles: " + totalCycles);
            //System.exit(0);
            return context.getVariableValue(Variable.RESULT);
        }

    public void manageRun(Execution context,List<pair> strings )
    {
        String functionName = "";
        String functionName2 = "";
        boolean isFunction = false;
        boolean isArgument = false;
        boolean take2 =false;
        List<Variable> vars = new ArrayList<>();

        for (int i = 0; i < strings.size(); i++) {
            pair curr = strings.get(i);
            pair next = (i + 1 < strings.size()) ? strings.get(i + 1) : null;
            if( next == null){
                break;
            }
            if(curr.isFunction() && next.isFunction()){ // function inside function
                functionName = curr.getName();
                functionName2 = next.getName();
                take2 = true;

            }
            if(curr.isFunction() && !next.isFunction() ){ // function and after Variables
                functionName = curr.getName();
                while(!next.isFunction())
                {
                    vars.add(parseVariable(next.getName()));
                    i+=1;
                    curr=next;
                    next = (i + 1 < strings.size()) ? strings.get(i + 1) : null;
                    if(next == null)
                        break;
                }
                if(take2){

                    long result = run(context ,findFunction(functionName2),vars);
                    for(String s: findFunction(functionName).getInputVariables()) {
                        context.updateVariable(parseVariable(s), result);
                        vars.clear();
                        vars.add(parseVariable(s));
                    }
                   run(context ,findFunction(functionName),vars);// need to change to variable
                }
                if(!take2){


                    run(context,findFunction(functionName),vars);

                }
                take2=false;
            }
            else if(curr.isFunction() && next==null){  // function with out Variables
                run(context,findFunction(curr.getName()),vars);
            }
            else if(!curr.isFunction() && !next.isFunction()){// just arguments
                vars.add(parseVariable(curr.getName()));
                while(!next.isFunction())
                {
                    vars.add(parseVariable(next.getName()));
                    i+=1;
                    curr=next;
                    next = (i + 1 < strings.size()) ? strings.get(i + 1) : null;
                    if(next == null)
                        break;
                }
                run(context,findFunction(this.functionName),vars);
                break;

            }

        }
    }

    public List<pair> toList(){

        boolean isFunction = false;
        boolean isArgument = false;

        List<pair> strings = new ArrayList<>();
        String functionName = "";
        String argument = "";


        for(char c : functionArguments.toCharArray()){
            if(c=='('){
                isFunction = true;
            }
            else if(c==')'|| c==',' || c=='\n'){
                isFunction = false;

                if(argument.length()>0){
                    strings.add(new pair(argument,false));
                    argument = "";
                }
                else if(functionName.length()>0) {
                    strings.add(new pair(functionName,true));
                    functionName = "";
                }
            }
            else if(isFunction) {
                functionName += c;
            }
            else{
                argument += c;

            }
        }
        if (!argument.isEmpty()) {
            strings.add(new pair(argument, false));
        } else if (!functionName.isEmpty()) {
            strings.add(new pair(functionName, true));
        }

        System.out.println("FuAr: " + functionArguments);
        for(pair pair : strings){
             System.out.println(" "+pair.getName());
        }
        return strings;
    }


    public Function findFunction(String functionName){
        for(Function f : program.getFunctions()) {
            if(f.getName().equals(functionName)) {
                return f;
            }
        }
        return null;
    }
    @Override
    public Label getJumpLabel() {
        return FixedLabel.EMPTY;
    }
    @Override
    public void setJumpLabel(Label label) {
        return;
    }

    }

