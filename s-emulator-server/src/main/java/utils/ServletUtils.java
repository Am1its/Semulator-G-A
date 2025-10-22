package main.java.utils;

import jakarta.servlet.ServletContext;
import all.logic.Engine;
import main.java.managers.ProgramManager;
import main.java.managers.UserManager;


public class ServletUtils {
    private static final String ENGINE_ATTR = "appEngine";
    private static final String USER_MGR_ATTR = "userManager";
    private static final String PROG_MGR_ATTR = "programManager";

    public static Engine getEngine(ServletContext ctx) {
        synchronized(ctx) {
            Engine e = (Engine) ctx.getAttribute(ENGINE_ATTR);
            if (e == null) {
                e = new Engine();
                ctx.setAttribute(ENGINE_ATTR, e);
            }
            return e;
        }
    }

    public static UserManager getUserManager(ServletContext ctx) {
        synchronized(ctx) {
            UserManager um = (UserManager) ctx.getAttribute(USER_MGR_ATTR);
            if (um == null) {
                um = UserManager.getInstance();
                ctx.setAttribute(USER_MGR_ATTR, um);
            }
            return um;
        }
    }

    public static ProgramManager getProgramManager(ServletContext ctx) {
        synchronized(ctx) {
            ProgramManager pm = (ProgramManager) ctx.getAttribute(PROG_MGR_ATTR);
            if (pm == null) {
                pm = ProgramManager.getInstance();
                ctx.setAttribute(PROG_MGR_ATTR, pm);
            }
            return pm;
        }
    }
}
