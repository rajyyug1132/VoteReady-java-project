package voteready.data;

import java.nio.file.Path;
import java.time.LocalDate;

import voteready.exception.DataLoadException;
import voteready.exception.InvalidPlanException;
import voteready.exception.InvalidPlanException.Field;
import voteready.model.VotingPlan;

/** Stores voting plans and checks each plan before it is saved. */
public class PlanRepository extends FileRepository<VotingPlan> {

    public PlanRepository(Path file) throws DataLoadException {
        super(file);
        load();
    }

    @Override
    protected String toLine(VotingPlan p) {
        return String.join("\t", p.getName(), p.getState(), p.getConstituency(),
                p.getPollingStation(), p.getPollingDate().toString(), p.getIdDocument());
    }

    @Override
    protected VotingPlan fromFields(String[] f) {
        return new VotingPlan(f[0], f[1], f[2], f[3], LocalDate.parse(f[4]), f[5]);
    }

    @Override
    protected void validate(VotingPlan p) throws InvalidPlanException {
        if (p.getName().isEmpty()) {
            throw new InvalidPlanException(Field.NAME, "Enter your name.");
        }
        if (p.getPollingStation().isEmpty()) {
            throw new InvalidPlanException(Field.STATION, "Enter the polling station.");
        }
        if (p.getPollingDate().isBefore(LocalDate.now())) {
            throw new InvalidPlanException(Field.DATE, "The polling date cannot be in the past.");
        }
    }
}
