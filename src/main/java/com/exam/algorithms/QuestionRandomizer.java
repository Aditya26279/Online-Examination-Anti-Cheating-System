package com.exam.algorithms;

import com.exam.models.Question;
import java.util.List;
import java.util.Random;

/**
 * ADA Module: Question Randomizer
 * Implements optimal shuffling algorithm to prevent concurrent cheating.
 */
public class QuestionRandomizer {
    
    /**
     * Shuffles the list of questions using the Fisher-Yates algorithm.
     * 
     * ADA Analysis: 
     * - Time Complexity: O(N) where N is the number of questions.
     * - Space Complexity: O(1) auxiliary space (in-place swap).
     *
     * @param questions The list of questions to shuffle.
     */
    public static void shuffleQuestions(List<Question> questions) {
        int n = questions.size();
        Random random = new Random();
        
        for (int i = n - 1; i > 0; i--) {
            // Generate a random integer j such that 0 <= j <= i
            int j = random.nextInt(i + 1);
            
            // Swap questions[i] and questions[j]
            Question temp = questions.get(i);
            questions.set(i, questions.get(j));
            questions.set(j, temp);
        }
    }
}
