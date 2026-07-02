package com.quizplatform.servlet.quiz;

import com.quizplatform.dao.AttemptDAO;
import com.quizplatform.dao.QuizDAO;
import com.quizplatform.dao.QuestionDAO;
import com.quizplatform.model.AttemptAnswer;
import com.quizplatform.model.Question;
import com.quizplatform.model.Quiz;
import com.quizplatform.model.QuizAttempt;
import com.quizplatform.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads only the wrong-answered questions from a previous attempt
 * and starts a fresh attempt with just those questions.
 */
@WebServlet("/quiz/retry")
public class QuizRetryServlet extends HttpServlet {

    private final AttemptDAO  attemptDAO  = new AttemptDAO();
    private final QuizDAO     quizDAO     = new QuizDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int attemptId = Integer.parseInt(req.getParameter("attemptId"));
        int userId    = SessionUtil.getUserId(req);

        try {
            QuizAttempt original = attemptDAO.findById(attemptId);
            if (original == null || original.getUserId() != userId) {
                resp.sendRedirect(req.getContextPath() + "/quiz/list");
                return;
            }

            List<AttemptAnswer> wrongAnswers = attemptDAO.findWrongAnswers(attemptId);
            if (wrongAnswers.isEmpty()) {
                // All correct — nothing to retry
                req.getSession().setAttribute("flashSuccess",
                        "You got everything right! Nothing to retry.");
                resp.sendRedirect(req.getContextPath() + "/quiz/list");
                return;
            }

            // Fetch full Question objects for wrong answers
            List<Question> retryQuestions = new ArrayList<>();
            for (AttemptAnswer wa : wrongAnswers) {
                Question q = questionDAO.findById(wa.getQuestionId());
                if (q != null) retryQuestions.add(q);
            }

            Quiz quiz = quizDAO.findById(original.getQuizId());

            // Start a new attempt
            int newAttemptId = attemptDAO.startAttempt(userId, original.getQuizId(),
                                                        retryQuestions.size());

            HttpSession session = req.getSession();
            session.setAttribute("currentAttemptId",    newAttemptId);
            session.setAttribute("currentQuestions",    retryQuestions);
            session.setAttribute("currentQuizId",       original.getQuizId());
            session.setAttribute("currentQuizTitle",    quiz.getTitle() + " (Retry)");
            session.setAttribute("currentTimeLimitSec", quiz.getTimeLimitSec());
            session.setAttribute("currentQuizIsDaily",  false);
            session.setAttribute("quizStartTime",       System.currentTimeMillis());

            resp.sendRedirect(req.getContextPath() + "/quiz/take");

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
