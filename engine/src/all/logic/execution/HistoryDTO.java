package all.logic.execution;

import all.logic.variable.Variable;
import java.util.List;


public class HistoryDTO {
    private int runNum;
    private int degree;
    private List<String> inputs;
    private long resultY;
    private int totalCycles;

    public HistoryDTO(int runNum, int degree, List<String> inputs, long resultY, int totalCycles) {
        this.runNum = runNum;
        this.degree = degree;
        this.inputs = inputs;
        this.resultY = resultY;
        this.totalCycles = totalCycles;
    }


    public int getRunNum() { return runNum; }
    public int getDegree() { return degree; }
    public List<String> getInputs() { return inputs; }
    public long getResultY() { return resultY; }
    public int getTotalCycles() { return totalCycles; }
}

