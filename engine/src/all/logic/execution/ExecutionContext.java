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
   /* public void initializeInputs(List<Long> inputs, List<String> variables ) {
       int index=0;
        for (String variableName : variables) {

            String variableNumberString = variableName.substring(1);
            int variableNumber = Integer.parseInt(variableNumberString);
            Variable inputVar = new VariableImpl(VariableType.INPUT, variableNumber);
            variableValues.put(inputVar, inputs.get(index++));
        }
    }*/

    @Override
    public long getVariableValue(Variable v) {
        return variableValues.getOrDefault(v, 0L);
    }

    @Override
    public void updateVariable(Variable v, long value) {
        variableValues.put(v, value);
    }

    public void addInputVariable(Variable v) {
        variableValues.put(v, 0L);
    }
    public Map<Variable, Long> variableState() {
        return Collections.unmodifiableMap(variableValues);
    }
}
