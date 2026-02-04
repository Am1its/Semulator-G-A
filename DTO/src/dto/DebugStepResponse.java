package dto;

import java.util.Map;

public class DebugStepResponse {
    private boolean success;
    private String message;
    private boolean finished;
    private int currentInstructionIndex;
    private String currentInstruction;
    private Map<String, String> variableStates;
    private int cycleCount;
    private int creditsRemaining;
    private long yResult;

    // Constructors
    public DebugStepResponse() {}

    public DebugStepResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isFinished() { return finished; }
    public void setFinished(boolean finished) { this.finished = finished; }

    public int getCurrentInstructionIndex() { return currentInstructionIndex; }
    public void setCurrentInstructionIndex(int index) {
        this.currentInstructionIndex = index;
    }

    public String getCurrentInstruction() { return currentInstruction; }
    public void setCurrentInstruction(String instruction) {
        this.currentInstruction = instruction;
    }

    public Map<String, String> getVariableStates() { return variableStates; }
    public void setVariableStates(Map<String, String> states) {
        this.variableStates = states;
    }

    public int getCycleCount() { return cycleCount; }
    public void setCycleCount(int cycleCount) { this.cycleCount = cycleCount; }

    public int getCreditsRemaining() { return creditsRemaining; }
    public void setCreditsRemaining(int creditsRemaining) {
        this.creditsRemaining = creditsRemaining;
    }

    public long getYResult() { return yResult; }
    public void setYResult(long yResult) { this.yResult = yResult; }
}
