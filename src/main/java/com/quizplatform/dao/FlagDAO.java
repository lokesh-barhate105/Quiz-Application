package com.quizplatform.dao;

import com.quizplatform.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO for question flag (error report) operations.
 */
public class FlagDAO {

    /**
     * Flags a question. Uses INSERT IGNORE so duplicate flags are silently skipped.
     */
    public void flagQuestion(int questionId, int userId, String reason) throws SQLException {
        String sql = "INSERT IGNORE INTO question_flags (question_id, user_id, reason) VALUES (?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            ps.setInt(2, userId);
            ps.setString(3, reason);
            ps.executeUpdate();
        }
    }

    public boolean isFlaggedByUser(int questionId, int userId) throws SQLException {
        String sql = "SELECT id FROM question_flags WHERE question_id = ? AND user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            ps.setInt(2, userId);
            return ps.executeQuery().next();
        }
    }

    /**
     * All flags — for admin review panel.
     */
    public List<Map<String, Object>> findAll() throws SQLException {
        String sql = "SELECT qf.id, qf.reason, qf.created_at, " +
                     "u.name AS user_name, q.text AS question_text, q.id AS question_id " +
                     "FROM question_flags qf " +
                     "JOIN users u ON qf.user_id = u.id " +
                     "JOIN questions q ON qf.question_id = q.id " +
                     "ORDER BY qf.created_at DESC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id",           rs.getInt("id"));
                row.put("reason",       rs.getString("reason"));
                row.put("createdAt",    rs.getTimestamp("created_at"));
                row.put("userName",     rs.getString("user_name"));
                row.put("questionText", rs.getString("question_text"));
                row.put("questionId",   rs.getInt("question_id"));
                list.add(row);
            }
        }
        return list;
    }

    public void deleteFlag(int flagId) throws SQLException {
        String sql = "DELETE FROM question_flags WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, flagId);
            ps.executeUpdate();
        }
    }
}
