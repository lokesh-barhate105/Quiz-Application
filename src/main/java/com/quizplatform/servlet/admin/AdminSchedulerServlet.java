package com.quizplatform.servlet.admin;

import com.quizplatform.util.DailyQuizScheduler;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * AdminSchedulerServlet — manually triggers daily quiz scheduling.
 * Accessible from the admin dashboard.
 */
@WebServlet("/admin/schedule-daily")
public class AdminSchedulerServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        boolean scheduled = DailyQuizScheduler.scheduleIfNeeded();
        String msg = scheduled
                ? "Daily quiz scheduled successfully for today."
                : "A daily quiz is already scheduled for today.";

        req.getSession().setAttribute("flashSuccess", msg);
        resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
    }
}
