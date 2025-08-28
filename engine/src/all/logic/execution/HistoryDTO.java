package all.logic.execution;

import all.logic.variable.Variable;
import java.util.List;

public class HistoryDTO {
    private int runNum;
    private int degree;
    private List<Variable> inputs;
    private int resultY;
    private int totalCycles;

    public HistoryDTO(int runNum, int degree, List<Variable> inputs, int resultY, int totalCycles) {
        this.runNum = runNum;
        this.degree = degree;
        this.inputs = inputs;
        this.resultY = resultY;
        this.totalCycles = totalCycles;
    }


    public int getRunNum() { return runNum; }
    public int getDegree() { return degree; }
    public List<Variable> getInputs() { return inputs; }
    public int getResultY() { return resultY; }
    public int getTotalCycles() { return totalCycles; }
}

