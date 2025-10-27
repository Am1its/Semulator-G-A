package all.logic.instruction;
import all.logic.label.Label;
import all.logic.program.LabelFactory;
import all.logic.program.VariableFactory;
import all.logic.variable.Variable;
import java.util.List;
import java.util.Set;

public interface SyntheticInstruction {
    List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels, LabelFactory labelFactory, VariableFactory variableFactory);
    Label getJumpLabel();
    void setJumpLabel(Label label);
    int getArchitecture();




}
