package voteready.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import voteready.model.QuizQuestion;

/** One quiz attempt: shuffled questions, the current position and the score. */
public class QuizSession {
    private final List<QuizQuestion> questions;
    private final Boolean[] results;
    private int position;
    private int score;

    public QuizSession(List<QuizQuestion> source) {
        questions = new ArrayList<>(source);
        Collections.shuffle(questions);
        results = new Boolean[questions.size()];
    }

    public QuizQuestion current() {
        return questions.get(position);
    }

    public boolean answer(boolean userAnswer) {
        boolean correct = current().isCorrect(userAnswer);
        results[position] = correct;
        if (correct) {
            score++;
        }
        return correct;
    }

    /** Moves to the next question. Returns false when the quiz is finished. */
    public boolean next() {
        position++;
        return position < questions.size();
    }

    public QuizQuestion get(int index) {
        return questions.get(index);
    }

    /** Returns null if the question has no answer yet. */
    public Boolean getResult(int index) {
        return results[index];
    }

    public boolean isFinished() {
        return position >= questions.size();
    }

    public int getNumber() {
        return position + 1;
    }

    public int size() {
        return questions.size();
    }

    public int getScore() {
        return score;
    }
}
