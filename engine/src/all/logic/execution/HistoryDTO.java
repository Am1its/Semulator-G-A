package all.logic.execution;


import java.util.List;

public final class HistoryDTO {
    private final int runNum;
    private final int degree;
    private final List<String> inputs;
    private final long resultY;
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
    public void addCycle(int cycles) {
        this.totalCycles+=cycles;
    }
}

