package com.quizplatform.servlet;

import com.quizplatform.dao.AnalyticsDAO;
import com.quizplatform.dao.AttemptDAO;
import com.quizplatform.util.JsonUtil;
import com.quizplatform.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/analytics")
public class AnalyticsServlet extends HttpServlet {

    private final AnalyticsDAO analyticsDAO = new AnalyticsDAO();
    private final AttemptDAO   attemptDAO   = new AttemptDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int userId = SessionUtil.getUserId(req);

        try {
            // Raw data for charts
            List<Map<String, Object>> scoreTrend    = analyticsDAO.getScoreTrend(userId, 10);
            List<Map<String, Object>> topicStrength = analyticsDAO.getTopicStrength(userId);
            List<Map<String, Object>> mostMissed    = analyticsDAO.getMostMissed(userId, 5);
            List<Map<String, Object>> leaderboard   = analyticsDAO.getLeaderboard(10);
            List<Map<String, Object>> weeklyBoard   = analyticsDAO.getWeeklyLeaderboard(10);
            Map<String, Object>       summary       = analyticsDAO.getUserSummary(userId);

            // Attempt history
            var history = attemptDAO.findByUser(userId);

            // Pass raw data to JSP
            req.setAttribute("summary",       summary);
            req.setAttribute("history",       history);
            req.setAttribute("mostMissed",    mostMissed);
            req.setAttribute("leaderboard",   leaderboard);
            req.setAttribute("weeklyBoard",   weeklyBoard);

            // Serialize chart data to JSON for Chart.js
            req.setAttribute("scoreTrendJson",    JsonUtil.GSON.toJson(scoreTrend));
            req.setAttribute("topicStrengthJson", JsonUtil.GSON.toJson(topicStrength));

            req.setAttribute("pageTitle", "My Analytics");
            req.getRequestDispatcher("/WEB-INF/views/analytics/analytics.jsp")
               .forward(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
