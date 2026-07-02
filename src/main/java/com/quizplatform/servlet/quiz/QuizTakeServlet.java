package com.quizplatform.servlet.quiz;

import com.quizplatform.model.Question;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/quiz/take")
public class QuizTakeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);

        // Guard: must have an active attempt
        if (session == null || session.getAttribute("currentAttemptId") == null) {
            resp.sendRedirect(req.getContextPath() + "/quiz/list");
            return;
        }

        @SuppressWarnings("unchecked")
        List<Question> questions = (List<Question>) session.getAttribute("currentQuestions");

        req.setAttribute("questions",     questions);
        req.setAttribute("attemptId",     session.getAttribute("currentAttemptId"));
        req.setAttribute("quizTitle",     session.getAttribute("currentQuizTitle"));
        req.setAttribute("timeLimitSec",  session.getAttribute("currentTimeLimitSec"));
        req.setAttribute("startTime",     session.getAttribute("quizStartTime"));
        req.setAttribute("pageTitle",     session.getAttribute("currentQuizTitle"));

        req.getRequestDispatcher("/WEB-INF/views/quiz/quiz-take.jsp").forward(req, resp);
    }
}
