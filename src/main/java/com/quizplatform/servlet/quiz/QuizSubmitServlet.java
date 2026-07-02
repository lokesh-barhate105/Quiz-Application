package com.quizplatform.servlet.quiz;

import com.quizplatform.dao.AttemptDAO;
import com.quizplatform.dao.UserDAO;
import com.quizplatform.model.AttemptAnswer;
import com.quizplatform.model.Question;
import com.quizplatform.model.QuizAttempt;
import com.quizplatform.util.BadgeService;
import com.quizplatform.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/quiz/submit")
public class QuizSubmitServlet extends HttpServlet {

    private final AttemptDAO  attemptDAO  = new AttemptDAO();
    private final UserDAO     userDAO     = new UserDAO();
    private final BadgeService badgeService = new BadgeService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("currentAttemptId") == null) {
            resp.sendRedirect(req.getContextPath() + "/quiz/list");
            return;
        }

        int attemptId = (int) session.getAttribute("currentAttemptId");
        int userId    = SessionUtil.getUserId(req);
        boolean isTimedOut = "true".equals(req.getParameter("timedOut"));

        @SuppressWarnings("unchecked")
        List<Question> questions = (List<Question>) session.getAttribute("currentQuestions");
        long startTime = (long) session.getAttribute("quizStartTime");
        boolean isDaily = Boolean.TRUE.equals(session.getAttribute("currentQuizIsDaily"));

        try {
            List<AttemptAnswer> answers = new ArrayList<>();
            int score = 0;

            for (Question q : questions) {
                String paramKey    = "answer_" + q.getId();
                String hintKey     = "hint_"   + q.getId();
                String chosen      = req.getParameter(paramKey);
                boolean hintUsed   = "true".equals(req.getParameter(hintKey));
                boolean correct    = chosen != null && q.isCorrect(chosen);

                if (correct) {
                    score += hintUsed ? 0 : 1;  // hint used → 0 marks for that question
                }

                AttemptAnswer ans = new AttemptAnswer();
                ans.setAttemptId(attemptId);
                ans.setQuestionId(q.getId());
                ans.setChosenOption(chosen);
                ans.setCorrect(correct);
                ans.setHintUsed(hintUsed);
                answers.add(ans);
            }

            // Save answers + submit attempt
            attemptDAO.saveAnswers(answers);
            String status = isTimedOut ? "timed_out" : "submitted";
            attemptDAO.submitAttempt(attemptId, score, status);

            // Add score to user's total
            userDAO.addScore(userId, score);

            // Badge evaluation
            long timeTakenSec = (System.currentTimeMillis() - startTime) / 1000;
            List<QuizAttempt> history = attemptDAO.findByUser(userId);
            boolean isFirst = history.size() == 1;

            // Check for streak-5 badge (5+ consecutive correct answers)
            int maxStreak = 0, streak = 0;
            for (AttemptAnswer a : answers) {
                if (a.isCorrect()) { streak++; maxStreak = Math.max(maxStreak, streak); }
                else               { streak = 0; }
            }
            boolean hasStreak5 = maxStreak >= 5;

            QuizAttempt attempt = new QuizAttempt();
            attempt.setId(attemptId);
            attempt.setUserId(userId);
            attempt.setScore(score);
            attempt.setTotalQ(questions.size());

            badgeService.evaluateAndAward(attempt, isFirst, isDaily, timeTakenSec, hasStreak5);

            // Clear quiz session data
            session.removeAttribute("currentAttemptId");
            session.removeAttribute("currentQuestions");
            session.removeAttribute("currentQuizId");
            session.removeAttribute("currentQuizTitle");
            session.removeAttribute("currentTimeLimitSec");
            session.removeAttribute("currentQuizIsDaily");
            session.removeAttribute("quizStartTime");

            resp.sendRedirect(req.getContextPath() + "/quiz/result?attemptId=" + attemptId);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
