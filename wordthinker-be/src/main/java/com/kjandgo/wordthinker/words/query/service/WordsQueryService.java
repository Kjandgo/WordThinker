package com.kjandgo.wordthinker.words.query.service;

import com.kjandgo.wordthinker.words.common.dto.WordDTO;

import java.util.List;

public interface WordsQueryService {
    List<WordDTO> getWords(Long memberId);

}
