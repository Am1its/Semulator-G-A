package main.java.managers;

import all.logic.Engine;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ExecutionSessionManager {

    public static class DebugSession {
        public String sessionId;
        public String username;
        public String programName;
        public int architecture;
        public Engine engine;
        public int cycleCount;
        public int creditsRemaining;
        public long createdTime;
        public boolean finished;

        public DebugSession(String sessionId, String username, String programName,
                            int architecture, Engine engine, int creditsRemaining) {
            this.sessionId = sessionId;
            this.username = username;
            this.programName = programName;
            this.architecture = architecture;
            this.engine = engine;
            this.creditsRemaining = creditsRemaining;
            this.cycleCount = 0;
            this.createdTime = System.currentTimeMillis();
            this.finished = false;
        }
    }

    private static final ConcurrentHashMap<String, DebugSession> sessions = new ConcurrentHashMap<>();
    private static final long SESSION_TIMEOUT = 30 * 60 * 1000; // 30 minutes

    // Architecture costs
    private static final Map<Integer, Integer> ARCHITECTURE_COSTS = new HashMap<>();
    static {
        ARCHITECTURE_COSTS.put(1, 5);
        ARCHITECTURE_COSTS.put(2, 100);
        ARCHITECTURE_COSTS.put(3, 500);
        ARCHITECTURE_COSTS.put(4, 1000);
    }

    /**
     * Create a new debug session
     */
    public static String createSession(String username, String programName,
                                       int architecture, Engine engine, int creditsRemaining) {
        String sessionId = UUID.randomUUID().toString();
        DebugSession session = new DebugSession(sessionId, username, programName,
                architecture, engine, creditsRemaining);
        sessions.put(sessionId, session);
        return sessionId;
    }

    /**
     * Get an active session
     */
    public static DebugSession getSession(String sessionId) {
        DebugSession session = sessions.get(sessionId);
        if (session != null) {
            // Check if session has expired
            if (System.currentTimeMillis() - session.createdTime > SESSION_TIMEOUT) {
                sessions.remove(sessionId);
                return null;
            }
        }
        return session;
    }

    /**
     * End a session
     */
    public static void endSession(String sessionId) {
        sessions.remove(sessionId);
    }

    /**
     * Get architecture cost
     */
    public static int getArchitectureCost(int architecture) {
        return ARCHITECTURE_COSTS.getOrDefault(architecture, 0);
    }

    /**
     * Update credits for a session after a step
     */
    public static void updateCredits(String sessionId, int cyclesUsed) {
        DebugSession session = sessions.get(sessionId);
        if (session != null) {
            session.cycleCount += cyclesUsed;
            session.creditsRemaining -= cyclesUsed;
        }
    }

    /**
     * Clean up expired sessions
     */
    public static void cleanupExpiredSessions() {
        long currentTime = System.currentTimeMillis();
        sessions.entrySet().removeIf(entry ->
                (currentTime - entry.getValue().createdTime) > SESSION_TIMEOUT);
    }
}
