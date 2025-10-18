package main.java.managers;


import main.java.dto.UserDTO;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages all user data and operations on the S-Emulator server
 * Thread-safe singleton implementation
 */
public class UserManager {
    private static UserManager instance;
    private final Map<String, UserDTO> loggedUsers;

    private UserManager() {
        loggedUsers = new ConcurrentHashMap<>();
    }

    public static synchronized UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
        }
        return instance;
    }

    /**
     * Attempts to login a user with given username
     * @param username - unique username
     * @return LoginResult with success status and message
     */
    public LoginResult loginUser(String username) {
        if (username == null || username.trim().isEmpty()) {
            return new LoginResult(false, "Username cannot be empty");
        }

        username = username.trim();

        // Check if username already exists
        if (loggedUsers.containsKey(username)) {
            return new LoginResult(false, "Username '" + username + "' is already taken");
        }

        // Create new user with default values (1000 credits to start)
        UserDTO newUser = new UserDTO(username, 1000);
        loggedUsers.put(username, newUser);

        return new LoginResult(true, "Login successful");
    }

    /**
     * Logs out a user
     */
    public void logoutUser(String username) {
        loggedUsers.remove(username);
    }

    /**
     * Gets all currently logged users
     */
    public List<UserDTO> getAllUsers() {
        return new ArrayList<>(loggedUsers.values());
    }

    /**
     * Gets specific user by username
     */
    public UserDTO getUser(String username) {
        return loggedUsers.get(username);
    }

    /**
     * Adds credits to user account
     */
    public boolean addCredits(String username, int credits) {
        UserDTO user = loggedUsers.get(username);
        if (user != null && credits > 0) {
            user.addCredits(credits);
            return true;
        }
        return false;
    }

    /**
     * Spends credits from user account
     */
    public boolean spendCredits(String username, int credits) {
        UserDTO user = loggedUsers.get(username);
        if (user != null) {
            return user.spendCredits(credits);
        }
        return false;
    }

    /**
     * Increments execution count for user
     */
    public void incrementUserExecutions(String username) {
        UserDTO user = loggedUsers.get(username);
        if (user != null) {
            user.incrementExecutions();
        }
    }

    /**
     * Checks if user exists and is logged in
     */
    public boolean isUserLoggedIn(String username) {
        return loggedUsers.containsKey(username);
    }

    /**
     * Gets current number of logged users
     */
    public int getUserCount() {
        return loggedUsers.size();
    }

    /**
     * Inner class for login results
     */
    public static class LoginResult {
        private final boolean success;
        private final String message;

        public LoginResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
    }
}