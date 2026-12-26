package voteready.service;

/** The result of an eligibility check. */
public class EligibilityResult {
    private final boolean eligible;
    private final String message;

    public EligibilityResult(boolean eligible, String message) {
        this.eligible = eligible;
        this.message = message;
    }

    public boolean isEligible() {
        return eligible;
    }

    public String getMessage() {
        return message;
    }
}
