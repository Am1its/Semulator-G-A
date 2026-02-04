package dto;

public class StatisticsDTO {
    private int runNum;
    private String type;  // "Program" or "Function"
    private String name;
    private int generation;
    private int runDegree;
    private long yResult;

    // Constructors
    public StatisticsDTO() {}

    public StatisticsDTO(int runNum, String type, String name, int generation,
                         int runDegree, long yResult) {
        this.runNum = runNum;
        this.type = type;
        this.name = name;
        this.generation = generation;
        this.runDegree = runDegree;
        this.yResult = yResult;
    }

    // Getters & Setters
    public int getRunNum() { return runNum; }
    public void setRunNum(int runNum) { this.runNum = runNum; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getGeneration() { return generation; }
    public void setGeneration(int generation) { this.generation = generation; }

    public int getRunDegree() { return runDegree; }
    public void setRunDegree(int runDegree) { this.runDegree = runDegree; }

    public long getYResult() { return yResult; }
    public void setYResult(int yResult) { this.yResult = yResult; }


}
