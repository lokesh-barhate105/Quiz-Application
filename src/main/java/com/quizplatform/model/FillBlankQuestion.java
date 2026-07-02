package com.quizplatform.model;

/**
 * Fill-in-the-blank question.
 * correctOption stores the exact expected answer (case-insensitive match).
 */
public class FillBlankQuestion extends Question {

    public FillBlankQuestion() {
        setType(Type.fill_blank);
    }

    @Override
    public boolean isCorrect(String answer) {
        if (answer == null) return false;
        return getCorrectOption().equalsIgnoreCase(answer.trim());
    }

    @Override
    public String getTypeLabel() { return "Fill in the Blank"; }
}
