package com.quizplatform.servlet;

import com.quizplatform.dao.*;
import com.quizplatform.model.*;
import com.quizplatform.util.PasswordUtil;
import com.quizplatform.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private final UserDAO    userDAO    = new UserDAO();
    private final BadgeDAO   badgeDAO   = new BadgeDAO();
    private final AttemptDAO attemptDAO = new AttemptDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int userId = SessionUtil.getUserId(req);
        try {
            User           user    = userDAO.findById(userId);
            List<Badge>    badges  = badgeDAO.findByUser(userId);
            List<QuizAttempt> history = attemptDAO.findByUser(userId);

            req.setAttribute("user",    user);
            req.setAttribute("badges",  badges);
            req.setAttribute("history", history);
            req.setAttribute("pageTitle", "My Profile");
            req.getRequestDispatcher("/WEB-INF/views/user/profile.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int    userId    = SessionUtil.getUserId(req);
        String action    = req.getParameter("action");

        try {
            if ("updateProfile".equals(action)) {
                String name      = req.getParameter("name").trim();
                String avatarUrl = req.getParameter("avatarUrl");
                userDAO.updateProfile(userId, name, avatarUrl);

                // Refresh session name
                req.getSession().setAttribute(SessionUtil.USER_NAME, name);
                req.setAttribute("success", "Profile updated successfully.");

            } else if ("changePassword".equals(action)) {
                String current = req.getParameter("currentPassword");
                String newPass = req.getParameter("newPassword");
                String confirm = req.getParameter("confirmPassword");

                User user = userDAO.findById(userId);
                if (!PasswordUtil.verify(current, user.getPasswordHash())) {
                    req.setAttribute("error", "Current password is incorrect.");
                } else if (!newPass.equals(confirm)) {
                    req.setAttribute("error", "New passwords do not match.");
                } else if (newPass.length() < 6) {
                    req.setAttribute("error", "Password must be at least 6 characters.");
                } else {
                    userDAO.updatePassword(userId, PasswordUtil.hash(newPass));
                    req.setAttribute("success", "Password changed successfully.");
                }
            }

            // Reload profile data
            doGet(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
