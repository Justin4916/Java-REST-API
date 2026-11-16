package org.example;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebServlet("/hello")
public class HelloServlet extends HttpServlet {


    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Retrieve the name parameter from the HTTP request
        String name = request.getParameter("name");

        // Handle the case where no name was provided
        if (name == null || name.isBlank()) {
            name = "Guest";
        }

        // Configure the HTTP response
        response.setContentType("text/plain");

        // Generate our response
        response.getWriter().println("Hello, " + name + "!");
    }
    @Override
    protected void doPost(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        ObjectMapper mapper = new ObjectMapper();

        User user = mapper.readValue(request.getReader(), User.class);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String json = mapper.writeValueAsString(user);

        response.getWriter().write(json);
    }
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain");
        response.getWriter().println("You sent a Put request");
    }
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain");
        response.getWriter().println("You sent a Delete request");
    }
}