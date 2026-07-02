package com.quizplatform.servlet.teacher;

import com.quizplatform.dao.AttemptDAO;
import com.quizplatform.dao.QuizDAO;
import com.quizplatform.dao.QuestionDAO;
import com.quizplatform.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/teacher/dashboard")
public class TeacherDashboardServlet extends HttpServlet {

    private final QuizDAO     quizDAO     = new QuizDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final AttemptDAO  attemptDAO  = new AttemptDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int userId = SessionUtil.getUserId(req);
        try {
            req.setAttribute("myQuizzes",  quizDAO.findByCreator(userId));
            req.setAttribute("allAttempts", attemptDAO.findAll());
            req.setAttribute("pageTitle",  "Teacher Dashboard");
            req.getRequestDispatcher("/WEB-INF/views/teacher/dashboard.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
