package com.quizplatform.util;

import com.quizplatform.model.*;
import org.apache.commons.csv.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * CSVUtil — handles bulk question import and attempt export.
 *
 * CSV format for question import:
 * quiz_id, category_id, type, text, option_a, option_b, option_c, option_d,
 * correct_option, difficulty, explanation
 *
 * Example MCQ row:
 * 1,1,mcq,"What is 2+2?","1","2","3","4","D",1,"Basic arithmetic"
 *
 * Example True/False row:
 * 1,1,true_false,"The sky is blue.",,,,,"true",1,"It reflects sunlight"
 *
 * Example Fill-blank row:
 * 1,1,fill_blank,"The capital of France is ___.",,,,,"Paris",1,""
 */
public class CSVUtil {

    private CSVUtil() {}

    /**
     * Parses an uploaded CSV InputStream into a list of Question objects.
     * Skips the header row automatically.
     */
    public static List<Question> parseQuestions(InputStream in) throws IOException {
        List<Question> questions = new ArrayList<>();

        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT
                     .withFirstRecordAsHeader()
                     .withIgnoreEmptyLines()
                     .withTrim()
                     .parse(reader)) {

            for (CSVRecord record : parser) {
                try {
                    String typeStr = record.get("type").toLowerCase();
                    Question q = QuestionFactory.create(typeStr);

                    q.setQuizId(Integer.parseInt(record.get("quiz_id")));
                    q.setCategoryId(Integer.parseInt(record.get("category_id")));
                    q.setText(record.get("text"));
                    q.setCorrectOption(record.get("correct_option"));
                    q.setDifficulty(Integer.parseInt(record.get("difficulty")));
                    q.setExplanation(record.get("explanation"));

                    if (q instanceof MCQQuestion mcq) {
                        mcq.setOptionA(record.get("option_a"));
                        mcq.setOptionB(record.get("option_b"));
                        mcq.setOptionC(record.get("option_c"));
                        mcq.setOptionD(record.get("option_d"));
                    }

                    questions.add(q);
                } catch (Exception e) {
                    // Skip malformed rows, continue processing
                    System.err.println("Skipping malformed CSV row " +
                            parser.getCurrentLineNumber() + ": " + e.getMessage());
                }
            }
        }
        return questions;
    }

    /**
     * Writes quiz attempt results to a CSV output stream.
     * Used by admin "Export Results" feature.
     */
    public static void writeAttempts(List<com.quizplatform.model.QuizAttempt> attempts,
                                     OutputStream out) throws IOException {
        try (Writer writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT
                     .withHeader("Attempt ID", "User", "Quiz", "Score",
                                 "Total Questions", "Percentage", "Grade",
                                 "Status", "Started At", "Submitted At"))) {

            for (com.quizplatform.model.QuizAttempt a : attempts) {
                printer.printRecord(
                    a.getId(),
                    a.getUserName(),
                    a.getQuizTitle(),
                    a.getScore(),
                    a.getTotalQ(),
                    a.getPercentage() + "%",
                    a.getGrade(),
                    a.getStatus().name(),
                    a.getStartedAt(),
                    a.getSubmittedAt()
                );
            }
        }
    }
}
