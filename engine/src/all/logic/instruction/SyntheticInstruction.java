package all.logic.instruction;
import all.logic.program.LabelFactory;
import all.logic.program.VariableFactory;
import all.logic.variable.Variable;

import java.util.List;
import java.util.Set;

public interface SyntheticInstruction {
    List<Instruction> expand(Set<Variable> usedWorkVars, Set<Integer> usedLabels, LabelFactory labelFactory, VariableFactory variableFactory);
}
