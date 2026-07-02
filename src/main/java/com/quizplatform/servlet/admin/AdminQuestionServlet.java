package com.quizplatform.servlet.admin;

import com.quizplatform.dao.CategoryDAO;
import com.quizplatform.dao.QuestionDAO;
import com.quizplatform.dao.QuizDAO;
import com.quizplatform.model.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/questions")
public class AdminQuestionServlet extends HttpServlet {

    private final QuestionDAO questionDAO = new QuestionDAO();
    private final QuizDAO     quizDAO     = new QuizDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    // ── LIST ──────────────────────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String action = req.getParameter("action");

            if ("edit".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                req.setAttribute("question",  questionDAO.findById(id));
                req.setAttribute("quizzes",   quizDAO.findAll());
                req.setAttribute("categories",categoryDAO.findAll());
                req.setAttribute("editMode",  true);
                req.setAttribute("pageTitle", "Edit Question");
                req.getRequestDispatcher("/WEB-INF/views/admin/question-form.jsp")
                   .forward(req, resp);

            } else if ("new".equals(action)) {
                req.setAttribute("quizzes",    quizDAO.findAll());
                req.setAttribute("categories", categoryDAO.findAll());
                req.setAttribute("editMode",   false);
                req.setAttribute("pageTitle",  "Add Question");
                req.getRequestDispatcher("/WEB-INF/views/admin/question-form.jsp")
                   .forward(req, resp);

            } else {
                req.setAttribute("questions", questionDAO.findAll());
                req.setAttribute("pageTitle", "Manage Questions");
                req.getRequestDispatcher("/WEB-INF/views/admin/questions.jsp")
                   .forward(req, resp);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // ── CREATE / UPDATE / DELETE ──────────────────────────────
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            switch (action) {
                case "create" -> {
                    Question q = buildFromRequest(req);
                    questionDAO.insert(q);
                    req.getSession().setAttribute("flashSuccess", "Question created.");
                }
                case "update" -> {
                    int id = Integer.parseInt(req.getParameter("id"));
                    Question q = buildFromRequest(req);
                    q.setId(id);
                    questionDAO.update(q);
                    req.getSession().setAttribute("flashSuccess", "Question updated.");
                }
                case "delete" -> {
                    int id = Integer.parseInt(req.getParameter("id"));
                    questionDAO.delete(id);
                    req.getSession().setAttribute("flashSuccess", "Question deleted.");
                }
                case "unflag" -> {
                    int id = Integer.parseInt(req.getParameter("id"));
                    questionDAO.setFlagged(id, false);
                }
            }
            resp.sendRedirect(req.getContextPath() + "/admin/questions");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // ── Helper: build Question from form params ───────────────
    private Question buildFromRequest(HttpServletRequest req) {
        String typeStr = req.getParameter("type");
        Question q = QuestionFactory.create(typeStr);

        q.setQuizId(Integer.parseInt(req.getParameter("quizId")));
        q.setCategoryId(Integer.parseInt(req.getParameter("categoryId")));
        q.setText(req.getParameter("text"));
        q.setCorrectOption(req.getParameter("correctOption"));
        q.setDifficulty(Integer.parseInt(req.getParameter("difficulty")));
        q.setExplanation(req.getParameter("explanation"));

        if (q instanceof MCQQuestion mcq) {
            mcq.setOptionA(req.getParameter("optionA"));
            mcq.setOptionB(req.getParameter("optionB"));
            mcq.setOptionC(req.getParameter("optionC"));
            mcq.setOptionD(req.getParameter("optionD"));
        }
        return q;
    }
}
