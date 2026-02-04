package all.logic.execution;
import all.logic.variable.Variable;

import java.util.Map;

public interface Execution {
    long getVariableValue(Variable v);
    void updateVariable(Variable v, long value);
    void addInputVariable(Variable v);
    Map<Variable, Long> variableState();
}
