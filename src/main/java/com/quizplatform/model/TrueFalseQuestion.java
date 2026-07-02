package com.quizplatform.model;

/**
 * True/False question.
 * correctOption stores "true" or "false" (lowercase string).
 */
public class TrueFalseQuestion extends Question {

    public TrueFalseQuestion() {
        setType(Type.true_false);
    }

    @Override
    public boolean isCorrect(String answer) {
        if (answer == null) return false;
        return getCorrectOption().equalsIgnoreCase(answer.trim());
    }

    @Override
    public String getTypeLabel() { return "True / False"; }

    /** Convenience: returns true if the correct answer is "true" */
    public boolean getCorrectBoolean() {
        return "true".equalsIgnoreCase(getCorrectOption());
    }
}
