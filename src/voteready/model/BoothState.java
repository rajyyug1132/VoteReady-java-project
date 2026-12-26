package voteready.model;

/** The states of the practice voting machine, in order. */
public enum BoothState {
    LOCKED("The machine is locked. Only the 3rd officer can start it."),
    READY("The machine is ready for one vote."),
    PRINTING("Read the slip in the VVPAT window. Wait for the beep."),
    DONE("The slip is in the sealed box. The beep confirms your vote.");

    private final String message;

    BoothState(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    /** LOCKED, READY, PRINTING, DONE, then LOCKED again for the next voter. */
    public BoothState next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
