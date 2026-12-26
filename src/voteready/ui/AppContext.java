package voteready.ui;

import java.nio.file.Path;

import voteready.AppInfo;
import voteready.data.DataRepository;
import voteready.data.PlanRepository;
import voteready.data.ProgressStore;
import voteready.data.Repository;
import voteready.exception.DataLoadException;
import voteready.model.VotingPlan;
import voteready.service.EligibilityService;
import voteready.service.OfflineAnswerSource;
import voteready.service.OnlineAnswerSource;
import voteready.service.QuestionService;
import voteready.service.SoundPlayer;

/** Creates the data and service objects once and shares them with all pages. */
public class AppContext {
    private final DataRepository data;
    private final Repository<VotingPlan> plans;
    private final ProgressStore progress;
    private final EligibilityService eligibility = new EligibilityService();
    private final QuestionService questions;
    private final SoundPlayer sound = new SoundPlayer();
    private Navigator navigator;

    public AppContext(Path folder) throws DataLoadException {
        data = new DataRepository();
        plans = new PlanRepository(folder.resolve("plans.txt"));
        progress = new ProgressStore(folder.resolve("progress.properties"));
        progress.applyTo(data.getChecklist());
        questions = new QuestionService(new OnlineAnswerSource(AppInfo.ASK_ADDRESS),
                new OfflineAnswerSource(data.getFaq()));
    }

    public void setNavigator(Navigator navigator) {
        this.navigator = navigator;
    }

    public void open(PageId page) {
        navigator.open(page);
    }

    public DataRepository getData() {
        return data;
    }

    public Repository<VotingPlan> getPlans() {
        return plans;
    }

    public ProgressStore getProgress() {
        return progress;
    }

    public EligibilityService getEligibility() {
        return eligibility;
    }

    public QuestionService getQuestions() {
        return questions;
    }

    public SoundPlayer getSound() {
        return sound;
    }
}
