package all.logic.instruction;

import java.util.List;

public class ArgumentsHandler {
    private final String functionName;
    private final List<Pair> argument;

    public ArgumentsHandler(String functionName, List<Pair> argument) {
        this.functionName = functionName;
        this.argument = argument;
    }

    public String getFunctionName() {
        return functionName;
    }
    public List<Pair> getArgument() {
        return argument;
    }



}
