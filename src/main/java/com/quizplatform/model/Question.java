package com.quizplatform.model;

import java.time.LocalDateTime;

/**
 * Abstract base class for all question types.
 * Subclasses: MCQQuestion, TrueFalseQuestion, FillBlankQuestion
 *
 * Demonstrates OOP: inheritance + polymorphism.
 */
public abstract class Question {

    public enum Type {
        mcq, true_false, fill_blank
    }

    private int           id;
    private int           quizId;
    private int           categoryId;
    private String        categoryName;  // joined
    private Type          type;
    private String        text;
    private String        correctOption;
    private int           difficulty;
    private String        explanation;
    private boolean       flagged;
    private LocalDateTime createdAt;

    public Question() {}

    public Question(int id, int quizId, int categoryId, Type type,
                    String text, String correctOption, int difficulty) {
        this.id            = id;
        this.quizId        = quizId;
        this.categoryId    = categoryId;
        this.type          = type;
        this.text          = text;
        this.correctOption = correctOption;
        this.difficulty    = difficulty;
    }

    /**
     * Each subclass must implement this to check if a given answer is correct.
     * Enables polymorphic grading.
     */
    public abstract boolean isCorrect(String answer);

    /**
     * Returns the question type as a display string.
     */
    public abstract String getTypeLabel();

    // --- Getters & Setters ---
    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public int getQuizId()                      { return quizId; }
    public void setQuizId(int quizId)           { this.quizId = quizId; }

    public int getCategoryId()                  { return categoryId; }
    public void setCategoryId(int c)            { this.categoryId = c; }

    public String getCategoryName()             { return categoryName; }
    public void setCategoryName(String n)       { this.categoryName = n; }

    public Type getType()                       { return type; }
    public void setType(Type type)              { this.type = type; }

    public String getText()                     { return text; }
    public void setText(String text)            { this.text = text; }

    public String getCorrectOption()            { return correctOption; }
    public void setCorrectOption(String c)      { this.correctOption = c; }

    public int getDifficulty()                  { return difficulty; }
    public void setDifficulty(int difficulty)   { this.difficulty = difficulty; }

    public String getExplanation()              { return explanation; }
    public void setExplanation(String e)        { this.explanation = e; }

    public boolean isFlagged()                  { return flagged; }
    public void setFlagged(boolean flagged)     { this.flagged = flagged; }

    public LocalDateTime getCreatedAt()              { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }
}
