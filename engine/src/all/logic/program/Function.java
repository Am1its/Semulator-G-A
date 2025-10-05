package all.logic.program;

import all.logic.execution.Execution;
import all.logic.execution.ExecutionContext;
import all.logic.instruction.Instruction;
import all.logic.instruction.InstructionDTO;
import all.logic.instruction.SyntheticInstruction;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.variable.Variable;
import all.logic.variable.VariableImpl;
import all.logic.variable.VariableType;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import static all.logic.filemanagement.InstructionParser.parseVariable;

public class Function implements Program {
    private final String name;
    private final List<Instruction> instructions= new ArrayList<>();
    private final LinkedHashSet<String> inputVariables = new LinkedHashSet<>();
    private final LinkedHashSet<String> labels = new LinkedHashSet<>();
    private final String userString;
    private final ProgramImpl OwnerProgram;



    public Function(String name, String userString, ProgramImpl OwnerProgram) {

        this.name = name;
        this.userString = userString;
        this.OwnerProgram = OwnerProgram;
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
        return OwnerProgram.getFunctions();
    }

    public long run(Long... inputs) {
        ExecutionContext context = new ExecutionContext();

        for (int i = 0; i < inputs.length; i++) {
            Variable xi = new VariableImpl(VariableType.INPUT, i + 1);
            context.addInputVariable(xi);
            context.updateVariable(xi, inputs[i]);
        }

        List<Instruction> instructions = this.getInstructions();
        if (instructions.isEmpty()) return 0L;

        int currIndex = 0;
        int totalCycles = 0;

        while (currIndex >= 0 && currIndex < instructions.size()) {
            Instruction current = instructions.get(currIndex);
            Label next = current.execute(context);
            totalCycles += current.cycles();

            if (next == FixedLabel.EMPTY) {
                currIndex++;
            } else if (next == FixedLabel.EXIT) {
                break;
            } else {
                // קפיצה ללייבל
                int idx = -1;
                for (int k = 0; k < instructions.size(); k++) {
                    Label lbl = instructions.get(k).getLabel();
                    if (lbl != null && lbl.equals(next)) { idx = k; break; }
                }
                if (idx == -1) break;
                currIndex = idx;
            }
        }

        getOwnerProgram().setAddedCycles(totalCycles);
        return context.getVariableValue(Variable.RESULT);
    }


    public ProgramImpl getOwnerProgram() {
        return OwnerProgram;
    }


}
