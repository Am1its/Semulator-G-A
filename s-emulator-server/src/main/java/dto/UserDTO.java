package main.java.dto;


/**
 * DTO for user information in S-Emulator Server
 */
public class UserDTO {
    private String username;
    private int availableCredits;
    private int spentCredits;
    private int programsCount;
    private int functionsCount;
    private int executionsCount;
    private boolean isLoggedIn;

    public UserDTO() {}

    public UserDTO(String username, int availableCredits) {
        this.username = username;
        this.availableCredits = availableCredits;
        this.spentCredits = 0;
        this.programsCount = 0;
        this.functionsCount = 0;
        this.executionsCount = 0;
        this.isLoggedIn = true;
    }

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public int getAvailableCredits() { return availableCredits; }
    public void setAvailableCredits(int availableCredits) { this.availableCredits = availableCredits; }

    public int getSpentCredits() { return spentCredits; }
    public void setSpentCredits(int spentCredits) { this.spentCredits = spentCredits; }

    public int getProgramsCount() { return programsCount; }
    public void setProgramsCount(int programsCount) { this.programsCount = programsCount; }

    public int getFunctionsCount() { return functionsCount; }
    public void setFunctionsCount(int functionsCount) { this.functionsCount = functionsCount; }

    public int getExecutionsCount() { return executionsCount; }
    public void setExecutionsCount(int executionsCount) { this.executionsCount = executionsCount; }

    public boolean isLoggedIn() { return isLoggedIn; }
    public void setLoggedIn(boolean loggedIn) { isLoggedIn = loggedIn; }

    // Helper methods
    public void addCredits(int credits) {
        this.availableCredits += credits;
    }

    public boolean spendCredits(int credits) {
        if (availableCredits >= credits) {
            this.availableCredits -= credits;
            this.spentCredits += credits;
            return true;
        }
        return false;
    }

    public void incrementExecutions() {
        this.executionsCount++;
    }

    public void incrementPrograms() {
        this.programsCount++;
    }

    public void incrementFunctions(int count) {
        this.functionsCount += count;
    }
}