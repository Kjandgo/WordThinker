package com.kjandgo.wordthinker.words.query.service;

import com.kjandgo.wordthinker.words.common.dto.WordDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface WordsQueryService {
    Page<WordDTO> getWords(Long memberId, Pageable pageable,String keyword);

}
