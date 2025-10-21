package dto;

public class ProgramDTO {
    private String programName;
    private String userName;
    private int basicInstructions;
    private int maxDegree;
    private int executeNums;

    // Constructors
    public ProgramDTO() {}

    public ProgramDTO(String programName, String userName, int basicInstructions,
                      int maxDegree, int executeNums) {
        this.programName = programName;
        this.userName = userName;
        this.basicInstructions = basicInstructions;
        this.maxDegree = maxDegree;
        this.executeNums = executeNums;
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
}
