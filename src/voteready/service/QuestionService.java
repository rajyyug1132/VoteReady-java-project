package voteready.service;

import voteready.exception.AnswerException;

/** Tries each answer source in order and returns the first answer. */
public class QuestionService {
    public static final int MAX_LENGTH = 500;
    private final AnswerSource[] sources;

    public QuestionService(AnswerSource... sources) {
        this.sources = sources;
    }

    /** Answers from the last source only. This source works without a network. */
    public String[] askOffline(String question) throws AnswerException {
        AnswerSource source = sources[sources.length - 1];
        return new String[] {source.getName(), source.answer(question)};
    }

    /** Returns two strings: the name of the source and the answer. */
    public String[] ask(String question) throws AnswerException {
        String text = question.trim();
        if (text.isEmpty()) {
            throw new AnswerException("Type a question first.");
        }
        if (text.length() > MAX_LENGTH) {
            throw new AnswerException("Use 500 characters or fewer.");
        }
        AnswerException last = new AnswerException("No answer source is available.");
        for (AnswerSource source : sources) {
            try {
                return new String[] {source.getName(), source.answer(text)};
            } catch (AnswerException e) {
                last = e;
            }
        }
        throw last;
    }
}
