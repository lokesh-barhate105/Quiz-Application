package com.quizplatform.util;

import com.quizplatform.model.Question;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * AdaptiveDifficulty — reorders questions so that after a correct streak
 * of 3, the next question is bumped to a harder difficulty level.
 *
 * Algorithm:
 *  1. Start with easy questions
 *  2. Track consecutive correct answers (streak)
 *  3. After streak of 3 → insert a medium/hard question next
 *  4. If streak resets (wrong answer) → fall back to easier questions
 *
 * Used at quiz-start time to pre-sort the question list.
 * The actual streak tracking happens client-side via hidden input
 * and is re-evaluated on each question render.
 */
public class AdaptiveDifficulty {

    private AdaptiveDifficulty() {}

    /**
     * Sorts questions adaptively:
     * Easy first, then interleave harder ones every 3 questions.
     *
     * @param questions full list of questions for the quiz
     * @return reordered list
     */
    public static List<Question> sort(List<Question> questions) {
        if (questions == null || questions.size() <= 3) {
            return questions;
        }

        List<Question> easy   = new ArrayList<>();
        List<Question> medium = new ArrayList<>();
        List<Question> hard   = new ArrayList<>();

        for (Question q : questions) {
            switch (q.getDifficulty()) {
                case 1 -> easy.add(q);
                case 2 -> medium.add(q);
                case 3 -> hard.add(q);
            }
        }

        // Shuffle within each tier
        Collections.shuffle(easy);
        Collections.shuffle(medium);
        Collections.shuffle(hard);

        List<Question> result = new ArrayList<>();
        int eIdx = 0, mIdx = 0, hIdx = 0;
        int position = 0;

        // Total questions to place
        int total = questions.size();

        while (result.size() < total) {
            // Every 3rd position (0-indexed: 2, 5, 8...) → try harder question
            if (position > 0 && position % 3 == 2) {
                if (hIdx < hard.size()) {
                    result.add(hard.get(hIdx++));
                } else if (mIdx < medium.size()) {
                    result.add(medium.get(mIdx++));
                } else if (eIdx < easy.size()) {
                    result.add(easy.get(eIdx++));
                }
            } else {
                // Normal position → easy first, then medium
                if (eIdx < easy.size()) {
                    result.add(easy.get(eIdx++));
                } else if (mIdx < medium.size()) {
                    result.add(medium.get(mIdx++));
                } else if (hIdx < hard.size()) {
                    result.add(hard.get(hIdx++));
                }
            }
            position++;
        }

        return result;
    }
}
