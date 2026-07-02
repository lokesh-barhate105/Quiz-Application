-- ============================================================
-- Quiz Platform — Full MySQL Schema
-- Run this once to set up the database
-- ============================================================

CREATE DATABASE IF NOT EXISTS quiz_platform
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE quiz_platform;

-- ------------------------------------------------------------
-- 1. USERS
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100)  NOT NULL,
    email         VARCHAR(150)  NOT NULL UNIQUE,
    password_hash VARCHAR(64)   NOT NULL,        -- SHA-256 hex string
    role          ENUM('student','teacher','admin') NOT NULL DEFAULT 'student',
    avatar_url    VARCHAR(255)  DEFAULT NULL,
    total_score   INT           NOT NULL DEFAULT 0,
    badge_count   INT           NOT NULL DEFAULT 0,
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login    DATETIME      DEFAULT NULL
);

-- ------------------------------------------------------------
-- 2. CATEGORIES
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS categories (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE,
    color VARCHAR(7)   DEFAULT '#6c757d'
);

-- ------------------------------------------------------------
-- 3. QUIZZES
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS quizzes (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(200) NOT NULL,
    description    TEXT         DEFAULT NULL,
    category_id    INT          NOT NULL,
    created_by     INT          NOT NULL,
    time_limit_sec INT          NOT NULL DEFAULT 600,
    difficulty     TINYINT      NOT NULL DEFAULT 1,   -- 1=Easy 2=Medium 3=Hard
    is_daily       TINYINT(1)   NOT NULL DEFAULT 0,
    scheduled_date DATE         DEFAULT NULL,
    is_active      TINYINT(1)   NOT NULL DEFAULT 1,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
    FOREIGN KEY (created_by)  REFERENCES users(id)      ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- 4. QUESTIONS
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS questions (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    quiz_id        INT          NOT NULL,
    category_id    INT          NOT NULL,
    type           ENUM('mcq','true_false','fill_blank') NOT NULL DEFAULT 'mcq',
    text           TEXT         NOT NULL,
    option_a       VARCHAR(500) DEFAULT NULL,
    option_b       VARCHAR(500) DEFAULT NULL,
    option_c       VARCHAR(500) DEFAULT NULL,
    option_d       VARCHAR(500) DEFAULT NULL,
    correct_option VARCHAR(500) NOT NULL,
    difficulty     TINYINT      NOT NULL DEFAULT 1,
    explanation    TEXT         DEFAULT NULL,
    flagged        TINYINT(1)   NOT NULL DEFAULT 0,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (quiz_id)     REFERENCES quizzes(id)    ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
);

-- ------------------------------------------------------------
-- 5. QUIZ ATTEMPTS
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS quiz_attempts (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT      NOT NULL,
    quiz_id      INT      NOT NULL,
    score        INT      NOT NULL DEFAULT 0,
    total_q      INT      NOT NULL DEFAULT 0,
    started_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at DATETIME DEFAULT NULL,
    status       ENUM('in_progress','submitted','timed_out') NOT NULL DEFAULT 'in_progress',
    FOREIGN KEY (user_id) REFERENCES users(id)   ON DELETE CASCADE,
    FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- 6. ATTEMPT ANSWERS
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS attempt_answers (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    attempt_id     INT          NOT NULL,
    question_id    INT          NOT NULL,
    chosen_option  VARCHAR(500) DEFAULT NULL,
    is_correct     TINYINT(1)   NOT NULL DEFAULT 0,
    hint_used      TINYINT(1)   NOT NULL DEFAULT 0,
    time_taken_sec INT          DEFAULT NULL,
    FOREIGN KEY (attempt_id)  REFERENCES quiz_attempts(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id)     ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- 7. BADGES
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS badges (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255) DEFAULT NULL,
    icon        VARCHAR(100) DEFAULT 'bi-award'
);

-- ------------------------------------------------------------
-- 8. USER BADGES
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS user_badges (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    user_id   INT      NOT NULL,
    badge_id  INT      NOT NULL,
    earned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_user_badge (user_id, badge_id),
    FOREIGN KEY (user_id)  REFERENCES users(id)  ON DELETE CASCADE,
    FOREIGN KEY (badge_id) REFERENCES badges(id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- 9. QUESTION COMMENTS
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS question_comments (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    question_id INT  NOT NULL,
    user_id     INT  NOT NULL,
    comment     TEXT NOT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)     REFERENCES users(id)     ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- 10. QUESTION FLAGS
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS question_flags (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    question_id INT          NOT NULL,
    user_id     INT          NOT NULL,
    reason      VARCHAR(500) DEFAULT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_flag (question_id, user_id),
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)     REFERENCES users(id)     ON DELETE CASCADE
);

-- ============================================================
-- SEED DATA
-- ============================================================

INSERT IGNORE INTO categories (name, color) VALUES
    ('General Knowledge', '#0d6efd'),
    ('Mathematics',       '#198754'),
    ('Science',           '#dc3545'),
    ('History',           '#fd7e14'),
    ('Technology',        '#6f42c1');

INSERT IGNORE INTO badges (name, description, icon) VALUES
    ('First Quiz',    'Completed your first quiz',               'bi-star'),
    ('Perfect Score', 'Scored 100% on a quiz',                   'bi-trophy'),
    ('Speed Demon',   'Finished a quiz in under 2 minutes',      'bi-lightning'),
    ('Streak 5',      'Answered 5 questions correctly in a row', 'bi-fire'),
    ('Daily Champ',   'Completed the daily challenge',           'bi-calendar-check');

-- Default admin (password: Admin@123)
-- SHA-256 hash of "Admin@123"
INSERT IGNORE INTO users (name, email, password_hash, role) VALUES
    ('Admin', 'admin@quiz.com', 'e86f78a8a3caf0b60d8e74e5942aa6d86dc150cd3c03338aef25b7d2d7e3acc7', 'admin');
