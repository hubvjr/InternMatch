package com.internmatch.servlet;

import com.internmatch.dao.ActivityLogDAO;
import com.internmatch.dao.UserDAO;
import com.internmatch.model.User;
import com.internmatch.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9._]{4,30}$");
    private static final Pattern EMAIL    = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String fullName  = trim(req.getParameter("fullName"));
        String username  = trim(req.getParameter("username"));
        String email     = trim(req.getParameter("email")).toLowerCase();
        String matricNo  = trim(req.getParameter("matricNo")).toUpperCase();
        String programme = trim(req.getParameter("programme"));
        String password  = req.getParameter("password") == null ? "" : req.getParameter("password");
        String confirm   = req.getParameter("confirmPassword") == null ? "" : req.getParameter("confirmPassword");

        List<String> errors = new ArrayList<>();
        if (fullName.isEmpty())  errors.add("Full name is required.");
        if (!USERNAME.matcher(username).matches())
            errors.add("Username must be 4-30 characters (letters, numbers, dot or underscore).");
        if (!EMAIL.matcher(email).matches()) errors.add("Please enter a valid email address.");
        if (matricNo.isEmpty())  errors.add("Matric number is required.");
        if (programme.isEmpty()) errors.add("Programme is required.");
        if (password.length() < 8 || !password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*"))
            errors.add("Password must be at least 8 characters and contain letters and numbers.");
        if (!password.equals(confirm)) errors.add("Passwords do not match.");

        try {
            if (errors.isEmpty()) {
                if (userDAO.usernameExists(username)) errors.add("This username is already taken.");
                if (userDAO.emailExists(email))       errors.add("This email is already registered.");
            }

            if (!errors.isEmpty()) {
                req.setAttribute("errors", errors);
                req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
                return;
            }

            User u = new User();
            u.setFullName(fullName);
            u.setUsername(username);
            u.setEmail(email);
            u.setPasswordHash(PasswordUtil.hash(password));
            u.setRole("STUDENT");

            int id = userDAO.registerStudent(u, matricNo, programme);
            new ActivityLogDAO().log(id, "REGISTER", "New student registered: " + username);

            resp.sendRedirect(req.getContextPath() + "/login?registered=1");

        } catch (Exception e) {
            log("Registration error", e);
            errors.add("A system error occurred. Your account was not created. Please try again.");
            req.setAttribute("errors", errors);
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
        }
    }

    private String trim(String s) { return s == null ? "" : s.trim(); }
}