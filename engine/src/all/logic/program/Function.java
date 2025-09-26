package all.logic.program;

import all.logic.instruction.Instruction;
import all.logic.instruction.InstructionDTO;
import all.logic.instruction.SyntheticInstruction;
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
}
