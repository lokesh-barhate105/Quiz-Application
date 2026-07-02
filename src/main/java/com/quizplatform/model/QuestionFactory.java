package com.quizplatform.model;

/**
 * Factory that creates the correct Question subclass based on type string.
 * Used by DAOs when reading questions from the database.
 *
 * Demonstrates OOP: Factory pattern + polymorphism.
 */
public class QuestionFactory {

    private QuestionFactory() {}

    /**
     * Creates a Question subclass instance based on the type string.
     * @param type "mcq", "true_false", or "fill_blank"
     * @return the appropriate Question subclass
     */
    public static Question create(String type) {
        return switch (type.toLowerCase()) {
            case "mcq"        -> new MCQQuestion();
            case "true_false" -> new TrueFalseQuestion();
            case "fill_blank" -> new FillBlankQuestion();
            default -> throw new IllegalArgumentException("Unknown question type: " + type);
        };
    }

    public static Question create(Question.Type type) {
        return switch (type) {
            case mcq        -> new MCQQuestion();
            case true_false -> new TrueFalseQuestion();
            case fill_blank -> new FillBlankQuestion();
        };
    }
}
