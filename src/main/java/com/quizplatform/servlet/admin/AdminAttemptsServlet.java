package com.quizplatform.servlet.admin;

import com.quizplatform.dao.AttemptDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/attempts")
public class AdminAttemptsServlet extends HttpServlet {

    private final AttemptDAO attemptDAO = new AttemptDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("attempts",  attemptDAO.findAll());
            req.setAttribute("pageTitle", "All Attempts");
            req.getRequestDispatcher("/WEB-INF/views/admin/attempts.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
