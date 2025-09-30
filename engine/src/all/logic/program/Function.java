package all.logic.program;

import all.logic.execution.Execution;
import all.logic.execution.ExecutionContext;
import all.logic.instruction.Instruction;
import all.logic.instruction.InstructionDTO;
import all.logic.instruction.SyntheticInstruction;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.variable.Variable;
import all.logic.variable.VariableType;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class Function implements Program {
    private final String name;
    private final List<Instruction> instructions= new ArrayList<>();
    private final LinkedHashSet<String> inputVariables = new LinkedHashSet<>();
    private final LinkedHashSet<String> labels = new LinkedHashSet<>();
    private final String userString;



    public Function(String name, String userString) {
        this.name = name;
        this.userString = userString;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void addInstruction(Instruction instruction) {
        instructions.add(instruction);
    }


    @Override
    public List<String> getInputVariables() {
        return new ArrayList<>(inputVariables);
    }

    @Override
    public List<String> getLabels() {
        return new ArrayList<>(labels);
    }

    @Override
    public List<Instruction> getInstructions() {
        return instructions;
    }


    @Override
    public int calculateMaxDegree() {
        int maxDegree = 0;

        for (Instruction instr : instructions) {
            if (instr.getDegree() > maxDegree) {
                maxDegree = instr.getDegree();
            }
        }

        return maxDegree;
    }

    public List<InstructionDTO> getInstructionsDTO() {
        int instructionNumber = 1;
        List <InstructionDTO> instructionDTOs = new ArrayList<>();
        for (Instruction instruction : instructions) {

            char type = getType(instruction);
            instruction.setInstructionNumber(instructionNumber);
            InstructionDTO instructionDTO = new InstructionDTO(instruction.getInstructionNumber(), type, instruction.getLabel(), instruction.toString(),instruction.cycles(),all.logic.program.ProgramDTO.changeToDTO(instruction.getParent()));
            instructionNumber++;
            instructionDTOs.add(instructionDTO);
        }
        return instructionDTOs;
    }
    @Override
    public void addInputVariable(Variable v) {
        if (v != null && v.getType() == VariableType.INPUT) {
            inputVariables.add(v.getRepresentation());
        }
    }
    public char getType(Instruction inst) {
        if (inst instanceof SyntheticInstruction)
            return 'S';
        else
            return 'B';
    }
    public String getUserString() {
    return userString;}
    @Override
    public List<Function> getFunctions(){
        List<Function> functions = new ArrayList<>();
        functions.add(this);
        return functions;
    }

    public long run(Long... inputs){

        ExecutionContext context = new ExecutionContext();
        // System.out.println(functionName+ " dsss");
        List<Instruction> instructions = new ArrayList<>();

        /*if(function.getInputVariables()!=null)
            for(int i=0;i<inputs.size();i++) {
                context.addInputVariable(inputs.get(i));
                //   context.updateVariable(parseVariable(function.getInputVariables().get(i)),progCon.getVariableValue(inputs.get(i)));
            }*/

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
}
