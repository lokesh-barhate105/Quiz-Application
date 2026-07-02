package com.quizplatform.servlet.admin;

import com.quizplatform.dao.*;
import com.quizplatform.util.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final UserDAO     userDAO     = new UserDAO();
    private final QuizDAO     quizDAO     = new QuizDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final AttemptDAO  attemptDAO  = new AttemptDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            // Summary counts via quick queries
            req.setAttribute("totalUsers",     count("SELECT COUNT(*) FROM users"));
            req.setAttribute("totalQuizzes",   count("SELECT COUNT(*) FROM quizzes"));
            req.setAttribute("totalQuestions", count("SELECT COUNT(*) FROM questions"));
            req.setAttribute("totalAttempts",  count("SELECT COUNT(*) FROM quiz_attempts WHERE status != 'in_progress'"));
            req.setAttribute("flaggedCount",   count("SELECT COUNT(*) FROM questions WHERE flagged = 1"));

            // Recent attempts for activity feed
            req.setAttribute("recentAttempts", attemptDAO.findAll()
                    .stream().limit(10).toList());

            // All users for user management table
            req.setAttribute("users", userDAO.findAll());

            req.setAttribute("pageTitle", "Admin Dashboard");
            req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private int count(String sql) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            return 0;
        }
    }
}
