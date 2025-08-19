package all.logic.execution;

import all.logic.variable.Variable;
import all.logic.variable.VariableImpl;
import all.logic.variable.VariableType;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ExecutionContext implements Execution {

    private final Map<Variable, Long> variableValues = new HashMap<>();

    public void initializeInputs(Long... inputs) {
        for (int i = 0; i < inputs.length; i++) {
            Variable inputVar = new VariableImpl(VariableType.INPUT, i + 1);
            variableValues.put(inputVar, inputs[i]);
        }
    }

    @Override
    public long getVariableValue(Variable v) {
        return variableValues.getOrDefault(v, 0L);
    }

    @Override
    public void updateVariable(Variable v, long value) {
        variableValues.put(v, value);
    }

    public Map<Variable, Long> variableState() {
        return Collections.unmodifiableMap(variableValues);
    }
}
