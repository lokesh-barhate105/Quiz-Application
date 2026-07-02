package com.quizplatform.dao;

import com.quizplatform.model.Badge;
import com.quizplatform.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Badge operations.
 */
public class BadgeDAO {

    /**
     * All badges — used to show full badge list on profile.
     */
    public List<Badge> findAll() throws SQLException {
        String sql = "SELECT * FROM badges ORDER BY id";
        List<Badge> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /**
     * Badges earned by a specific user — with earned_at timestamp.
     */
    public List<Badge> findByUser(int userId) throws SQLException {
        String sql = "SELECT b.*, ub.earned_at FROM badges b " +
                     "JOIN user_badges ub ON b.id = ub.badge_id " +
                     "WHERE ub.user_id = ? ORDER BY ub.earned_at DESC";
        List<Badge> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Badge b = mapRow(rs);
                Timestamp earnedAt = rs.getTimestamp("earned_at");
                if (earnedAt != null) b.setEarnedAt(earnedAt.toLocalDateTime());
                list.add(b);
            }
        }
        return list;
    }

    /**
     * Checks if a user already has a specific badge.
     */
    public boolean userHasBadge(int userId, int badgeId) throws SQLException {
        String sql = "SELECT id FROM user_badges WHERE user_id = ? AND badge_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, badgeId);
            return ps.executeQuery().next();
        }
    }

    /**
     * Awards a badge to a user (ignores if already awarded).
     */
    public void awardBadge(int userId, int badgeId) throws SQLException {
        String sql = "INSERT IGNORE INTO user_badges (user_id, badge_id) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, badgeId);
            ps.executeUpdate();
        }
    }

    public Badge findByName(String name) throws SQLException {
        String sql = "SELECT * FROM badges WHERE name = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    private Badge mapRow(ResultSet rs) throws SQLException {
        return new Badge(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getString("icon")
        );
    }
}
