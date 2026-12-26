package voteready.exception;

/** Thrown when an answer source cannot answer a question. */
public class AnswerException extends VoteReadyException {
    private static final long serialVersionUID = 1L;

    public AnswerException(String message) {
        super(message);
    }

    public AnswerException(String message, Throwable cause) {
        super(message, cause);
    }
}
