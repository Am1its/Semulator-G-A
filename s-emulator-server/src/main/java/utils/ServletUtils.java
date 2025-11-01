package main.java.utils;

import jakarta.servlet.ServletContext;
import kotlin.jvm.Synchronized;
import main.java.managers.InstructionManager;
import main.java.managers.StatisticsManager;
import main.java.managers.UserManager;
import main.java.managers.ProgramManager;
import all.logic.Engine;

public class ServletUtils {

    private static final String ENGINE = "engine";
    private static final String USER_MANAGER = "userManager";
    private static final String PROGRAM_MANAGER = "programManager";
    private static final String INSTRUCTION_MANAGER = "instructionManager";
    private static final String STATISTICS_MANAGER = "statisticsManager";

    public static synchronized Engine getEngine(ServletContext context) {
        if (context.getAttribute(ENGINE) == null) {
            context.setAttribute(ENGINE, new Engine());
        }
        return (Engine) context.getAttribute(ENGINE);
    }

    public static synchronized UserManager getUserManager(ServletContext context) {
        if (context.getAttribute(USER_MANAGER) == null) {
            context.setAttribute(USER_MANAGER, UserManager.getInstance());
        }
        return (UserManager) context.getAttribute(USER_MANAGER);
    }

    public static synchronized ProgramManager getProgramManager(ServletContext context) {
        if (context.getAttribute(PROGRAM_MANAGER) == null) {
            context.setAttribute(PROGRAM_MANAGER, ProgramManager.getInstance());
        }
        return (ProgramManager) context.getAttribute(PROGRAM_MANAGER);
    }
    public static synchronized InstructionManager getInstructionManager(ServletContext context) {
        if (context.getAttribute(INSTRUCTION_MANAGER) == null) {
            context.setAttribute(INSTRUCTION_MANAGER,InstructionManager.getInstance());
        }
        return (InstructionManager) context.getAttribute(INSTRUCTION_MANAGER);
    }

    public static synchronized StatisticsManager getStatisticsManager(ServletContext context) {
        if (context.getAttribute(STATISTICS_MANAGER) == null) {
            context.setAttribute(STATISTICS_MANAGER,StatisticsManager.getInstance());
        }
        return (StatisticsManager) context.getAttribute(STATISTICS_MANAGER);
    }
}
