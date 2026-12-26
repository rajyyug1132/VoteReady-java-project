package voteready.exception;

/** Thrown when a voting plan has a missing or wrong value. It also tells which field is wrong. */
public class InvalidPlanException extends VoteReadyException {
    /** The fields that the user can fill in. */
    public enum Field { NAME, STATION, DATE }

    private static final long serialVersionUID = 1L;
    private final Field field;

    public InvalidPlanException(Field field, String message) {
        super(message);
        this.field = field;
    }

    public Field getField() {
        return field;
    }
}
