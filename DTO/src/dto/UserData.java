package dto;

public class UserData {

    private String username;
    private Integer programsUploaded;
    private Integer functionsContributed;
    private Integer credits;
    private Integer creditsSpent;
    private Integer totalRuns;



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
    public Integer getProgramsUploaded() { return programsUploaded; }
    public Integer getFunctionsContributed() { return functionsContributed; }
    public Integer getCredits() { return credits; }
    public Integer getCreditsSpent() { return creditsSpent; }
    public Integer getTotalRuns() { return totalRuns; }
}
