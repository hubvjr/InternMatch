package com.internmatch.util;

import com.internmatch.dao.UserDAO;
import com.internmatch.model.User;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        UserDAO dao = new UserDAO();
        try {
            if (dao.countByRole("ADMIN") == 0) {
                dao.createUser(build("PPPA Administrator", "admin",
                        "admin@internmatch.local", "Admin@1234", "ADMIN"));
                sce.getServletContext().log("InternMatch: default ADMIN account created");
            }
            if (dao.countByRole("COORDINATOR") == 0) {
                dao.createUser(build("Industrial Training Coordinator", "coordinator",
                        "coordinator@internmatch.local", "Coord@1234", "COORDINATOR"));
                sce.getServletContext().log("InternMatch: default COORDINATOR account created");
            }
        } catch (Exception e) {
            sce.getServletContext().log("InternMatch: could not create default accounts", e);
        }
    }

    private User build(String name, String username, String email, String password, String role) {
        User u = new User();
        u.setFullName(name);
        u.setUsername(username);
        u.setEmail(email);
        u.setPasswordHash(PasswordUtil.hash(password));
        u.setRole(role);
        return u;
    }
}