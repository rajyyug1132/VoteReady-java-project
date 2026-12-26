package voteready.model;

import java.time.LocalDate;

/** A plan for polling day. The fields are the same as in the VoteReady web app. */
public class VotingPlan implements Identifiable {
    private int id;
    private final String name;
    private final String state;
    private final String constituency;
    private final String pollingStation;
    private final LocalDate pollingDate;
    private final String idDocument;

    public VotingPlan(String name, String state, String constituency, String pollingStation,
                      LocalDate pollingDate, String idDocument) {
        this.name = clean(name);
        this.state = state;
        this.constituency = constituency;
        this.pollingStation = clean(pollingStation);
        this.pollingDate = pollingDate;
        this.idDocument = idDocument;
    }

    /** Removes extra spaces, tabs and line breaks from typed text. */
    private static String clean(String text) {
        return text.trim().replaceAll("\\s+", " ");
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getState() {
        return state;
    }

    public String getConstituency() {
        return constituency;
    }

    public String getPollingStation() {
        return pollingStation;
    }

    public LocalDate getPollingDate() {
        return pollingDate;
    }

    public String getIdDocument() {
        return idDocument;
    }
}
