package voteready.model;

/** A true-or-false statement with its explanation. */
public class QuizQuestion {
    private final String statement;
    private final boolean correctAnswer;
    private final String explanation;

    public QuizQuestion(String statement, boolean correctAnswer, String explanation) {
        this.statement = statement;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
    }

    public String getStatement() {
        return statement;
    }

    public String getExplanation() {
        return explanation;
    }

    /** True if the statement is a fact, and false if it is a myth. */
    public boolean isFact() {
        return correctAnswer;
    }

    public boolean isCorrect(boolean userAnswer) {
        return userAnswer == correctAnswer;
    }
}
