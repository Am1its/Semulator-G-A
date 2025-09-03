package all.logic.execution;

import all.logic.variable.Variable;
import java.util.Map;
public interface ProgramExecutor {
    long run(Long... input);
    Map<Variable, Long> getVariableValues();

}
