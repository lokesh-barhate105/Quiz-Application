package com.quizplatform.servlet.auth;

import com.quizplatform.dao.UserDAO;
import com.quizplatform.model.User;
import com.quizplatform.util.PasswordUtil;
import com.quizplatform.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (SessionUtil.isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/quiz/list");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email    = req.getParameter("email")    != null ? req.getParameter("email").trim()    : "";
        String password = req.getParameter("password") != null ? req.getParameter("password").trim() : "";

        if (email.isEmpty() || password.isEmpty()) {
            req.setAttribute("error", "Email and password are required.");
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
            return;
        }

        try {
            User user = userDAO.findByEmail(email);

            if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
                req.setAttribute("error", "Invalid email or password.");
                req.setAttribute("email", email);
                req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
                return;
            }

            // Update last login timestamp
            userDAO.updateLastLogin(user.getId());

            // Store in session
            SessionUtil.login(req, user);

            // Redirect to originally requested URL if saved, else role-based default
            HttpSession session = req.getSession(false);
            String redirect = (String) session.getAttribute("redirectAfterLogin");
            session.removeAttribute("redirectAfterLogin");

            if (redirect != null && !redirect.contains("/login") && !redirect.contains("/register")) {
                resp.sendRedirect(redirect);
            } else {
                resp.sendRedirect(req.getContextPath() + getDefaultRedirect(user.getRole()));
            }

        } catch (Exception e) {
            req.setAttribute("error", "Login failed. Please try again.");
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        }
    }

    private String getDefaultRedirect(User.Role role) {
        return switch (role) {
            case admin   -> "/admin/dashboard";
            case teacher -> "/teacher/dashboard";
            default      -> "/quiz/list";
        };
    }
}
