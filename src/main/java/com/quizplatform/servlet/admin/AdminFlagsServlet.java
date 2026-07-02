package com.quizplatform.servlet.admin;

import com.quizplatform.dao.FlagDAO;
import com.quizplatform.dao.QuestionDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/flags")
public class AdminFlagsServlet extends HttpServlet {

    private final FlagDAO     flagDAO     = new FlagDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("flags",     flagDAO.findAll());
            req.setAttribute("pageTitle", "Flagged Questions");
            req.getRequestDispatcher("/WEB-INF/views/admin/flags.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if ("dismiss".equals(action)) {
                flagDAO.deleteFlag(Integer.parseInt(req.getParameter("flagId")));
            } else if ("unflag".equals(action)) {
                questionDAO.setFlagged(Integer.parseInt(req.getParameter("questionId")), false);
                flagDAO.deleteFlag(Integer.parseInt(req.getParameter("flagId")));
            }
            resp.sendRedirect(req.getContextPath() + "/admin/flags");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
