package all.logic.instruction;

import java.util.ArrayList;
import java.util.List;

public class ArgumentsHandler {
    private final String functionName;
    private final List<pair> argument;

    public ArgumentsHandler(String functionName, List<pair> argument) {
        this.functionName = functionName;
        this.argument = argument;
    }

    public String getFunctionName() {
        return functionName;
    }
    public List<pair> getArgument() {
        return argument;
    }



}
