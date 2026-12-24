package com.kjandgo.wordthinker.words.command.service;

import com.kjandgo.wordthinker.words.common.dto.WordDTO;

public interface WordsCommandService {
    void insertWord(Long memberId, WordDTO wordDTO);

    void updateWord(Long memberId, WordDTO wordDTO);

    void deleteWord(Long memberId, WordDTO wordDTO);
}
