package com.quizplatform.servlet.admin;

import com.quizplatform.dao.AttemptDAO;
import com.quizplatform.dao.QuestionDAO;
import com.quizplatform.model.Question;
import com.quizplatform.util.CSVUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/csv")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024)   // 5 MB max
public class AdminCSVServlet extends HttpServlet {

    private final QuestionDAO questionDAO = new QuestionDAO();
    private final AttemptDAO  attemptDAO  = new AttemptDAO();

    // ── Import questions from CSV ─────────────────────────────
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if ("import".equals(action)) {
            Part filePart = req.getPart("csvFile");
            if (filePart == null || filePart.getSize() == 0) {
                req.getSession().setAttribute("flashError", "No file selected.");
                resp.sendRedirect(req.getContextPath() + "/admin/questions");
                return;
            }
            try {
                List<Question> questions = CSVUtil.parseQuestions(filePart.getInputStream());
                questionDAO.bulkInsert(questions);
                req.getSession().setAttribute("flashSuccess",
                        questions.size() + " questions imported successfully.");
            } catch (Exception e) {
                req.getSession().setAttribute("flashError",
                        "Import failed: " + e.getMessage());
            }
            resp.sendRedirect(req.getContextPath() + "/admin/questions");

        } else if ("export".equals(action)) {
            // Export all attempts as CSV download
            try {
                resp.setContentType("text/csv");
                resp.setHeader("Content-Disposition",
                        "attachment; filename=\"quiz_results.csv\"");
                CSVUtil.writeAttempts(attemptDAO.findAll(), resp.getOutputStream());
            } catch (Exception e) {
                throw new ServletException(e);
            }
        }
    }
}
