package voteready.service;

import voteready.model.BoothState;

/** The practice voting machine. It allows each action only in the correct state. */
public class BoothMachine {
    public static final int SLIP_SECONDS = 7;
    public static final String[] CANDIDATES =
            {"Candidate A", "Candidate B", "Candidate C", "Candidate D", "NOTA"};

    private BoothState state = BoothState.LOCKED;
    private int choice = -1;
    private int secondsLeft;

    public BoothState getState() {
        return state;
    }

    public int getChoice() {
        return choice;
    }

    public int getSecondsLeft() {
        return secondsLeft;
    }

    public boolean pressBallot() {
        if (state != BoothState.LOCKED) {
            return false;
        }
        state = state.next();
        return true;
    }

    public boolean vote(int candidate) {
        if (state != BoothState.READY || candidate < 0 || candidate >= CANDIDATES.length) {
            return false;
        }
        choice = candidate;
        secondsLeft = SLIP_SECONDS;
        state = state.next();
        return true;
    }

    /** Called once each second while the slip is visible. */
    public void tick() {
        if (state == BoothState.PRINTING && --secondsLeft == 0) {
            state = state.next();
        }
    }

    public void reset() {
        state = BoothState.LOCKED;
        choice = -1;
        secondsLeft = 0;
    }
}
