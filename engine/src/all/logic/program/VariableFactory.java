package all.logic.program;

import all.logic.variable.Variable;
import all.logic.variable.VariableImpl;
import all.logic.variable.VariableType;
import java.util.Set;



public class VariableFactory {
    private int WorkCounter = 1;
    private int InputCounter= 1;

    public Variable nextFreeWorkVariable(Set<Variable> forbidden) {
        Variable v;
        do {
            v = new VariableImpl(VariableType.WORK, WorkCounter++);
        } while (forbidden.contains(v));
        return v;
    }
    public Variable nextFreeInputVariable(Set<Variable> forbidden) {
        Variable v;
        do {
            v = new VariableImpl(VariableType.INPUT, InputCounter++);
        } while (forbidden.contains(v));
        return v;
    }
}