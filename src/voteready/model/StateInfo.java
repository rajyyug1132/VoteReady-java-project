package voteready.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A state or union territory, its seats and its place on the tile map. */
public class StateInfo {
    private final String name;
    private final String capital;
    private final String ceoWebsite;
    private final int lokSabhaSeats;
    private final int vidhanSabhaSeats;
    private final String code;
    private final int mapColumn;
    private final int mapRow;
    private final List<Constituency> constituencies = new ArrayList<>();

    public StateInfo(String name, String capital, String ceoWebsite, int lokSabhaSeats,
                     int vidhanSabhaSeats, String code, int mapColumn, int mapRow) {
        this.name = name;
        this.capital = capital;
        this.ceoWebsite = ceoWebsite;
        this.lokSabhaSeats = lokSabhaSeats;
        this.vidhanSabhaSeats = vidhanSabhaSeats;
        this.code = code;
        this.mapColumn = mapColumn;
        this.mapRow = mapRow;
    }

    public void addConstituency(Constituency c) {
        constituencies.add(c);
    }

    public List<Constituency> getConstituencies() {
        return Collections.unmodifiableList(constituencies);
    }

    public String getName() {
        return name;
    }

    public String getCapital() {
        return capital;
    }

    public String getCeoWebsite() {
        return ceoWebsite;
    }

    public int getLokSabhaSeats() {
        return lokSabhaSeats;
    }

    public int getVidhanSabhaSeats() {
        return vidhanSabhaSeats;
    }

    public String getCode() {
        return code;
    }

    public int getMapColumn() {
        return mapColumn;
    }

    public int getMapRow() {
        return mapRow;
    }

    @Override
    public String toString() {
        return name;
    }
}
