package com.quizplatform.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a quiz containing a set of questions.
 */
public class Quiz {

    private int           id;
    private String        title;
    private String        description;
    private int           categoryId;
    private String        categoryName;   // joined field for display
    private int           createdBy;
    private String        createdByName;  // joined field for display
    private int           timeLimitSec;
    private int           difficulty;     // 1=Easy, 2=Medium, 3=Hard
    private boolean       isDaily;
    private LocalDate     scheduledDate;
    private boolean       isActive;
    private LocalDateTime createdAt;

    public Quiz() {}

    // --- Helpers ---
    public String getDifficultyLabel() {
        return switch (difficulty) {
            case 1 -> "Easy";
            case 2 -> "Medium";
            case 3 -> "Hard";
            default -> "Unknown";
        };
    }

    public String getDifficultyBadgeClass() {
        return switch (difficulty) {
            case 1 -> "success";
            case 2 -> "warning";
            case 3 -> "danger";
            default -> "secondary";
        };
    }

    // --- Getters & Setters ---
    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public String getTitle()                    { return title; }
    public void setTitle(String title)          { this.title = title; }

    public String getDescription()              { return description; }
    public void setDescription(String d)        { this.description = d; }

    public int getCategoryId()                  { return categoryId; }
    public void setCategoryId(int categoryId)   { this.categoryId = categoryId; }

    public String getCategoryName()             { return categoryName; }
    public void setCategoryName(String n)       { this.categoryName = n; }

    public int getCreatedBy()                   { return createdBy; }
    public void setCreatedBy(int createdBy)     { this.createdBy = createdBy; }

    public String getCreatedByName()            { return createdByName; }
    public void setCreatedByName(String n)      { this.createdByName = n; }

    public int getTimeLimitSec()                { return timeLimitSec; }
    public void setTimeLimitSec(int t)          { this.timeLimitSec = t; }

    public int getDifficulty()                  { return difficulty; }
    public void setDifficulty(int difficulty)   { this.difficulty = difficulty; }

    public boolean isDaily()                    { return isDaily; }
    public void setDaily(boolean daily)         { isDaily = daily; }

    public LocalDate getScheduledDate()         { return scheduledDate; }
    public void setScheduledDate(LocalDate d)   { this.scheduledDate = d; }

    public boolean isActive()                   { return isActive; }
    public void setActive(boolean active)       { isActive = active; }

    public LocalDateTime getCreatedAt()              { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Quiz{id=" + id + ", title='" + title + "', difficulty=" + difficulty + "}";
    }
}
