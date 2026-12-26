package voteready.service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import voteready.data.DataRepository;
import voteready.data.PlanRepository;
import voteready.data.ProgressStore;
import voteready.exception.AnswerException;
import voteready.exception.InvalidPlanException;
import voteready.exception.VoteReadyException;
import voteready.model.BoothState;
import voteready.model.BoothStation;
import voteready.model.StateInfo;
import voteready.model.VotingPlan;

/** Checks the logic without any test library. Run its main method. */
public class AllTests {
    private static int passed;
    private static int failed;

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok) {
            passed++;
        } else {
            failed++;
        }
    }

    public static void main(String[] args) throws Exception {
        DataRepository data = new DataRepository();
        testData(data);
        testEligibility();
        testPlans();
        testProgress(data);
        testBooth();
        testQuestions(data);
        testQuiz(data);
        System.out.println(passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void testData(DataRepository data) {
        int constituencies = 0;
        boolean seatsMatch = true;
        Set<String> tiles = new HashSet<>();
        for (StateInfo s : data.getStates()) {
            constituencies += s.getConstituencies().size();
            seatsMatch &= s.getConstituencies().size() == s.getLokSabhaSeats();
            tiles.add(s.getMapColumn() + "," + s.getMapRow());
        }
        check("36 states and union territories", data.getStates().size() == 36);
        check("543 constituencies", constituencies == 543);
        check("seats match the constituency list in each state", seatsMatch);
        check("each state has its own map tile", tiles.size() == 36);
        check("8 checklist steps", data.getChecklist().size() == 8);
        check("EPIC and 12 alternative documents", data.getIdDocuments().size() == 13);
        check("search finds a part of a name", data.findConstituencies("bangalore").size() == 4);
        check("search knows the new name Bengaluru",
                data.findConstituencies("Bengaluru").size() == 4);
        check("search knows the new name Mysuru",
                data.findConstituencies("mysu").get(0).getName().equals("Mysore"));
        check("search needs two letters", data.findConstituencies("b").isEmpty());
        check("search without a match is empty", data.findConstituencies("zzz").isEmpty());
    }

    private static void testEligibility() {
        EligibilityService e = new EligibilityService();
        check("birthday on 1 April qualifies on that day",
                e.firstQualifyingDate(LocalDate.of(2008, 4, 1)).equals(LocalDate.of(2026, 4, 1)));
        check("birthday on 2 April waits until 1 July",
                e.firstQualifyingDate(LocalDate.of(2008, 4, 2)).equals(LocalDate.of(2026, 7, 1)));
        check("birthday on 15 December waits until 1 January",
                e.firstQualifyingDate(LocalDate.of(2008, 12, 15)).equals(LocalDate.of(2027, 1, 1)));
        check("29 February birthday",
                e.firstQualifyingDate(LocalDate.of(2008, 2, 29)).equals(LocalDate.of(2026, 4, 1)));
        LocalDate today = LocalDate.of(2026, 12, 22);
        check("adult citizen is eligible",
                e.check(LocalDate.of(2007, 5, 5), true, true, today).isEligible());
        check("non-citizen is not eligible",
                !e.check(LocalDate.of(2000, 5, 5), false, true, today).isEligible());
        check("future birth date is refused",
                !e.check(LocalDate.of(2030, 1, 1), true, true, today).isEligible());
    }

    private static VotingPlan plan(String name, LocalDate date) {
        return new VotingPlan(name, "Karnataka", "Bangalore South", "BMSCE Main Block",
                date, "Aadhaar Card");
    }

    private static void testPlans() throws Exception {
        Path file = Files.createTempDirectory("voteready").resolve("plans.txt");
        PlanRepository plans = new PlanRepository(file);
        LocalDate later = LocalDate.now().plusDays(30);
        plans.add(plan("Asha", later));
        plans.add(plan("Tab\tName", later));
        check("two plans added with ids 1 and 2",
                plans.findAll().size() == 2 && plans.findById(2) != null);
        check("plans are read again from the file",
                new PlanRepository(file).findById(2).getName().equals("Tab Name"));
        VotingPlan changed = plan("Asha R", later);
        changed.setId(1);
        plans.update(changed);
        check("plan updated", new PlanRepository(file).findById(1).getName().equals("Asha R"));
        plans.delete(1);
        check("plan deleted", new PlanRepository(file).findById(1) == null);
        VotingPlan old = plan("Old plan", LocalDate.of(2024, 4, 26));
        old.setId(1);
        plans.restore(old);
        check("undo keeps the id and an old date",
                new PlanRepository(file).findById(1).getName().equals("Old plan"));
        check("today is accepted", accepts(plans, plan("Ravi", LocalDate.now())));
        check("past date is refused", !accepts(plans, plan("Ravi", LocalDate.now().minusDays(1))));
        check("empty name is refused", !accepts(plans, plan("  ", later)));
        InvalidPlanException.Field wrong = null;
        try {
            plans.add(plan("Ravi", LocalDate.now().minusDays(1)));
        } catch (InvalidPlanException e) {
            wrong = e.getField();
        }
        check("the exception names the wrong field", wrong == InvalidPlanException.Field.DATE);
        boolean refused = false;
        try {
            plans.delete(99);
        } catch (VoteReadyException e) {
            refused = true;
        }
        check("delete of an unknown id is refused", refused);
        PlanRepository unsaved = new PlanRepository(file.resolve("folder/plans.txt"));
        refused = false;
        try {
            unsaved.add(plan("Ravi", later));
        } catch (VoteReadyException e) {
            refused = true;
        }
        check("failed save leaves no record in memory",
                refused && unsaved.findAll().isEmpty());
        Files.write(file, "broken line".getBytes(StandardCharsets.UTF_8));
        refused = false;
        try {
            new PlanRepository(file);
        } catch (VoteReadyException e) {
            refused = true;
        }
        check("damaged file is reported", refused);
    }

    private static boolean accepts(PlanRepository plans, VotingPlan p) throws VoteReadyException {
        try {
            plans.add(p);
            return true;
        } catch (InvalidPlanException e) {
            return false;
        }
    }

    private static void testProgress(DataRepository data) throws Exception {
        Path file = Files.createTempDirectory("voteready").resolve("progress.properties");
        ProgressStore store = new ProgressStore(file);
        data.getChecklist().get(0).setDone(true);
        store.saveStep(data.getChecklist().get(0));
        store.saveScore(7);
        store.saveScore(4);
        data.getChecklist().get(0).setDone(false);
        ProgressStore again = new ProgressStore(file);
        again.applyTo(data.getChecklist());
        check("completed step is saved", data.getChecklist().get(0).isDone());
        check("only the best quiz score is kept", again.getBestScore() == 7);
        Files.write(file, "quiz.best=many".getBytes(StandardCharsets.UTF_8));
        boolean refused = false;
        try {
            new ProgressStore(file);
        } catch (VoteReadyException e) {
            refused = true;
        }
        check("damaged score is reported", refused);
    }

    private static void testBooth() {
        check("the walk stops at the compartment",
                BoothStation.COMPARTMENT.next() == BoothStation.COMPARTMENT);
        check("the walk starts at the queue",
                BoothStation.QUEUE.previous() == BoothStation.QUEUE);
        BoothMachine m = new BoothMachine();
        check("vote is refused when locked", !m.vote(0));
        check("ballot button unlocks the machine",
                m.pressBallot() && m.getState() == BoothState.READY);
        check("one vote is accepted", m.vote(4) && m.getState() == BoothState.PRINTING);
        check("second vote is refused", !m.vote(1) && m.getChoice() == 4);
        for (int i = 0; i < 6; i++) {
            m.tick();
        }
        check("slip is visible after 6 seconds", m.getState() == BoothState.PRINTING);
        m.tick();
        check("slip drops after 7 seconds", m.getState() == BoothState.DONE);
        m.reset();
        check("reset locks the machine", m.getState() == BoothState.LOCKED);
    }

    private static void testQuestions(DataRepository data) throws Exception {
        OfflineAnswerSource offline = new OfflineAnswerSource(data.getFaq());
        check("offline answer about Form 6",
                offline.answer("How do I register as a new voter?").contains("Form 6"));
        String[][] common = {
            {"Which documents do I carry?", "12 alternative photo IDs"},
            {"What if my name is missing?", "electoralsearch.eci.gov.in"},
            {"What happens in the booth?", "indelible ink"},
            {"When does polling close?", "closing time"},
            {"How can I check my vote?", "VVPAT window"},
            {"Where is my polling station?", "Find your polling station"},
            {"Who can vote?", "18 or older"}
        };
        boolean allCorrect = true;
        for (String[] pair : common) {
            allCorrect &= offline.answer(pair[0]).contains(pair[1]);
        }
        check("the common questions have the correct stored answer", allCorrect);
        AnswerSource broken = new OnlineAnswerSource("http://127.0.0.1:9/ask");
        check("no network uses the offline source",
                new QuestionService(broken, offline).ask("Which documents do I carry?")[0]
                        .equals("Stored answers"));
        boolean unknown = false;
        try {
            offline.answer("zebra");
        } catch (AnswerException e) {
            unknown = true;
        }
        check("unknown question is not guessed", unknown);
        check("JSON escapes are read", OnlineAnswerSource
                .readAnswer("{\"answer\":\"Say \\\"yes\\\"\\nto \\u0041\"}")
                .equals("Say \"yes\"\nto A"));
        check("an incomplete last sentence is removed", OnlineAnswerSource.completeSentences(
                "Polling ends at 6 PM. Do not worry, because you are still allowed to cast")
                .equals("Polling ends at 6 PM."));
        boolean refused = false;
        try {
            OnlineAnswerSource.completeSentences("If your name is not on the roll, unfortunately");
        } catch (AnswerException e) {
            refused = true;
        }
        check("an answer without a complete sentence is refused", refused);
        check("a complete answer is not changed", OnlineAnswerSource.completeSentences(
                "Open voters.eci.gov.in. Then use Form 6.")
                .equals("Open voters.eci.gov.in. Then use Form 6."));
        check("a list is not changed", OnlineAnswerSource.completeSentences(
                "Carry one of these.\n- Aadhaar card\n- PAN card").endsWith("PAN card"));
        check("JSON escapes are written",
                OnlineAnswerSource.escape("a\"b\\c").equals("a\\\"b\\\\c"));
    }

    private static void testQuiz(DataRepository data) {
        QuizSession quiz = new QuizSession(data.getQuiz());
        int count = 0;
        do {
            quiz.answer(quiz.current().isCorrect(true));
            count++;
        } while (quiz.next());
        check("all 10 correct answers give 10 points", count == 10 && quiz.getScore() == 10);
        check("the quiz knows each result", quiz.isFinished() && quiz.getResult(9));
    }
}
