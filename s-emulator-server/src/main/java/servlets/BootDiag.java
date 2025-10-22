package main.java.servlets;
import jakarta.servlet.ServletContextEvent;

import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class BootDiag implements ServletContextListener {
    @Override public void contextInitialized(ServletContextEvent sce) {
        System.out.println("=== BOOT DIAG: servlet mappings ===");
        sce.getServletContext().getServletRegistrations().forEach((name, reg) ->
                System.out.println("Servlet: " + name + " -> " + reg.getMappings()));
    }
}
