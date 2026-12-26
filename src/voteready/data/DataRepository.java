package voteready.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import voteready.exception.DataLoadException;
import voteready.model.ChecklistStep;
import voteready.model.Constituency;
import voteready.model.QuizQuestion;
import voteready.model.StateInfo;

/** Loads the read-only voter data from the tab-separated files in the data folder. */
public class DataRepository {
    private final Map<String, StateInfo> states = new LinkedHashMap<>();
    private final List<ChecklistStep> checklist = new ArrayList<>();
    private final List<QuizQuestion> quiz = new ArrayList<>();
    private final List<String> idDocuments = new ArrayList<>();
    private final Map<String, String> faq = new LinkedHashMap<>();
    private final Map<String, String> newNames = new LinkedHashMap<>();

    public DataRepository() throws DataLoadException {
        for (String[] f : readRows("states.tsv", 8)) {
            states.put(f[0], new StateInfo(f[0], f[1], f[2], Integer.parseInt(f[3]),
                    Integer.parseInt(f[4]), f[5], Integer.parseInt(f[6]), Integer.parseInt(f[7])));
        }
        for (String[] f : readRows("constituencies.tsv", 3)) {
            states.get(f[0]).addConstituency(
                    new Constituency(f[0], Integer.parseInt(f[1]), f[2]));
        }
        for (String[] f : readRows("checklist.tsv", 6)) {
            checklist.add(new ChecklistStep(f[0], f[1], f[2], f[3], f[4],
                    Arrays.asList(f[5].split(" \\| "))));
        }
        for (String[] f : readRows("quiz.tsv", 3)) {
            quiz.add(new QuizQuestion(f[0], Boolean.parseBoolean(f[1]), f[2]));
        }
        idDocuments.add("EPIC (Voter ID card)");
        for (String[] f : readRows("id_documents.tsv", 2)) {
            idDocuments.add(f[1]);
        }
        for (String[] f : readRows("faq.tsv", 2)) {
            faq.put(f[0], f[1]);
        }
        for (String[] f : readRows("aliases.tsv", 2)) {
            newNames.put(f[0], f[1]);
        }
    }

    private List<String[]> readRows(String file, int columns) throws DataLoadException {
        List<String[]> rows = new ArrayList<>();
        InputStream in = DataRepository.class.getResourceAsStream("/data/" + file);
        if (in == null) {
            throw new DataLoadException("Data file not found: data/" + file, null);
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] fields = line.split("\t");
                if (fields.length != columns) {
                    throw new IOException("Wrong number of columns in: " + line);
                }
                rows.add(fields);
            }
        } catch (IOException e) {
            throw new DataLoadException("Cannot read data/" + file, e);
        }
        return rows;
    }

    public Collection<StateInfo> getStates() {
        return states.values();
    }

    public StateInfo getState(String name) {
        return states.get(name);
    }

    /** Finds constituencies by a part of the name. New city names work too, such as Mysuru. */
    public List<Constituency> findConstituencies(String text) {
        String wanted = text.trim().toLowerCase();
        List<Constituency> found = new ArrayList<>();
        if (wanted.length() < 2) {
            return found;
        }
        Set<String> parts = new LinkedHashSet<>();
        parts.add(wanted);
        for (Map.Entry<String, String> entry : newNames.entrySet()) {
            if (entry.getKey().startsWith(wanted)) {
                parts.add(entry.getValue());
            }
        }
        for (StateInfo state : states.values()) {
            for (Constituency c : state.getConstituencies()) {
                for (String part : parts) {
                    if (c.getName().toLowerCase().contains(part)) {
                        found.add(c);
                        break;
                    }
                }
            }
        }
        return found;
    }

    public List<ChecklistStep> getChecklist() {
        return checklist;
    }

    public List<QuizQuestion> getQuiz() {
        return quiz;
    }

    public List<String> getIdDocuments() {
        return idDocuments;
    }

    public Map<String, String> getFaq() {
        return faq;
    }
}
