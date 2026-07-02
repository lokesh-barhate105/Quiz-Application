package com.quizplatform.dao;

import com.quizplatform.model.*;
import com.quizplatform.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Question operations.
 */
public class QuestionDAO {

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    public int insert(Question q) throws SQLException {
        String sql = "INSERT INTO questions (quiz_id, category_id, type, text, " +
                     "option_a, option_b, option_c, option_d, correct_option, " +
                     "difficulty, explanation) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, q.getQuizId());
            ps.setInt(2, q.getCategoryId());
            ps.setString(3, q.getType().name());
            ps.setString(4, q.getText());

            if (q instanceof MCQQuestion mcq) {
                ps.setString(5, mcq.getOptionA());
                ps.setString(6, mcq.getOptionB());
                ps.setString(7, mcq.getOptionC());
                ps.setString(8, mcq.getOptionD());
            } else {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
            }

            ps.setString(9, q.getCorrectOption());
            ps.setInt(10, q.getDifficulty());
            ps.setString(11, q.getExplanation());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    /**
     * Bulk insert — used by CSV import.
     */
    public void bulkInsert(List<Question> questions) throws SQLException {
        String sql = "INSERT INTO questions (quiz_id, category_id, type, text, " +
                     "option_a, option_b, option_c, option_d, correct_option, " +
                     "difficulty, explanation) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            con.setAutoCommit(false);
            for (Question q : questions) {
                ps.setInt(1, q.getQuizId());
                ps.setInt(2, q.getCategoryId());
                ps.setString(3, q.getType().name());
                ps.setString(4, q.getText());

                if (q instanceof MCQQuestion mcq) {
                    ps.setString(5, mcq.getOptionA());
                    ps.setString(6, mcq.getOptionB());
                    ps.setString(7, mcq.getOptionC());
                    ps.setString(8, mcq.getOptionD());
                } else {
                    ps.setNull(5, Types.VARCHAR);
                    ps.setNull(6, Types.VARCHAR);
                    ps.setNull(7, Types.VARCHAR);
                    ps.setNull(8, Types.VARCHAR);
                }

                ps.setString(9, q.getCorrectOption());
                ps.setInt(10, q.getDifficulty());
                ps.setString(11, q.getExplanation());
                ps.addBatch();
            }
            ps.executeBatch();
            con.commit();
        }
    }

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    public Question findById(int id) throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name FROM questions q " +
                     "JOIN categories c ON q.category_id = c.id WHERE q.id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    /**
     * All questions for a quiz — used when starting a quiz attempt.
     */
    public List<Question> findByQuiz(int quizId) throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name FROM questions q " +
                     "JOIN categories c ON q.category_id = c.id " +
                     "WHERE q.quiz_id = ? ORDER BY q.id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quizId);
            return mapList(ps.executeQuery());
        }
    }

    /**
     * Questions filtered by difficulty — used for adaptive difficulty.
     */
    public List<Question> findByQuizAndDifficulty(int quizId, int difficulty) throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name FROM questions q " +
                     "JOIN categories c ON q.category_id = c.id " +
                     "WHERE q.quiz_id = ? AND q.difficulty = ? ORDER BY q.id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quizId);
            ps.setInt(2, difficulty);
            return mapList(ps.executeQuery());
        }
    }

    /**
     * All questions — for admin panel.
     */
    public List<Question> findAll() throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name FROM questions q " +
                     "JOIN categories c ON q.category_id = c.id ORDER BY q.created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return mapList(ps.executeQuery());
        }
    }

    /**
     * Flagged questions — for admin/teacher review.
     */
    public List<Question> findFlagged() throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name FROM questions q " +
                     "JOIN categories c ON q.category_id = c.id " +
                     "WHERE q.flagged = 1 ORDER BY q.created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return mapList(ps.executeQuery());
        }
    }

    /**
     * Most missed questions — for analytics dashboard.
     * Returns questions with the highest wrong-answer count.
     */
    public List<Question> findMostMissed(int limit) throws SQLException {
        String sql = "SELECT q.*, c.name AS category_name, " +
                     "COUNT(aa.id) AS miss_count " +
                     "FROM questions q " +
                     "JOIN categories c ON q.category_id = c.id " +
                     "JOIN attempt_answers aa ON aa.question_id = q.id " +
                     "WHERE aa.is_correct = 0 " +
                     "GROUP BY q.id ORDER BY miss_count DESC LIMIT ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            return mapList(ps.executeQuery());
        }
    }

    // ----------------------------------------------------------------
    // UPDATE
    // ----------------------------------------------------------------

    public void update(Question q) throws SQLException {
        String sql = "UPDATE questions SET quiz_id=?, category_id=?, type=?, text=?, " +
                     "option_a=?, option_b=?, option_c=?, option_d=?, correct_option=?, " +
                     "difficulty=?, explanation=? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, q.getQuizId());
            ps.setInt(2, q.getCategoryId());
            ps.setString(3, q.getType().name());
            ps.setString(4, q.getText());

            if (q instanceof MCQQuestion mcq) {
                ps.setString(5, mcq.getOptionA());
                ps.setString(6, mcq.getOptionB());
                ps.setString(7, mcq.getOptionC());
                ps.setString(8, mcq.getOptionD());
            } else {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
            }

            ps.setString(9, q.getCorrectOption());
            ps.setInt(10, q.getDifficulty());
            ps.setString(11, q.getExplanation());
            ps.setInt(12, q.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Toggles the flagged status of a question.
     */
    public void setFlagged(int questionId, boolean flagged) throws SQLException {
        String sql = "UPDATE questions SET flagged = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, flagged);
            ps.setInt(2, questionId);
            ps.executeUpdate();
        }
    }

    /**
     * Updates explanation only — used by teacher.
     */
    public void updateExplanation(int questionId, String explanation) throws SQLException {
        String sql = "UPDATE questions SET explanation = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, explanation);
            ps.setInt(2, questionId);
            ps.executeUpdate();
        }
    }

    // ----------------------------------------------------------------
    // DELETE
    // ----------------------------------------------------------------

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM questions WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ----------------------------------------------------------------
    // MAPPER
    // ----------------------------------------------------------------

    private List<Question> mapList(ResultSet rs) throws SQLException {
        List<Question> list = new ArrayList<>();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    private Question mapRow(ResultSet rs) throws SQLException {
        String typeStr = rs.getString("type");
        Question q = QuestionFactory.create(typeStr);

        q.setId(rs.getInt("id"));
        q.setQuizId(rs.getInt("quiz_id"));
        q.setCategoryId(rs.getInt("category_id"));
        q.setCategoryName(rs.getString("category_name"));
        q.setText(rs.getString("text"));
        q.setCorrectOption(rs.getString("correct_option"));
        q.setDifficulty(rs.getInt("difficulty"));
        q.setExplanation(rs.getString("explanation"));
        q.setFlagged(rs.getBoolean("flagged"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) q.setCreatedAt(createdAt.toLocalDateTime());

        if (q instanceof MCQQuestion mcq) {
            mcq.setOptionA(rs.getString("option_a"));
            mcq.setOptionB(rs.getString("option_b"));
            mcq.setOptionC(rs.getString("option_c"));
            mcq.setOptionD(rs.getString("option_d"));
        }

        return q;
    }
}
