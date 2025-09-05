package all.logic.program;

import all.logic.variable.Variable;
import all.logic.variable.VariableImpl;
import all.logic.variable.VariableType;
import java.util.Set;



public class VariableFactory {
    private int workCounter = 1;

    public Variable nextFreeWorkVariable(Set<Variable> forbidden) {
        Variable v;
        do {
            v = new VariableImpl(VariableType.WORK, workCounter++);
        } while (forbidden.contains(v));
        return v;
    }

    public void reset()
    {
        workCounter=1;
    }
}
