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
import javafx.util.Pair;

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

         context.updateVariable(getVariable(),RunHandler(context,toList()));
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
        usedWorkVars.add(getVariable());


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



    /*public void manageRun(Execution context,List<pair> strings )
    {
        String fName = "";
        String fName2 = "";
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
                fName = curr.getName();
                fName2 = next.getName();
                take2 = true;

            }
            if(curr.isFunction() && !next.isFunction() ){// function and after Variables
                if(!take2)
                  fName = curr.getName();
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

                    long result = run(context ,findFunction(fName2),vars);
                    for(String s: findFunction(fName).getInputVariables()) {
                        context.updateVariable(parseVariable(s), result);
                        vars.clear();
                        vars.add(parseVariable(s));
                    }
                   run(context ,findFunction(fName),vars);
                }
                if(!take2){

                    //findFunction(fName).run();
                    run(context,findFunction(fName),vars);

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
    }*/

    /*public List<pair> toList(){

        boolean isFunction = false;
        boolean isArgument = false;
//        (Bigger_Equal_Than,z3,x2),(NOT,(EQUAL,z3,(CONST0)))
        //(bigger,x1),(const)

//        (Smaller_Equal_Than,x1,x2),(Smaller_Equal_Than,x2,x1)
//        x1,x2
//        (Smaller_Equal_Than,x1,x2),(NOT,(EQUAL,x2,x1))
//        (Smaller_Than,x1,x2)
        List<pair> strings = new ArrayList<>();
        String functionName = "";
        String argument = "";


        for(char c : functionArguments.toCharArray()){
            if(c=='('){
                isFunction = true;
            }
            else if(c==')'){
                //strings.add(new pair)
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

        strings.add(new pair("END", false));

        System.out.println("FuAr: " + functionArguments);
        for(pair pair : strings){
             System.out.println(" "+pair.getName());
        }
        return strings;
    }*/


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


    /*public List<pair> toList2(ExecutionContext context){

        boolean isFunction = false;
        boolean isArgument = false;
//        (Bigger_Equal_Than,z3,x2),(NOT,(EQUAL,z3,(CONST0)))
        //(bigger,x1),(const)

//        (Smaller_Equal_Than,x1,x2),(Smaller_Equal_Than,x2,x1)
//        x1,x2
//        (Smaller_Equal_Than,x1,x2),(NOT,(EQUAL,x2,x1))
//        (Smaller_Than,x1,x2)
        List<pair> strings = new ArrayList<>();
        String insideFunction = "";
        String functionName = "";
        String argument = "";
        String Fargument = "";
        boolean isFunctionArgument = false;
        List<Long> inputs = new ArrayList<>();
        List<Long> InsideInputs = new ArrayList<>();
        List <ArgumentsHandler> A = new ArrayList<>();

        for(char c : functionArguments.toCharArray()){
            if(c=='(' && functionName.equals("")){
                isFunction = true;
            }
            else if(c=='(')
            {
                Fargument +=c;
            }
            else if(c==')'){
                if(argument.length()>0)
                    strings.add(new pair(argument,false));
                //A.add(new ArgumentsHandler(functionName, strings));
                for(pair x : strings){
                    if(isFunctionArgument){
                       if(!x.isFunction())
                           InsideInputs.add(context.getVariableValue(parseVariable(x.getName())));
                       if(x.isFunction())
                           InsideInputs.add(findFunction(x.getName()).run());
                       //inputs.add(findFunction(insideFunction).run(InsideInputs));
                    }
                    if(!x.isFunction())
                        inputs.add(context.getVariableValue(parseVariable(x.getName())));
                    if(x.isFunction()) {
                        insideFunction = x.getName();
                        isFunctionArgument = true;
                    }
                }
               // findFunction(functionName).run(inputs);
                functionName = "";
                argument = "";
            }
            else if(c==','){
                isFunction=false;
                if(Fargument.length()>0)
                    strings.add(new pair(Fargument,true));
                if(argument.length()>0)
                    strings.add(new pair(argument,false));
                argument = "";
            }
            else if(isFunction) {
                functionName += c;
            }
            else if (!isFunction) {
                argument += c;
            }
        }
        if (!argument.isEmpty()) {
            strings.add(new pair(argument, false));
        } else if (!functionName.isEmpty()) {
            strings.add(new pair(functionName, true));
        }

        strings.add(new pair("END", false));
        return strings;
    }*/



    public List<ArgumentsHandler> toList(){
        int counter = 0;
        boolean isFunction = false;
        boolean InsideFunction = false;
        String FuncName = "";
        //String InsideFunction = "";
        String FuncArgument = "";
        String argument = "";

        List<Long> inputs = new ArrayList<>();
        List<Long> InsideInputs = new ArrayList<>();
        List<ArgumentsHandler> A = new ArrayList<>();
        List<pair> arguments = new ArrayList<>();
        if(functionArguments.isEmpty()) {
            return A;
        }
        char StartChar = functionArguments.charAt(0);
        for(char c : functionArguments.toCharArray()){
            if(c=='('&& functionName.equals("")){
                isFunction = true;
                counter++;
            }
            else if(c=='(') {
                counter++;
                InsideFunction = true;
            }
            else if(InsideFunction) {
                FuncArgument+=c;
            }
            else if(c==')'){
                counter--;
                if(FuncArgument.length()>0) {
                    arguments.add(new pair(FuncArgument,true));
                    FuncArgument = "";
                }
                if(argument.length()>0){
                    arguments.add(new pair(argument,false));
                    argument = "";
                }
                if(counter==0){
                    A.add(new ArgumentsHandler(FuncName, arguments));
                    FuncName = "";
                    argument = "";
                    arguments.clear();
                }
            }
            else if(c==','){
                isFunction = false;
                if(FuncArgument.length()>0) {
                    arguments.add(new pair(FuncArgument,true));
                    FuncArgument = "";
                }
                if(argument.length()>0){
                    arguments.add(new pair(argument,false));
                    argument = "";
                }

            }
            else if(isFunction) {
                FuncName += c;
            }
            else{
                argument += c;
            }
        }
        if (!argument.isEmpty()) {
            arguments.add(new pair(argument, false));
            A.add(new ArgumentsHandler(FuncName, arguments));
        }
        return A;
    }


    public long RunHandler(Execution context, List<ArgumentsHandler> args){
        long Result;
        boolean  JustVariables = false;
        List<Long> BigInputs = new ArrayList<>();
        for (ArgumentsHandler arg : args) {
            System.out.println(arg.getFunctionName());
            String FuncName = "";
            List<Long> inputs = new ArrayList<>();
            Long insideFunction = null;
             if(arg.getFunctionName().equals("")){
                 JustVariables = true;
             }
            for(pair x : arg.getArgument()){

                if(JustVariables){
                    BigInputs.add(context.getVariableValue(parseVariable(x.getName())));
                }
                if(x.isFunction()&& FuncName.equals("")){
                 FuncName += x.getName();
                }
                else if(!x.isFunction()){
                    inputs.add(context.getVariableValue(parseVariable(x.getName())));
                }
               else if(x.isFunction()){
                   inputs.add(findFunction(x.getName()).run());
                }
            }
            if(FuncName.length()>0) {
                insideFunction = findFunction(FuncName).run(inputs.toArray(new Long[0]));
                BigInputs.add(findFunction(arg.getFunctionName()).run(insideFunction));

            }
            else if(!JustVariables){
                BigInputs.add(findFunction(arg.getFunctionName()).run(inputs.toArray(new Long[0])));
            }
        }
            Result = findFunction(functionName).run(BigInputs.toArray(new Long[0]));
            for(long x : BigInputs){
                System.out.println(x);
            }
            System.out.println(functionName);
        return Result;
    }



    }


