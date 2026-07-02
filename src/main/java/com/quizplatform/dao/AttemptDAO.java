package com.quizplatform.dao;

import com.quizplatform.model.AttemptAnswer;
import com.quizplatform.model.QuizAttempt;
import com.quizplatform.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for quiz attempts and answers.
 */
public class AttemptDAO {

    // ----------------------------------------------------------------
    // ATTEMPT — CREATE
    // ----------------------------------------------------------------

    /**
     * Starts a new attempt. Returns the generated attempt ID.
     */
    public int startAttempt(int userId, int quizId, int totalQ) throws SQLException {
        String sql = "INSERT INTO quiz_attempts (user_id, quiz_id, total_q, status) " +
                     "VALUES (?, ?, ?, 'in_progress')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, userId);
            ps.setInt(2, quizId);
            ps.setInt(3, totalQ);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    // ----------------------------------------------------------------
    // ATTEMPT — READ
    // ----------------------------------------------------------------

    public QuizAttempt findById(int id) throws SQLException {
        String sql = "SELECT qa.*, u.name AS user_name, q.title AS quiz_title " +
                     "FROM quiz_attempts qa " +
                     "JOIN users u ON qa.user_id = u.id " +
                     "JOIN quizzes q ON qa.quiz_id = q.id " +
                     "WHERE qa.id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapAttemptRow(rs) : null;
        }
    }

