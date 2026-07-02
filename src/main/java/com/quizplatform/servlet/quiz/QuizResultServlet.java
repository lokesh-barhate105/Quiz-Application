package com.quizplatform.servlet.quiz;

import com.quizplatform.dao.AttemptDAO;
import com.quizplatform.dao.BadgeDAO;
import com.quizplatform.model.AttemptAnswer;
import com.quizplatform.model.QuizAttempt;
import com.quizplatform.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/quiz/result")
public class QuizResultServlet extends HttpServlet {

    private final AttemptDAO attemptDAO = new AttemptDAO();
    private final BadgeDAO   badgeDAO   = new BadgeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int attemptId = Integer.parseInt(req.getParameter("attemptId"));
        int userId    = SessionUtil.getUserId(req);

        try {
            QuizAttempt attempt = attemptDAO.findById(attemptId);

            // Security: only the owner can view their result
            if (attempt == null || attempt.getUserId() != userId) {
                resp.sendRedirect(req.getContextPath() + "/quiz/list");
                return;
            }

            List<AttemptAnswer> answers = attemptDAO.findAnswersByAttempt(attemptId);

            req.setAttribute("attempt",   attempt);
            req.setAttribute("answers",   answers);
            req.setAttribute("badges",    badgeDAO.findByUser(userId));
            req.setAttribute("pageTitle", "Quiz Result");
            req.getRequestDispatcher("/WEB-INF/views/quiz/quiz-result.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
