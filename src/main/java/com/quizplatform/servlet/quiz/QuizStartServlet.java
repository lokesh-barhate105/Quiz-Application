package com.quizplatform.servlet.quiz;

import com.quizplatform.dao.AttemptDAO;
import com.quizplatform.dao.QuizDAO;
import com.quizplatform.dao.QuestionDAO;
import com.quizplatform.model.Question;
import com.quizplatform.model.Quiz;
import com.quizplatform.util.AdaptiveDifficulty;
import com.quizplatform.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@WebServlet("/quiz/start")
public class QuizStartServlet extends HttpServlet {

    private final QuizDAO     quizDAO     = new QuizDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final AttemptDAO  attemptDAO  = new AttemptDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int quizId = Integer.parseInt(req.getParameter("quizId"));
        int userId = SessionUtil.getUserId(req);

        try {
            Quiz           quiz      = quizDAO.findById(quizId);
            List<Question> questions = questionDAO.findByQuiz(quizId);

            if (quiz == null || questions.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/quiz/list");
                return;
            }

            // Shuffle questions, then apply adaptive difficulty ordering
            Collections.shuffle(questions);
            questions = AdaptiveDifficulty.sort(questions);

            // Start attempt in DB
            int attemptId = attemptDAO.startAttempt(userId, quizId, questions.size());

            // Store in session so quiz-take page can use them
            HttpSession session = req.getSession();
            session.setAttribute("currentAttemptId", attemptId);
            session.setAttribute("currentQuestions",  questions);
            session.setAttribute("currentQuizId",     quizId);
            session.setAttribute("currentQuizTitle",  quiz.getTitle());
            session.setAttribute("currentTimeLimitSec", quiz.getTimeLimitSec());
            session.setAttribute("currentQuizIsDaily",  quiz.isDaily());
            session.setAttribute("quizStartTime",     System.currentTimeMillis());

            resp.sendRedirect(req.getContextPath() + "/quiz/take");

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
