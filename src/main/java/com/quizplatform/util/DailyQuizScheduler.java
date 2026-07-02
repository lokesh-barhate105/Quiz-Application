package com.quizplatform.util;

import com.quizplatform.dao.QuizDAO;
import com.quizplatform.model.Quiz;
import com.quizplatform.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.logging.Logger;

/**
 * DailyQuizScheduler — picks a quiz to be the daily challenge for today.
 *
 * Logic:
 *  1. Check if a daily quiz is already scheduled for today → skip
 *  2. Pick a random active non-daily quiz that hasn't been daily recently
 *  3. Mark it as daily with today's scheduled_date
 *
 * Call this from a servlet context listener on app startup,
 * or trigger manually from the admin panel.
 */
public class DailyQuizScheduler {

    private static final Logger log = Logger.getLogger(DailyQuizScheduler.class.getName());

    private DailyQuizScheduler() {}

    /**
     * Schedules today's daily quiz if one isn't already set.
     * @return true if a new daily was scheduled, false if already exists
     */
    public static boolean scheduleIfNeeded() {
        try (Connection con = DBConnection.getConnection()) {

            // 1. Check if today already has a daily quiz
            String checkSql = "SELECT id FROM quizzes " +
                              "WHERE is_daily = 1 AND scheduled_date = CURDATE() AND is_active = 1";
            try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                if (ps.executeQuery().next()) {
                    log.info("Daily quiz already scheduled for today.");
                    return false;
                }
            }

            // 2. Pick a random active quiz not used as daily in last 7 days
            String pickSql = """
                SELECT id FROM quizzes
                WHERE is_active = 1
                  AND (is_daily = 0 OR scheduled_date < DATE_SUB(CURDATE(), INTERVAL 7 DAY))
                ORDER BY RAND()
                LIMIT 1
                """;
            int quizId = -1;
            try (PreparedStatement ps = con.prepareStatement(pickSql)) {
                ResultSet rs = ps.executeQuery();
                if (rs.next()) quizId = rs.getInt("id");
            }

            if (quizId == -1) {
                log.warning("No eligible quiz found for daily challenge.");
                return false;
            }

            // 3. Mark it as today's daily
            String updateSql = "UPDATE quizzes SET is_daily = 1, scheduled_date = CURDATE() " +
                               "WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setInt(1, quizId);
                ps.executeUpdate();
            }

            log.info("Daily quiz scheduled: quizId=" + quizId + " for " + LocalDate.now());
            return true;

        } catch (Exception e) {
            log.severe("DailyQuizScheduler error: " + e.getMessage());
            return false;
        }
    }
}
