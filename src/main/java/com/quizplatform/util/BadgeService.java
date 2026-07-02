package com.quizplatform.util;

import com.quizplatform.dao.BadgeDAO;
import com.quizplatform.dao.UserDAO;
import com.quizplatform.model.Badge;
import com.quizplatform.model.QuizAttempt;

import java.sql.SQLException;

/**
 * BadgeService — checks conditions and awards badges after each quiz submission.
 *
 * Badge rules:
 *  "First Quiz"    → user's first ever submitted attempt
 *  "Perfect Score" → score == totalQ
 *  "Speed Demon"   → submitted in under 2 minutes
 *  "Daily Champ"   → attempt was on a daily quiz
 */
public class BadgeService {

    private final BadgeDAO badgeDAO = new BadgeDAO();
    private final UserDAO  userDAO  = new UserDAO();

    /**
     * Evaluates and awards all applicable badges for a completed attempt.
     *
     * @param attempt        the just-submitted attempt
     * @param isFirstAttempt true if this is the user's very first quiz
     * @param isDailyQuiz    true if the quiz is a daily challenge
     * @param timeTakenSec   total seconds from start to submit
     * @param hasStreak5     true if user got 5+ consecutive correct answers
     */
    public void evaluateAndAward(QuizAttempt attempt, boolean isFirstAttempt,
                                 boolean isDailyQuiz, long timeTakenSec,
                                 boolean hasStreak5) {
        try {
            int userId = attempt.getUserId();

            if (isFirstAttempt) {
                award(userId, "First Quiz");
            }

            if (attempt.getScore() == attempt.getTotalQ() && attempt.getTotalQ() > 0) {
                award(userId, "Perfect Score");
            }

            if (timeTakenSec > 0 && timeTakenSec < 120) {
                award(userId, "Speed Demon");
            }

            if (isDailyQuiz) {
                award(userId, "Daily Champ");
            }

            if (hasStreak5) {
                award(userId, "Streak 5");
            }

        } catch (SQLException e) {
            System.err.println("Badge award error: " + e.getMessage());
        }
    }

    /**
     * Overload without streak — for backward compatibility.
     */
    public void evaluateAndAward(QuizAttempt attempt, boolean isFirstAttempt,
                                 boolean isDailyQuiz, long timeTakenSec) {
        evaluateAndAward(attempt, isFirstAttempt, isDailyQuiz, timeTakenSec, false);
    }

    private void award(int userId, String badgeName) throws SQLException {
        Badge badge = badgeDAO.findByName(badgeName);
        if (badge == null) return;

        boolean alreadyHas = badgeDAO.userHasBadge(userId, badge.getId());
        if (!alreadyHas) {
            badgeDAO.awardBadge(userId, badge.getId());
            userDAO.incrementBadgeCount(userId);
        }
    }
}
