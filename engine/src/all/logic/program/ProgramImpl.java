package all.logic.program;

import all.logic.instruction.Instruction;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import all.logic.variable.Variable;
import all.logic.variable.VariableType;
import all.logic.label.Label;

public class ProgramImpl implements Program{

    private final String name;
    private final List<Instruction> instructions;
    private final LinkedHashSet<String> inputVariables = new LinkedHashSet<>();
    private final LinkedHashSet<String> labels = new LinkedHashSet<>();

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

        Variable var = instruction.getVariable();
        if (var != null && var.getType() == VariableType.INPUT) {
            inputVariables.add(var.getRepresentation());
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
    public boolean validate() {
        return false;
    }

    @Override
    public int calculateMaxDegree() {
        int maxDegree = 0;
        /*
        for (Instruction instr : instructions) {
            int degree = instr.getExpandDegree(); // יש להוסיף בממשק Instruction ובמחלקות מימוש
            if (degree > maxDegree) {
                maxDegree = degree;
            }
        }
         */
        return maxDegree;
    }


    @Override
    public int calculateCycles() {
        int sum = 0;
        for (Instruction instr : instructions) {
            sum += instr.cycles();
        }
        return sum;
    }

}