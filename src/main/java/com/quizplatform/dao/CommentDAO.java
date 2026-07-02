package com.quizplatform.dao;

import com.quizplatform.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO for question comments/notes.
 */
public class CommentDAO {

    public void addComment(int questionId, int userId, String comment) throws SQLException {
        String sql = "INSERT INTO question_comments (question_id, user_id, comment) VALUES (?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            ps.setInt(2, userId);
            ps.setString(3, comment);
            ps.executeUpdate();
        }
    }

    /**
     * Returns comments for a question as a list of maps (for easy JSP use).
     * Each map has: id, user_name, comment, created_at
     */
    public List<Map<String, Object>> findByQuestion(int questionId) throws SQLException {
        String sql = "SELECT qc.id, u.name AS user_name, qc.comment, qc.created_at " +
                     "FROM question_comments qc " +
                     "JOIN users u ON qc.user_id = u.id " +
                     "WHERE qc.question_id = ? ORDER BY qc.created_at ASC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id",         rs.getInt("id"));
                row.put("userName",   rs.getString("user_name"));
                row.put("comment",    rs.getString("comment"));
                row.put("createdAt",  rs.getTimestamp("created_at"));
                list.add(row);
            }
        }
        return list;
    }

    public void deleteComment(int commentId) throws SQLException {
        String sql = "DELETE FROM question_comments WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, commentId);
            ps.executeUpdate();
        }
    }
}
