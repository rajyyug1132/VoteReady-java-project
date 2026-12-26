package voteready.model;

/** One Lok Sabha constituency. */
public class Constituency {
    private final String stateName;
    private final int number;
    private final String name;

    public Constituency(String stateName, int number, String name) {
        this.stateName = stateName;
        this.number = number;
        this.name = name;
    }

    public String getStateName() {
        return stateName;
    }

    public int getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
