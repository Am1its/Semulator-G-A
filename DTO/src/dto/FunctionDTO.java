package dto;

public class FunctionDTO {
    private String functionName;
    private String programName;
    private String userName;
    private int basicInstructions;
    private int maxDegree;

    // Constructors
    public FunctionDTO() {}

    public FunctionDTO(String functionName, String programName, String userName,
                       int basicInstructions, int maxDegree) {
        this.functionName = functionName;
        this.programName = programName;
        this.userName = userName;
        this.basicInstructions = basicInstructions;
        this.maxDegree = maxDegree;
    }

    // Getters & Setters
    public String getFunctionName() { return functionName; }
    public void setFunctionName(String functionName) { this.functionName = functionName; }

    public String getProgramName() { return programName; }
    public void setProgramName(String programName) { this.programName = programName; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public int getBasicInstructions() { return basicInstructions; }
    public void setBasicInstructions(int basicInstructions) { this.basicInstructions = basicInstructions; }

    public int getMaxDegree() { return maxDegree; }
    public void setMaxDegree(int maxDegree) { this.maxDegree = maxDegree; }
}
