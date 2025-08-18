package all.logic.execution;
import all.logic.variable.Variable;
public interface Execution {
    Execution getVariableValue(Variable v);
    void updateVariable(Variable v, long value);
}
