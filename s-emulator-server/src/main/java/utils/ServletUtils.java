// src/main/java/utils/ServletUtils.java
package main.java.utils;

import jakarta.servlet.ServletContext;
//import managers.ProgramManager;
import main.java.managers.UserManager;

/**
 * Utility class for accessing application-wide managers from servlets
 */
public class ServletUtils {
    private static final String USER_MANAGER_ATTRIBUTE = "userManager";
    private static final String PROGRAM_MANAGER_ATTRIBUTE = "programManager";

    /**
     * Gets the UserManager instance from ServletContext
     */
    public static UserManager getUserManager(ServletContext context) {
        synchronized (context) {
            UserManager userManager = (UserManager) context.getAttribute(USER_MANAGER_ATTRIBUTE);
            if (userManager == null) {
                userManager = UserManager.getInstance();
                context.setAttribute(USER_MANAGER_ATTRIBUTE, userManager);
            }
            return userManager;
        }
    }
}

    /*
     //Gets the ProgramManager instance from ServletContext

    public static ProgramManager getProgramManager(ServletContext context) {
        synchronized (context) {
            ProgramManager programManager = (ProgramManager) context.getAttribute(PROGRAM_MANAGER_ATTRIBUTE);
            if (programManager == null) {
                programManager = ProgramManager.getInstance();
                context.setAttribute(PROGRAM_MANAGER_ATTRIBUTE, programManager);
            }
            return programManager;
        }
    }
}
     */
