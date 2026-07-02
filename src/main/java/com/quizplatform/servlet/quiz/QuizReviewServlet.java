package com.quizplatform.servlet.quiz;

import com.quizplatform.dao.AttemptDAO;
import com.quizplatform.dao.CommentDAO;
import com.quizplatform.dao.FlagDAO;
import com.quizplatform.model.AttemptAnswer;
import com.quizplatform.model.QuizAttempt;
import com.quizplatform.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/quiz/review")
public class QuizReviewServlet extends HttpServlet {

    private final AttemptDAO attemptDAO = new AttemptDAO();
    private final CommentDAO commentDAO = new CommentDAO();
    private final FlagDAO    flagDAO    = new FlagDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int attemptId = Integer.parseInt(req.getParameter("attemptId"));
        int userId    = SessionUtil.getUserId(req);

        try {
            QuizAttempt attempt = attemptDAO.findById(attemptId);

            if (attempt == null || attempt.getUserId() != userId) {
                resp.sendRedirect(req.getContextPath() + "/quiz/list");
                return;
            }

            List<AttemptAnswer> answers = attemptDAO.findAnswersByAttempt(attemptId);

            // Attach comments for each question
            for (AttemptAnswer a : answers) {
                req.setAttribute("comments_" + a.getQuestionId(),
                        commentDAO.findByQuestion(a.getQuestionId()));
                req.setAttribute("flagged_" + a.getQuestionId(),
                        flagDAO.isFlaggedByUser(a.getQuestionId(), userId));
            }

            req.setAttribute("attempt",   attempt);
            req.setAttribute("answers",   answers);
            req.setAttribute("pageTitle", "Review: " + attempt.getQuizTitle());
            req.getRequestDispatcher("/WEB-INF/views/quiz/quiz-review.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action     = req.getParameter("action");
        int    userId     = SessionUtil.getUserId(req);
        int    questionId = Integer.parseInt(req.getParameter("questionId"));
        int    attemptId  = Integer.parseInt(req.getParameter("attemptId"));

        try {
            switch (action) {
                case "addComment" -> {
                    String comment = req.getParameter("comment");
                    if (comment != null && !comment.isBlank()) {
                        commentDAO.addComment(questionId, userId, comment.trim());
                    }
                }
                case "flagQuestion" -> {
                    String reason = req.getParameter("reason");
                    flagDAO.flagQuestion(questionId, userId, reason);
                }
            }
            resp.sendRedirect(req.getContextPath() + "/quiz/review?attemptId=" + attemptId
                    + "#q" + questionId);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
