package all.logic.execution;
import all.logic.variable.Variable;
public interface Execution {
    long getVariableValue(Variable v);
    void updateVariable(Variable v, long value);
}
