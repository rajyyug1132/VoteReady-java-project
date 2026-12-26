package voteready.service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import voteready.exception.AnswerException;

/** Finds the stored answer that shares the most keywords with the question. */
public class OfflineAnswerSource implements AnswerSource {
    private final Map<String, String> faq;

    public OfflineAnswerSource(Map<String, String> faq) {
        this.faq = faq;
    }

    @Override
    public String getName() {
        return "Stored answers";
    }

    @Override
    public String answer(String question) throws AnswerException {
        Set<String> words = new HashSet<>(
                Arrays.asList(question.toLowerCase().split("[^a-z0-9]+")));
        String best = null;
        int bestScore = 0;
        for (Map.Entry<String, String> entry : faq.entrySet()) {
            int score = 0;
            for (String keyword : entry.getKey().split(" ")) {
                if (words.contains(keyword)) {
                    score++;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = entry.getValue();
            }
        }
        if (best == null) {
            throw new AnswerException("I do not know the answer. Call the voter helpline 1950 "
                    + "or open voters.eci.gov.in.");
        }
        return best;
    }
}
