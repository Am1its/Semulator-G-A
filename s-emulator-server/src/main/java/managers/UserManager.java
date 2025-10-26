package main.java.managers;

import dto.UserData;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UserManager {
    private static final UserManager instance = new UserManager();
    public static UserManager getInstance() {
        return instance;
    }

    // Thread-safe storage
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> programFunctions = new ConcurrentHashMap<>();

    // ==================== INNER CLASSES ====================

    // Inner User class
    private static class User {
        private final String username;
        private int credits;
        private int creditsSpent;
        private int executionCount;
        private final Set<String> uploadedPrograms;

        public User(String username) {
            this.username = username;
            this.credits = 10;
            this.creditsSpent = 0;
            this.executionCount = 0;
            this.uploadedPrograms = new HashSet<>();
        }

        public String getUsername() {
            return username;
        }

        public int getCredits() {
            return credits;
        }

        public void addCredits(int amount) {
            this.credits += amount;
        }

        public boolean deductCredits(int amount) {
            if (credits >= amount) {
                credits -= amount;
                creditsSpent += amount;
                return true;
            }
            return false;
        }

        public void incrementExecutionCount() {
            executionCount++;
        }

        public int getExecutionCount() {
            return executionCount;
        }

        public int getCreditsSpent() {
            return creditsSpent;
        }

        public void addProgram(String programName) {

            uploadedPrograms.add(programName);
        }


        public int getProgramCount() {

            return uploadedPrograms.size();
        }

        public Set<String> getUploadedPrograms() {
            return new HashSet<>(uploadedPrograms);
        }
    }

    // ==================== PUBLIC METHODS ====================

    /**
     * Add a new user (returns false if user already exists)
     */
    public synchronized boolean addUser(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        if (users.containsKey(username)) {
            return false; // User already exists
        }

        users.put(username, new User(username));
        return true;
    }

    /**
     * Check if user exists
     */
    public boolean userExists(String username) {
        return users.containsKey(username);
    }

    /**
     * Get user credits
     */
    public int getUserCredits(String username) {
        User user = users.get(username);
        return user != null ? user.getCredits() : 0;
    }

    /**
     * Add credits to user
     */
    public synchronized void addCredits(String username, int amount) {
        User user = users.get(username);
        if (user != null && amount > 0) {
            user.addCredits(amount);
        }
    }

    /**
     * Deduct credits from user (returns false if insufficient credits)
     */
    public synchronized boolean deductCredits(String username, int amount) {
        User user = users.get(username);
        if (user != null) {
            return user.deductCredits(amount);
        }
        return false;
    }

    public int getUserCreditsSpent(String username) {
        User user = users.get(username);
        return user != null ? user.getCreditsSpent() : 0;
    }

    /**
     * Record an execution by user
     */
    public synchronized void recordExecution(String username) {
        User user = users.get(username);
        if (user != null) {
            user.incrementExecutionCount();
        }
    }

    /**
     * Add a program to user's uploaded programs
     */
    public synchronized void addProgramToUser(String username, String programName) {
        User user = users.get(username);
        if (user != null) {
            user.addProgram(programName);
        }
    }

    public synchronized void addProgramWithFunctions(String username, String programName, Set<String> functionNames) {
        User user = users.get(username);
        if (user != null) {
            user.addProgram(programName);

            // Store functions for this program
            if (functionNames != null && !functionNames.isEmpty()) {
                programFunctions.put(programName, new HashSet<>(functionNames));
                System.out.println("✓ Added program '" + programName + "' with " + functionNames.size() + " functions");
            }
        }
    }

    public int getUserFunctionsCount(String username) {
        User user = users.get(username);
        if (user == null) {
            return 0;
        }

        int totalFunctions = 0;
        Set<String> userPrograms = user.getUploadedPrograms();

        for (String programName : userPrograms) {
            Set<String> functions = programFunctions.get(programName);
            if (functions != null) {
                totalFunctions += functions.size();
            }
        }

        return totalFunctions;
    }

    /**
     * Get all user data as DTOs
     */
    public List<UserData> getAllUsers() {
        List<UserData> userDataList = new ArrayList<>();


        for (User user : users.values()) {
            int functionsCount = getUserFunctionsCount(user.getUsername());

            UserData userData = new UserData(
                    user.getUsername(),          // username
                    user.getProgramCount(),      // programsUploaded
                    functionsCount,            // functionsContributed
                    user.getCredits(),           // credits
                    user.getCreditsSpent(),      // creditsSpent
                    user.getExecutionCount()     // totalRuns
            );

            userDataList.add(userData);
        }

        return userDataList;
    }


    /**
     * Get user count
     */
    public int getUserCount() {
        return users.size();
    }


    /**
     * Get user's uploaded programs
     */
    public Set<String> getUserPrograms(String username) {
        User user = users.get(username);
        return user != null ? user.getUploadedPrograms() : new HashSet<>();
    }

    /**
     * Clear all users (for testing)
     */
    public synchronized void clearAll() {
        users.clear();
        programFunctions.clear();
    }
}
