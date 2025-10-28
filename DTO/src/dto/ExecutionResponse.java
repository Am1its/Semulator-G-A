package dto;

import java.util.Map;

public class ExecutionResponse {
    private boolean success;
    private String message;
    private long result;
    private int cycleCount;
    private Map<String, String> variableStates;
    private int creditsSpent;
    private int creditsRemaining;
    private int architecture;

    // Constructors
    public ExecutionResponse() {}

    public ExecutionResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public long getResult() { return result; }
    public void setResult(long result) { this.result = result; }

    public int getCycleCount() { return cycleCount; }
    public void setCycleCount(int cycleCount) { this.cycleCount = cycleCount; }

    public Map<String, String> getVariableStates() { return variableStates; }
    public void setVariableStates(Map<String, String> variableStates) {
        this.variableStates = variableStates;
    }

    public int getCreditsSpent() { return creditsSpent; }
    public void setCreditsSpent(int creditsSpent) { this.creditsSpent = creditsSpent; }

    public int getCreditsRemaining() { return creditsRemaining; }
    public void setCreditsRemaining(int creditsRemaining) {
        this.creditsRemaining = creditsRemaining;
    }

    public int getArchitecture() { return architecture; }
    public void setArchitecture(int architecture) { this.architecture = architecture; }
}
