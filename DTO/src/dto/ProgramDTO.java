package dto;

public class ProgramDTO {
    private String programName;
    private String userName;
    private int basicInstructions;
    private int maxDegree;
    private int executeNums;
    private int averageCredits;

    // Constructors
    public ProgramDTO() {}

    public ProgramDTO(String programName, String userName, int basicInstructions,
                      int maxDegree, int executeNums,int averageCredits) {
        this.programName = programName;
        this.userName = userName;
        this.basicInstructions = basicInstructions;
        this.maxDegree = maxDegree;
        this.executeNums = executeNums;
        this.averageCredits = averageCredits;

    }

    // Getters & Setters
    public String getProgramName() { return programName; }
    public void setProgramName(String programName) { this.programName = programName; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public int getBasicInstructions() { return basicInstructions; }
    public void setBasicInstructions(int basicInstructions) { this.basicInstructions = basicInstructions; }

    public int getMaxDegree() { return maxDegree; }
    public void setMaxDegree(int maxDegree) { this.maxDegree = maxDegree; }

    public int getExecuteNums() { return executeNums; }
    public void setExecuteNums(int executeNums) { this.executeNums = executeNums; }

    public int getAverageCredits() { return averageCredits; }
    public void setAverageCredits(int averageCredits) {this.averageCredits = averageCredits; }

    public Object getInstruction() {
        return null;
    }

    public Iterable<? extends Object> getInstructions() {
        return null;
    }
}
