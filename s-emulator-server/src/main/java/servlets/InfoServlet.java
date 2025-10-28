package main.java.servlets;


import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import main.java.managers.UserManager;

import java.io.IOException;

@WebServlet ("/api/info")
public class InfoServlet extends HttpServlet {
    private UserManager userManager = UserManager.getInstance();
    private final Gson gson = new Gson();
    //Get request will give - username, function/program name ,type(Program/Function);
    //Get request for available credits
}
