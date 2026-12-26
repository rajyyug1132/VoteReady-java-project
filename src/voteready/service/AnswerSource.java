package voteready.service;

import voteready.exception.AnswerException;

/** Something that can answer a voter's question. */
public interface AnswerSource {
    String getName();

    String answer(String question) throws AnswerException;
}
