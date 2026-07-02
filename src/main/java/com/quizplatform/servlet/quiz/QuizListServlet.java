package com.quizplatform.servlet.quiz;

import com.quizplatform.dao.CategoryDAO;
import com.quizplatform.dao.QuizDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/quiz/list")
public class QuizListServlet extends HttpServlet {

    private final QuizDAO     quizDAO     = new QuizDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String catParam  = req.getParameter("category");
            String diffParam = req.getParameter("difficulty");

            Object quizzes;
            if (catParam != null && !catParam.isEmpty()) {
                quizzes = quizDAO.findByCategory(Integer.parseInt(catParam));
            } else if (diffParam != null && !diffParam.isEmpty()) {
                quizzes = quizDAO.findByDifficulty(Integer.parseInt(diffParam));
            } else {
                quizzes = quizDAO.findAllActive();
            }

            req.setAttribute("quizzes",    quizzes);
            req.setAttribute("categories", categoryDAO.findAll());
            req.setAttribute("selCat",     catParam);
            req.setAttribute("selDiff",    diffParam);
            req.setAttribute("pageTitle",  "Browse Quizzes");
            req.getRequestDispatcher("/WEB-INF/views/quiz/quiz-list.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
