package dto;

public class UserData {

    private String username;
    private int programsUploaded;
    private int functionsContributed;
    private int credits;
    private int creditsSpent;
    private int totalRuns;

    // Constructor
    public UserData(String username, int programsUploaded, int functionsContributed,
                    int credits, int creditsSpent, int totalRuns) {
        this.username = username;
        this.programsUploaded = programsUploaded;
        this.functionsContributed = functionsContributed;
        this.credits = credits;
        this.creditsSpent = creditsSpent;
        this.totalRuns = totalRuns;
    }

    // Default constructor for Gson
    public UserData() {}

    // Getters
    public String getUsername() { return username; }
    public int getProgramsUploaded() { return programsUploaded; }
    public int getFunctionsContributed() { return functionsContributed; }
    public int getCredits() { return credits; }
    public int getCreditsSpent() { return creditsSpent; }
    public int getTotalRuns() { return totalRuns; }
}
