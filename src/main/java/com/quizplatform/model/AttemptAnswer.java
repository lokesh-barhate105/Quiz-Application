package com.quizplatform.model;

/**
 * Stores a user's answer to a single question within an attempt.
 */
public class AttemptAnswer {

    private int     id;
    private int     attemptId;
    private int     questionId;
    private String  questionText;   // joined for review page
    private String  correctOption;  // joined for review page
    private String  explanation;    // joined for review page
    private String  chosenOption;
    private boolean isCorrect;
    private boolean hintUsed;
    private int     timeTakenSec;

    public AttemptAnswer() {}

    // --- Getters & Setters ---
    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public int getAttemptId()                   { return attemptId; }
    public void setAttemptId(int a)             { this.attemptId = a; }

    public int getQuestionId()                  { return questionId; }
    public void setQuestionId(int q)            { this.questionId = q; }

    public String getQuestionText()             { return questionText; }
    public void setQuestionText(String t)       { this.questionText = t; }

    public String getCorrectOption()            { return correctOption; }
    public void setCorrectOption(String c)      { this.correctOption = c; }

    public String getExplanation()              { return explanation; }
    public void setExplanation(String e)        { this.explanation = e; }

    public String getChosenOption()             { return chosenOption; }
    public void setChosenOption(String c)       { this.chosenOption = c; }

    public boolean isCorrect()                  { return isCorrect; }
    public void setCorrect(boolean correct)     { isCorrect = correct; }

    public boolean isHintUsed()                 { return hintUsed; }
    public void setHintUsed(boolean h)          { this.hintUsed = h; }

    public int getTimeTakenSec()                { return timeTakenSec; }
    public void setTimeTakenSec(int t)          { this.timeTakenSec = t; }
}
