package com.quizplatform.servlet.admin;

import com.quizplatform.dao.CategoryDAO;
import com.quizplatform.dao.QuizDAO;
import com.quizplatform.model.Quiz;
import com.quizplatform.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.time.LocalDate;

@WebServlet("/admin/quizzes")
public class AdminQuizServlet extends HttpServlet {

    private final QuizDAO     quizDAO     = new QuizDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String action = req.getParameter("action");

            if ("edit".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                req.setAttribute("quiz",       quizDAO.findById(id));
                req.setAttribute("categories", categoryDAO.findAll());
                req.setAttribute("editMode",   true);
                req.setAttribute("pageTitle",  "Edit Quiz");
                req.getRequestDispatcher("/WEB-INF/views/admin/quiz-form.jsp").forward(req, resp);

            } else if ("new".equals(action)) {
                req.setAttribute("categories", categoryDAO.findAll());
                req.setAttribute("editMode",   false);
                req.setAttribute("pageTitle",  "Create Quiz");
                req.getRequestDispatcher("/WEB-INF/views/admin/quiz-form.jsp").forward(req, resp);

            } else {
                req.setAttribute("quizzes",   quizDAO.findAll());
                req.setAttribute("pageTitle", "Manage Quizzes");
                req.getRequestDispatcher("/WEB-INF/views/admin/quizzes.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            switch (action) {
                case "create" -> {
                    Quiz q = buildFromRequest(req);
                    quizDAO.insert(q);
                    req.getSession().setAttribute("flashSuccess", "Quiz created.");
                }
                case "update" -> {
                    int id = Integer.parseInt(req.getParameter("id"));
                    Quiz q = buildFromRequest(req);
                    q.setId(id);
                    quizDAO.update(q);
                    req.getSession().setAttribute("flashSuccess", "Quiz updated.");
                }
                case "delete" -> {
                    quizDAO.delete(Integer.parseInt(req.getParameter("id")));
                    req.getSession().setAttribute("flashSuccess", "Quiz deleted.");
                }
            }
            resp.sendRedirect(req.getContextPath() + "/admin/quizzes");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private Quiz buildFromRequest(HttpServletRequest req) {
        Quiz q = new Quiz();
        q.setTitle(req.getParameter("title"));
        q.setDescription(req.getParameter("description"));
        q.setCategoryId(Integer.parseInt(req.getParameter("categoryId")));
        q.setCreatedBy(SessionUtil.getUserId(req));
        q.setTimeLimitSec(Integer.parseInt(req.getParameter("timeLimitSec")));
        q.setDifficulty(Integer.parseInt(req.getParameter("difficulty")));
        q.setDaily("on".equals(req.getParameter("isDaily")));
        q.setActive("on".equals(req.getParameter("isActive")));
        String sched = req.getParameter("scheduledDate");
        if (sched != null && !sched.isBlank()) q.setScheduledDate(LocalDate.parse(sched));
        return q;
    }
}
