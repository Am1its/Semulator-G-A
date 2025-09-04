package all.logic.execution;

import all.logic.variable.Variable;
import all.logic.variable.VariableImpl;
import all.logic.variable.VariableType;
import java.util.Collections;
import java.util.HashMap;
import java.util.*;

public class ExecutionContext implements Execution {

    private final Map<Variable, Long> variableValues = new HashMap<>();

    public ExecutionContext() {}

    @Override
    public long getVariableValue(Variable v) {
        return variableValues.getOrDefault(v, 0L);
    }

    @Override
    public void updateVariable(Variable v, long value) {
        variableValues.put(v, value);
    }

    @Override
    public void addInputVariable(Variable v) {
        variableValues.put(v, 0L);
    }

    @Override
    public Map<Variable, Long> variableState() {
        return Collections.unmodifiableMap(variableValues);
    }
}
