package voteready.exception;

/** Thrown when a data file cannot be read or written. */
public class DataLoadException extends VoteReadyException {
    private static final long serialVersionUID = 1L;

    public DataLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
