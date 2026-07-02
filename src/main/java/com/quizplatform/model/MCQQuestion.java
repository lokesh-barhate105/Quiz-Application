package com.quizplatform.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Multiple Choice Question — 4 options (A, B, C, D).
 * correctOption stores the letter: "A", "B", "C", or "D".
 */
public class MCQQuestion extends Question {

    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;

    public MCQQuestion() {
        setType(Type.mcq);
    }

    /**
     * Returns options as a shuffleable list of Option objects.
     * Each Option holds the letter key and display text.
     */
    public List<Option> getOptions() {
        return Arrays.asList(
            new Option("A", optionA),
            new Option("B", optionB),
            new Option("C", optionC),
            new Option("D", optionD)
        );
    }

    /**
     * Returns shuffled options — used during quiz attempt.
     */
    public List<Option> getShuffledOptions() {
        List<Option> opts = getOptions();
        Collections.shuffle(opts);
        return opts;
    }

    @Override
    public boolean isCorrect(String answer) {
        if (answer == null) return false;
        return getCorrectOption().equalsIgnoreCase(answer.trim());
    }

    @Override
    public String getTypeLabel() { return "Multiple Choice"; }

    // --- Getters & Setters ---
    public String getOptionA()          { return optionA; }
    public void setOptionA(String a)    { this.optionA = a; }

    public String getOptionB()          { return optionB; }
    public void setOptionB(String b)    { this.optionB = b; }

    public String getOptionC()          { return optionC; }
    public void setOptionC(String c)    { this.optionC = c; }

    public String getOptionD()          { return optionD; }
    public void setOptionD(String d)    { this.optionD = d; }

    /**
     * Inner class representing a single option with its key and text.
     */
    public static class Option {
        private final String key;   // "A", "B", "C", "D"
        private final String text;

        public Option(String key, String text) {
            this.key  = key;
            this.text = text;
        }

        public String getKey()  { return key; }
        public String getText() { return text; }
    }
}
