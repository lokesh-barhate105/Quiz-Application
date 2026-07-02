package com.quizplatform.dao;

import com.quizplatform.model.Quiz;
import com.quizplatform.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Quiz operations.
 */
public class QuizDAO {

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    public int insert(Quiz quiz) throws SQLException {
        String sql = "INSERT INTO quizzes (title, description, category_id, created_by, " +
                     "time_limit_sec, difficulty, is_daily, scheduled_date, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, quiz.getTitle());
            ps.setString(2, quiz.getDescription());
            ps.setInt(3, quiz.getCategoryId());
            ps.setInt(4, quiz.getCreatedBy());
            ps.setInt(5, quiz.getTimeLimitSec());
            ps.setInt(6, quiz.getDifficulty());
            ps.setBoolean(7, quiz.isDaily());
            ps.setObject(8, quiz.getScheduledDate());
            ps.setBoolean(9, quiz.isActive());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    public Quiz findById(int id) throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name, u.name AS created_by_name " +
                     "FROM quizzes q " +
                     "JOIN categories c ON q.category_id = c.id " +
                     "JOIN users u ON q.created_by = u.id " +
                     "WHERE q.id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    /**
     * All active quizzes — for student quiz list page.
     */
    public List<Quiz> findAllActive() throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name, u.name AS created_by_name " +
                     "FROM quizzes q " +
                     "JOIN categories c ON q.category_id = c.id " +
                     "JOIN users u ON q.created_by = u.id " +
                     "WHERE q.is_active = 1 AND q.is_daily = 0 " +
                     "ORDER BY q.created_at DESC";
        return queryList(sql);
    }

    /**
     * All quizzes — for admin panel.
     */
    public List<Quiz> findAll() throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name, u.name AS created_by_name " +
                     "FROM quizzes q " +
                     "JOIN categories c ON q.category_id = c.id " +
                     "JOIN users u ON q.created_by = u.id " +
                     "ORDER BY q.created_at DESC";
        return queryList(sql);
    }

    /**
     * Filter by category.
     */
    public List<Quiz> findByCategory(int categoryId) throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name, u.name AS created_by_name " +
                     "FROM quizzes q " +
                     "JOIN categories c ON q.category_id = c.id " +
                     "JOIN users u ON q.created_by = u.id " +
                     "WHERE q.category_id = ? AND q.is_active = 1 AND q.is_daily = 0 " +
                     "ORDER BY q.created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            return mapList(ps.executeQuery());
        }
    }

    /**
     * Filter by difficulty.
     */
    public List<Quiz> findByDifficulty(int difficulty) throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name, u.name AS created_by_name " +
                     "FROM quizzes q " +
                     "JOIN categories c ON q.category_id = c.id " +
                     "JOIN users u ON q.created_by = u.id " +
                     "WHERE q.difficulty = ? AND q.is_active = 1 AND q.is_daily = 0 " +
                     "ORDER BY q.created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, difficulty);
            return mapList(ps.executeQuery());
        }
    }

    /**
     * Returns today's daily challenge quiz, or null if none scheduled.
     */
    public Quiz findDailyQuiz() throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name, u.name AS created_by_name " +
                     "FROM quizzes q " +
                     "JOIN categories c ON q.category_id = c.id " +
                     "JOIN users u ON q.created_by = u.id " +
                     "WHERE q.is_daily = 1 AND q.scheduled_date = CURDATE() AND q.is_active = 1 " +
                     "LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    /**
     * Quizzes created by a specific teacher.
     */
    public List<Quiz> findByCreator(int userId) throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name, u.name AS created_by_name " +
                     "FROM quizzes q " +
                     "JOIN categories c ON q.category_id = c.id " +
                     "JOIN users u ON q.created_by = u.id " +
                     "WHERE q.created_by = ? ORDER BY q.created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return mapList(ps.executeQuery());
        }
    }

    // ----------------------------------------------------------------
    // UPDATE
    // ----------------------------------------------------------------

    public void update(Quiz quiz) throws SQLException {
        String sql = "UPDATE quizzes SET title=?, description=?, category_id=?, " +
                     "time_limit_sec=?, difficulty=?, is_daily=?, scheduled_date=?, is_active=? " +
                     "WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, quiz.getTitle());
            ps.setString(2, quiz.getDescription());
            ps.setInt(3, quiz.getCategoryId());
            ps.setInt(4, quiz.getTimeLimitSec());
            ps.setInt(5, quiz.getDifficulty());
            ps.setBoolean(6, quiz.isDaily());
            ps.setObject(7, quiz.getScheduledDate());
            ps.setBoolean(8, quiz.isActive());
            ps.setInt(9, quiz.getId());
            ps.executeUpdate();
        }
    }

    // ----------------------------------------------------------------
    // DELETE
    // ----------------------------------------------------------------

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM quizzes WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ----------------------------------------------------------------
    // HELPERS
    // ----------------------------------------------------------------

    private List<Quiz> queryList(String sql) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return mapList(ps.executeQuery());
        }
    }

    private List<Quiz> mapList(ResultSet rs) throws SQLException {
        List<Quiz> list = new ArrayList<>();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    private Quiz mapRow(ResultSet rs) throws SQLException {
        Quiz q = new Quiz();
        q.setId(rs.getInt("id"));
        q.setTitle(rs.getString("title"));
        q.setDescription(rs.getString("description"));
        q.setCategoryId(rs.getInt("category_id"));
        q.setCategoryName(rs.getString("category_name"));
        q.setCreatedBy(rs.getInt("created_by"));
        q.setCreatedByName(rs.getString("created_by_name"));
        q.setTimeLimitSec(rs.getInt("time_limit_sec"));
        q.setDifficulty(rs.getInt("difficulty"));
        q.setDaily(rs.getBoolean("is_daily"));
        q.setActive(rs.getBoolean("is_active"));

        Date scheduled = rs.getDate("scheduled_date");
        if (scheduled != null) q.setScheduledDate(scheduled.toLocalDate());

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) q.setCreatedAt(createdAt.toLocalDateTime());

        return q;
    }
}
