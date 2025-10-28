package main.java.servlets;

import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import main.java.managers.UserManager;

@WebServlet("/api/instructions")
public class InstructionServlet extends HttpServlet {
    private UserManager userManager = UserManager.getInstance();
    private final Gson gson = new Gson();
    // Post request will give - Instructions,  instructions Amount , Basic instruction , Instruction parents - with the request degree
    // will give as List of Instruction DTO
}
