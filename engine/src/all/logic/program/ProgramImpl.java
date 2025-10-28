package all.logic.program;

import all.logic.instruction.Instruction;

import java.util.*;

import all.logic.instruction.SyntheticInstruction;
import all.logic.variable.Variable;
import all.logic.variable.VariableType;
import all.logic.label.Label;

public class ProgramImpl implements Program{

    private final String name;
    private final List<Instruction> instructions;
    private final LinkedHashSet<String> inputVariables = new LinkedHashSet<>();
    private final LinkedHashSet<String> labels = new LinkedHashSet<>();
    private final Map<String, Function> functions = new HashMap<>();
    private int addedCycles=0;


    public ProgramImpl(String name) {
        this.name = name;
        instructions = new ArrayList<>();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void addInstruction(Instruction instruction) {
        instructions.add(instruction);

        Variable varIn = instruction.getVariable();
        if (varIn != null && varIn.getType() == VariableType.INPUT) {
            inputVariables.add(varIn.getRepresentation());
        }

        Label label = instruction.getLabel();
        if (label != null && !label.getLabelRepresentation().isEmpty()) {
            if (label.getLabelRepresentation().equalsIgnoreCase("EXIT")) {
                labels.remove("EXIT");
                labels.add("EXIT");
            } else {
                labels.add(label.getLabelRepresentation());
            }
        }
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

    @Override
    public void addInputVariable(Variable v) {
        if (v != null && v.getType() == VariableType.INPUT) {
            inputVariables.add(v.getRepresentation());
        }
    }

    public void addFunction(Function f) { functions.put(f.getName(), f); }
   public void setAddedCycles(int addedCycles) {
        this.addedCycles += addedCycles;
   }
   public int getAddedCycles() {
        return addedCycles;
   }
   public void resetAddedCycles() {
        addedCycles = 0;
   }
    @Override
    public List<Function> getFunctions() {
        return new ArrayList<>(functions.values());
    }
    @Override
    public int getBasicInstructions() {
        int counter=0;
        for(Instruction inst: instructions)
            if(inst instanceof SyntheticInstruction)
                counter++;
        return counter;
    }

}