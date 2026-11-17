package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/users/*")
public class HelloServlet extends HttpServlet {

    private final ObjectMapper mapper = new ObjectMapper();


    // GET: Retrieve all users or a specific user

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp) throws IOException {

        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {

            writeJson(resp, HttpServletResponse.SC_OK,
                    UserStore.getAll());

        } else {

            Integer id = extractId(path);

            if (id == null) {
                writeError(resp, 400, "Invalid user ID");
                return;
            }

            User user = UserStore.get(id);

            if (user == null) {
                writeError(resp, 404, "User not found");
                return;
            }

            writeJson(resp, HttpServletResponse.SC_OK, user);
        }
    }


    // POST: Create a new user

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp) throws IOException {

        User user;

        try {
            user = mapper.readValue(req.getInputStream(), User.class);
        } catch (Exception e) {
            writeError(resp, 400, "Invalid JSON");
            return;
        }

        if (user.getUsername() == null ||
                user.getEmail() == null) {

            writeError(resp, 400, "Username and email are required");
            return;
        }

        User createdUser = UserStore.create(user);

        writeJson(resp, HttpServletResponse.SC_CREATED, createdUser);
    }


    // PUT: Update an existing user

    @Override
    protected void doPut(HttpServletRequest req,
                         HttpServletResponse resp) throws IOException {

        Integer id = extractId(req.getPathInfo());

        if (id == null) {
            writeError(resp, 400, "Invalid user ID");
            return;
        }

        User updatedUser;

        try {
            updatedUser = mapper.readValue(req.getInputStream(), User.class);
        } catch (Exception e) {
            writeError(resp, 400, "Invalid JSON");
            return;
        }

        User result = UserStore.update(id, updatedUser);

        if (result == null) {
            writeError(resp, 404, "User not found");
            return;
        }

        writeJson(resp, HttpServletResponse.SC_OK, result);
    }


    // DELETE: Delete an existing user

    @Override
    protected void doDelete(HttpServletRequest req,
                            HttpServletResponse resp) throws IOException {

        Integer id = extractId(req.getPathInfo());

        if (id == null) {
            writeError(resp, 400, "Invalid user ID");
            return;
        }

        User deletedUser = UserStore.delete(id);

        if (deletedUser == null) {
            writeError(resp, 404, "User not found");
            return;
        }

        writeJson(resp, HttpServletResponse.SC_OK, deletedUser);
    }


    // Extract the user ID from the URL

    private Integer extractId(String path) {

        if (path == null || !path.matches("/\\d+")) {
            return null;
        }

        try {
            return Integer.parseInt(path.substring(1));
        } catch (NumberFormatException e) {
            return null;
        }
    }


    // Convert Java objects into JSON responses

    private void writeJson(HttpServletResponse resp,
                           int status,
                           Object data) throws IOException {

        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        mapper.writeValue(resp.getOutputStream(), data);
    }


    // Return JSON error responses

    private void writeError(HttpServletResponse resp,
                            int status,
                            String message) throws IOException {

        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        mapper.writeValue(resp.getOutputStream(),
                java.util.Map.of("error", message));
    }
}