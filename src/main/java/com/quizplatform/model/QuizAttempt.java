package com.quizplatform.model;

import java.time.LocalDateTime;

/**
 * Represents a single attempt by a user on a quiz.
 */
public class QuizAttempt {

    public enum Status {
        in_progress, submitted, timed_out
    }

    private int           id;
    private int           userId;
    private String        userName;    // joined
    private int           quizId;
    private String        quizTitle;   // joined
    private int           score;
    private int           totalQ;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private Status        status;

    public QuizAttempt() {}

    // --- Helpers ---
    public int getPercentage() {
        if (totalQ == 0) return 0;
        return (int) Math.round((score * 100.0) / totalQ);
    }

    public String getGrade() {
        int pct = getPercentage();
        if (pct >= 90) return "A";
        if (pct >= 75) return "B";
        if (pct >= 60) return "C";
        if (pct >= 40) return "D";
        return "F";
    }

    public boolean isPassed() { return getPercentage() >= 60; }

    /** Returns formatted submitted date for JSP display */
    public String getSubmittedAtFormatted() {
        if (submittedAt == null) return "—";
        return submittedAt.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"));
    }

    public String getSubmittedDateOnly() {
        if (submittedAt == null) return "—";
        return submittedAt.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy"));
    }

    // --- Getters & Setters ---
    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public int getUserId()                      { return userId; }
    public void setUserId(int userId)           { this.userId = userId; }

    public String getUserName()                 { return userName; }
    public void setUserName(String n)           { this.userName = n; }

    public int getQuizId()                      { return quizId; }
    public void setQuizId(int quizId)           { this.quizId = quizId; }

    public String getQuizTitle()                { return quizTitle; }
    public void setQuizTitle(String t)          { this.quizTitle = t; }

    public int getScore()                       { return score; }
    public void setScore(int score)             { this.score = score; }

    public int getTotalQ()                      { return totalQ; }
    public void setTotalQ(int totalQ)           { this.totalQ = totalQ; }

    public LocalDateTime getStartedAt()              { return startedAt; }
    public void setStartedAt(LocalDateTime s)        { this.startedAt = s; }

    public LocalDateTime getSubmittedAt()            { return submittedAt; }
    public void setSubmittedAt(LocalDateTime s)      { this.submittedAt = s; }

    public Status getStatus()                   { return status; }
    public void setStatus(Status status)        { this.status = status; }
}
