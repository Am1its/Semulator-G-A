package dto;

import java.util.List;

public class ExecutionRequest {
    private String username;
    private String programName;
    private String type; // "PROGRAM" or "FUNCTION"
    private int architecture; // 1, 2, 3, or 4
    private List<Long> inputs;

    // Constructors
    public ExecutionRequest() {}

    public ExecutionRequest(String username, String programName, String type,
                            int architecture, List<Long> inputs) {
        this.username = username;
        this.programName = programName;
        this.type = type;
        this.architecture = architecture;
        this.inputs = inputs;
    }

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getProgramName() { return programName; }
    public void setProgramName(String programName) { this.programName = programName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getArchitecture() { return architecture; }
    public void setArchitecture(int architecture) { this.architecture = architecture; }

    public List<Long> getInputs() { return inputs; }
    public void setInputs(List<Long> inputs) { this.inputs = inputs; }
}
