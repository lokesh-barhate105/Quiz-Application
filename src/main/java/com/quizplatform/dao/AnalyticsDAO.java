package com.quizplatform.dao;

import com.quizplatform.util.DBConnection;

import java.sql.*;
import java.util.*;

/**
 * AnalyticsDAO — all queries needed for the analytics dashboard.
 * Returns raw data as List<Map> so JSP + Chart.js can consume it easily.
 */
public class AnalyticsDAO {

    // ----------------------------------------------------------------
    // SCORE TREND — last N attempts for a user
    // Returns: [{label, score, percentage, quizTitle}]
    // ----------------------------------------------------------------
    public List<Map<String, Object>> getScoreTrend(int userId, int limit) throws SQLException {
        String sql = """
            SELECT qa.score, qa.total_q, qa.submitted_at, qz.title
            FROM quiz_attempts qa
            JOIN quizzes qz ON qa.quiz_id = qz.id
            WHERE qa.user_id = ? AND qa.status = 'submitted'
            ORDER BY qa.submitted_at ASC
            LIMIT ?
            """;
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                int score   = rs.getInt("score");
                int totalQ  = rs.getInt("total_q");
                int pct     = totalQ > 0 ? (int) Math.round(score * 100.0 / totalQ) : 0;
                row.put("label",      rs.getTimestamp("submitted_at")
                                        .toLocalDateTime()
                                        .toLocalDate().toString());
                row.put("score",      score);
                row.put("totalQ",     totalQ);
                row.put("percentage", pct);
                row.put("quizTitle",  rs.getString("title"));
                list.add(row);
            }
        }
        return list;
    }

    // ----------------------------------------------------------------
    // TOPIC STRENGTH — per-category correct % for a user
    // Returns: [{categoryName, correct, total, percentage}]
    // ----------------------------------------------------------------
    public List<Map<String, Object>> getTopicStrength(int userId) throws SQLException {
        String sql = """
            SELECT c.name AS category_name,
                   SUM(aa.is_correct) AS correct_count,
                   COUNT(aa.id)       AS total_count
            FROM attempt_answers aa
            JOIN questions q  ON aa.question_id = q.id
            JOIN categories c ON q.category_id  = c.id
            JOIN quiz_attempts qa ON aa.attempt_id = qa.id
            WHERE qa.user_id = ? AND qa.status = 'submitted'
            GROUP BY c.id, c.name
            ORDER BY c.name
            """;
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                int correct = rs.getInt("correct_count");
                int total   = rs.getInt("total_count");
                int pct     = total > 0 ? (int) Math.round(correct * 100.0 / total) : 0;
                row.put("categoryName", rs.getString("category_name"));
                row.put("correct",      correct);
                row.put("total",        total);
                row.put("percentage",   pct);
                list.add(row);
            }
        }
        return list;
    }

    // ----------------------------------------------------------------
    // MOST MISSED — top N questions with highest wrong-answer count
    // Returns: [{questionText, categoryName, missCount, totalAttempts}]
    // ----------------------------------------------------------------
    public List<Map<String, Object>> getMostMissed(int userId, int limit) throws SQLException {
        String sql = """
            SELECT q.text AS question_text,
                   c.name AS category_name,
                   COUNT(aa.id) AS miss_count
            FROM attempt_answers aa
            JOIN questions q  ON aa.question_id = q.id
            JOIN categories c ON q.category_id  = c.id
            JOIN quiz_attempts qa ON aa.attempt_id = qa.id
            WHERE qa.user_id = ? AND aa.is_correct = 0 AND qa.status = 'submitted'
            GROUP BY q.id, q.text, c.name
            ORDER BY miss_count DESC
            LIMIT ?
            """;
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("questionText", rs.getString("question_text"));
                row.put("categoryName", rs.getString("category_name"));
                row.put("missCount",    rs.getInt("miss_count"));
                list.add(row);
            }
        }
        return list;
    }

    // ----------------------------------------------------------------
    // LEADERBOARD — top N students by total score
    // Returns: [{rank, name, totalScore, badgeCount}]
    // ----------------------------------------------------------------
    public List<Map<String, Object>> getLeaderboard(int limit) throws SQLException {
        String sql = """
            SELECT id, name, total_score, badge_count
            FROM users
            WHERE role = 'student'
            ORDER BY total_score DESC
            LIMIT ?
            """;
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            int rank = 1;
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("rank",       rank++);
                row.put("name",       rs.getString("name"));
                row.put("totalScore", rs.getInt("total_score"));
                row.put("badgeCount", rs.getInt("badge_count"));
                list.add(row);
            }
        }
        return list;
    }

    // ----------------------------------------------------------------
    // WEEKLY LEADERBOARD — top N by score in last 7 days
    // ----------------------------------------------------------------
    public List<Map<String, Object>> getWeeklyLeaderboard(int limit) throws SQLException {
        String sql = """
            SELECT u.name, SUM(qa.score) AS weekly_score
            FROM quiz_attempts qa
            JOIN users u ON qa.user_id = u.id
            WHERE qa.status = 'submitted'
              AND qa.submitted_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
              AND u.role = 'student'
            GROUP BY u.id, u.name
            ORDER BY weekly_score DESC
            LIMIT ?
            """;
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            int rank = 1;
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("rank",        rank++);
                row.put("name",        rs.getString("name"));
                row.put("weeklyScore", rs.getInt("weekly_score"));
                list.add(row);
            }
        }
        return list;
    }

    // ----------------------------------------------------------------
    // USER SUMMARY STATS — total attempts, avg score, best score
    // ----------------------------------------------------------------
    public Map<String, Object> getUserSummary(int userId) throws SQLException {
        String sql = """
            SELECT COUNT(*)                          AS total_attempts,
                   COALESCE(AVG(score * 100.0 / NULLIF(total_q,0)), 0) AS avg_pct,
                   COALESCE(MAX(score * 100.0 / NULLIF(total_q,0)), 0) AS best_pct,
                   COALESCE(SUM(score), 0)           AS total_score
            FROM quiz_attempts
            WHERE user_id = ? AND status = 'submitted'
            """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            Map<String, Object> row = new LinkedHashMap<>();
            if (rs.next()) {
                row.put("totalAttempts", rs.getInt("total_attempts"));
                row.put("avgPct",        (int) Math.round(rs.getDouble("avg_pct")));
                row.put("bestPct",       (int) Math.round(rs.getDouble("best_pct")));
                row.put("totalScore",    rs.getInt("total_score"));
            }
            return row;
        }
    }
}
