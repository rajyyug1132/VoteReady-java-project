package voteready.model;

/** The five places in a polling station, in the order in which a voter meets them. */
public enum BoothStation {
    QUEUE("Queue", "Join the queue",
            "Keep your EPIC, or one of the 12 alternative photo IDs, ready in your hand."),
    FIRST_OFFICER("1st officer", "Show your ID",
            "The First Polling Officer checks your ID and finds your name on the electoral roll."),
    SECOND_OFFICER("2nd officer", "Get your finger inked",
            "The Second Polling Officer puts ink on your left index finger, records you in the "
            + "Form 17A register, takes your signature or thumb impression, and gives you a slip."),
    THIRD_OFFICER("3rd officer", "The officer starts the machine",
            "The Third Polling Officer checks the ink mark and presses Ballot on the Control "
            + "Unit. Do the officer's work: press Ballot below."),
    COMPARTMENT("Compartment", "Cast your vote",
            "Press the blue button beside one candidate. A red light glows. Read the paper slip. "
            + "After about 7 seconds it drops into the box, and a beep confirms your vote.");

    private final String label;
    private final String title;
    private final String text;

    BoothStation(String label, String title, String text) {
        this.label = label;
        this.title = title;
        this.text = text;
    }

    public String getLabel() {
        return label;
    }

    public String getTitle() {
        return title;
    }

    public String getText() {
        return text;
    }

    public boolean isFirst() {
        return ordinal() == 0;
    }

    public BoothStation next() {
        return values()[Math.min(ordinal() + 1, values().length - 1)];
    }

    public BoothStation previous() {
        return values()[Math.max(ordinal() - 1, 0)];
    }
}