    /**
     * All attempts by a user — for attempt history page.
     */
    public List<QuizAttempt> findByUser(int userId) throws SQLException {
        String sql = "SELECT qa.*, u.name AS user_name, q.title AS quiz_title " +
                     "FROM quiz_attempts qa " +
                     "JOIN users u ON qa.user_id = u.id " +
                     "JOIN quizzes q ON qa.quiz_id = q.id " +
                     "WHERE qa.user_id = ? AND qa.status != 'in_progress' " +
                     "ORDER BY qa.submitted_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return mapAttemptList(ps.executeQuery());
        }
    }

    /**
     * All attempts — for admin panel.
     */
    public List<QuizAttempt> findAll() throws SQLException {
        String sql = "SELECT qa.*, u.name AS user_name, q.title AS quiz_title " +
                     "FROM quiz_attempts qa " +
                     "JOIN users u ON qa.user_id = u.id " +
                     "JOIN quizzes q ON qa.quiz_id = q.id " +
                     "WHERE qa.status != 'in_progress' " +
                     "ORDER BY qa.submitted_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return mapAttemptList(ps.executeQuery());
        }
    }

    /**
     * Checks if user already completed today's daily quiz.
     */
    public boolean hasCompletedDailyToday(int userId, int quizId) throws SQLException {
        String sql = "SELECT id FROM quiz_attempts " +
                     "WHERE user_id = ? AND quiz_id = ? " +
                     "AND DATE(started_at) = CURDATE() AND status = 'submitted'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, quizId);
            return ps.executeQuery().next();
        }
    }

    /**
     * Score trend for a user — returns last N submitted attempts.
     * Used for Chart.js line chart on analytics dashboard.
     */
    public List<QuizAttempt> getScoreTrend(int userId, int limit) throws SQLException {
        String sql = "SELECT qa.*, u.name AS user_name, q.title AS quiz_title " +
                     "FROM quiz_attempts qa " +
                     "JOIN users u ON qa.user_id = u.id " +
                     "JOIN quizzes q ON qa.quiz_id = q.id " +
                     "WHERE qa.user_id = ? AND qa.status = 'submitted' " +
                     "ORDER BY qa.submitted_at DESC LIMIT ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            return mapAttemptList(ps.executeQuery());
        }
    }

    // ----------------------------------------------------------------
    // ATTEMPT — UPDATE (submit)
    // ----------------------------------------------------------------

    /**
     * Submits an attempt — sets score, status, submitted_at.
     */
    public void submitAttempt(int attemptId, int score, String status) throws SQLException {
        String sql = "UPDATE quiz_attempts SET score = ?, status = ?, submitted_at = NOW() " +
                     "WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, score);
            ps.setString(2, status);
            ps.setInt(3, attemptId);
            ps.executeUpdate();
        }
    }

    // ----------------------------------------------------------------
    // ANSWERS — CREATE
    // ----------------------------------------------------------------

    /**
     * Saves all answers for an attempt in a single batch.
     */
    public void saveAnswers(List<AttemptAnswer> answers) throws SQLException {
        String sql = "INSERT INTO attempt_answers " +
                     "(attempt_id, question_id, chosen_option, is_correct, hint_used, time_taken_sec) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            con.setAutoCommit(false);
            for (AttemptAnswer a : answers) {
                ps.setInt(1, a.getAttemptId());
                ps.setInt(2, a.getQuestionId());
                ps.setString(3, a.getChosenOption());
                ps.setBoolean(4, a.isCorrect());
                ps.setBoolean(5, a.isHintUsed());
                ps.setInt(6, a.getTimeTakenSec());
                ps.addBatch();
            }
            ps.executeBatch();
            con.commit();
        }
    }

    // ----------------------------------------------------------------
    // ANSWERS — READ
    // ----------------------------------------------------------------

    /**
     * All answers for an attempt — used on review page.
     */
    public List<AttemptAnswer> findAnswersByAttempt(int attemptId) throws SQLException {
        String sql = "SELECT aa.*, q.text AS question_text, " +
                     "q.correct_option, q.explanation " +
                     "FROM attempt_answers aa " +
                     "JOIN questions q ON aa.question_id = q.id " +
                     "WHERE aa.attempt_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, attemptId);
            return mapAnswerList(ps.executeQuery());
        }
    }

    /**
     * Only wrong answers for an attempt — used for "retry wrong questions".
     */
    public List<AttemptAnswer> findWrongAnswers(int attemptId) throws SQLException {
        String sql = "SELECT aa.*, q.text AS question_text, " +
                     "q.correct_option, q.explanation " +
                     "FROM attempt_answers aa " +
                     "JOIN questions q ON aa.question_id = q.id " +
                     "WHERE aa.attempt_id = ? AND aa.is_correct = 0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, attemptId);
            return mapAnswerList(ps.executeQuery());
        }
    }

    // ----------------------------------------------------------------
    // MAPPERS
    // ----------------------------------------------------------------

    private List<QuizAttempt> mapAttemptList(ResultSet rs) throws SQLException {
        List<QuizAttempt> list = new ArrayList<>();
        while (rs.next()) list.add(mapAttemptRow(rs));
        return list;
    }

    private QuizAttempt mapAttemptRow(ResultSet rs) throws SQLException {
        QuizAttempt a = new QuizAttempt();
        a.setId(rs.getInt("id"));
        a.setUserId(rs.getInt("user_id"));
        a.setUserName(rs.getString("user_name"));
        a.setQuizId(rs.getInt("quiz_id"));
        a.setQuizTitle(rs.getString("quiz_title"));
        a.setScore(rs.getInt("score"));
        a.setTotalQ(rs.getInt("total_q"));
        a.setStatus(QuizAttempt.Status.valueOf(rs.getString("status")));

        Timestamp startedAt = rs.getTimestamp("started_at");
        if (startedAt != null) a.setStartedAt(startedAt.toLocalDateTime());

        Timestamp submittedAt = rs.getTimestamp("submitted_at");
        if (submittedAt != null) a.setSubmittedAt(submittedAt.toLocalDateTime());

        return a;
    }

    private List<AttemptAnswer> mapAnswerList(ResultSet rs) throws SQLException {
        List<AttemptAnswer> list = new ArrayList<>();
        while (rs.next()) {
            AttemptAnswer a = new AttemptAnswer();
            a.setId(rs.getInt("id"));
            a.setAttemptId(rs.getInt("attempt_id"));
            a.setQuestionId(rs.getInt("question_id"));
            a.setQuestionText(rs.getString("question_text"));
            a.setCorrectOption(rs.getString("correct_option"));
            a.setExplanation(rs.getString("explanation"));
            a.setChosenOption(rs.getString("chosen_option"));
            a.setCorrect(rs.getBoolean("is_correct"));
            a.setHintUsed(rs.getBoolean("hint_used"));
            a.setTimeTakenSec(rs.getInt("time_taken_sec"));
            list.add(a);
        }
        return list;
    }
}
