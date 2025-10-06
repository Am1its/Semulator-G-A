package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.*;
import all.logic.variable.Variable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;

import static all.logic.filemanagement.InstructionParser.parseVariable;

public class Quote extends AbstractInstruction implements SyntheticInstruction {

    private final String functionName;
    private final String functionArguments;
    private final Program program;
    public String QS="";
    public boolean justVars=false;

    public Quote(Variable variable, Label label, String functionName,
                 String functionArguments, Instruction parent, int instructionNumber, Program program) {
        super(InstructionData.QUOTE, variable, label, parent, instructionNumber);
        this.functionName = functionName;
        this.functionArguments = functionArguments;
        this.program = program;
    }

    public Quote(Variable variable, String functionName,
                 String functionArguments, Instruction parent, int instructionNumber, Program program) {
        super(InstructionData.QUOTE, variable, FixedLabel.EMPTY, parent, instructionNumber);
        this.functionName = functionName;
        this.functionArguments = functionArguments;
        this.program = program;

    }

    @Override
    public Label execute(Execution context) {

        context.updateVariable(getVariable(), runHandler(context, toList()));
        return FixedLabel.EMPTY;
    }

    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels,
                                    LabelFactory labelFactory, VariableFactory variableFactory) {
        return expandQuotedProgram(usedWorkVars, usedLabels, labelFactory, variableFactory);
    }


    private List<Instruction> expandQuotedProgram(Set<Variable> usedWorkVars, Set<Label> usedLabels,
                                                  LabelFactory labelFactory, VariableFactory variableFactory) {
        usedWorkVars.add(getVariable());


        usedLabels.add(getLabel());
        List<Instruction> instructions = new ArrayList<>();
        List<Instruction> quotedInstructions = new ArrayList<>();


        program.getFunctions().forEach(f -> {
            if (f.getName().equals(functionName)) {
                for (Instruction instruction : f.getInstructions()) {
                    if (!instruction.getLabel().equals(FixedLabel.EMPTY)) {
                        usedLabels.add(instruction.getLabel());
                    }
                    quotedInstructions.add(copyInstruction(instruction));
                }
            }
        });


        if (quotedInstructions == null || quotedInstructions.isEmpty()) {
            if (getLabel() != FixedLabel.EMPTY) {
                usedLabels.add(getLabel());
                instructions.add(new Neutral(getVariable(), getLabel(), this, INITIALIZE));
            } else {
                instructions.add(new Neutral(getVariable(), this, INITIALIZE));
            }
            return instructions;
        }

        List<Variable> inputVariables;
        inputVariables = EI(quotedInstructions);


        List<Variable> qInputVariables = extractInputs(quotedInstructions);

        List<Label> qLabels = extractLabels(quotedInstructions);

        Map<Variable, Variable> variableMapping = createVariableMapping(qInputVariables, usedWorkVars, variableFactory);

        Map<Label, Label> labelMapping = createLabelMapping(qLabels, usedLabels, labelFactory);
        Variable zy = null;


        zy=variableFactory.nextFreeWorkVariable(usedWorkVars);
        variableMapping.put(Variable.RESULT, zy);
        usedWorkVars.add(zy);


        Label endLabel = labelMapping.get(FixedLabel.EXIT);


        if (getLabel() != FixedLabel.EMPTY) {
            usedLabels.add(getLabel());
            instructions.add(new Neutral(getVariable(), getLabel(), this, INITIALIZE));
        }

        int i=0;
        if (functionArguments != "" && inputVariables.size() > 0) {
            List<ArgumentsHandler> args;
            args = toList();


            for(ArgumentsHandler arg : args) {
                if(arg.getFunctionName().equals("")) {
                    continue;
                }
                if(!arg.getArgument().isEmpty()) {
                    for (Pair p: arg.getArgument()){
                        instructions.add(new Quote(variableMapping.get(inputVariables.get(i++)),getLabel(),arg.getFunctionName(),p.getName(),this,INITIALIZE,program));

                }}
                else
                    instructions.add(new Quote(variableMapping.get(inputVariables.get(i++)),getLabel(),arg.getFunctionName(),"",this,INITIALIZE,program));
                    }}

        if (functionArguments == ""&&  inputVariables.size() > 0) {
            List<ArgumentsHandler> args;
            args = toList();

            for (ArgumentsHandler arg : args) {
                if (arg.getFunctionName().equals("")) {
                    justVars = true;
                }
                for (Pair p : arg.getArgument()) {
                    instructions.add(new Assignment(variableMapping.get(inputVariables.get(i++)), parseVariable(p.getName()), this, INITIALIZE));
                }
            }
        }


        for (Instruction qInstruction : quotedInstructions) {
            Instruction mappedInstruction = mapInstruction(qInstruction, variableMapping, labelMapping);
            if (mappedInstruction != null) {
                instructions.add(mappedInstruction);
            }
        }


        if(endLabel != null)

         instructions.add(new Assignment(getVariable(),endLabel ,variableMapping.get(Variable.RESULT), this, INITIALIZE));
        else
            instructions.add(new Assignment(getVariable() ,variableMapping.get(Variable.RESULT), this, INITIALIZE));

        for (Instruction p : instructions) {
            p.setParent(this);
        }
        return instructions;


    }



    private List<Variable> EI(List<Instruction> instructions) {
        List<Variable> qInputVars = new ArrayList<>();
        for (Instruction instruction : instructions) {
            if (instruction instanceof Assignment) {
                qInputVars.add(((Assignment) instruction).getAssignedVariable());
            } else if (instruction instanceof JumpEqualVariable) {
                qInputVars.add(((JumpEqualVariable) instruction).getAssignedVariable());
            }
        }
        return qInputVars;
    }

    private List<Variable> extractInputs(List<Instruction> qInstructions) {

        List<Variable> inputVars = new ArrayList<>();
        for (Instruction instruction : qInstructions) {
               inputVars.add(instruction.getVariable());

            if (instruction instanceof Assignment) {

                inputVars.add(((Assignment) instruction).getAssignedVariable());

            }
            else if (instruction instanceof JumpEqualVariable) {
                inputVars.add(((JumpEqualVariable) instruction).getAssignedVariable());
            }
        }
        return inputVars;



    }


    private List<Label> extractLabels(List<Instruction> instructions) {

        List<Label> labels = new ArrayList<>();

        for (Instruction instr : instructions) {
            if (instr.getLabel() != null && instr.getLabel() != FixedLabel.EMPTY) {
                labels.add(instr.getLabel());
            }
            if (instr instanceof SyntheticInstruction)
                if (((SyntheticInstruction) instr).getJumpLabel() != FixedLabel.EMPTY)
                    labels.add(((SyntheticInstruction) instr).getJumpLabel());
            if (instr instanceof JumpNotZero)
                labels.add(((JumpNotZero) instr).getJumpLabel());
        }
        return labels;


    }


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



    private Instruction mapInstruction(Instruction original,
                                       Map<Variable, Variable> variableMapping,
                                       Map<Label, Label> labelMapping) {

        original.setVariable(variableMapping.get(original.getVariable()));
        if (original instanceof Assignment) {
            ((Assignment) original).setAssignedVariable(variableMapping.get(((Assignment) original).getAssignedVariable()));
        }
        if (original instanceof JumpEqualVariable) {
            ((JumpEqualVariable) original).setAssignedVariable(variableMapping.get(((JumpEqualVariable) original).getAssignedVariable()));
        }

        if (original.getLabel() != null && original.getLabel() != FixedLabel.EMPTY) {
            original.setLabel(labelMapping.get(original.getLabel()));
        }
        if (original instanceof SyntheticInstruction)
            if (((SyntheticInstruction) original).getJumpLabel() != FixedLabel.EMPTY)
                ((SyntheticInstruction) original).setJumpLabel(labelMapping.get(((SyntheticInstruction) original).getJumpLabel()));
        if (original instanceof JumpNotZero)
            ((JumpNotZero) original).setJumpLabel(labelMapping.get(((JumpNotZero) original).getJumpLabel()));
        return original;
    }

    @Override
    public int getDegree() {
        return 3;
    }

    @Override
    public String toString() {
        print(toList());
        boolean close=false;
        StringBuilder sb = new StringBuilder();
        sb.append(getVariable().getRepresentation()).append(" ← (");
        for (Function f : program.getFunctions()) {
            if (f.getName().equals(functionName)) {
                sb.append(f.getUserString());
            }
        }
        boolean happened = false;
        if (!functionArguments.isEmpty()) {
            sb.append(",");

            boolean firstArg = true;

            for(ArgumentsHandler arg: toList()){
                if(!firstArg)
                    sb.append(",");
                if(!arg.getFunctionName().equals("")) {
                    sb.append("(");
                    close=true;
                    sb.append(findFunction(arg.getFunctionName()).getUserString());
                    sb.append(",");

                }else
                   sb.append("(");

                boolean first = true;
                for(Pair x:arg.getArgument())
                {   if(!first)
                      sb.append(",");
                    if(close && first && x.isFunction()) {
                        sb.append("(");
                        happened=true;
                    }
                       first = false;

                    if(x.isFunction())
                        sb.append(findFunction(x.getName()).getUserString());
                    else
                        sb.append(x.getName());

                }
                firstArg = false;
                sb.append(")");

        }}
        if(close&& happened)
            sb.append(")");

        sb.append(")");
        return sb.toString();
    }



    public Function findFunction(String functionName) {

        for (Function f : program.getFunctions()) {
            if (f.getName().equals(functionName)) {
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
    public void setJumpLabel(Label label) {}


    public List<ArgumentsHandler> toList() {
        int counter = 0;
        boolean isFunction = false;
        boolean insideFunction = false;
        String funcName = "";
        String funcArgument = "";
        String argument = "";
        String fa= "";

        List<ArgumentsHandler> A = new ArrayList<>();
        List<Pair> arguments = new ArrayList<>();
        if (functionArguments.isEmpty()) {
            System.out.println("functionArguments is empty");
            return A;
        }
        for (char c : functionArguments.toCharArray()) {
            if (c == '(' && funcName.equals("")) {
                isFunction = true;
                counter++;

            } else if (c == '(') {
                isFunction = false;
                counter++;
                insideFunction = true;
            } else if (c == ')') {
                counter--;
                if (funcArgument.length() > 0) {
                    arguments.add(new Pair(funcArgument, true));
                    funcArgument = "";
                }
                if (argument.length() > 0) {
                    arguments.add(new Pair(argument, false));
                    argument = "";
                }

                if (counter == 0) {
                    QS = fa;
                    A.add(new ArgumentsHandler(funcName, new ArrayList<>(arguments)));
                    funcName = "";
                    argument = "";
                    funcArgument = "";
                    insideFunction = false;
                    arguments.clear();
                }
            } else if (c == ',') {
                isFunction = false;
                insideFunction = false;
                if (funcArgument.length() > 0) {
                    arguments.add(new Pair(funcArgument, true));
                    funcArgument = "";
                }
                if (argument.length() > 0) {
                    arguments.add(new Pair(argument, false));
                    argument = "";
                }

            } else if (isFunction) {
                funcName += c;
            } else if (insideFunction) {
                funcArgument += c;
            } else {
                argument += c;
            }

            if(!isFunction){
                fa += c;
            }
        }
        if (!argument.isEmpty()) {
            arguments.add(new Pair(argument, false));
            A.add(new ArgumentsHandler(funcName, new ArrayList<>(arguments)));
        }


        return A;
    }


    public long runHandler(Execution context, List<ArgumentsHandler> args) {
        long result;
        boolean justVariables = false;
        List<Long> bigInputs = new ArrayList<>();
        for (ArgumentsHandler arg : args) {

            String funcName = "";
            List<Long> inputs = new ArrayList<>();
            Long insideFunction = null;
            if (arg.getFunctionName().equals("")) {
                justVariables = true;
            }
            for (Pair x : arg.getArgument()) {


                if (justVariables) {
                    bigInputs.add(context.getVariableValue(parseVariable(x.getName())));
                } else if (x.isFunction() && funcName.equals("")) {
                    funcName += x.getName();
                } else if (!x.isFunction()) {
                    inputs.add(context.getVariableValue(parseVariable(x.getName())));
                } else if (x.isFunction()) {
                    inputs.add(findFunction(x.getName()).run());
                    System.out.println("run " + x.getName());
                }
            }
            if (funcName.length() > 0) {
                insideFunction = findFunction(funcName).run(inputs.toArray(new Long[0]));
                System.out.println("run " +funcName);
                bigInputs.add(findFunction(arg.getFunctionName()).run(insideFunction));

            } else if (!justVariables) {
                bigInputs.add(findFunction(arg.getFunctionName()).run(inputs.toArray(new Long[0])));
                System.out.println("run " + arg.getFunctionName());
            }
        }
        result = findFunction(functionName).run(bigInputs.toArray(new Long[0]));
        System.out.println("run " + functionName);

        return result;
    }



    public Instruction copyInstruction(Instruction inst) {

        Variable v  = inst.getVariable();
        Label   lbl = inst.getLabel();
        Instruction parent = inst.getParent();
        int num = inst.getInstructionNumber();

        boolean hasLabel = (lbl != null && lbl != FixedLabel.EMPTY);

        switch (inst.getName()) {

            case "INCREASE":
                return hasLabel
                        ? new Increase(v, lbl, parent, num)
                        : new Increase(v, parent, num);

            case "DECREASE":
                return hasLabel
                        ? new Decrease(v, lbl, parent, num)
                        : new Decrease(v, parent, num);

            case "NEUTRAL":
                return hasLabel
                        ? new Neutral(v, lbl, parent, num)
                        : new Neutral(v, parent, num);

            case "ZERO_VARIABLE":
                return hasLabel
                        ? new ZeroVariable(v, lbl, parent, num)
                        : new ZeroVariable(v, parent, num);

            case "GOTO_LABEL": {
                GotoLabel s = (GotoLabel) inst;
                Label target = s.getJumpLabel(); // היעד (label)
                return hasLabel
                        ? new GotoLabel(s.getVariable(), lbl, target, parent, num)
                        : new GotoLabel(s.getVariable(),      target, parent, num);
            }

            case "JNZ": {
                JumpNotZero s = (JumpNotZero) inst;
                Label target = s.getJumpLabel();
                return hasLabel
                        ? new JumpNotZero(v, lbl, target, parent, num)
                        : new JumpNotZero(v,      target, parent, num);
            }

            case "JUMP_ZERO": {
                JumpZero s = (JumpZero) inst;
                Label target = s.getJumpLabel();
                return hasLabel
                        ? new JumpZero(v, lbl, target, parent, num)
                        : new JumpZero(v,      target, parent, num);
            }

            case "ASSIGNMENT": {
                Assignment s = (Assignment) inst;
                Variable rhs = s.getAssignedVariable();
                return hasLabel
                        ? new Assignment(v, lbl, rhs, parent, num)
                        : new Assignment(v,      rhs, parent, num);
            }

            case "CONSTANT_ASSIGNMENT": {
                ConstantAssignment s = (ConstantAssignment) inst;
                long c = s.getConstantValue();
                return hasLabel
                        ? new ConstantAssignment(v, lbl, c, parent, num)
                        : new ConstantAssignment(v,      c, parent, num);
            }

            case "JUMP_EQUAL_CONSTANT": {
                JumpEqualConstant s = (JumpEqualConstant) inst;
                long c = s.getConstantValue();
                Label target = s.getJumpLabel();
                return hasLabel
                        ? new JumpEqualConstant(v, lbl, target, c, parent, num)
                        : new JumpEqualConstant(v,      target, c, parent, num);
            }

            case "JUMP_EQUAL_VARIABLE": {
                JumpEqualVariable s = (JumpEqualVariable) inst;
                Variable rhs = s.getAssignedVariable();
                Label target = s.getJumpLabel();
                return hasLabel
                        ? new JumpEqualVariable(v, lbl, target, rhs, parent, num)
                        : new JumpEqualVariable(v,      target, rhs, parent, num);
            }

            case "JUMP_EQUAL_FUNCTION": {
                JumpEqualFunction s = (JumpEqualFunction) inst;
                Label target = s.getJumpLabel();
                String fName = s.getFunctionName();
                String fArgs = s.getFunctionArguments();
                Program prog = (s.getProgram() != null) ? s.getProgram() : this.program;
                return hasLabel
                        ? new JumpEqualFunction(v, lbl, target, fName, fArgs, parent, num, prog)
                        : new JumpEqualFunction(v,      target, fName, fArgs, parent, num, prog);
            }

            case "QUOTE": {
                Quote s = (Quote) inst;
                String fName = s.getFunctionName();
                String fArgs = s.getFunctionArguments();
                Program prog = (s.getProgram() != null) ? s.getProgram() : this.program;
                return hasLabel
                        ? new Quote(v, lbl, fName, fArgs, parent, num, prog)
                        : new Quote(v,      fName, fArgs, parent, num, prog);
            }


        }
        return null;
    }


    public String getFunctionName(){
        return functionName;
    }
    public String getFunctionArguments(){
        return functionArguments;
    }
    public Program getProgram(){
        return program;
    }

    public void print(List<ArgumentsHandler> s){
       for(ArgumentsHandler h : s){
            System.out.println(h.getFunctionName());
            for(Pair x: h.getArgument()){
                if(x.isFunction())
                    System.out.println("F: "+x);
                else
                    System.out.println("S: "+x);
        }
       }
    }
}


