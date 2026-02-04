package dto;

import java.util.List;

public class DebugSessionRequest {
    private String username;
    private String programName;
    private String type;
    private int architecture;
    private List<Long> inputs;

    // Constructors
    public DebugSessionRequest() {}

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
