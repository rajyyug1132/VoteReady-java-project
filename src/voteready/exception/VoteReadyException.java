package voteready.exception;

/** Parent of all checked exceptions in this project. */
public class VoteReadyException extends Exception {
    private static final long serialVersionUID = 1L;

    public VoteReadyException(String message) {
        super(message);
    }

    public VoteReadyException(String message, Throwable cause) {
        super(message, cause);
    }
}
