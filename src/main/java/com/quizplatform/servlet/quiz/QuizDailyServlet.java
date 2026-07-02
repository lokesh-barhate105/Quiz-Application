package com.quizplatform.servlet.quiz;

import com.quizplatform.dao.AttemptDAO;
import com.quizplatform.dao.QuizDAO;
import com.quizplatform.model.Quiz;
import com.quizplatform.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/quiz/daily")
public class QuizDailyServlet extends HttpServlet {

    private final QuizDAO    quizDAO    = new QuizDAO();
    private final AttemptDAO attemptDAO = new AttemptDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int userId = SessionUtil.getUserId(req);

        try {
            Quiz daily = quizDAO.findDailyQuiz();

            if (daily == null) {
                req.setAttribute("noDaily", true);
            } else {
                boolean alreadyDone = attemptDAO.hasCompletedDailyToday(userId, daily.getId());
                req.setAttribute("daily",       daily);
                req.setAttribute("alreadyDone", alreadyDone);
            }

            req.setAttribute("pageTitle", "Daily Challenge");
            req.getRequestDispatcher("/WEB-INF/views/quiz/quiz-daily.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
